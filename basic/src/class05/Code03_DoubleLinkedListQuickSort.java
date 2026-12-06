package class05;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * @ClassName: Code03_DoubleLinkedListQuickSort
 * @Package: class05
 * @Description: 双向链表的随机快速排序（产出升序，正反两条链都保持完整）
 * @Author HGL
 * @Create: 2026/11/30 13:18
 * <p>
 * 现实类比：一排手拉手的人按身高重新排队。数组版能喊"第 i 号出列"（随机访问），
 * 链表版只能沿拉手链一个个走，所以"交换位置"全部改成"松手再重新拉手"（指针手术）。
 * 失真边界：手术只改指针不动 value，节点对象还是原来那批；若哪条边忘了松/忘了拉，
 * 正向或反向遍历就会断链或拖出旧链（实测见 equal 的双向校验）。
 * <p>
 * 两步口诀：挖出枢轴成独立节点，荷兰国旗拆成三条断开的链；
 * 只递归小于链和大于链，等于链原地就位，最后左==右串头尾。
 * <p>
 * 与数组版（Code02_PartitionAndQuickSort）的镜像对照：
 * - 枢轴安置：数组版"寄存 R 格，排除位置不排除值"；链表版"挖出节点，位置值都排除"，
 *   枢轴直接当等于链的种子（eh=et=pivot）；
 * - 分区动作：数组版原地 swap；链表版摘节点挂到三条独立链尾；
 * - 递归边界：数组版靠 p-1 / p[1]+1 剔除已就位格；链表版三链天然断开，
 *   等于链不递归就是"剔除"，不需要任何 -1/+1；
 * - 返回值：数组版返回边界下标；链表版头会变（原头可能被挖走），必须返回新头新尾 HeadTail。
 * <p>
 * 复杂度：期望 O(N log N)，最坏 O(N²)（随机枢轴把最坏概率压到可忽略）；
 * 额外空间 O(log N) 期望递归栈，无 help 数组。每层"走找随机节点"合计行程 O(N)，被同阶吸收。
 * 稳定性：尾插保持各链内部输入顺序，但随机枢轴被挖到等于链头部 → 整体不稳定。
 */
public class Code03_DoubleLinkedListQuickSort {

    /**
     * 双向链表节点：value 是货物，last/next 是拉向前后邻居的两只手。
     * 所有排序手术只改两只手的指向，从不改 value。
     */
    public static class Node {
        public int value;
        public Node last;
        public Node next;

        public Node(int v) {
            value = v;
        }
    }

    /**
     * 对外入口：升序排序整条双向链表，返回排好序的新头。
     * 先走一遍数出 N 并摸到尾 e：链表没有 length 字段，
     * 随机下标和递归规模都靠这个 N；尾 e 是 process 的右端点契约。
     */
    public static Node quickSort(Node h) {
        if (h == null) {
            return null; // 空链天然有序，也防后面摸尾空指针
        }
        int N = 0;
        Node c = h;
        Node e = null;
        while (c != null) {
            N++;
            e = c; // e 始终跟着 c 走，c 走到空时 e 恰好停在真尾
            c = c.next;
        }
        // 头可能换人（原头被挖成枢轴或挂进大于链），必须接返回值，不能继续用旧 h
        return process(h, e, N).h;
    }

    /**
     * 一段排好序链表的"头+尾"打包返回。
     * 为什么尾也要返回：拼接时左段尾接等于头、等于尾接右段头，
     * 两端都是 O(1) 现成引用；只返回头的话每次拼接还得 O(N) 重新摸尾。
     */
    public static class HeadTail {
        public Node h;
        public Node t;

        public HeadTail(Node head, Node tail) {
            h = head;
            t = tail;
        }
    }

