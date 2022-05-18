package norbert.aisd.lista4.zad5;

import norbert.aisd.lista4.zad3.RedBlackTree;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class SplayTree<T extends Comparable<T>> {

    private TreeNode root;
    private TreeNode nilNode;
    private class TreeNode {
        T value = null;

        TreeNode left = null;
        TreeNode right = null;
        TreeNode parent = null;

        public TreeNode(T value, TreeNode left, TreeNode right, TreeNode parent) {
            this.value = value;
            this.left = left;
            this.right = right;
            this.parent = parent;
        }
    }

    public SplayTree() {
        nilNode = new TreeNode(null, null, null, null);
        nilNode.parent = nilNode;
        root = nilNode;
    }

    public void insert(T value) {
        TreeNode node = new TreeNode(value, nilNode, nilNode, nilNode);

        if (root == nilNode) {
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

    public void traversePreOrder(StringBuilder sb, String padding, String pointer, TreeNode node) {
        if (node != nilNode) {
            sb.append(padding);
            sb.append(pointer);
            sb.append(node.value);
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

    public void print() {
        StringBuilder sb = new StringBuilder();
        traversePreOrder(sb, "", "", this.root);
        System.out.print(sb.toString());
    }

    public void delete(T value) {
        deletePrivate(value);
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
        temp1 = forDeletion.parent;
        if (forDeletion.left == nilNode) {
            replace(forDeletion, forDeletion.right);
        } else if (forDeletion.right == nilNode) {
            replace(forDeletion, forDeletion.left);
        } else {
            temp2 = forDeletion.right;
            while (temp2.left != nilNode) {
                temp2 = temp2.left;
            }
            temp1 = temp2.parent;
            if (temp2.parent == forDeletion) {
                temp1 = forDeletion.left;
            } else {
                replace(temp2, temp2.right);
                temp2.right = forDeletion.right;
                temp2.right.parent = temp2;
            }

            replace(forDeletion, temp2);
            temp2.left = forDeletion.left;
            temp2.left.parent = temp2;
        }
        fixTree(temp1);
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

    private void fixTree(TreeNode node) {
        if (node == nilNode) {
            return;
        }
        while (root != node) {
            TreeNode grandpa = node.parent.parent;
            TreeNode father = node.parent;
            if (father.left == node) {
                if (grandpa.left == father) {
                    rotateRight(grandpa);
                    rotateRight(father);
                }
                else if (grandpa.right == father) {
                    rotateRight(father);
                    rotateLeft(grandpa);
                }
                else {
                    rotateRight(father);
                }
            }
            else if (father.right == node) {
                if (grandpa.left == father) {
                    rotateLeft(father);
                    rotateRight(grandpa);
                }
                else if (grandpa.right == father) {
                    rotateLeft(grandpa);
                    rotateLeft(father);
                }
                else {
                    rotateLeft(father);
                }
            }
        }
    }

    public boolean search(T value) {
        if (root != nilNode) {
            TreeNode temp = root;
            while (temp != nilNode) {
                if (temp.value.compareTo(value) == 0) {
                    fixTree(temp);
                    return true;
                } else if (temp.value.compareTo(value) < 0) {
                    temp = temp.right;
                } else {
                    temp = temp.left;
                }
            }
        }
        return false;
    }

    public static void main (String[] args) {
        SplayTree<Integer> tree = new SplayTree<>();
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
