package main

import (
	"math"
	"strings"
)

const boardWidth = 10
const boardHeight = 10
const numTravelers = 5

const (
	reqMove reqType = iota
	reqLeave
)

var spaceLength = int(math.Ceil(math.Log10(numTravelers)))
var space = strings.Repeat(" ", int(spaceLength))

type reqType uint

type travelerId uint

type traveler struct {
	id travelerId
	x  uint
	y  uint
}

type field struct {
	travelerId travelerId
	occupied   bool
	req        chan travelerId
	resp       chan bool
}
