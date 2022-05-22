package norbert.aisd.lista4.zad3;


import java.util.*;

public class RedBlackTree<T extends Comparable<T>> {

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

    private final TreeNode nilNode;
    private TreeNode root = null;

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

    public RedBlackTree() {
        nilNode = new TreeNode(null, null, null, null);
        nilNode.left = nilNode.right = nilNode.parent = nilNode;
        root = nilNode;
    }

    private class TreeNode {
        KeyProxy value = null;
        TreeNode left = null;
        TreeNode right = null;
        TreeNode parent = null;
        NodeColor color = NodeColor.BLACK;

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
            if (currentNode.value.compareTo(value) == 0) {
                return;
            }
            else if (currentNode.value.compareTo(value) > 0) {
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
                break;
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
        NodeColor originalColor = temp2.color;
        if (forDeletion.getLeft() == nilNode) {
            temp1 = forDeletion.getRight();
            replace(forDeletion, forDeletion.getRight());
        } else if (forDeletion.getRight() == nilNode) {
            temp1 = forDeletion.getLeft();
            replace(forDeletion, forDeletion.getLeft());
        } else {
            temp2 = forDeletion.getRight();
            while (temp2.getLeft() != nilNode) {
                temp2 = temp2.getLeft();
            }
            originalColor = temp2.color;
            temp1 = temp2.getRight();
            if (temp2.getParent() == forDeletion) {
                temp1.setParent(temp2);
            } else {
                replace(temp2, temp2.getRight());
                temp2.setRight(forDeletion.getRight());
                temp2.getRight().setParent(temp2);
            }

            replace(forDeletion, temp2);
            temp2.setLeft(forDeletion.left);
            temp2.getLeft().setParent(temp2);
            temp2.color = forDeletion.color;
        }
        if (originalColor == NodeColor.BLACK){
            fixTreeDelete(temp1);
        }
    }

    private void replace(TreeNode target, TreeNode replacement) {
        if (target.parent == nilNode) {
            root = replacement;
        } else if (target == target.getParent().getLeft()){
            target.getParent().setLeft(replacement);
        } else {
            target.getParent().setRight(replacement);
        }
        replacement.setParent(target.getParent());
    }

    private void fixTreeDelete(TreeNode node) {
        TreeNode temp;
        while (node != root && node.color == NodeColor.BLACK) {
            if (node == node.getParent().getLeft()) {
                temp = node.getParent().getRight();
                if (temp.color == NodeColor.RED) {
                    temp.color = NodeColor.BLACK;
                    node.getParent().color = NodeColor.RED;
                    rotateLeft(node.getParent());
                    temp = node.getParent().getRight();
                }

                if (temp.getLeft().color == NodeColor.BLACK && temp.getRight().color == NodeColor.BLACK) {
                    temp.color = NodeColor.RED;
                    node = node.getParent();
                } else {
                    if (temp.getRight().color == NodeColor.BLACK) {
                        temp.getLeft().color = NodeColor.BLACK;
                        temp.color = NodeColor.RED;
                        rotateRight(temp);
                        temp = node.getParent().getRight();
                    }

                    temp.color = node.getParent().color;
                    node.getParent().color = NodeColor.BLACK;
                    temp.getRight().color = NodeColor.BLACK;
                    rotateLeft(node.getParent());
                    node = root;
                }
            } else {
                temp = node.getParent().getLeft();
                if (temp.color == NodeColor.RED) {
                    temp.color = NodeColor.BLACK;
                    node.getParent().color = NodeColor.RED;
                    rotateRight(node.getParent());
                    temp = node.getParent().getLeft();
                }

                if (temp.getRight().color == NodeColor.BLACK) {
                    temp.color = NodeColor.RED;
                    node = node.getParent();
                } else {
                    if (temp.getLeft().color == NodeColor.BLACK) {
                        temp.getRight().color = NodeColor.BLACK;
                        temp.color = NodeColor.RED;
                        rotateLeft(temp);
                        temp = node.getParent().getLeft();
                    }

                    temp.color = node.getParent().color;
                    node.getParent().color = NodeColor.BLACK;
                    temp.getLeft().color = NodeColor.BLACK;
                    rotateRight(node.getParent());
                    node = root;
                }
            }
        }
        node.color = NodeColor.BLACK;
    }

    private void fixTree(TreeNode inserted){
        TreeNode uncle;
        while (inserted.getParent().color == NodeColor.RED) {
            if (inserted.getParent() == inserted.getParent().getParent().getRight()) {
                uncle = inserted.getParent().getParent().getLeft(); // uncle
                if (uncle.color == NodeColor.RED) {
                    // case 3.1
                    uncle.color = NodeColor.BLACK;
                    inserted.getParent().color = NodeColor.BLACK;
                    inserted.getParent().getParent().color = NodeColor.RED;
                    inserted = inserted.getParent().getParent();
                } else {
                    if (inserted == inserted.getParent().getLeft()) {
                        // case 3.2.2
                        inserted = inserted.getParent();
                        rotateRight(inserted);
                    }
                    // case 3.2.1
                    inserted.getParent().color = NodeColor.BLACK;
                    inserted.getParent().getParent().color = NodeColor.RED;
                    rotateLeft(inserted.getParent().getParent());
                }
            } else {
                uncle = inserted.getParent().getParent().getRight(); // uncle

                if (uncle.color == NodeColor.RED) {
                    // mirror case 3.1
                    uncle.color = NodeColor.BLACK;
                    inserted.getParent().color = NodeColor.BLACK;
                    inserted.getParent().getParent().color = NodeColor.RED;
                    inserted = inserted.getParent().getParent();
                } else {
                    if (inserted == inserted.getParent().getRight()) {
                        // mirror case 3.2.2
                        inserted = inserted.getParent();
                        rotateLeft(inserted);
                    }
                    // mirror case 3.2.1
                    inserted.getParent().color = NodeColor.BLACK;
                    inserted.getParent().getParent().color = NodeColor.RED;
                    rotateRight(inserted.getParent().getParent());
                }
            }
            if (inserted == root) {
                break;
            }
        }
        root.color = NodeColor.BLACK;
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
                if (temp.left != nilNode) {
                    queue.add(temp.left);
                } else if (temp.right != nilNode) {
                    queue.add(temp.right);
                }
            }
            height++;
        }
        return height;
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
