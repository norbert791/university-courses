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
        test.print();
    }
}
