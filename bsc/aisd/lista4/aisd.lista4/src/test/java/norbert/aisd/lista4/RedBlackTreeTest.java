package norbert.aisd.lista4;

import norbert.aisd.lista4.zad1.BinaryTree;
import norbert.aisd.lista4.zad3.RedBlackTree;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RedBlackTreeTest {

    private static void randomNumbers(Collection<Integer> collection, int size) {
        collection.clear();
        for (int i = 0; i < size; i++) {
            collection.add(ThreadLocalRandom.current().nextInt(size * 2 - 1));
        }
    }

    @Test
    public void insertTest() {
        RedBlackTree<Integer> test = new RedBlackTree<>();

        test.insert(10);
        test.insert(15);
        //test.print();
        test.insert(0);
        //test.print();
        test.insert(3);
        //test.print();
        test.insert(30);
     //   test.print();
        test.insert(20);
      //  test.print();
        test.insert(25);
       // test.print();
        test.insert(6);
        test.insert(5);
        test.insert(4);

        test.print();
    }

    @Test
    public void deleteTest() {
        RedBlackTree<Integer> test = new RedBlackTree<>();

        test.insert(10);
        test.insert(15);
        //test.print();
        test.insert(0);
        //test.print();
        test.insert(3);
        //test.print();
        test.insert(30);
        //   test.print();
        test.insert(20);
        //  test.print();
        test.insert(25);
        // test.print();
        test.delete(6);
        test.delete(5);
        test.delete(4);
        System.out.println();
        //test.print();
        test.delete(3);
        //test.print();
        test.delete(30);
        //   test.print();
       // test.delete(20);
        test.print();
        test.delete(25);
         //test.print();
        test.delete(6);
        //test.print();
        test.delete(5);
        test.delete(4);
        test.delete(10);
       // test.print();
        test.delete(15);
        //test.print();
        test.delete(0);
        test.delete(20);
        System.out.println("finish");
        test.print();
    }

    @Test
    public void sortedInsertTest() {
        RedBlackTree<Integer> test = new RedBlackTree<>();

        test.insert(0);
        test.insert(3);
       // test.print();
        test.insert(10);
     //   test.print();
        test.insert(15);
        //test.print();
        test.insert(30);
        //test.print();
        test.insert(40);
     //   test.print();
        test.insert(45);
        //test.print();
        test.insert(40);
        test.print();
    }

    @Test
    public void insertionSequence() {

        List<Integer> randomNumbers = new ArrayList<>();
        RedBlackTree<Integer> test = new RedBlackTree<>();
        final int lenght = 10;

        randomNumbers(randomNumbers, lenght);

        for (Integer number : randomNumbers) {
            test.insert(number);
        }

        randomNumbers(randomNumbers, lenght);

        for (Integer number : randomNumbers) {
            test.insert(number);
        }

        System.out.println("Comparisons: " + test.getComparisons() / (2 * lenght));
        System.out.println("Reads " + test.getPointerRead() / (2 * lenght));
        System.out.println("Writes: " + test.getPointerWrite() / (2 * lenght));
    }

}
