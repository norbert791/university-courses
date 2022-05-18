package norbert.aisd.lista4.zad2;

import norbert.aisd.lista4.MyInteger;
import norbert.aisd.lista4.zad1.BinaryTree;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Random;

public class Experiment1 {

    private static Random rng = new Random();
    private static void randomNumbers(Collection<MyInteger> collection, int size) {
        collection.clear();
        for (int i = 0; i < size; i++) {
            collection.add(new MyInteger(rng.nextInt(size * 2 - 1)));
        }
    }
    private static final int start = 10000;
    private static final int finish = 10 * start;

    public static void main(String[] args) {
        try (FileWriter writer = new FileWriter("zad2sorted.csv")){

            writer.write("Length,AverageComparisons,MaxComparisons,AverageGets,MaxGets,AverageSets,MaxSets,AverageHeight,MaxHeight\n");

            ArrayList<MyInteger> array = new ArrayList<>();

            for(int i = start; i <= finish; i += start) {

                long averageComparisons = 0;
                long maxComparisons = 0;
                long averageGets = 0;
                long maxGets = 0;
                long averageSets = 0;
                long maxSets = 0;
                long averageHeight = 0;
                long maxHeight = 0;

                for (int j = 0; j < 20; j++) {
                    BinaryTree<MyInteger> tree = new BinaryTree<>();
                    randomNumbers(array, i);
                    Collections.sort(array);

                    for (MyInteger temp :array) {
                        tree.insert(temp);
                        averageComparisons += MyInteger.getComps();
                        maxComparisons = Math.max(MyInteger.getComps(), maxComparisons);
                        averageGets += tree.getPointerRead();
                        maxGets = Math.max(tree.getPointerRead(), maxGets);
                        averageSets += tree.getPointerWrite();
                        maxSets = Math.max(tree.getPointerWrite(), maxSets);
                        long height = tree.iterativeHeight();
                        averageHeight += height;
                        maxHeight = Math.max(height, maxHeight);
                    }

                    randomNumbers(array, i);

                    for (MyInteger temp :array) {
                        tree.insert(temp);
                        averageComparisons += MyInteger.getComps();
                        maxComparisons = Math.max(MyInteger.getComps(), maxComparisons);
                        averageGets += tree.getPointerRead();
                        maxGets = Math.max(tree.getPointerRead(), maxGets);
                        averageSets += tree.getPointerWrite();
                        maxSets = Math.max(tree.getPointerWrite(), maxSets);
                        long height = tree.iterativeHeight();
                        averageHeight += height;
                        maxHeight = Math.max(height, maxHeight);
                    }

                    tree = new BinaryTree<>();
                }
                averageComparisons /= 40 * i;
                averageGets /= 40 * i;
                averageHeight /= 40 * i;
                averageSets /= 40 * i;
                writer.write(i + "," + averageComparisons + "," + maxComparisons
                        + "," + averageGets + "," + maxGets + "," +
                        averageSets + "," + maxSets + "," +
                        averageHeight + "," + maxHeight + "\n");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try (FileWriter writer = new FileWriter("zad2Unsorted.csv")){

            writer.write("Length,AverageComparisons,MaxComparisons,AverageGets,MaxGets,AverageSets,MaxSets,AverageHeight,MaxHeight\n");

            ArrayList<MyInteger> array = new ArrayList<>();

            for(int i = start; i <= finish; i += start) {

                long averageComparisons = 0;
                long maxComparisons = 0;
                long averageGets = 0;
                long maxGets = 0;
                long averageSets = 0;
                long maxSets = 0;
                long averageHeight = 0;
                long maxHeight = 0;

                for (int j = 0; j < 20; j++) {
                    BinaryTree<MyInteger> tree = new BinaryTree<>();
                    randomNumbers(array, i);

                    for (MyInteger temp :array) {
                        tree.insert(temp);
                        averageComparisons += MyInteger.getComps();
                        maxComparisons = Math.max(MyInteger.getComps(), maxComparisons);
                        averageGets += tree.getPointerRead();
                        maxGets = Math.max(tree.getPointerRead(), maxGets);
                        averageSets += tree.getPointerWrite();
                        maxSets = Math.max(tree.getPointerWrite(), maxSets);
                        int height = tree.height();
                        averageHeight += height;
                        maxHeight = Math.max(height, maxHeight);
                    }

                    randomNumbers(array, i);

                    for (MyInteger temp :array) {
                        tree.insert(temp);
                        averageComparisons += MyInteger.getComps();
                        maxComparisons = Math.max(MyInteger.getComps(), maxComparisons);
                        averageGets += tree.getPointerRead();
                        maxGets = Math.max(tree.getPointerRead(), maxGets);
                        averageSets += tree.getPointerWrite();
                        maxSets = Math.max(tree.getPointerWrite(), maxSets);
                        int height = tree.height();
                        averageHeight += height;
                        maxHeight = Math.max(height, maxHeight);
                    }

                    tree = new BinaryTree<>();
                }
                averageComparisons /= 40 * i;
                averageGets /= 40 * i;
                averageHeight /= 40 * i;
                averageSets /= 40 * i;
                writer.write(i + "," + averageComparisons + "," + maxComparisons
                        + "," + averageGets + "," + maxGets + "," +
                        averageSets + "," + maxSets + "," +
                        averageHeight + "," + maxHeight + "\n");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
