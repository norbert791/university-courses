package norbert.aisd.lista4;

import org.junit.Test;

public class RedBlackTreeTest {

    @Test
    public void insertTest() {
        RedBlackTree<Integer> test = new RedBlackTree<>();

        test.insert(10);
        test.insert(15);
        test.insert(0);
        test.insert(3);
        test.insert(30);
        test.insert(20);
        test.insert(25);
        test.insert(5);
        test.insert(4);

        test.print();
    }
    @Test
    public void deleteTest() {
        RedBlackTree<Integer> test = new RedBlackTree<>();

        test.insert(10);
        test.insert(15);
        test.insert(0);
        test.insert(3);
        test.insert(30);
        test.print();
        System.out.println("");
        test.delete(0);

        test.print();
    }

    @Test
    public void sortedInsertTest() {
        RedBlackTree<Integer> test = new RedBlackTree<>();

        test.insert(0);
        test.insert(3);
       // test.print();
        test.insert(10);
      //  test.print();
        test.insert(15);
        test.print();
        test.insert(30);
        test.print();
        test.insert(40);
       //test.print();
        test.insert(45);
      //  test.insert(40);
   //     test.print();
    }
}
