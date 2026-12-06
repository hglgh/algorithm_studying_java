package class03;

/**
 * @ClassName: DoubleNode
 * @Package: class03
 * @Description:
 * @Author HGL
 * @Create: 2026/11/24 15:44
 */
public class DoubleNode<T> {
    public T value;
    public DoubleNode<T> prev;
    public DoubleNode<T> next;

    public DoubleNode(T value, DoubleNode<T> prev, DoubleNode<T> next) {
        this.value = value;
        this.prev = prev;
        this.next = next;
    }

    public DoubleNode(T value) {
        this(value, null, null);
    }
}
