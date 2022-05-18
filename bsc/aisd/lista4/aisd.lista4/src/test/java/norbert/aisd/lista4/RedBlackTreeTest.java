package norbert.aisd.lista4;

import norbert.aisd.lista4.zad3.RedBlackTree;
import org.junit.Test;

public class RedBlackTreeTest {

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
}
