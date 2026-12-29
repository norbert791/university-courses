package mysync

type Semaphore struct {
	queue chan struct{}
}

func NewSemaphore(n int) Semaphore {
	if n <= 0 {
		panic("semaphore: must have positive capacity")
	}
	return Semaphore{queue: make(chan struct{}, n)}
}

func (s *Semaphore) Lock() {
	s.queue <- struct{}{}
}

func (s *Semaphore) Release() {
	<-s.queue
}
