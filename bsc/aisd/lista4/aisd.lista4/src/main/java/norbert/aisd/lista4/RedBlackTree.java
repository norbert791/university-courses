package norbert.aisd.lista4;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class RedBlackTree<T extends Comparable<T>> {

    private final TreeNode nilNode;
    private TreeNode root = null;

    public RedBlackTree() {
        nilNode = new TreeNode(null, null, null, null);
        nilNode.left = nilNode.right = nilNode.parent = nilNode;
        root = nilNode;
    }

    private class TreeNode {
        T value = null;
        TreeNode left = null;
        TreeNode right = null;
        TreeNode parent = null;
        NodeColor color = NodeColor.BLACK;

        public TreeNode(T value, TreeNode left, TreeNode right, TreeNode parent) {
            this.value = value;
            this.left = left;
            this.right = right;
            this.parent = parent;
        }
    }

    private enum NodeColor {
        RED,
        BLACK
    }

    public void insert(T value) {
        TreeNode node = new TreeNode(value, nilNode, nilNode, nilNode);
        node.color = NodeColor.RED;

        if (root == nilNode) {
            node.color = NodeColor.BLACK;
            root = node;
            return;
        }
        TreeNode currentNode = root;
        TreeNode candidate = null;
        while (currentNode != nilNode) {
            candidate = currentNode;
            if (currentNode.value.compareTo(value) > 0) {
                currentNode = currentNode.left;
            } else {
                currentNode = currentNode.right;
            }
        }
        node.parent = candidate;
        if (node.value.compareTo(node.parent.value) < 0) {
            node.parent.left = node;
        }
        else {
            node.parent.right = node;
        }

        fixTree(node);
    }

    public void delete(T value) {
       deletePrivate(value);
    }
    private void deletePrivate(T value) {
        // find the node containing key
        TreeNode forDeletion = nilNode;
        TreeNode node = root;
        TreeNode temp1, temp2;
        while (node != nilNode){
            if (node.value.compareTo(value) == 0) {
                forDeletion = node;
            }

            if (node.value.compareTo(value) <= 0) {
                node = node.right;
            } else {
                node = node.left;
            }
        }

        if (forDeletion == nilNode) {
            return;
        }

        temp2 = forDeletion;
        NodeColor originalColor = temp2.color;
        if (forDeletion.left == nilNode) {
            temp1 = forDeletion.right;
            replace(forDeletion, forDeletion.right);
        } else if (forDeletion.right == nilNode) {
            temp1 = forDeletion.left;
            replace(forDeletion, forDeletion.left);
        } else {
            //temp2 = minimum(forDeletion.right);
            temp2 = forDeletion.right;
            while (temp2.left != nilNode) {
                temp2 = temp2.left;
            }
            originalColor = temp2.color;
            temp1 = temp2.right;
            if (temp2.parent == forDeletion) {
                temp1.parent = temp2;
            } else {
                replace(temp2, temp2.right);
                temp2.right = forDeletion.right;
                temp2.right.parent = temp2;
            }

            replace(forDeletion, temp2);
            temp2.left = forDeletion.left;
            temp2.left.parent = temp2;
            temp2.color = forDeletion.color;
        }
        if (originalColor == NodeColor.BLACK){
            fixTreeDelete(temp1);
        }
    }

    private void replace(TreeNode target, TreeNode replacement) {
        if (target.parent == nilNode) {
            root = replacement;
        } else if (target == target.parent.left){
            target.parent.left = replacement;
        } else {
            target.parent.right = replacement;
        }
        replacement.parent = target.parent;
    }

    private void fixTreeDelete(TreeNode node) {
        TreeNode temp;
        while (node != root && node.color == NodeColor.BLACK) {
            if (node == node.parent.left) {
                temp = node.parent.right;
                if (temp.color == NodeColor.RED) {
                    temp.color = NodeColor.BLACK;
                    node.parent.color = NodeColor.RED;
                    rotateLeft(node.parent);
                    temp = node.parent.right;
                }

                if (temp.left.color == NodeColor.BLACK && temp.right.color == NodeColor.BLACK) {
                    temp.color = NodeColor.RED;
                    node = node.parent;
                } else {
                    if (temp.right.color == NodeColor.BLACK) {
                        temp.left.color = NodeColor.BLACK;
                        temp.color = NodeColor.RED;
                        rotateRight(temp);
                        temp = node.parent.right;
                    }

                    temp.color = node.parent.color;
                    node.parent.color = NodeColor.BLACK;
                    temp.right.color = NodeColor.BLACK;
                    rotateLeft(node.parent);
                    node = root;
                }
            } else {
                temp = node.parent.left;
                if (temp.color == NodeColor.RED) {
                    temp.color = NodeColor.BLACK;
                    node.parent.color = NodeColor.RED;
                    rotateRight(node.parent);
                    temp = node.parent.left;
                }

                if (temp.right.color == NodeColor.BLACK) {
                    temp.color = NodeColor.RED;
                    node = node.parent;
                } else {
                    if (temp.left.color == NodeColor.BLACK) {
                        temp.right.color = NodeColor.BLACK;
                        temp.color = NodeColor.RED;
                        rotateLeft(temp);
                        temp = node.parent.left;
                    }

                    temp.color = node.parent.color;
                    node.parent.color = NodeColor.BLACK;
                    temp.left.color = NodeColor.BLACK;
                    rotateRight(node.parent);
                    node = root;
                }
            }
        }
        node.color = NodeColor.BLACK;
    }

    private void fixTree(TreeNode inserted){
        TreeNode uncle;
        while (inserted.parent.color == NodeColor.RED) {
            if (inserted.parent == inserted.parent.parent.right) {
                uncle = inserted.parent.parent.left; // uncle
                if (uncle.color == NodeColor.RED) {
                    // case 3.1
                    uncle.color = NodeColor.BLACK;
                    inserted.parent.color = NodeColor.BLACK;
                    inserted.parent.parent.color = NodeColor.RED;
                    inserted = inserted.parent.parent;
                } else {
                    if (inserted == inserted.parent.left) {
                        // case 3.2.2
                        inserted = inserted.parent;
                        rotateRight(inserted);
                    }
                    // case 3.2.1
                    inserted.parent.color = NodeColor.BLACK;
                    inserted.parent.parent.color = NodeColor.RED;
                    rotateLeft(inserted.parent.parent);
                }
            } else {
                uncle = inserted.parent.parent.right; // uncle

                if (uncle.color == NodeColor.RED) {
                    // mirror case 3.1
                    uncle.color = NodeColor.BLACK;
                    inserted.parent.color = NodeColor.BLACK;
                    inserted.parent.parent.color = NodeColor.RED;
                    inserted = inserted.parent.parent;
                } else {
                    if (inserted == inserted.parent.right) {
                        // mirror case 3.2.2
                        inserted = inserted.parent;
                        rotateLeft(inserted);
                    }
                    // mirror case 3.2.1
                    inserted.parent.color = NodeColor.BLACK;
                    inserted.parent.parent.color = NodeColor.RED;
                    rotateRight(inserted.parent.parent);
                }
            }
            if (inserted == root) {
                break;
            }
        }
        root.color = NodeColor.BLACK;
    }

    private void rotateRight(TreeNode node) {
        TreeNode temp = node.left;
        node.left = temp.right;
        if (temp.right != nilNode) {
            temp.right.parent = node;
        }
        temp.parent = node.parent;
        if (node.parent == nilNode) {
            root = temp;
        }
        else if (node == node.parent.left) {
            node.parent.left = temp;
        }
        else {
            node.parent.right = temp;
        }
        temp.right = node;
        node.parent = temp;
    }

    private void rotateLeft(TreeNode node) {
        TreeNode temp = node.right;
        node.right = temp.left;
        if (temp.left != nilNode) {
            temp.left.parent = node;
        }
        temp.parent = node.parent;
        if (node.parent == nilNode) {
            root = temp;
        }
        else if (node == node.parent.left){
            node.parent.left = temp;
        }
        else {
            node.parent.right = temp;
        }
        temp.left = node;
        node.parent = temp;
    }

    public void traversePreOrder(StringBuilder sb, String padding, String pointer, TreeNode node) {
        if (node != nilNode) {
            sb.append(padding);
            sb.append(pointer);
            sb.append(node.value);
            sb.append(node.color == NodeColor.BLACK ? "B" : "R");
            sb.append("\n");

            StringBuilder paddingBuilder = new StringBuilder(padding);
            paddingBuilder.append("│  ");

            String paddingForBoth = paddingBuilder.toString();
            String pointerForRight = "└──";
            String pointerForLeft = "├──"; //(node.right != null) ? "├──" : "└── "

            traversePreOrder(sb, paddingForBoth, pointerForLeft, node.left);
            traversePreOrder(sb, paddingForBoth, pointerForRight, node.right);
        }
    }

    private int height(TreeNode node) {
        if (node == nilNode) {
            return 0;
        }
        else {
            return Math.max(height(node.left), height(node.right)) + 1;
        }
    }

    public int height() {
        return height(root);
    }

    public void print() {
        StringBuilder sb = new StringBuilder();
        traversePreOrder(sb, "", "", this.root);
        System.out.print(sb.toString());
    }

    public static void main(String[] args) {
        RedBlackTree<Integer> tree = new RedBlackTree<>();
        List<Integer> sequence= new ArrayList<>();

        Random rng = new Random();

        final int length = 50;
        final int BOUND = 2 * length;


        System.out.println("___________Sorted insertion, random deletion_________");
        for (int i = 0; i < length; i++) {
            sequence.add(rng.nextInt(BOUND));
        }
        Collections.sort(sequence);
        System.out.print("random sorted array of: ");
        for (int i = 0; i < length; i++) {
            System.out.print(sequence.get(i));
            System.out.print(" ");
        }
        System.out.print("\n");
        for (Integer numb : sequence) {
            System.out.print("Inserting: ");
            System.out.println(numb);
            tree.insert(numb);
            tree.print();
            System.out.print("\n");
        }
        System.out.println("Done");

        sequence.clear();
        System.out.println("Random array: ");
        for (int i = 0; i < length; i++) {
            Integer temp = rng.nextInt(BOUND);
            sequence.add(temp);
            System.out.print(temp);
            System.out.print(" ");
        }

        System.out.print("\n");
        for (Integer numb : sequence) {
            System.out.print("Deleting: ");
            System.out.println(numb);
            tree.delete(numb);
            tree.print();
            System.out.print("\n");
        }
        System.out.println("Done");

        System.out.println("___________Random insertion, random deletion_________");

        sequence.clear();
        System.out.println("Random array: ");
        for (int i = 0; i < length; i++) {
            Integer temp = rng.nextInt(BOUND);
            sequence.add(temp);
            System.out.print(temp);
            System.out.print(" ");
        }

        System.out.print("\n");
        for (Integer numb : sequence) {
            System.out.print("Inserting: ");
            System.out.println(numb);
            tree.insert(numb);
            tree.print();
            System.out.print("\n");
        }
        System.out.println("Done");

        sequence.clear();
        System.out.println("Random array: ");
        for (int i = 0; i < length; i++) {
            Integer temp = rng.nextInt(BOUND);
            sequence.add(temp);
            System.out.print(temp);
            System.out.print(" ");
        }

        System.out.print("\n");
        for (Integer numb : sequence) {
            System.out.print("Deleting: ");
            System.out.println(numb);
            tree.delete(numb);
            tree.print();
            System.out.print("\n");
        }
        System.out.println("Done");
    }
}
