package main

import (
	"context"
	"fmt"
	"math"
	"math/rand"
	"strings"
	"time"
)

type Coordinates [2]int

const boardWidth = 10
const boardHeight = 10
const numTravelers = 5

var emptyFieldString = strings.Repeat(" ", int(math.Log10(numTravelers))+1)
var traceFieldString = strings.Repeat("-", int(math.Log10(numTravelers))+1)
var paddingSize = int(math.Floor(math.Log10(numTravelers)))

type fieldCommand uint

const (
	// traveler commands
	enter fieldCommand = iota + 1
	leave
	// camera commands
	photo
)

type travellerCommand uint

const (
	travLock travellerCommand = iota + 1
	travUnlock
	report
)

type cameraRequest request[*traveler]

type camera struct {
	board     *board
	travelers []*traveler
	camReq    <-chan cameraRequest
}

func NewCamera(fields *board, input <-chan cameraRequest) *camera {
	return &camera{
		board:  fields,
		camReq: input,
	}
}

func (c *camera) Run(ctx context.Context) {
	ticker := time.NewTicker(time.Duration(rand.Int63n(9)+1) * time.Second)
	defer ticker.Stop()
	c.makePhoto(ctx)

	for {
		select {
		case <-ctx.Done():
			return
		case <-ticker.C:
			c.makePhoto(ctx)
		case req := <-c.camReq:
			trav := req.body
			c.travelers = append(c.travelers, trav)
			req.response <- true
		}
	}
}

type pair struct {
	f, t Coordinates
}

func (c *camera) makePhoto(ctx context.Context) {
	state := make(map[Coordinates]travelerId, boardWidth*boardHeight)
	edges := make(map[pair]struct{})
	wildLocators := make(map[Coordinates]struct{})
	killerLocators := make(map[Coordinates]struct{})

	reportChan := make(chan travelerReport)

	for _, trav := range c.travelers {
		select {
		case <-ctx.Done():
			return
		case trav.Req <- travelerRequest{command: travLock}:
		}
	}
	defer func() {
		for _, trav := range c.travelers {
			select {
			case <-ctx.Done():
			case trav.Req <- travelerRequest{command: travUnlock}:
			}
		}
	}()

	for _, trav := range c.travelers {
		select {
		case <-ctx.Done():
			return
		case trav.Req <- travelerRequest{command: report, response: reportChan}:
			resp := <-reportChan
			if !resp.alive {
				continue
			}
			switch resp.travType {
			case TravelerTypeNormal:
				state[resp.pos] = trav.id
				for _, v := range resp.hist {
					edges[v] = struct{}{}
				}
			case TravelerTypeWild:
				wildLocators[resp.pos] = struct{}{}
			case TravelerTypeKiller:
				killerLocators[resp.pos] = struct{}{}
			}
		}
	}

	c.printBoard(state, edges, wildLocators, killerLocators)
}

func (*camera) printBoard(board map[Coordinates]travelerId, edges map[pair]struct{}, wildLocators map[Coordinates]struct{}, killerLocators map[Coordinates]struct{}) {
	fmt.Println(strings.Repeat("-", 2*(boardWidth*(paddingSize+1)+1)))

	for y := 0; y < boardHeight; y++ {
		for x := 0; x < boardWidth; x++ {
			// print vertex
			if val, ok := board[Coordinates{x, y}]; ok {
				fmt.Printf("%*d", paddingSize, val)
			} else if _, ok := wildLocators[Coordinates{x, y}]; ok {
				fmt.Printf("%*s", paddingSize, "*")
			} else if _, ok := killerLocators[Coordinates{x, y}]; ok {
				fmt.Printf("%*s", paddingSize, "#")
			} else {
				fmt.Printf("%*d", paddingSize, 0)
			}
			// print horizontal edge
			if _, ok := edges[pair{Coordinates{x, y}, Coordinates{x + 1, y}}]; ok {
				fmt.Print(traceFieldString)
			} else if _, ok := edges[pair{Coordinates{x + 1, y}, Coordinates{x, y}}]; ok {
				fmt.Print(traceFieldString)
			} else {
				fmt.Printf("%s", emptyFieldString)
			}
		}
		fmt.Print("\n")
		// Print vertical edge
		for i := 0; i < paddingSize+1; i++ {
			for x := 0; x < boardWidth; x++ {
				if _, ok := edges[pair{Coordinates{x, y}, Coordinates{x, y + 1}}]; ok {
					fmt.Print("|")
				} else if _, ok := edges[pair{Coordinates{x, y + 1}, Coordinates{x, y}}]; ok {
					fmt.Print("|")
				} else {
					fmt.Print(" ")
				}
				fmt.Printf("%s", emptyFieldString)
			}
			fmt.Print("\n")
		}
	}
	fmt.Println(strings.Repeat("-", 2*(boardWidth*(paddingSize+1)+1)))
}

type travelerId uint

type TravelerType uint

const (
	TravelerTypeNormal TravelerType = iota
	TravelerTypeWild
	TravelerTypeKiller
)

type travelerReport struct {
	travType TravelerType
	pos      Coordinates
	hist     []pair
	alive    bool
}

type travelerRequest struct {
	command  travellerCommand
	response chan<- travelerReport
}

type traveler struct {
	travType     TravelerType
	visitedEdges []pair
	board        *board
	cords        Coordinates
	id           travelerId
	response     chan bool
	dead         chan struct{}

	Req chan travelerRequest
}

