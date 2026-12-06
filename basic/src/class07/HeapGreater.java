package class07;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/**
 * @ClassName: HeapGreater
 * @Package: class07
 * @Description: 加强堆（带反向索引表的堆）
 * <p>
 * 核心契约（元素唯一性）：堆里不能同时出现两个 equals 相等的元素；
 * 加强堆认元素，不认包装——调用方手里的值必须能直接定位堆里的对象。
 * 口诀：indexMap 是"元素 ↔ 位置"的一一对应表；重复值会让对应关系变成多对一，表当场失真。
 * <p>
 * 原因与后果：map 的 key 按 equals + hashCode 判重，两个"相等"的元素就是同一个 key——
 * 传入两个相同的数（如 Integer 5），后写入的下标覆盖先写入的，另一个 5"失联"；
 * 而 swap 维护、remove 定位、contains 判定全依赖这张表，下标错乱，堆结构损坏。
 * <p>
 * 常见错误解法"包一层 Inner"为什么无效（两条岔路都堵死）：
 * 岔路 A：Inner 不重写 equals → 靠引用区分，map 不冲突了，但用户手里只有值 5、
 *   没有当初那个 Inner 引用，contains(new Inner(5)) 永远 false、remove 永远找不到——按值操作废掉；
 * 岔路 B：Inner 重写 equals 按 value 比较 → 两个 Inner(5) 又相等，map 又互相覆盖——bug 原样回来。
 * 结论：要么没用，要么白干；包一层不是解法，是把问题藏起来。
 * <p>
 * 正确解法：让元素自己长身份证——
 * 1）自定义类不重写 equals（每个实例天然唯一），或 equals 按唯一 id 比较；
 * 2）若 T 按值比较（Integer / String 等），调用方必须保证堆内元素互不重复。
 * 需要装重复值的用法演示见 Code03_ShowHeapGreater（Inner 静态内部类方案）。
 * 注：泛型 T 本身只能是引用类型（HeapGreater<int> 编译不过），真正的坑不是
 * "基础类型 vs 引用类型"，而是 Integer 这类按值比较的类型在 key 维度装不下两个相等的值。
 * @Author HGL
 * @Create: 2026/12/2 17:35
 */
public class HeapGreater<T> {
    // 堆
    private final ArrayList<T> heap;
    // 堆中元素位置信息(元素 -> 索引)反向索引表
    private final HashMap<T, Integer> indexMap;
    // 堆中元素个数
    private int heapSize;
    // 堆的比较器
    private Comparator<? super T> comp;

    // 默认最小堆
    public HeapGreater() {
        heap = new ArrayList<>();
        indexMap = new HashMap<>();
        heapSize = 0;
    }

    public HeapGreater(Comparator<? super T> c) {
        heap = new ArrayList<>();
        indexMap = new HashMap<>();
        heapSize = 0;
        comp = c;
    }

    public boolean isEmpty() {
        return heapSize == 0;
    }
    public int size() {
        return heapSize;
    }

    public boolean contains(T o) {
        return indexMap.containsKey(o);
    }

    public T peek() {
        return heap.getFirst();
    }
    public void clear() {
        heap.clear();
        indexMap.clear();
        heapSize = 0;
    }

    /**
     * 入堆：先落座末尾，再上浮修序，同时登记反向索引。
     * 口诀：先登记门牌，再往上顶职——swap 一换，两边的门牌才不会记错。
     */
    public void push(T obj) {
        heap.add(obj);                 // 落座末位：形状天然合法
        indexMap.put(obj, heapSize);   // 登记门牌：元素 -> 当前下标
        heapInsert(heapSize++);        // 上浮修序；++ 放这里，上浮时 size 还是旧值
    }

    /**
     * 弹出堆顶：顶先接走，末位顶缺，删账后下沉。
     * 口诀：先接答案，再挪末位，最后删账——顺序反了就把要删的人记到别人头上。
     */
    public T pop() {
        T ans = heap.getFirst();             // 先接走答案
        swap(0, heapSize - 1);           // 末位顶到根（swap 已同步两边门牌）
        indexMap.remove(ans);            // 删答案的账
        heap.remove(--heapSize);         // 先减规模再删末格，避免把已出堆元素算进来
        heapify(0);                      // 新根可能违规，下沉修序
        return ans;
    }

    /**
     * 按元素删除（加强堆的招牌能力）：末位顶替、双表同步、顶替者双向修序。
     * 口诀：末位顶上缺，先删旧账再记新账；顶替者可能该上也可能该下，双向各修一次。
     * 前提：obj 必须在堆里——先 contains 再 remove。
     */
    public void remove(T obj) {
        T replace = heap.get(heapSize - 1); // 拿末位当顶替者
        int index = indexMap.get(obj);      // 定位要删的位置
        indexMap.remove(obj);               // 先删旧账
        heap.remove(--heapSize);            // 规模减一，末格出堆
        if (obj != replace) {               // 要删的恰好是末位时，没有顶替发生
            heap.set(index, replace);       // 顶替者落到空缺位置
            indexMap.put(replace, index);   // 记新账
            resign(replace);                // 它可能比父大也可能比子小，上下各修一次
        }
    }

    /**
     * 顶替者双向修序：先试上浮，再试下沉。
     * 口诀：位置不变就看两头——上面乱了就上浮，下面乱了就下沉，两条路只可能走一条。
     */
    public void resign(T obj) {
        heapInsert(indexMap.get(obj));
        heapify(indexMap.get(obj));
    }

    /**
     * 上浮：比父亲"更优"（小根堆更小）就换，一路顶到顶不动为止。
     * 口诀：比爹小就换，换完再比新爹。
     */
    private void heapInsert(int index) {
        while (compare(heap.get(index), heap.get((index - 1) / 2)) < 0) {
            swap(index, (index - 1) / 2);
            index = (index - 1) / 2;
        }
    }

    /**
     * 下沉：孩子里挑"更优"的（小根堆更小），比我优就换，一路沉到没孩子为止。
     * 口诀：孩子里挑小的，比我小就换——小根堆的世界里，大就是罪。
     */
    private void heapify(int index) {
        int left = index * 2 + 1;
        while (left < heapSize) {
            int better = left + 1 < heapSize && compare(heap.get(left + 1), heap.get(left)) < 0
                    ? left + 1 : left;
            better = compare(heap.get(better), heap.get(index)) < 0 ? better : index;
            if (better == index) {
                break;
            }
            swap(better, index);
            index = better;
            left = index * 2 + 1;
        }
    }

    /**
     * 交换两格并同步反向索引表——这张表是加强堆的全部命脉。
     * 口诀：换位置必须换门牌；漏记一个，remove 就找不到人。
     */
    private void swap(int i, int j) {
        T o1 = heap.get(i);
        T o2 = heap.get(j);
        heap.set(i, o2);
        heap.set(j, o1);
        indexMap.put(o1, j);
        indexMap.put(o2, i);
    }

    public List<T> getAllElements() {
        return new ArrayList<>(heap);
    }
    /**
     * 统一比较入口：有比较器用比较器，没有就要求 T 自己实现 Comparable（默认最小堆）。
     */
    @SuppressWarnings("unchecked")
    private int compare(T a, T b) {
        if (comp != null) {
            return comp.compare(a, b);
        }
        return ((Comparable<? super T>) a).compareTo(b);
    }

}
