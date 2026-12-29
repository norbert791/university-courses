package lista5.zad1;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class ExperimentV2 {

    private static List<Integer> randomList(int size) {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            list.add((int) (ThreadLocalRandom.current().nextInt(0, 2 * size - 1)));
        }
        return list;
    }

    public static void main(String[] args) {

        final int minVal = 100;
        final int step = 100;
        final int maxVal = 1_000;

        HeapSort<Integer> heapSort = new HeapSort<>();

        for (int k = 1; k <= 100; k *= 10) {
            try (FileWriter writer = new FileWriter("tFile" + "K" + k + ".txt")) {
                for (int i = minVal; i <= maxVal; i += step) {

                    for (int j = 0; j < k; j++) {
                        List<Integer> list = randomList(i);
                        heapSort.sort(list);
                    }
                    long comparisons = heapSort.getComparisons() / k;
                    long swaps = heapSort.getSwaps() / k;
                    heapSort.clear();
                    writer.write(String.format("%d %d\n", comparisons, swaps));
                }
            }
            catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
