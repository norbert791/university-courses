package norbert.aisd.lista4;


public class RedBlackTree<T extends Comparable<T>> {

    private final TreeNode nilNode;
    private TreeNode root = null;

    private TreeNode lastDeletion = null;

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

    private TreeNode insert(TreeNode node, T element) {
        if (node == nilNode || node.value.compareTo(element) == 0) {
            return nilNode;
        }
        if (node.value.compareTo(element) < 0) { // node.value < element
            if (node.right == nilNode) {
                node.right = new TreeNode(element, nilNode, nilNode, node);
                node.right.color = NodeColor.RED;
                return node.right;
            }
            else {
               return insert(node.right, element);
            }
        }
        else if (node.value.compareTo(element) > 0) { // node.value > element
                if (node.left == nilNode) {
                    node.left = new TreeNode(element, nilNode, nilNode, node);
                    node.left.color = NodeColor.RED;
                    return node.left;
                }
                else {
                    return insert(node.left, element);
                }
        }
        return nilNode;
    }

    public void insert(T element) {
        if (root == nilNode) {
            root = new TreeNode(element, nilNode, nilNode, nilNode);
        }
        else {
            TreeNode temp = insert(root, element);
            if (temp != nilNode && temp.parent.color == NodeColor.RED) {
                fixTree(temp);
            }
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

    private void reorder(TreeNode node) {
        TreeNode grandPa = node.parent.parent;
        if (node == root || node == nilNode) {
            return;
        }
        if (node.color == NodeColor.RED && grandPa.left.color == NodeColor.RED && grandPa.right.color == NodeColor.RED) {
            grandPa.left.color = NodeColor.BLACK;
            grandPa.right.color = NodeColor.BLACK;
            grandPa.color = NodeColor.RED;
        }
        reorder(grandPa);
    }

    private void rotateRight(TreeNode node) {
        if (node.left == nilNode) {
            return;
        }
        if (node.parent.left == node) {
            node.parent.left = node.left;
        }
        else if (node.parent.right == node){
            node.parent.right = node.left;
        }
        else {
            root = node.left;
        }
        TreeNode rotate = node;
        TreeNode middle = node.left;

        middle.parent = rotate.parent;
        rotate.left = middle.right;
        middle.right = rotate;
        rotate.left.parent = rotate;
        rotate.parent = middle;

        nilNode.parent = nilNode;
    }

    private void rotateLeft(TreeNode node) {
        if (node.right == nilNode) {
            return;
        }
        else if (node.parent.left == node) {
            node.parent.left = node.right;
        }
        else if (node.parent.right == node){
            node.parent.right = node.right;
        }
        else {
            root = node.right;
        }

        TreeNode rotate = node;
        TreeNode insert = node.right;

        insert.parent = rotate.parent;
        rotate.parent = insert;
        rotate.right = insert.left;
        rotate.right.parent = rotate;
        insert.left = rotate;
        /*
        node.right.parent = node.parent;
        node.right.left.parent = node;
        node.parent = node.right;
        node.right = node.parent.left;
        node.parent.left = node;
        */
        nilNode.parent = nilNode;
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

    private void fixTree(TreeNode node) {
        root.color = NodeColor.BLACK;
        TreeNode grandpa = node.parent.parent;
        TreeNode parent, uncle;
        if (grandpa.left == node.parent) {
            parent = grandpa.left;
            uncle = grandpa.right;
        }
        else {
            parent = grandpa.right;
            uncle = grandpa.left;
        }
        boolean reordered = uncle.color == NodeColor.RED && parent.color == NodeColor.RED;
        if (reordered) {
            reorder(node);
        }
        /*print();
        System.out.print("\n");*/
        if (parent.right == node && uncle.color == NodeColor.BLACK && grandpa.left == parent) {
            rotateLeft(parent);
            parent = parent.parent;
            grandpa = parent.parent;
           /* print();
            System.out.print("\n");*/
        }
        else if (parent.left == node && uncle.color == NodeColor.BLACK && grandpa.right == parent) {
            rotateRight(parent);
            parent = parent.parent;
            grandpa = parent.parent;
        }
        if ((parent.color == NodeColor.RED || reordered)   && parent.left == node) {
            rotateRight(grandpa);
            grandpa.color = NodeColor.RED;
            parent.color = NodeColor.BLACK;
            if (grandpa == root) {
                root = parent;
            }
            /*
            print();
            System.out.print("\n");*/
        }
        else if ((parent.color == NodeColor.RED || reordered)  && parent.right == node) {
            rotateLeft(grandpa);
            grandpa.color = NodeColor.RED;
            parent.color = NodeColor.BLACK;
            if (grandpa == root) {
                root = parent;
            }
        }
    }

    public void print() {
        StringBuilder sb = new StringBuilder();
        traversePreOrder(sb, "", "", this.root);
        System.out.print(sb.toString());
    }

    private TreeNode delete(TreeNode node, T element) {
        if (node == nilNode) {
            return nilNode;
        }
        else if (node.value.compareTo(element) > 0) {
            node.left = delete(node.left, element);
            node.left.parent = node;
        }
        else if (node.value.compareTo(element) < 0) {
            node.right = delete(node.right, element);
            node.right.parent = node;
        }
        else {
            if (node.left != nilNode && node.right != nilNode) {
                TreeNode minNode = node.right;
                while (minNode.left != nilNode) {
                    minNode = minNode.left;
                }
                node.value = minNode.value;

                if (minNode.parent == node) {
                    node.right = minNode.right;
                    node.right.parent = node;
                    lastDeletion = node.right;
                }
                else {
                    minNode.parent.left = minNode.right;
                    minNode.right.parent = minNode.parent;
                    lastDeletion = minNode.right;
                }
                return node;
            }
            else if (node.left != nilNode) {
                lastDeletion = node.left;
                return node.left;
            }
            else if (node.right != nilNode) {
                lastDeletion = node.right;
                return node.right;
            }
            else {
                lastDeletion = null;
                return nilNode;
            }
        }
        return node;
    }

    public void delete(T value) {
        this.root = delete(root, value);
        nilNode.parent = nilNode;
        if (lastDeletion != null && lastDeletion.parent.color == NodeColor.RED) {
            fixTree(lastDeletion);
            lastDeletion = null;
        }
    }
    public static void main(String[] args) {
        RedBlackTree<Integer> tree = new RedBlackTree();

        tree.insert(10);
        tree.insert(5);
        tree.insert(20);
    }
}
