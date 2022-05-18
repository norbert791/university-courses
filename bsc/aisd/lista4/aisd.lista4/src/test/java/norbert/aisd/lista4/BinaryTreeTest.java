package norbert.aisd.lista4;

import norbert.aisd.lista4.zad1.BinaryTree;
import org.junit.Test;

public class BinaryTreeTest {

    @Test
    public void deleteRootTest(){
        BinaryTree<Integer> test = new BinaryTree<>();
        test.insert(100);
        test.insert(50);
        test.insert(110);
        test.insert(80);
        test.print();
        System.out.print("\n");
        test.delete(100);
        test.print();
    }
}
