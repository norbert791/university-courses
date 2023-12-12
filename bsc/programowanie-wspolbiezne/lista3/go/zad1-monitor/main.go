package main

import (
	"context"
	"fmt"
	"math/rand"
	"os"
	"os/signal"
	"sync"
	"time"

	"norbert.lista3/mysync"
)

const numOfPhilosophers = 10
const sleepMs = 10000

type Fork struct {
	free bool
	id   int
}

type Philosopher struct {
	id        int
	leftFork  *Fork
	rightFork *Fork
}

type monitor struct {
	forks [numOfPhilosophers]Fork

	mtx      mysync.Semaphore
	waitChan chan struct{}
	waiting  int
}

func (m *monitor) pickForks(ctx context.Context, leftId, rightId int, f func(id1, id2 int)) {
	for {
		m.mtx.Lock()
		if m.forks[leftId].free && m.forks[rightId].free {
			m.forks[leftId].free = false
			m.forks[rightId].free = false
			m.mtx.Release()
			f(leftId, rightId)
			m.mtx.Lock()
			m.forks[leftId].free = true
			m.forks[rightId].free = true
			if m.waiting > 0 {
				m.waiting--
				select {
				case <-ctx.Done():
				case m.waitChan <- struct{}{}:
				}
			}
			m.mtx.Release()
			return
		} else {
			m.waiting++
			m.mtx.Release()

			select {
			case <-ctx.Done():
			case <-m.waitChan:
			}
		}
	}
}

type listElement struct {
	leftId  int
	rightId int
	philId  int
}

type Printer struct {
	Input  chan listElement
	Remove chan int

	list map[int]listElement
}

func (p *Printer) Run(ctx context.Context) {
	for {
		select {
		case <-ctx.Done():
			return
		case element := <-p.Input:
			p.list[element.leftId] = element
			p.print()
		case id := <-p.Remove:
			delete(p.list, id)
			p.print()
		}
	}
}

func (p *Printer) print() {
	str := "["
	for _, v := range p.list {
		str += fmt.Sprintf(" (LF:%d, P:%d, RF:%d)", v.leftId, v.philId, v.rightId)
	}
	str += " ]"
	fmt.Println(str)
}

var globalPrinter = Printer{Input: make(chan listElement, numOfPhilosophers), Remove: make(chan int, numOfPhilosophers), list: make(map[int]listElement)}

var globalMonitor = monitor{waitChan: make(chan struct{}), mtx: mysync.NewSemaphore(1)}

func (p *Philosopher) Run(ctx context.Context) {
	for {
		sleepTime := rand.Int63n(sleepMs) + sleepMs/10
		select {
		case <-ctx.Done():
			return
		case <-time.After(time.Duration(sleepTime) * time.Millisecond):
			p.eat(ctx)
		}
	}
}

func (p *Philosopher) eat(ctx context.Context) {
	globalMonitor.pickForks(ctx, p.leftFork.id, p.rightFork.id, func(id1, id2 int) {
		select {
		case <-ctx.Done():
			return
		case globalPrinter.Input <- listElement{leftId: p.leftFork.id, rightId: p.rightFork.id, philId: p.id}:
			sleepTime := rand.Int63n(sleepMs) + sleepMs/10
			time.Sleep(time.Duration(sleepTime) * time.Millisecond)
		}
		select {
		case <-ctx.Done():
			return
		case globalPrinter.Remove <- p.id:
		}
	})
}

func main() {
	philosophers := [numOfPhilosophers]Philosopher{}

	for i := 0; i < numOfPhilosophers; i++ {
		globalMonitor.forks[i] = Fork{free: true, id: i}
	}

	for i := 0; i < numOfPhilosophers; i++ {
		philosophers[i] = Philosopher{id: i, leftFork: &globalMonitor.forks[i], rightFork: &globalMonitor.forks[(i+1)%numOfPhilosophers]}
	}

	wg := sync.WaitGroup{}

	ctx := context.Background()
	ctx, cancel := signal.NotifyContext(ctx, os.Interrupt, os.Kill)
	defer cancel()

	wg.Add(1)
	go func() {
		defer wg.Done()
		go globalPrinter.Run(ctx)
	}()
	for i := 0; i < numOfPhilosophers; i++ {
		i := i
		wg.Add(1)
		go func() {
			defer wg.Done()
			philosophers[i].Run(ctx)
		}()
	}
	<-ctx.Done()

	wg.Wait()
}
