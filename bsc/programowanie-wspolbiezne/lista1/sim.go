package main

import (
	"context"
	"fmt"
	"math"
	"strings"
)

const boardWidth = 10
const boardHeight = 10
const numTravelers = 5

var spaceLength = int(math.Ceil(math.Log10(numTravelers)))
var space = strings.Repeat(" ", int(spaceLength))

type travelerCommand uint
type fieldCommand uint
type cameraCommand uint
type travelerId uint

const (
	travelerAccepted travelerCommand = 1
	travelerDenied   travelerCommand = 2
)

const (
	fieldEntry fieldCommand = iota + 1
	fieldLeave fieldCommand = iota + 1
)

const (
	cameraMove = iota + 1
)

type Coordinates struct {
	X, Y uint
}

type TravelerData struct {
	Coordinates
	id travelerId
}

type traveler struct {
	TravelerData
	input chan<- travelerCommand
	board *board
	id    travelerId
}

type fieldRequest struct {
	TravelerData
	Cmd  fieldCommand
	resp chan<- travelerCommand
}

type field struct {
	manager         chan<- TravelerData
	input           <-chan *fieldRequest
	currentTraveler travelerId
}

func (f *field) Run(ctx context.Context) {
	for {
		val, ok := cancalableReceive(ctx, f.input)
		if !ok {
			return
		}
		if f.currentTraveler > 0 {
			val.resp <- travelerDenied
			continue
		}
		if val.Cmd == fieldEntry {
			if ok := f.handleTravelerEntry(ctx, val); !ok {
				return
			}
		} else {

		}
	}
}

func (f *field) handleTravelerEntry(ctx context.Context, val *fieldRequest) bool {
	if f.currentTraveler > 0 {
		return cancalableSend(ctx, val.resp, travelerDenied)
	}
	ok := cancalableSend(ctx, f.manager, TravelerData{Coordinates: Coordinates{val.X, val.Y}, id: val.id})
	if !ok {
		return false
	}
	f.currentTraveler = val.id
	return cancalableSend(ctx, val.resp, travelerAccepted)
}

type board [boardWidth][boardHeight]chan<- fieldRequest

type manager struct {
	currentState   []TravelerData
	visitedFields  []Coordinates
	datas          <-chan TravelerData
	camera         chan<- TravelerData
	requestPicture <-chan struct{}
}

type camera struct {
	currentState map[Coordinates]travelerId
}

func (c *camera) printBoard() {
	for y := uint(0); y < boardHeight; y++ {
		for x := uint(0); x < boardWidth; x++ {
			if v, ok := c.currentState[Coordinates{x, y}]; ok {
				fmt.Printf("|%d", v)
			} else {
				print(space)
			}
		}
		println()
	}
}

func cancalableSend[T any](ctx context.Context, ch chan<- T, v T) bool {
	select {
	case <-ctx.Done():
		return false
	case ch <- v:
		return true
	}
}

func cancalableReceive[T any](ctx context.Context, ch <-chan T) (T, bool) {
	var res T
	select {
	case <-ctx.Done():
		return res, false
	case v := <-ch:
		return v, true
	}
}
