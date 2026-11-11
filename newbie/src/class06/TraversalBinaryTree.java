package class06;

/**
 * @ClassName: TraversalBinaryTree
 * @Package: class06
 * @Description:
 * @Author HGL
 * @Create: 2026/11/11 14:43
 */
public class TraversalBinaryTree {
    public static class Node {
        public int value;
        public Node left;
        public Node right;

        public Node(int v) {
            value = v;
        }
    }

    public static void f(Node head) {
        if (head == null) {
            return;
        }
        // 1
        f(head.left);
        // 2
        f(head.right);
        // 3
    }

    /**
     * 递归序：每个节点都会被「来到」三次
     * 1 刚进入该节点
     * 2 左子树处理完返回
     * 3 右子树处理完返回
     * 所以长度一定是 3 * N
     */
    public static void recursionOrder(Node head) {
        if (head == null) {
            return;
        }
        System.out.print(head.value + " "); // 1
        recursionOrder(head.left);
        System.out.print(head.value + " "); // 2
        recursionOrder(head.right);
        System.out.print(head.value + " "); // 3
    }

    public static void preOrder(Node head) {
        if (head == null) {
            return;
        }
        System.out.print(head.value + " ");
        preOrder(head.left);
        preOrder(head.right);
    }

    public static void inOrder(Node head) {
        if (head == null) {
            return;
        }
        inOrder(head.left);
        System.out.print(head.value + " ");
        inOrder(head.right);
    }

    public static void posOrder(Node head) {
        if (head == null) {
            return;
        }
        posOrder(head.left);
        posOrder(head.right);
        System.out.print(head.value + " ");
    }

    public static void main(String[] args) {
        Node head = new Node(1);
        head.left = new Node(2);
        head.right = new Node(3);
        head.left.left = new Node(4);
        head.left.right = new Node(5);
        head.right.left = new Node(6);
        head.right.right = new Node(7);

        recursionOrder(head);
        System.out.println("========");
        preOrder(head);
        System.out.println("========");
        inOrder(head);
        System.out.println("========");
        posOrder(head);
        System.out.println("========");

    }
}
