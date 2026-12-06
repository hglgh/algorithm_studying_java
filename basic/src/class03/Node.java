package class03;

/**
 * @ClassName: Node
 * @Package: class03
 * @Description:
 * @Author HGL
 * @Create: 2026/11/24 15:42
 */
public class Node<T> {
    public T value;
    public Node<T> next;

    public Node(T value, Node<T> next) {
        this.value = value;
        this.next = next;
    }

    public Node(T value) {
        this(value, null);
    }
}