func (t *traveler) Run(ctx context.Context) {
	ticker := time.NewTicker(time.Duration(rand.Int63n(9000)+1000) * time.Millisecond)
	// travelers thare are not normal will stop immediately
	if t.travType == TravelerTypeNormal {
		defer ticker.Stop()
	} else {
		ticker.Stop()
	}
	running := true

	alive := true

	for alive {
		select {
		case <-maybe[struct{}](t.dead, running):
			alive = false
			t.board[t.cords[0]][t.cords[1]].TravInput <- fieldRequestTrav{body: fieldRequestTravBody{cm: leave}, response: t.response}
			<-t.response
		case <-ctx.Done():
			return
		case <-maybe[time.Time](ticker.C, running):
			t.move()
		case req := <-t.Req:
			switch req.command {
			case travLock:
				running = false
			case travUnlock:
				running = true
			case report:
				req.response <- travelerReport{pos: t.cords, hist: t.visitedEdges, travType: t.travType, alive: true}
				t.visitedEdges = nil
			}
		}
	}

	for {
		select {
		case <-ctx.Done():
			return
		case req := <-t.Req:
			if req.command == report {
				req.response <- travelerReport{pos: t.cords, hist: t.visitedEdges, travType: t.travType, alive: false}
				return
			}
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
		field.TravInput <- fieldRequestTrav{body: fieldRequestTravBody{cm: enter, id: t.id, dead: t.dead}, response: t.response}
		if <-t.response {
			// leave the previous field
			t.board[t.cords[0]][t.cords[1]].TravInput <- fieldRequestTrav{body: fieldRequestTravBody{cm: leave}, response: t.response}
			<-t.response
			// update visited edges
			t.visitedEdges = append(t.visitedEdges, pair{t.cords, opt})
			// substitue current cords
			t.cords = opt
			return
		}
	}
}

func NewTraveler(b *board, id travelerId, cords Coordinates, travType TravelerType) *traveler {
	return &traveler{
		Req:      make(chan travelerRequest),
		board:    b,
		cords:    cords,
		id:       id,
		response: make(chan bool),
		travType: travType,
		dead:     make(chan struct{}),
	}
}

type fieldRequestTravBody struct {
	cm   fieldCommand
	id   travelerId
	dead chan struct{}
}

type fieldRequestTrav request[fieldRequestTravBody]

type field struct {
	TravInput chan fieldRequestTrav

	occupied bool
	board    *board
	cords    Coordinates

	camera    chan<- cameraRequest
	idChan    <-chan travelerId
	recycleId chan<- travelerId
}

func NewField(camera chan<- cameraRequest, idChan <-chan travelerId, board *board, cords Coordinates, recycleId chan<- travelerId) *field {
	return &field{
		board:     board,
		cords:     cords,
		TravInput: make(chan fieldRequestTrav),
		camera:    camera,
		idChan:    idChan,
		recycleId: recycleId,
	}
}

func (f *field) Run(ctx context.Context) {
	nextSpawn := time.Now().Add(time.Duration(rand.Intn(10000)) * time.Millisecond)
	nextWeirdSpawn := time.After(time.Duration(rand.Intn(10000)) * time.Millisecond)
	var toSpawn *traveler
	response := make(chan bool)
	expirationChan := make(<-chan time.Time)

	for {
		select {
		case <-ctx.Done():
			return
		// traveler sends info
		case <-expirationChan:
			expirationChan = nil
			close(toSpawn.dead)
			toSpawn = nil
			nextSpawn = time.Now().Add(time.Duration(rand.Intn(10000)) * time.Millisecond)
			f.occupied = false
		case req := <-f.TravInput:
			switch req.body.cm {
			case enter:
				if f.occupied {
					req.response <- false
					continue
				}
				if toSpawn != nil && toSpawn.travType == TravelerTypeKiller {
					close(toSpawn.dead)
					close(req.body.dead)
					f.recycleId <- req.body.id
					expirationChan = nil
					toSpawn = nil
					continue
				}
				f.occupied = true
				req.response <- true
			case leave:
				f.occupied = false
				req.response <- true
			}
		case <-maybe[time.Time](nextWeirdSpawn, toSpawn == nil && !f.occupied):
			flip := rand.Float32()
			if flip < 0.5 {
				toSpawn = NewTraveler(f.board, 0, f.cords, TravelerTypeWild)
			} else {
				toSpawn = NewTraveler(f.board, 0, f.cords, TravelerTypeKiller)
			}
			f.occupied = true
		case id := <-maybe[travelerId](f.idChan, !f.occupied && toSpawn == nil && nextSpawn.After(time.Now())):
			toSpawn = NewTraveler(f.board, id, f.cords, TravelerTypeNormal)
			f.occupied = true
		case maybe[cameraRequest](f.camera, toSpawn != nil) <- cameraRequest{toSpawn, response}:
			if <-response {
				spawned := toSpawn
				switch toSpawn.travType {
				case TravelerTypeNormal:
					toSpawn = nil
					nextSpawn = time.Now().Add(time.Duration(rand.Intn(10000)) * time.Millisecond)
				case TravelerTypeKiller:
					f.occupied = false
					fallthrough
				case TravelerTypeWild:
					temp := time.After(time.Duration(rand.Int63n(29000)+1000) * time.Millisecond)
					expirationChan = temp
				}
				go spawned.Run(ctx)
			} else {
				panic("camera rejected traveler")
			}
		}
	}
}

type board [boardWidth][boardHeight]*field

func maybe[T any, C interface{ <-chan T | chan<- T | chan T }](ch C, cond bool) C {
	if cond {
		return ch
	}
	return nil
}

type request[T any] struct {
	body     T
	response chan<- bool
}
