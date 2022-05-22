package norbert.aisd.lista4.zad1;

import norbert.aisd.lista4.zad3.RedBlackTree;
import norbert.aisd.lista4.zad5.SplayTree;

import java.util.*;

public class BinaryTree<T extends Comparable<T>> {

    private class KeyProxy implements Comparable<KeyProxy> {

        private final T value;
        public KeyProxy(T value) {
            this.value = value;
        }
        @Override
        public int compareTo(KeyProxy keyProxy) {
            comparisons++;
            return value.compareTo(keyProxy.value);
        }
        public int compareTo(T value) {
            comparisons++;
            return this.value.compareTo(value);
        }

        @Override
        public String toString() {
            return value.toString();
        }
    }

    public static final int length = 50;
    public static final int BOUND = 2 * length;
    private Node root = null;

    private long pointerRead = 0;
    private long pointerWrite = 0;
    private long comparisons = 0;

    public long getPointerRead() {
        return pointerRead;
    }

    public long getPointerWrite() {
        return pointerWrite;
    }

    public long getComparisons() {
        return comparisons;
    }

    public void clearStats() {
        pointerRead = 0;
        pointerWrite = 0;
        comparisons = 0;
    }

    private class Node implements Comparable<Node>{
        KeyProxy value;
        private Node parent = null;
        private Node left = null;
        private Node right = null;

        public Node getParent() {
            pointerRead++;
            return parent;
        }

        public void setParent(Node parent) {
            pointerWrite++;
            this.parent = parent;
        }

        public Node getLeft() {
            pointerRead++;
            return left;
        }

        public void setLeft(Node left) {
            pointerWrite++;
            this.left = left;
        }

        public Node getRight() {
            pointerRead++;
            return right;
        }

        public void setRight(Node right) {
            pointerWrite++;
            this.right = right;
        }

        @Override
        public int compareTo(Node node) {
            return this.value.compareTo(node.value);
        }

        public Node(T value, Node parent) {
            this.value = new KeyProxy(value);
            this.setParent(parent);
        }

        public void insert(T value) {
            if (this.value.compareTo(value) < 0) {
                if (this.getRight() == null) {
                    this.setRight(new Node(value, this));
                }
                else {
                    this.getRight().insert(value);
                }
            }
            else if (this.value.compareTo(value) > 0) {
                if (this.getLeft() == null) {
                    this.setLeft(new Node(value, this));
                }
                else {
                    this.getLeft().insert(value);
                }
            }
        }

        public int height() {
            int l = 0, r = 0;
            if (this.getLeft() != null) {
                l = left.height();
            }
            if (this.getRight() != null) {
                r = right.height();
            }
            return 1 + (Math.max(l, r));
        }

        public void deleteNonRoot(T element) {
            Node forDeletion = null;
            boolean left = false;
            Node newNode = null;
            if (this.value.compareTo(element) < 0) {
                forDeletion = this.getRight();
            }
            else if (this.value.compareTo(element) > 0) {
                forDeletion = this.getLeft();
                left = true;
            }
            if (forDeletion == null) {
                return;
            }
            else if (forDeletion.value.compareTo(element) == 0) {
                if (forDeletion.getLeft() == null) {
                    newNode = forDeletion.getRight();
                    if (newNode != null) {
                        newNode.parent = this;
                    }
                }
                else if (forDeletion.getRight() == null) {
                    newNode = forDeletion.getLeft();
                    newNode.parent = this;
                }
                else {
                    Node temp = forDeletion.getRight();
                    while (temp.getLeft() != null) {
                        temp = temp.getLeft();
                    }
                    forDeletion.value = temp.value;
                    if (temp.getRight() != null) {
                        temp.getRight().setParent(temp.parent);
                    }
                    if (temp.parent.left == temp) {
                        temp.getParent().setLeft(temp.right);
                    }
                    else {
                        temp.getParent().setRight(temp.right);
                    }
                    return;
                }
                if (left) {
                    this.setLeft(newNode);
                }
                else {
                    this.setRight(newNode);
                }
            }
            else {
                forDeletion.deleteNonRoot(element);
            }
        }
    }

    public void insert(T element) {
        Node node = new Node(element, null);

        if (root == null) {
            root = node;
            return;
        }
        Node currentNode = root;
        Node candidate = null;
        while (currentNode != null) {
            candidate = currentNode;
            if (currentNode.value.compareTo(element) == 0) {
                return;
            }
            else if (currentNode.value.compareTo(element) > 0) {
                currentNode = currentNode.getLeft();
            } else {
                currentNode = currentNode.getRight();
            }
        }
        node.parent = candidate;
        if (node.value.compareTo(node.parent.value) < 0) {
            node.getParent().setLeft(node);
        }
        else {
            node.getParent().setRight(node);
        }
    }

    public void delete(T element) {
        if (root == null) {
            return;
        }
        Node temp = root;
        Node previous = null;
        while (temp != null && temp.value.compareTo(element) != 0) {
            if (temp.value.compareTo(element) < 0) {
                previous = temp;
                temp = temp.getRight();
            }
            else {
                previous = temp;
                temp = temp.getLeft();
            }
        }
        if (temp == null) {
            return;
        }
        if (temp.getLeft() == null) {
            sonSwap(previous, temp, temp.right);
        }
        else if (temp.getRight() == null) {
            sonSwap(previous, temp, temp.left);
        }
        else {
            Node forDeleteion = temp.getRight();
            while (forDeleteion.getLeft() != null) {
                forDeleteion = forDeleteion.getLeft();
            }
            temp.value = forDeleteion.value;
            sonSwap(forDeleteion.parent, forDeleteion, forDeleteion.getRight());
        }
    }

    void sonSwap(Node parent, Node currentSon, Node newSon) {
        if (parent == null) {
            root = newSon;
        }
        else if (parent.getLeft() == currentSon) {
            parent.setLeft(newSon);
        }
        else {
            parent.setRight(newSon);

        }
        if (newSon != null) {
            newSon.setParent(parent);
        }
    }

    public void traversePreOrder(StringBuilder sb, String padding, String pointer, Node node) {
        if (node != null) {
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

    public int height() {
        if (root == null) {
            return 0;
        }
        return root.height();
    }

    public long iterativeHeight() {
        if (root == null) {
            return 0;
        }
        long height = 1;
        Queue<Node> queue = new LinkedList<>();
        queue.add(root);
        while(!queue.isEmpty()) {
            long size = queue.size();
            for (int i = 0; i < size; i++) {
                Node temp = queue.poll();
                if (temp.left != null) {
                    queue.add(temp.left);
                } else if (temp.right != null) {
                    queue.add(temp.right);
                }
            }
            height++;
        }
        return height;
    }
    public static void main(String[] args) {
        BinaryTree<Integer> tree = new BinaryTree<>();
        List<Integer> sequence= new ArrayList<>();

        Random rng = new Random();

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
