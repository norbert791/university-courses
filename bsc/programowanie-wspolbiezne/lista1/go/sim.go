package main

import (
	"context"
	"fmt"
	"math"
	"math/rand"
	"strings"
	"sync"
	"time"
)

type Coordinates [2]int

const boardWidth = 10
const boardHeight = 10
const numTravelers = 5

var emptyFieldString = strings.Repeat(" ", int(math.Ceil(math.Log10(boardWidth*boardHeight))))
var traceFieldString = strings.Repeat("-", int(math.Ceil(math.Log10(boardWidth*boardHeight))))
var paddingSize = int(math.Floor(math.Log10(boardWidth * boardHeight)))

type cameraCommand uint

const (
	lock cameraCommand = iota + 1
)

type fieldCommand uint

const (
	// traveler commands
	enter fieldCommand = iota + 1
	leave
	insert
	// camera commands
	photo
)

type request[T any] struct {
	body     T
	response chan<- bool
}

type cameraRequest request[cameraCommand]

type camera struct {
	fields   *board
	input    <-chan cameraRequest
	bodyChan chan fieldRequestCamBody
}

func NewCamera(fields *board, input <-chan cameraRequest) *camera {
	return &camera{
		fields:   fields,
		input:    input,
		bodyChan: make(chan fieldRequestCamBody),
	}
}

func (c *camera) Run(ctx context.Context) {
	ticker := time.Tick(5 * time.Second)

	c.makePhoto()

	for {
		select {
		case <-ctx.Done():
			return
		case <-ticker:
			c.makePhoto()
		case req := <-c.input:
			req.response <- true
		}
	}
}

func (c *camera) makePhoto() {
	state := make(map[Coordinates]travelerId, boardWidth*boardHeight)

	for y := 0; y < boardHeight; y++ {
		for x := 0; x < boardWidth; x++ {
			field := c.fields[x][y]
			field.camInput <- fieldRequestCam{response: c.bodyChan}
			resp := <-c.bodyChan
			if resp.visited && resp.id == 0 {
				state[Coordinates{x, y}] = 0
			}
			if resp.id > 0 {
				state[Coordinates{x, y}] = resp.id
			}
		}
	}
	c.printBoard(state)
}

func (*camera) printBoard(board map[Coordinates]travelerId) {
	fmt.Println(strings.Repeat("-", boardWidth*(paddingSize+1)+1))

	for y := 0; y < boardHeight; y++ {
		for x := 0; x < boardWidth; x++ {
			val, ok := board[Coordinates{x, y}]
			if !ok {
				fmt.Printf("|%s", emptyFieldString)
				continue
			}
			if board[Coordinates{x, y}] == 0 {
				fmt.Printf("|%s", strings.Repeat("-", paddingSize))
				continue
			}
			fmt.Printf("|%*d", paddingSize, val)
		}
		fmt.Print("|\n")
	}
	fmt.Println(strings.Repeat("-", boardWidth*(paddingSize+1)+1))
}

type travelerId uint

type traveler struct {
	board    *board
	cords    Coordinates
	id       travelerId
	response chan bool
}

func (t *traveler) Run(ctx context.Context) {
	ticker := time.Tick(1 * time.Second)

	for {
		select {
		case <-ctx.Done():
			return
		case <-ticker:
			t.move()
		}
	}
}

func (t *traveler) getNeighbours() []Coordinates {
	opts := []Coordinates{
		{t.cords[0] - 1, t.cords[1]},
		{t.cords[0] + 1, t.cords[1]},
		{t.cords[0], t.cords[1] - 1},
		{t.cords[0], t.cords[1] + 1},
	}

	result := make([]Coordinates, 0, len(opts))

	for i, cords := range opts {
		if cords[0] < 0 || cords[0] >= boardWidth || cords[1] < 0 || cords[1] >= boardHeight {
			continue
		}
		result = append(result, opts[i])
	}

	return result
}

func (t *traveler) move() {
	opts := t.getNeighbours()
	rand.Shuffle(len(opts), func(i, j int) { opts[i], opts[j] = opts[j], opts[i] })

	for _, opt := range opts {
		field := t.board[opt[0]][opt[1]]
		field.travInput <- fieldRequestTrav{body: fieldRequestTravBody{cm: enter, id: t.id, cords: t.cords}, response: t.response}
		if <-t.response {
			t.cords = opt
			return
		}
	}
}

