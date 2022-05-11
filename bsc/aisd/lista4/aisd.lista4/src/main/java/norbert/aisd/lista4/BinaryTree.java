package norbert.aisd.lista4;

import java.util.*;

public class BinaryTree<T extends Comparable<T>> {

    public static final int length = 50;
    public static final int BOUND = 2 * length;
    private Node root = null;

    private class Node implements Comparable<Node>{
        T value;
        private Node parent = null;
        private Node left = null;
        private Node right = null;

        @Override
        public int compareTo(Node node) {
            return this.value.compareTo(node.value);
        }

        public Node(T value, Node parent) {
            this.value = value;
            this.parent = parent;
        }

        public void insert(T value) {
            if (this.value.compareTo(value) < 0) {
                if (this.right == null) {
                    this.right = new Node(value, this);
                }
                else {
                    this.right.insert(value);
                }
            }
            else if (this.value.compareTo(value) > 0) {
                if (this.left == null) {
                    this.left = new Node(value, this);
                }
                else {
                    this.left.insert(value);
                }
            }
        }

        public int height() {
            int l = 0, r = 0;
            if (this.left != null) {
                l = left.height();
            }
            if (this.right != null) {
                r = right.height();
            }
            return 1 + (Math.max(l, r));
        }

        public void deleteNonRoot(T element) {
            Node forDeletion = null;
            boolean left = false;
            Node newNode = null;
            if (this.value.compareTo(element) < 0) {
                forDeletion = this.right;
            }
            else if (this.value.compareTo(element) > 0) {
                forDeletion = this.left;
                left = true;
            }
            if (forDeletion == null) {
                return;
            }
            else if (forDeletion.value.compareTo(element) == 0) {
                if (forDeletion.left == null) {
                    newNode = forDeletion.right;
                    if (newNode != null) {
                        newNode.parent = this;
                    }
                }
                else if (forDeletion.right == null) {
                    newNode = forDeletion.left;
                    newNode.parent = this;
                }
                else {
                    Node temp = forDeletion.right;
                    while (temp.left != null) {
                        temp = temp.left;
                    }
                    forDeletion.value = temp.value;
                    if (temp.right != null) {
                        temp.right.parent = temp.parent;
                    }
                    if (temp.parent.left == temp) {
                        temp.parent.left = temp.right;
                    }
                    else {
                        temp.parent.right = temp.right;
                    }
                    return;
                }
                if (left) {
                    this.left = newNode;
                }
                else {
                    this.right = newNode;
                }
            }
            else {
                forDeletion.deleteNonRoot(element);
            }
        }
    }

    public void insert(T element) {
        if (root == null) {
            root = new Node(element, null);
        }
        else {
            root.insert(element);
        }
    }

    public void delete(T element) {
        if (root == null) {
            return;
        }
        else if (root.value.compareTo(element) == 0) {
            if (root.left == null) {
                root = root.right;
            }
            else if(root.right == null) {
                root = root.left;
            }
            else {
                Node temp = root.right;
                while (temp.left != null) {
                    temp = temp.left;
                }
                root.value = temp.value;
                if (temp.right != null) {
                    temp.right.parent = temp.parent;
                }
                if (temp.parent.left == temp) {
                    temp.parent.left = temp.right;
                }
                else {
                    temp.parent.right = temp.right;
                }
            }
        }
        else {
            root.deleteNonRoot(element);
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

    public static void main(String args[]) {
        Scanner input = new Scanner(System.in);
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
