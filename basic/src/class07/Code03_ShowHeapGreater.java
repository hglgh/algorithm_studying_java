package class07;

/**
 * @ClassName: Code03_ShowHeapGreater
 * @Package: class07
 * @Description: 加强堆用法演示：Inner 身份包装让"值相同"的元素共存
 * <p>
 * 为什么单独成文件：Inner 不是加强堆的实现细节，而是"调用方持有身份证"的用法示范；
 * 留在 HeapGreater 里会让堆本体和演示混在一起。
 * @Author HGL
 * @Create: 2026/12/2
 */
public class Code03_ShowHeapGreater {

    /**
     * 身份包装：给"值相同但必须共存"的元素发一张身份证。
     * 口诀：Inner 不重写 equals，身份靠引用；身份证发到用户手上，remove 才对得上号。
     * <p>
     * 为什么存在：Integer 这类按值比较的类型，两个 5 在 indexMap 里是同一个 key 会互相覆盖；
     * 包一层且不重写 equals，两个 Inner(5) 靠引用区分即可共存。
     * <p>
     * 使用纪律（缺一不可）：
     * 1. 永远不重写 equals/hashCode——一重写就退回按值比较，共存立刻失效；
     * 2. 比较器里取 inner.value 比较——Inner 不实现 Comparable，默认构造的堆会 NPE；
     * 3. push/remove 传同一个引用——new Inner<>(5) 是新身份，永远查不到。
     * <p>
     * 失效边界：想用值查找/删除（remove(new Inner<>(5))）永远失败；
     * 业务若要求"按值删除且允许重复"，它不是解法——该用带唯一 id 的自定义类。
     */
    public static class Inner<T> {
        public T value;

        public Inner(T v) {
            this.value = v;
        }
    }

    public static void main(String[] args) {
        // ① 两条同值元素共存 + 按引用删除
        HeapGreater<Inner<Integer>> heap = new HeapGreater<>((a, b) -> a.value.compareTo(b.value));
        Inner<Integer> fiveA = new Inner<>(5);
        Inner<Integer> fiveB = new Inner<>(5);
        heap.push(fiveA);
        heap.push(fiveB);
        System.out.println("push 两个值都是 5 的元素后: size=" + heap.size() + "（共存成功）");
        System.out.println("contains(fiveA)=" + heap.contains(fiveA)
                + ", contains(fiveB)=" + heap.contains(fiveB));
        System.out.println("contains(new Inner<>(5))=" + heap.contains(new Inner<>(5))
                + "（新身份对不上号，这正是必须保管原引用的原因）");

        heap.remove(fiveB);
        System.out.println("remove(fiveB) 后: size=" + heap.size()
                + ", contains(fiveA)=" + heap.contains(fiveA)
                + ", contains(fiveB)=" + heap.contains(fiveB));

        // ② 顺带验证堆序：不重复的值直接用 Integer（默认最小堆）
        HeapGreater<Integer> sorted = new HeapGreater<>();
        for (int v : new int[]{3, 1, 2}) {
            sorted.push(v);
        }
        System.out.print("普通 Integer 堆 pop 序列: ");
        while (!sorted.isEmpty()) {
            System.out.print(sorted.pop() + " ");
        }
        System.out.println();
    }
}
