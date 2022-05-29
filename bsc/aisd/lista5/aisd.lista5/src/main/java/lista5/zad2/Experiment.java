package lista5.zad2;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class Experiment {

    private static List<Integer> randomInts(long numberOfInts) {
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < numberOfInts; i++) {
            result.add(ThreadLocalRandom.current().nextInt());
        }
        return result;
    }
    private static class Instance {
        public long number = 0;
        public long comparisons = 0;
        public long swaps = 0;

        public Instance(long number) {
            this.number = number;
        }

        @Override
        public String toString() {
            return Long.toString(number) + "," + Long.toString(comparisons) + "," + Long.toString(swaps);
        }
    }

    public static void main(String[] args) {
        final int minVal = 10_000;
        final int step = 10_000;
        final int maxVal = 100_000;

        List<Instance> insertionList = Collections.synchronizedList(new ArrayList<Instance>());
        List<Instance> deletionList = Collections.synchronizedList(new ArrayList<Instance>());

        Stream<Integer> stream = Stream.of(minVal);
        for (int i = minVal * 2; i <= maxVal; i += step) {
            stream = Stream.concat(stream, Stream.of(i));
        }

        stream = StreamSupport.stream(stream.spliterator(), true);

        stream.forEach( number -> {
            System.out.println("Processing number: " + number);

            Instance insertions = new Instance(number);
            Instance deletion = new Instance(number);
            Heap<Integer> heap = new ListHeap<>();
            List<Integer> list = randomInts(number);

            for (Integer integer : list) {
                heap.insert(integer);
                insertions.comparisons += heap.getComparisons();
                insertions.swaps += heap.getSwaps();
                heap.clearStats();
            }

            insertions.comparisons /= number;
            insertions.swaps /= number;

            heap.clearStats();

            for (Integer integer : list) {
                heap.extractMax();
                deletion.comparisons += heap.getComparisons();
                deletion.swaps += heap.getSwaps();
                heap.clearStats();
            }

            deletion.comparisons /= number;
            deletion.swaps /= number;

            insertionList.add(insertions);
            deletionList.add(deletion);

        });

        insertionList.sort(Comparator.comparingLong(instance -> instance.number));
        deletionList.sort(Comparator.comparingLong(instance -> instance.number));

        try (FileWriter writer = new FileWriter("zad2Insertions.csv")) {
            writer.write("length,comparisons,swaps\n");
            for (Instance temp : insertionList) {
                writer.write(temp.toString() + "\n");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try (FileWriter writer = new FileWriter("zad2IDeletions.csv")) {
            writer.write("length,comparisons,swaps\n");
            for (Instance temp : deletionList) {
                writer.write(temp.toString() + "\n");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
