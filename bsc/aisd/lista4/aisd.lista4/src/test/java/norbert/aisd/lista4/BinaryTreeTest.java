package norbert.aisd.lista4;

import norbert.aisd.lista4.zad1.BinaryTree;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class BinaryTreeTest {


    private static void randomNumbers(Collection<Integer> collection, int size) {
        collection.clear();
        for (int i = 0; i < size; i++) {
            collection.add(ThreadLocalRandom.current().nextInt(size * 2 - 1));
        }
    }

    @Test
    public void deleteRootTest(){
        BinaryTree<Integer> test = new BinaryTree<>();
        test.insert(100);
        test.insert(50);
        test.insert(110);
        test.insert(80);
        test.insert(80);
        test.print();
        System.out.print("\n");
        test.delete(100);
        test.print();
    }

    @Test
    public void insertionSequence() {

        List<Integer> randomNumbers = new ArrayList<>();
        BinaryTree<Integer> test = new BinaryTree<>();

        final int length = 100000;

        randomNumbers(randomNumbers, length);

        for (Integer number : randomNumbers) {
            test.insert(number);
        }

        randomNumbers(randomNumbers, length);
        randomNumbers.sort(null);

        for (Integer number : randomNumbers) {
            test.delete(number);
        }

        System.out.println("Comparisons: " + test.getComparisons() / (2 * length));
        System.out.println("Reads " + test.getPointerRead() / (2 * length));
        System.out.println("Writes: " + test.getPointerWrite() / (2 * length));
    }
}