func NewTraveler(b *board, id travelerId, cords Coordinates) *traveler {
	return &traveler{
		board:    b,
		cords:    cords,
		id:       id,
		response: make(chan bool),
	}
}

type fieldRequestTravBody struct {
	cm    fieldCommand
	id    travelerId
	cords Coordinates
}

type fieldRequestTrav request[fieldRequestTravBody]

type fieldRequestCamBody struct {
	id      travelerId
	visited bool
}

type fieldRequestCam struct {
	response chan<- fieldRequestCamBody
}

type field struct {
	board     *board
	id        travelerId
	visited   bool
	travInput chan fieldRequestTrav
	response  chan bool
	camInput  chan fieldRequestCam
	camera    chan<- cameraRequest
}

func NewField(b *board, camera chan<- cameraRequest) *field {
	return &field{
		board:     b,
		travInput: make(chan fieldRequestTrav),
		response:  make(chan bool),
		camInput:  make(chan fieldRequestCam),
		camera:    camera,
	}
}

func (f *field) Run(ctx context.Context) {
	for {
		select {
		case <-ctx.Done():
			return
		// traveler sends info
		case req := <-f.travInput:
			switch req.body.cm {
			// he wants to enter
			case enter:
				// if field is locked, traveler can't enter
				if f.id > 0 {
					req.response <- false
					continue
				}
				// Otherwise he can enter: start transaction
			TransactionEntry:
				for {
					select {
					// Lock onto camera channel
					case f.camera <- cameraRequest{body: lock, response: f.response}:
						// Wait for response - camera may be mid photo
						<-f.response
						// Send leave command to previous field
						f2 := f.board[req.body.cords[0]][req.body.cords[1]]
						f2.travInput <- fieldRequestTrav{fieldRequestTravBody{cm: leave}, f.response}
						// Wait untils it respond - they might be mid transaction
						<-f.response
						// Update field state
						f.visited = true
						f.id = req.body.id
						// Accept traveler
						req.response <- true
						break TransactionEntry

					// Camera may be mid photo and requests info
					case r := <-f.camInput:
						r.response <- fieldRequestCamBody{id: f.id, visited: f.visited}
					}
				}
			case leave:
				f.id = 0
				req.response <- true
			case insert:
				if f.id > 0 {
					req.response <- false
					continue
				}
			TransactionInsert:
				for {
					select {
					case f.camera <- cameraRequest{body: lock, response: f.response}:
						<-f.response
						f.visited = true
						f.id = req.body.id
						req.response <- true
						break TransactionInsert
					case r := <-f.camInput:
						r.response <- fieldRequestCamBody{id: 0, visited: f.visited}
					}
				}
			}
		case req := <-f.camInput:
			req.response <- fieldRequestCamBody{id: f.id, visited: f.visited}
			f.visited = false
		}
	}
}

type travelerSpanwer struct {
	board *board
	id    travelerId
	res   chan bool
	wg    sync.WaitGroup
}

func NewTravelerSpanwer(b *board) *travelerSpanwer {
	return &travelerSpanwer{board: b, id: 1, res: make(chan bool), wg: sync.WaitGroup{}}
}

func (t *travelerSpanwer) Run(ctx context.Context) {
	sleepPeriod := time.Second

	for {
		select {
		case <-time.After(sleepPeriod):
			t.spawn(ctx)
			sleepPeriod = time.Duration(rand.Intn(10)) * time.Second
		case <-ctx.Done():
			t.wg.Wait()
			return
		}
	}

}

func (t *travelerSpanwer) spawn(ctx context.Context) {
	randomField := Coordinates{rand.Intn(boardWidth), rand.Intn(boardHeight)}
	traveler := NewTraveler(t.board, travelerId(t.id), randomField)
	req := fieldRequestTrav{body: fieldRequestTravBody{cm: insert, id: traveler.id, cords: randomField}, response: t.res}
	t.id++

	t.wg.Add(1)

	t.board[randomField[0]][randomField[1]].travInput <- req
	<-t.res
	go func() { traveler.Run(ctx); t.wg.Done() }()
}

type board [boardWidth][boardHeight]*field