    /**
     * 递归主体：把 L..R 这一段排好序，返回新头新尾。
     * 契约：L.last == null 且 R.next == null（独立段，两端不拖外面的链），共 N 个节点。
     * <p>
     * 流程：随机挖一个节点当枢轴 → partition 拆成 <、==、> 三条断开的链
     * → 只递归 < 和 >（== 链含枢轴已全部就位，对应数组版剔除 (p[0]-1, p[1]+1)）
     * → 按 左==右 顺序两两拼接，每次拼接拉两条边（next + last）。
     * 拼接口诀：左尾拉等于头，等于尾拉右头；谁空就跳过谁。
     */
    public static HeadTail process(Node L, Node R, int N) {
        if (L == null) {
            return null; // 空段：partition 可能产出空的 < 或 > 链
        }
        if (L == R) {
            return new HeadTail(L, R); // 单节点天然有序，头尾同一人
        }
        // L..R上不只一个节点
        // 随机下标 ∈ [0, N-1]：Math.random()*N 取整，N 个位置等概率
        int randomIndex = (int) (Math.random() * N);
        // 链表没有随机访问，只能沿 next 走 randomIndex 步找到随机节点（O(N)）
        Node randomNode = L;
        while (randomIndex-- != 0) {
            randomNode = randomNode.next;
        }
        // 把随机节点从原来的环境里分离出来（先让邻居松手，再孤立自己）
        // 比如 a(L) -> b -> c -> d(R), 如果randomNode = c，那么调整之后
        // a(L) -> b -> d(R), c会被挖出来，randomNode = c
        if (randomNode == L || randomNode == R) {
            if (randomNode == L) {
                L = randomNode.next; // 挖的是头：新头顺位
                L.last = null;       // 新头必须松掉指向被挖枢轴的反手，否则左端拖旧链
            } else {
                randomNode.last.next = null; // 挖的是尾：新尾的 next 必须断，否则右端拖枢轴
            }
        } else { // randomNode一定是中间的节点：前后邻居互相拉手，绕过被挖者
            randomNode.last.next = randomNode.next;
            randomNode.next.last = randomNode.last;
        }
        // 彻底孤立枢轴：两只手都松开。忘断 next 的话，等于链会拖着旧链走
        // （实测：4->6->5->1 挖 5 忘断 next，等于段变成 5->1，1 同时挂在小于段，节点共享）
        randomNode.last = null;
        randomNode.next = null;
        Info info = partition(L, randomNode);
        // <randomNode的部分去排序（ls 是左链规模，供下一层随机下标用）
        HeadTail lht = process(info.lh, info.lt, info.ls);
        // >randomNode的部分去排序；== 链不递归：枢轴+同值节点已全部就位
        HeadTail rht = process(info.rh, info.rt, info.rs);
        // 左部分排好序、右部分排好序，把它们串在一起
        if (lht != null) { // 左链可能空（没有比枢轴小的），空就跳过拼接
            lht.t.next = info.eh; // 左尾拉等于头：两条边都要拉，缺一条反向遍历就断
            info.eh.last = lht.t;
        }
        if (rht != null) { // 右链可能空（没有比枢轴大的）
            info.et.next = rht.h; // 等于尾拉右头
            rht.h.last = info.et;
        }
        // 返回排好序之后总的头和总的尾：左非空总头=左头，否则等于头；右非空总尾=右尾，否则等于尾
        Node h = lht != null ? lht.h : info.eh;
        Node t = rht != null ? rht.t : info.et;
        return new HeadTail(h, t);
    }

    /**
     * partition 的账单：三条链各自的头、尾、规模。
     * lh/lt/ls = 小于链，rh/rt/rs = 大于链，eh/et = 等于链。
     * 为什么等于链没有规模 es：它不递归，用不到随机下标；
     * < 和 > 要递归，ls/rs 就是下一层 process 的 N。
     */
    public static class Info {
        public Node lh;
        public Node lt;
        public int ls;
        public Node rh;
        public Node rt;
        public int rs;
        public Node eh;
        public Node et;

        public Info(Node lH, Node lT, int lS, Node rH, Node rT, int rS, Node eH, Node eT) {
            lh = lH;
            lt = lT;
            ls = lS;
            rh = rH;
            rt = rT;
            rs = rS;
            eh = eH;
            et = eT;
        }
    }

    /**
     * 荷兰国旗链表版：把 L 开头的整条链拆成 <pivot、=pivot、>pivot 三条断开的链。
     * 契约：pivot 是不在链上的独立节点（process 已挖出并孤立），它直接当等于链的种子。
     * <p>
     * 口诀：先摘手再挂链尾，三链各自长；等于链有种子，挂尾不用判空。
     * 比如 4(L)->6->7->1->5->0->9->null pivot=5(这个5和链表中的5，是不同的节点)
     * 调整完成后:
     * 4->1->0 小于的部分
     * 5->5 等于的部分（独立枢轴在前，链里同值节点按输入顺序尾插在后）
     * 6->7->9 大于的部分
     * 三个部分是断开的（每个节点摘下来时 next/last 都清零，再重新挂链）。
     * 然后返回Info：
     * 小于部分的头、尾、节点个数 : lh,lt,ls
     * 大于部分的头、尾、节点个数 : rh,rt,rs
     * 等于部分的头、尾 : eh,et
     * <p>
     * 实测逐帧（上述例题）：摘4挂左 摘6挂右 摘7挂右 摘1挂左 摘5挂等 摘0挂左 摘9挂右
     * → 左=4 1 0 等=5 5 右=6 7 9，ls=3 rs=3，正反两条链都完整。
     */
    public static Info partition(Node L, Node pivot) {
        Node lh = null;
        Node lt = null;
        int ls = 0;
        Node rh = null;
        Node rt = null;
        int rs = 0;
        Node eh = pivot; // 等于链的种子：枢轴自己就是第一个等于成员，链天然非空
        Node et = pivot;
        Node tmp = null;
        while (L != null) {
            tmp = L.next; // 先备份后继再动手术：忘了存 tmp，断链后下一节点地址就丢了
                          // （实测：7 个节点只处理 1 个，其余 6 个凭空丢失）
            L.next = null; // 摘节点：两只手都松开旧环境，防止旧边把旧链拖进新链
            L.last = null;
            if (L.value < pivot.value) {
                ls++;
                if (lh == null) { // 左链第一个节点：头尾同一人
                    lh = L;
                    lt = L;
                } else { // 尾插：旧尾拉新节点，新节点回拉旧尾，尾指针顺位
                    lt.next = L;
                    L.last = lt;
                    lt = L;
                }
            } else if (L.value > pivot.value) {
                rs++;
                if (rh == null) { // 右链第一个节点
                    rh = L;
                    rt = L;
                } else {
                    rt.next = L;
                    L.last = rt;
                    rt = L;
                }
            } else {
                // 等于链不用判空：eh=et=pivot 已是种子，直接尾插
                et.next = L;
                L.last = et;
                et = L;
            }
            L = tmp; // 沿备份的后继继续，不依赖已被清零的 L.next
        }
        return new Info(lh, lt, ls, rh, rt, rs, eh, et);
    }

