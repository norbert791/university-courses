package lista5.zad4;

import lista5.zad1.HeapSort;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class Experiment {

    private static List<Integer> randomInts(int numberOfInts) {
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < numberOfInts; i++) {
            result.add(ThreadLocalRandom.current().nextInt(0, 2 * numberOfInts - 1));
        }
        return result;
    }

    public static void main(String[] args) {

        final int minVal = 1_000;
        final int step = 1_000;
        final int maxVal = 5_000;
        final int k = 1;

        LongestCommonSubsequence<Integer> alg = new LongestCommonSubsequence<>();

        try (FileWriter writer = new FileWriter("zad4.csv")) {
            writer.write("length,comparisons\n");

            for (int i = minVal; i <= maxVal; i += step) {
                for (int j = 0; j < k; j++) {
                    List<Integer> list = randomInts(i);
                    List<Integer> list2 = randomInts(i);
                    alg.longestCommonSubsequence(list, list2);
                }
                long comparisons = alg.getComparisons() / k;
                alg.clear();
                writer.write(String.format("%d,%d\n", i, comparisons));

            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
