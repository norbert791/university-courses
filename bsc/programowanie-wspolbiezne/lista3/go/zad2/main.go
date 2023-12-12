package main

import (
	"context"
	"fmt"
	"math/rand"
	"os"
	"os/signal"
	"time"

	"norbert.lista3/mysync"
)

const numOfReaders = 15
const numOfWriters = 2

const readerSleepMs = 1000
const writerSleepMs = readerSleepMs * 3

type Printer struct {
	Input  chan string
	Remove chan string

	list map[string]struct{}
}

func (p *Printer) Run(ctx context.Context) {
	for {
		select {
		case <-ctx.Done():
			return
		case element := <-p.Input:
			p.list[element] = struct{}{}
			p.print()
		case id := <-p.Remove:
			delete(p.list, id)
			p.print()
		}
	}
}

func (p *Printer) print() {
	fmt.Println(p.list)
}

var globalPrinter = Printer{Input: make(chan string, numOfReaders), Remove: make(chan string, numOfReaders+numOfWriters), list: make(map[string]struct{})}

func main() {

	ctx := context.Background()
	ctx, cancel := signal.NotifyContext(ctx, os.Interrupt, os.Kill)
	defer cancel()

	mtx := mysync.NewRWMutex()

	go globalPrinter.Run(ctx)

	for i := 0; i < numOfReaders; i++ {
		go func(id int) {
			for {
				delay := rand.Int63n(readerSleepMs) + readerSleepMs/10
				select {
				case <-ctx.Done():
					return
				case <-time.After(time.Duration(delay) * time.Millisecond):
					mtx.RLock()
					globalPrinter.Input <- fmt.Sprintf("R-%d", id)
					time.Sleep(time.Duration(delay) * time.Millisecond)
					globalPrinter.Remove <- fmt.Sprintf("R-%d", id)
					mtx.RUnlock()
				}
			}
		}(i)
	}

	for i := 0; i < numOfWriters; i++ {
		go func(id int) {
			for {
				delay := rand.Int63n(writerSleepMs) + writerSleepMs/10
				lockTime := rand.Int63n(readerSleepMs) + readerSleepMs/10
				select {
				case <-ctx.Done():
					return
				case <-time.After(time.Duration(delay) * time.Millisecond):
					mtx.Lock()
					globalPrinter.Input <- fmt.Sprintf("W-%d", id)
					time.Sleep(time.Duration(lockTime) * time.Millisecond)
					globalPrinter.Remove <- fmt.Sprintf("W-%d", id)
					mtx.Unlock()
				}
			}
		}(i)
	}

	<-ctx.Done()

}
