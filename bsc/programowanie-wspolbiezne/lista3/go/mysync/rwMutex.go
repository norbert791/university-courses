package mysync

import "sync"

const numOfReaders = 30
const numOfWriters = 1

type RWMutex struct {
	readers int
	writing bool

	okToRead        sync.Cond
	okToWrite       sync.Cond
	writersWainting int
	mtx             *sync.Mutex
}

func (r *RWMutex) RLock() {
	r.mtx.Lock()
	for r.writing || r.writersWainting > 0 {
		r.okToRead.Wait()
	}
	r.readers++
	r.mtx.Unlock()
}

func (r *RWMutex) RUnlock() {
	r.mtx.Lock()
	r.readers--
	if r.readers == 0 {
		r.okToWrite.Signal()
	}
	r.mtx.Unlock()
}

func (r *RWMutex) Lock() {
	r.mtx.Lock()
	for r.writing || r.readers > 0 {
		r.writersWainting++
		r.okToWrite.Wait()
		r.writersWainting--
	}
	r.writing = true
	r.mtx.Unlock()
}

func (r *RWMutex) Unlock() {
	r.mtx.Lock()
	r.writing = false

	r.okToRead.Signal()
	r.okToWrite.Signal()
	r.mtx.Unlock()

}

func NewRWMutex() RWMutex {
	mtx := &sync.Mutex{}
	return RWMutex{okToRead: *sync.NewCond(mtx), okToWrite: *sync.NewCond(mtx), mtx: mtx}
}
