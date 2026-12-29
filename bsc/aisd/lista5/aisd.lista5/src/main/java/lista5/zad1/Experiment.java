package lista5.zad1;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class Experiment {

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

        try (FileWriter writer = new FileWriter("zad1.csv")) {
            writer.write("length,comparisons_1,swaps_1,comparisons_10,swaps_10,comparisons_100,swaps_100\n");

            for (int i = minVal; i <= maxVal; i += step) {
                writer.write(i + ",");
                for (int k = 1; k <= 100; k *= 10) {
                    for (int j = 0; j < k; j++) {
                        List<Integer> list = randomList(i);
                        heapSort.sort(list);
                    }
                    long comparisons = heapSort.getComparisons() / k;
                    long swaps = heapSort.getSwaps() / k;
                    heapSort.clear();
                    writer.write(String.format("%d,%d", comparisons, swaps));
                    if (k < 100) {
                        writer.write(",");
                    } else {
                        writer.write("\n");
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
