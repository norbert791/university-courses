package main

import (
	"context"
	"log/slog"
	"os"
	"os/signal"
	"time"
)

var logger *slog.Logger

func main() {
	loggerFile, err := os.Create("log.txt")
	if err != nil {
		panic(err)
	}
	defer loggerFile.Close()
	logger = slog.New(slog.NewTextHandler(loggerFile, nil))

	b := board{}
	input := make(chan cameraRequest)
	cam := NewCamera(&b, input)

	idChan := make(chan travelerId)
	recycleId := make(chan travelerId)

	for i := range b {
		for j := range b[i] {
			b[i][j] = NewField(input, idChan, &b, Coordinates{i, j}, recycleId)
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
		idList := make([]travelerId, 0, numTravelers)
		for i := travelerId(2); i <= numTravelers; i++ {
			idList = append(idList, i)
		}
		ticker := time.NewTicker(time.Second * 5)
		defer ticker.Stop()
		ready := true
		nextId := travelerId(1)

		for {
			if nextId == 0 {
				panic("nextId is 0")
			}
			select {
			case <-ctx.Done():
				return
			case maybe[travelerId](idChan, ready) <- nextId:
				ready = false
			case <-maybe[time.Time](ticker.C, len(idList) > 0 && !ready):
				nextId = idList[len(idList)-1]
				ready = true
				idList = idList[:len(idList)-1]
			case temp := <-recycleId:
				idList = append(idList, temp)
			}
		}
	}()

	<-sigChan
	cancel()
	time.Sleep(time.Second)
}
