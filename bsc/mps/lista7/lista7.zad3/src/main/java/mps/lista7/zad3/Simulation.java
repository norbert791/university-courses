package mps.lista7.zad3;

import java.time.Duration;
import java.time.Instant;

public class Simulation {
    private final RandomNumberGenerator generator = new XoroshiroAdapter();

    public final SimulationRecord runSimulation(int permutationLength){
        int[] array = generator.generateRandomPermutation(permutationLength);
        return insertionSort(array);
    }

    private SimulationRecord insertionSort(int[] array) {
        int key;
        int i;
        int numOfSwaps = 0;
        int numOfComparisons = 0;
        Instant start = Instant.now();
        for(int j = 1; j < array.length; j++){
            key = array[j];
            i = j - 1;
            while (i > -1 && array[i] > key) {
                array[i + 1] = array[i];
                i = i - 1;
                numOfComparisons++;
            }
            array[i + 1] = key;
            numOfSwaps++;
            numOfComparisons++;
        }
        Instant end = Instant.now();
        return new SimulationRecord(array.length, numOfComparisons, numOfSwaps, Duration.between(start, end));
    }
}
