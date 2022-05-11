package norbert.aisd.lista4;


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

    private TreeNode insert(TreeNode node, T element) {
        if (node == nilNode || node.value.compareTo(element) == 0) {
            return nilNode;
        }
        if (node.value.compareTo(element) < 0) { // node.value < element
            if (node.right == nilNode) {
                node.right = new TreeNode(element, nilNode, nilNode, node);
                return node.right;
            }
            else {
               return insert(node.right, element);
            }
        }
        else if (node.value.compareTo(element) > 0) { // node.value > element
                if (node.left == nilNode) {
                    node.left = new TreeNode(element, nilNode, nilNode, node);
                    return node.left;
                }
                else {
                    return insert(node.left, element);
                }
        }
    }

    public void insert(T element) {
        if (root == nilNode) {
            root = new TreeNode(element, nilNode, nilNode, nilNode);
        }
        else {
            TreeNode temp = insert(root, element);
            if (temp != nilNode && temp.color == NodeColor.BLACK && temp.parent.color == NodeColor.BLACK) {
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
        node.color = node.color == NodeColor.BLACK ? NodeColor.RED : NodeColor.BLACK;
    }

    private void rotateRight(TreeNode node) {
        if (node.left == nilNode) {
            return;
        }
        else if (node.parent.left == node) {
            node.parent.left = node.left;
        }
        else if (node.parent.right == node){
            node.parent.right = node.left;
        }
        else {
            root = node.left;
        }
        node.left.parent = node.parent;
        node.parent = node.left;
        node.left = node.parent.right;
        node.parent.right = node;
        node.left.parent = node;

        nilNode.parent = nilNode;
    }

    private void rotateLeft(TreeNode node) {
        if (node.right == nilNode) {
            return;
        }
        else if (node.parent.left == node) {
            node.parent.left = node.left;
        }
        else if (node.parent.right == node){
            node.parent.right = node.left;
        }
        else {
            root = node.left;
        }
        node.left.right.parent = node.parent;
        node.parent = node.right;
        node.right = node.parent.left;
        node.parent.left = node;
        node.right.parent = node;

        nilNode.parent = nilNode;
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

    private void fixTree(TreeNode node) {
        TreeNode insertedNode = node;

        while (insertedNode.parent.color != NodeColor.RED) {
            if (insertedNode.parent == insertedNode.parent.parent.left) {
                if (insertedNode.parent.parent.right.color == NodeColor.RED) {
                    insertedNode.parent.color = NodeColor.BLACK;
                    insertedNode.parent.parent.right.color = NodeColor.BLACK;
                    insertedNode = insertedNode.parent.parent;
                }
                else if (insertedNode ==  insertedNode.parent.right) {
                    insertedNode = insertedNode.parent;
                    rotateLeft(insertedNode);
                }
                else {
                    insertedNode.parent.color = NodeColor.BLACK;
                    insertedNode.parent.parent.color = NodeColor.RED;
                    rotateRight(insertedNode);
                }
            }
            else {
                if ()
            }
        }
    }

    public void print() {
        StringBuilder sb = new StringBuilder();
        traversePreOrder(sb, "", "", this.root);
        System.out.print(sb.toString());
    }

    private void delete(TreeNode node, T element) {

    }


    public static void main(String[] args) {
        RedBlackTree<Integer> tree = new RedBlackTree();

        tree.insert(10);
        tree.insert(5);
        tree.insert(20);
    }
}
