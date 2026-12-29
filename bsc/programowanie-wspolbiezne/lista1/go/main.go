package main

import (
	"context"
	"os"
	"os/signal"
	"time"
)

func main() {
	b := board{}
	input := make(chan cameraRequest)
	cam := NewCamera(&b, input)

	idChan := make(chan travelerId)

	for i := range b {
		for j := range b[i] {
			b[i][j] = NewField(input, idChan, &b, Coordinates{i, j})
		}
	}

	sigChan := make(chan os.Signal, 1)
	signal.Notify(sigChan, os.Interrupt)

	ctx := context.Background()
	ctx, cancel := context.WithCancel(ctx)

	for i := range b {
		for j := range b[i] {
			go b[i][j].Run(ctx)
		}
	}

	go cam.Run(ctx)
	go func() {
		for i := 1; i <= numTravelers; i++ {
			idChan <- travelerId(i)
			time.Sleep(time.Second * 5)
		}
	}()

	<-sigChan
	cancel()
	time.Sleep(time.Second)
}
