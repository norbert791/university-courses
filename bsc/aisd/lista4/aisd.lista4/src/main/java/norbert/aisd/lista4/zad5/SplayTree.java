package norbert.aisd.lista4.zad5;


import java.util.*;

public class SplayTree<T extends Comparable<T>> {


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
    private TreeNode root;
    private TreeNode nilNode;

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

    private class TreeNode {
        KeyProxy value = null;

        TreeNode left = null;
        TreeNode right = null;
        TreeNode parent = null;

        public TreeNode(T value, TreeNode left, TreeNode right, TreeNode parent) {
            this.value = new KeyProxy(value);
            this.left = left;
            this.right = right;
            this.parent = parent;
        }

        public TreeNode getLeft() {
            pointerRead++;
            return left;
        }

        public void setLeft(TreeNode left) {
            pointerWrite++;
            this.left = left;
        }

        public TreeNode getRight() {
            pointerRead++;
            return right;
        }

        public void setRight(TreeNode right) {
            pointerWrite++;
            this.right = right;
        }

        public TreeNode getParent() {
            pointerRead++;
            return parent;
        }

        public void setParent(TreeNode parent) {
            pointerWrite++;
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
            if (currentNode.value.compareTo(value) == 0) {
                return;
            }
            if (currentNode.value.compareTo(value) > 0) {
                currentNode = currentNode.getLeft();
            } else {
                currentNode = currentNode.getRight();
            }
        }
        node.setParent(candidate);
        if (node.value.compareTo(node.getParent().value) < 0) {
            node.getParent().setLeft(node);
        }
        else {
            node.getParent().setRight(node);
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
        if (target.getParent() == nilNode) {
            root = replacement;
        } else if (target == target.parent.left){
            target.getParent().setLeft(replacement);
        } else {
            target.getParent().setRight(replacement);
        }
        replacement.setParent(target.getParent());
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
                node = node.getRight();
            } else {
                node = node.getLeft();
            }
        }

        if (forDeletion == nilNode) {
            return;
        }

        temp2 = forDeletion;
        temp1 = forDeletion.parent;
        if (forDeletion.getLeft() == nilNode) {
            replace(forDeletion, forDeletion.right);
        } else if (forDeletion.getRight() == nilNode) {
            replace(forDeletion, forDeletion.getLeft());
        } else {
            temp2 = forDeletion.getRight();
            while (temp2.getLeft() != nilNode) {
                temp2 = temp2.getLeft();
            }
            temp1 = temp2.getParent();
            if (temp2.getParent() == forDeletion) {
                temp1 = forDeletion.getLeft();
            } else {
                replace(temp2, temp2.getRight());
                temp2.setRight(forDeletion.getRight());
                temp2.getRight().setParent(temp2);
            }

            replace(forDeletion, temp2);
            temp2.setLeft(forDeletion.getLeft());
            temp2.getLeft().setParent(temp2);
        }
        fixTree(temp1);
    }

    private void rotateRight(TreeNode node) {
        TreeNode temp = node.getLeft();
        node.setLeft(temp.getRight());
        if (temp.getRight() != nilNode) {
            temp.getRight().setParent(node);
        }
        temp.setParent(node.getParent());
        if (node.getParent() == nilNode) {
            root = temp;
        }
        else if (node == node.getParent().getLeft()) {
            node.getParent().setLeft(temp);
        }
        else {
            node.getParent().setRight(temp);
        }
        temp.setRight(node);
        node.setParent(temp);
    }

    private void rotateLeft(TreeNode node) {
        TreeNode temp = node.getRight();
        node.setRight(temp.getLeft());
        if (temp.getLeft() != nilNode) {
            temp.getLeft().setParent(node);
        }
        temp.setParent(node.getParent());
        if (node.getParent() == nilNode) {
            root = temp;
        }
        else if (node == node.getParent().getLeft()){
            node.getParent().setLeft(temp);
        }
        else {
            node.getParent().setRight(temp);
        }
        temp.setLeft(node);
        node.setParent(temp);
    }

    private void fixTree(TreeNode node) {
        if (node == nilNode) {
            return;
        }
        while (root != node) {
            TreeNode grandpa = node.getParent().getParent();
            TreeNode father = node.getParent();
            if (father.getLeft() == node) {
                if (grandpa.getLeft() == father) {
                    rotateRight(grandpa);
                    rotateRight(father);
                }
                else if (grandpa.getRight() == father) {
                    rotateRight(father);
                    rotateLeft(grandpa);
                }
                else {
                    rotateRight(father);
                }
            }
            else if (father.getRight() == node) {
                if (grandpa.getLeft() == father) {
                    rotateLeft(father);
                    rotateRight(grandpa);
                }
                else if (grandpa.getRight() == father) {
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

    public long iterativeHeight() {
        if (root == null) {
            return 0;
        }
        long height = 0;
        Queue<TreeNode> queue = new LinkedList<>();
        queue.add(root);
        while(!queue.isEmpty()) {
            long size = queue.size();
            for (int i = 0; i < size; i++) {
                TreeNode temp = queue.poll();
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