    /**
     * 为了测试：节点比较器，按 value 升序（负留前，正赶后，零随意，见 class06）。
     * 本题值域 [0,500) 相减不会溢出；生产代码写 Integer.compare 防大跨度正负翻转。
     */
    public static class NodeComp implements Comparator<Node> {

        @Override
        public int compare(Node o1, Node o2) {
            return o1.value - o2.value;
        }

    }

    /**
     * 为了测试：绝对正确方法（慢点没关系，对就行）。
     * 收集全部节点进 ArrayList → 按 value 排序 → 重新拉成双向链表，O(N log N)。
     * 注意重建时逐节点拉 next/last 两条边并断尾，否则旧指针会拖出环。
     */
    public static Node sort(Node head) {
        if (head == null) {
            return null;
        }
        ArrayList<Node> arr = new ArrayList<>();
        while (head != null) {
            arr.add(head);
            head = head.next;
        }
        arr.sort(new NodeComp());
        Node h = arr.get(0);
        h.last = null;
        Node p = h;
        for (int i = 1; i < arr.size(); i++) {
            Node c = arr.get(i);
            p.next = c;
            c.last = p;
            c.next = null;
            p = c;
        }
        return h;
    }

    /**
     * 为了测试：随机双向链表生成器。n==0 返回 null，空链天然覆盖；
     * 值 ∈ [0, v)，窄值域造大量重复，专攻等于链分支。
     */
    public static Node generateRandomDoubleLinkedList(int n, int v) {
        if (n == 0) {
            return null;
        }
        Node[] arr = new Node[n];
        for (int i = 0; i < n; i++) {
            arr[i] = new Node((int) (Math.random() * v));
        }
        Node head = arr[0];
        Node pre = head;
        for (int i = 1; i < n; i++) {
            pre.next = arr[i];
            arr[i].last = pre;
            pre = arr[i];
        }
        return head;
    }

    /**
     * 为了测试：深拷贝（新建节点只抄 value）。
     * 为什么必须深拷贝：quickSort 原地做指针手术，浅拷贝会让两份输入共享节点互相污染。
     */
    public static Node cloneDoubleLinkedList(Node head) {
        if (head == null) {
            return null;
        }
        Node h = new Node(head.value);
        Node p = h;
        head = head.next;
        while (head != null) {
            Node c = new Node(head.value);
            p.next = c;
            c.last = p;
            p = c;
            head = head.next;
        }
        return h;
    }

    /**
     * 为了测试：双向比对。把两条链各转成"正向字符串 | 反向字符串"再比，
     * 同时验 next 链和 last 链：只验正向会漏掉断 last 边
     * （实测：人为断一条 last，正向值序列仍相同，equal 返回 false 抓出）。
     */
    public static boolean equal(Node h1, Node h2) {
        return doubleLinkedListToString(h1).equals(doubleLinkedListToString(h2));
    }

    /**
     * 为了测试：先顺 next 走到尾记下 end，再沿 last 倒走回来，
     * 一个字符串同时暴露两条链的完整性（中间用 | 分隔）。
     */
    public static String doubleLinkedListToString(Node head) {
        Node cur = head;
        Node end = null;
        StringBuilder builder = new StringBuilder();
        while (cur != null) {
            builder.append(cur.value + " ");
            end = cur;
            cur = cur.next;
        }
        builder.append("| ");
        while (end != null) {
            builder.append(end.value + " ");
            end = end.last;
        }
        return builder.toString();
    }

    /**
     * 为了测试：对数器主入口，10000 轮。
     * size = (int)(Math.random()*N) ∈ [0,499]：不含 N 本身，500 上限抽不中，
     * 但空链（size=0）天然覆盖；V=500 窄值域造重复值。
     * 每轮：生成 → 深拷贝隔离 → quickSort vs sort → equal 双向比对，失败即停。
     * 实测本轮运行：测试开始/测试结束，无"出错了!"，全部通过。
     */
    public static void main(String[] args) {
        int N = 500;
        int V = 500;
        int testTime = 10000;
        System.out.println("测试开始");
        for (int i = 0; i < testTime; i++) {
            int size = (int) (Math.random() * N);
            Node head1 = generateRandomDoubleLinkedList(size, V);
            Node head2 = cloneDoubleLinkedList(head1);
            Node sort1 = quickSort(head1);
            Node sort2 = sort(head2);
            if (!equal(sort1, sort2)) {
                System.out.println("出错了!");
                break;
            }
        }
        System.out.println("测试结束");
    }

}
