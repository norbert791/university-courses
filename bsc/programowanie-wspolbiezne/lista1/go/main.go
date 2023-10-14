package main

import (
	"context"
	"os"
	"os/signal"
)

func main() {
	b := board{}
	input := make(chan cameraRequest)
	cam := NewCamera(&b, input)

	for i := range b {
		for j := range b[i] {
			b[i][j] = NewField(&b, input)
		}
	}

	sigChan := make(chan os.Signal, 1)
	signal.Notify(sigChan, os.Interrupt)

	ctx := context.Background()
	spawnerContext, h1 := context.WithCancel(ctx)
	cameraContext, h2 := context.WithCancel(ctx)
	fieldContext, h3 := context.WithCancel(ctx)

	spawner := NewTravelerSpanwer(&b)

	go func() {
		spawner.Run(spawnerContext)
		h2()
	}()

	for _, row := range b {
		for _, f := range row {
			go f.Run(fieldContext)
		}
	}

	finished := make(chan struct{})

	go func() { cam.Run(cameraContext); h3(); close(finished) }()

	<-sigChan

	h1()
	<-finished
}
