package norbert.aisd.lista4.zad4;

import norbert.aisd.lista4.MyInteger;
import norbert.aisd.lista4.zad1.BinaryTree;
import norbert.aisd.lista4.zad3.RedBlackTree;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class Experiment2 {
    private static class Instance {
        public long length = 0;
        public long averageComparisons = 0;
        public long maxComparisons = 0;
        public long averageGets = 0;
        public long maxGets = 0;
        public long averageSets = 0;
        public long maxSets = 0;
        public long averageHeight = 0;
        public long maxHeight = 0;
        public Instance(long length) {
            this.length = length;
        }

        @Override
        public String toString() {
            return length + "," + averageComparisons + "," + maxComparisons + ","
                    + averageGets + "," + maxGets + "," + averageSets
                    + "," + maxSets + "," + averageHeight + "," + maxHeight + "\n";
        }
    }

    private static void randomNumbers(Collection<Integer> collection, int size) {
        collection.clear();
        for (int i = 0; i < size; i++) {
            collection.add(ThreadLocalRandom.current().nextInt(size * 2 - 1));
        }
    }
    private static final int start = 10000;
    private static final int finish = 10 * start;

    public static void main(String[] args) {

        try (FileWriter writer = new FileWriter("zad4sorted.csv")) {

            writer.write("Length,AverageComparisons,MaxComparisons,AverageGets,MaxGets,AverageSets,MaxSets,AverageHeight,MaxHeight\n");

            List<Instance> results = Collections.synchronizedList(new ArrayList<>());

            Stream<Integer> stream = Stream.of(start);
            for (int i = start * 2; i <= finish; i += start) {
                stream = Stream.concat(stream, Stream.of(i));
            }

            stream = StreamSupport.stream(stream.spliterator(), true);
            stream.forEach(number -> {
                Instance res = new Instance(number);
                List<Integer> array = new ArrayList<>();

                for (int j = 0; j < 20; j++) {
                    System.out.println("Processing number: " + number + " trial: " + j);
                    RedBlackTree<Integer> tree = new RedBlackTree<>();
                    randomNumbers(array, number);
                    Collections.sort(array);

                    for (Integer temp : array) {
                       // System.out.println(temp);
                        tree.insert(temp);
                        res.averageComparisons += tree.getComparisons();
                        res.maxComparisons = Math.max(tree.getComparisons(), res.maxComparisons);
                        res.averageGets += tree.getPointerRead();
                        res.maxGets = Math.max(tree.getPointerRead(), res.maxGets);
                        res.averageSets += tree.getPointerWrite();
                        res.maxSets = Math.max(tree.getPointerWrite(), res.maxSets);
                        long height = tree.iterativeHeight();
                        res.averageHeight += height;
                        res.maxHeight = Math.max(height, res.maxHeight);
                        tree.clearStats();
                    }

                    randomNumbers(array, number);

                    for (Integer temp : array) {
                       // System.out.println(temp);
                        tree.delete(temp);
                        res.averageComparisons += tree.getComparisons();
                        res.maxComparisons = Math.max(tree.getComparisons(), res.maxComparisons);
                        res.averageGets += tree.getPointerRead();
                        res.maxGets = Math.max(tree.getPointerRead(), res.maxGets);
                        res.averageSets += tree.getPointerWrite();
                        res.maxSets = Math.max(tree.getPointerWrite(), res.maxSets);
                        long height = tree.iterativeHeight();
                        res.averageHeight += height;
                        res.maxHeight = Math.max(height, res.maxHeight);
                        tree.clearStats();
                    }

                    tree = new RedBlackTree<>();
                }
                res.averageComparisons /= 40L * number;
                res.averageGets /= 40L * number;
                res.averageHeight /= 40L * number;
                res.averageSets /= 40L * number;
                results.add(res);
            });
            results.sort((Comparator.comparingLong(instance -> instance.length)));
            for (Instance inst : results) {
                writer.write(inst.toString());
            }
        } catch (IOException e) {
            System.err.println("Error");
            System.exit(1);
        }

        try (FileWriter writer = new FileWriter("zad4Unsorted.csv")) {

            writer.write("Length,AverageComparisons,MaxComparisons,AverageGets,MaxGets,AverageSets,MaxSets,AverageHeight,MaxHeight\n");

            List<Instance> results = Collections.synchronizedList(new ArrayList<>());

            Stream<Integer> stream = Stream.of(start);
            for (int i = start * 2; i <= finish; i += start) {
                stream = Stream.concat(stream, Stream.of(i));
            }

            stream = StreamSupport.stream(stream.spliterator(), true);
            stream.forEach(number -> {
                Instance res = new Instance(number);
                List<Integer> array = new ArrayList<>();


                for (int j = 0; j < 20; j++) {
                    System.out.println("Processing number: " + number + " trial: " + j);
                    RedBlackTree<Integer> tree = new RedBlackTree<>();
                    randomNumbers(array, number);

                    for (Integer temp : array) {
                        tree.insert(temp);
                        res.averageComparisons += tree.getComparisons();
                        res.maxComparisons = Math.max(tree.getComparisons(), res.maxComparisons);
                        res.averageGets += tree.getPointerRead();
                        res.maxGets = Math.max(tree.getPointerRead(), res.maxGets);
                        res.averageSets += tree.getPointerWrite();
                        res.maxSets = Math.max(tree.getPointerWrite(), res.maxSets);
                        long height = tree.iterativeHeight();
                        res.averageHeight += height;
                        res.maxHeight = Math.max(height, res.maxHeight);
                        tree.clearStats();
                    }

                    randomNumbers(array, number);

                    for (Integer temp : array) {
                        tree.delete(temp);
                        res.averageComparisons += tree.getComparisons();
                        res.maxComparisons = Math.max(tree.getComparisons(), res.maxComparisons);
                        res.averageGets += tree.getPointerRead();
                        res.maxGets = Math.max(tree.getPointerRead(), res.maxGets);
                        res.averageSets += tree.getPointerWrite();
                        res.maxSets = Math.max(tree.getPointerWrite(), res.maxSets);
                        long height = tree.iterativeHeight();
                        res.averageHeight += height;
                        res.maxHeight = Math.max(height, res.maxHeight);
                        tree.clearStats();
                    }

                    tree = new RedBlackTree<>();
                }
                res.averageComparisons /= 40L * number;
                res.averageGets /= 40L * number;
                res.averageHeight /= 40L * number;
                res.averageSets /= 40L * number;
                results.add(res);
            });
            results.sort((Comparator.comparingLong(instance -> instance.length)));
            for (Instance inst : results) {
                writer.write(inst.toString());
            }
        } catch (IOException e) {
            System.err.println("Error");
            System.exit(1);
        }

    }
}
