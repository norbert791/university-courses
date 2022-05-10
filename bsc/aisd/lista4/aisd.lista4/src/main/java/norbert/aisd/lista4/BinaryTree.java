package norbert.aisd.lista4;

public class BinaryTree<T extends Comparable<T>> {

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
                if (this.left == null) {
                    this.left = new Node(value, this);
                }
                else {
                    this.left.insert(value);
                }
            }
            else if (this.value.compareTo(value) > 0) {
                if (this.right == null) {
                    this.right = new Node(value, this);
                }
                else {
                    this.right.insert(value);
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
                forDeletion = this.left;
                left = true;
            }
            else if (this.value.compareTo(element) > 0) {
                forDeletion = this.right;
            }
            if (forDeletion == null) {
                return;
            }
            else if (forDeletion.value.compareTo(element) == 0) {
                if (forDeletion.left == null) {
                    newNode = forDeletion.right;
                    newNode.parent = this;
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
                    temp.right.parent = temp.parent;
                    temp.parent.left = temp.right;
                }
                if (newNode != null) {
                    if (left) {
                        this.left = newNode;
                    }
                    else {
                        this.right = newNode;
                    }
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
                temp.right.parent = temp.parent;
                temp.parent.left = temp.right;
            }
        }
        else {
            if (root.value.compareTo(element) < 0 && root.left != null) {
                root.left.deleteNonRoot(element);
            }
            else if (root.right != null) {
                root.right.deleteNonRoot(element);
            }
        }
    }

}
