package mps.lista7.zad3;

import java.time.Duration;

public record SimulationRecord(int size, int numberOfComparisons, int numberOfSwaps, Duration timeOfExecution) {
    @Override
    public String toString() {
        return size + " " + numberOfComparisons +
                " " + numberOfSwaps + " " + timeOfExecution.toMillis();

    }
}
