package main

import (
	"context"
	"fmt"
	"time"
)

type Coordinates [2]uint

const boardWidth = 10
const boardHeight = 10
const numTravelers = 5

type cameraCommand uint

const (
	lock cameraCommand = iota + 1
	unlock
)

type fieldCommand uint

const (
	// traveler commands
	enter fieldCommand = iota + 1
	leave
	// camera commands
	photo
)

type request[T any] struct {
	body     T
	response chan<- bool
}

type cameraRequest request[cameraCommand]

type camera struct {
	// TODO: remove counter
	counter  uint
	selfLock bool
	input    <-chan cameraRequest
	response chan bool
}

func (c *camera) Run(ctx context.Context) {
	ticker := time.Tick(1 * time.Second)
	for {
		select {
		case <-ticker:
			c.makePhoto(ctx)
		case req := <-c.input:
			switch req.body {
			case lock:
				c.counter++
				req.response <- true
			case unlock:
				c.counter--
				req.response <- true
			default:
				req.response <- false
			}
		}
	}
}

func (c *camera) handle(req *cameraRequest) {
	switch req.body {
	case lock:
		if !c.selfLock {
			c.counter++
		}
		req.response <- !c.selfLock
	case unlock:
		c.counter--
		req.response <- true
	default:
		req.response <- false
	}
}

func (c *camera) makePhoto(_ context.Context) {
	c.selfLock = true
	for c.counter > 0 {
		req := <-c.input
		c.handle(&req)
	}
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

type travelerId uint

type traveler struct {
	cords    Coordinates
	id       travelerId
	response chan bool
}

type fieldRequestTrav request[struct {
	fieldCommand
	id    travelerId
	cords Coordinates
}]

type fieldRequestCam request[cameraCommand]

type field struct {
	id        travelerId
	occupied  bool
	visited   bool
	travInput chan<- fieldRequestTrav
	camInput  chan<- cameraRequest
	response  chan bool
}

type board map[Coordinates]field
