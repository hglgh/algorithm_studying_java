package class03;

import java.util.*;

/**
 * @ClassName: Code04_DoubleLinkedListImplementationQueue
 * @Package: class03
 * @Description: 用链表实现队列（先进先出），文件内三个版本递进：
 * BasicQueue 单链表队列，尾进头出；
 * TailInHeadOutQueue 双链表队列，功能同上，多维护一条 prev 反向边；
 * DoubleEndedQueue 双链表双端队列，头尾都能进出
 * 口诀：入队把新节点接到边界外侧，出队摘掉边界节点，摘完检查另一头是否也该置空
 * 空队列语义：poll 系列返回 null，不抛异常
 * @Author HGL
 * @Create: 2026/11/24 17:20
 */
public class Code04_DoubleLinkedListImplementationQueue {

    /**
     * 单链表队列：tail 进、head 出，进出都是 O(1)。
     * 单链表只有 next，天然只能拼出"尾进头出"的普通队列
     */
    public static class BasicQueue<T> {
        private Node<T> head;
        private Node<T> tail;
        private int size;

        /**
         * 判断队列是否为空
         *
         * @return 队列是否为空
         */
        public boolean isEmpty() {
            return size == 0;
        }

        /**
         * 获取队列的大小
         *
         * @return 队列的大小
         */
        public int size() {
            return size;
        }

        /**
         * 入队
         *
         * @param value 要入队的元素
         */
        public void offer(T value) {
            Node<T> node = new Node<>(value);
            // 先挂到旧尾后面，再移动 tail；顺序反了旧尾就丢了
            if (tail != null) {
                tail.next = node;
            }
            tail = node;
            // 空队列入队时，新节点同时也是头
            if (head == null) {
                head = node;
            }
            size++;
        }

        /**
         * 出队：摘掉头节点
         *
         * @return 出队的元素；空队列返回 null
         */
        public T poll() {
            if (head == null) {
                return null;
            }
            T value = head.value;
            head = head.next;
            // 摘掉最后一个节点后 tail 必须同步置空，否则悬空指向已出队节点
            if (head == null) {
                tail = null;
            }
            size--;
            return value;
        }
    }

    /**
     * 双链表"尾进头出"队列：tail 进、head 出，进出都是 O(1)，行为与 BasicQueue 相同。
     * 多一条 prev 的代价：入队要接"旧尾.next → 新节点"和"新节点.prev → 旧尾"两条边，
     * 出队要把新头的 prev 断开，少接或漏断都会留下错指的反向边
     */
    public static class TailInHeadOutQueue<T> {
        private DoubleNode<T> head;
        private DoubleNode<T> tail;
        private int size;

        /**
         * 判断队列是否为空
         *
         * @return 队列是否为空
         */
        public boolean isEmpty() {
            return size == 0;
        }

        /**
         * 获取队列的大小
         *
         * @return 队列的大小
         */
        public int size() {
            return size;
        }

        /**
         * 入队(尾进)
         *
         * @param value 要入队的元素
         */
        public void offer(T value) {
            DoubleNode<T> node = new DoubleNode<>(value);
            if (tail != null) {
                // 双向连边：旧尾.next 指新节点，新节点.prev 回指旧尾，两条都要接
                tail.next = node;
                node.prev = tail;
            }
            tail = node;
            // 空队列入队时，新节点同时也是头
            if (head == null) {
                head = node;
            }
            size++;
        }

        /**
         * 出队(头出)：摘掉头节点，再断新头的 prev
         *
         * @return 出队的元素；空队列返回 null
         */
        public T poll() {
            if (head == null) {
                return null;
            }
            T value = head.value;
            head = head.next;
            if (head == null) {
                // 摘掉最后一个节点：tail 同步置空，否则会悬空指向已出队节点
                tail = null;
            } else {
                // 新头.prev 断开，否则还反向指着已出队的旧头
                head.prev = null;
            }
            size--;
            return value;
        }
    }

    /**
     * 双链表双端队列：头尾都能进、都能出，四个操作都是 O(1)。
     * 能两头进出靠的是 prev + next 两个方向，代价是每条边都要在两端同时维护。
     * 入队口诀：新节点挂在哪一头，就把"旧边界指向它、它指回旧边界"两条边都接上；
     * 出队口诀：摘掉节点后，新边界上指向已出队节点的那个指针要断开——头端断 prev、尾端断 next，
     * 否则已出队节点还会被挂在队列上
     */
    public static class DoubleEndedQueue<T> {
        private DoubleNode<T> head;
        private DoubleNode<T> tail;
        private int size;

        /**
         * 判断队列是否为空
         *
         * @return 队列是否为空
         */
        public boolean isEmpty() {
            return size == 0;
        }

        /**
         * 获取队列的大小
         *
         * @return 队列的大小
         */
        public int size() {
            return size;
        }

        /**
         * 从头入队
         *
         * @param value 要入队的元素
         */
        public void offerFromHead(T value) {
            DoubleNode<T> node = new DoubleNode<>(value);
            if (head != null) {
                // 新头接旧头要连两条边：node.next 指旧头，旧头.prev 回指 node
                node.next = head;
                head.prev = node;
            }
            head = node;
            // 原队列为空时，新节点同时也是尾
            if (tail == null) {
                tail = node;
            }
            size++;
        }

        /**
         * 从尾入队
         *
         * @param value 要入队的元素
         */
        public void offerFromTail(T value) {
            DoubleNode<T> node = new DoubleNode<>(value);
            if (tail != null) {
                // 新尾接旧尾同样要连两条边：node.prev 回指旧尾，旧尾.next 指 node
                node.prev = tail;
                tail.next = node;
            }
            tail = node;
            // 原队列为空时，新节点同时也是头
            if (head == null) {
                head = node;
            }
            size++;
        }

        /**
         * 从头出队：摘掉头节点，再断新头的 prev
         *
         * @return 出队的元素；空队列返回 null
         */
        public T pollFromHead() {
            if (head == null) {
                return null;
            }
            T value = head.value;
            head = head.next;
            if (head == null) {
                // 摘掉最后一个节点：tail 同步置空
                tail = null;
            } else {
                // 新头.prev 断开，否则还指着已出队的旧头
                head.prev = null;
            }
            size--;
            return value;
        }

        /**
         * 从尾出队：摘掉尾节点，再断新尾的 next
         *
         * @return 出队的元素；空队列返回 null
         */
        public T pollFromTail() {
            if (tail == null) {
                return null;
            }
            T value = tail.value;
            tail = tail.prev;
            if (tail == null) {
                // 摘掉最后一个节点：head 同步置空
                head = null;
            } else {
                // 新尾.next 断开，否则还指着已出队的旧尾
                tail.next = null;
            }
            size--;
            return value;
        }
    }

    /**
     * 对数器：三个自研队列 vs 官方 ArrayDeque / LinkedList
     * - BasicQueue、TailInHeadOutQueue 是"尾进头出"，对照 java.util.Queue 的 offer/poll
     * - DoubleEndedQueue 四方向全开，对照 ArrayDeque 的 offerFirst/offerLast/pollFirst/pollLast
     * 每步随机入队或出队；出队步核对返回值，每步核对 size、isEmpty；每轮结束把剩余元素全部弹出比对顺序
     */
    public static void main(String[] args) {
        int testTimes = 100000;
        int oneTestDataNum = 200;
        int value = 10000;
        for (int i = 0; i < testTimes; i++) {
            if (!runOneRound(i, oneTestDataNum, value)) {
                return;
            }
        }
        System.out.println("对数器验证全部通过");
    }

    /**
     * 一轮对拍的上下文：三个自研队列 + 三个官方对照，打包传递避免处处传 6 个参数
     */
    private static class QueueContext {
        BasicQueue<Integer> myQueue = new BasicQueue<>();
        TailInHeadOutQueue<Integer> myTailInHeadOut = new TailInHeadOutQueue<>();
        DoubleEndedQueue<Integer> myDeque = new DoubleEndedQueue<>();
        Queue<Integer> stdQueue = new ArrayDeque<>();
        Queue<Integer> stdLinkedList = new LinkedList<>();
        Deque<Integer> stdDeque = new ArrayDeque<>();
    }

    /**
     * 跑一轮：随机 oneTestDataNum 步操作，每步核对 size/isEmpty，最后清空三个队列做收尾比对
     *
     * @return 本轮是否全部一致，不一致时已打印原因
     */
    private static boolean runOneRound(int round, int oneTestDataNum, int value) {
        QueueContext ctx = new QueueContext();
        for (int step = 0; step < oneTestDataNum; step++) {
            int num = (int) (Math.random() * value);
            if (!stepBasicQueues(ctx, num, round, step)) {
                return false;
            }
            if (!stepDeque(ctx, num, round, step)) {
                return false;
            }
            if (ctx.myQueue.size() != ctx.stdQueue.size()
                    || ctx.myTailInHeadOut.size() != ctx.stdQueue.size()
                    || ctx.myDeque.size() != ctx.stdDeque.size()
                    || ctx.myQueue.isEmpty() != ctx.stdQueue.isEmpty()
                    || ctx.myTailInHeadOut.isEmpty() != ctx.stdQueue.isEmpty()
                    || ctx.myDeque.isEmpty() != ctx.stdDeque.isEmpty()) {
                return fail("第 " + round + " 轮第 " + step + " 步 size/isEmpty 不一致");
            }
        }
        return drainAll(ctx, round);
    }

    /**
     * 普通队列走一步：空队列只许入队，否则 50% 入队、50% 出队并核对四个实现的返回值
     */
    private static boolean stepBasicQueues(QueueContext ctx, int num, int round, int step) {
        if (ctx.myQueue.isEmpty() || Math.random() < 0.5) {
            ctx.myQueue.offer(num);
            ctx.myTailInHeadOut.offer(num);
            ctx.stdQueue.offer(num);
            ctx.stdLinkedList.offer(num);
            return true;
        }
        Integer a = ctx.myQueue.poll();
        Integer b = ctx.myTailInHeadOut.poll();
        Integer c = ctx.stdQueue.poll();
        Integer d = ctx.stdLinkedList.poll();
        // Integer 是引用类型，不能用 != 比较，大数超出缓存范围会误报
        if (Objects.equals(a, b) && Objects.equals(a, c) && Objects.equals(a, d)) {
            return true;
        }
        return fail("第 " + round + " 轮第 " + step + " 步普通队列 poll 不一致：" + a + "," + b + "," + c + "," + d);
    }

    /**
     * 双端队列走一步：空队列只许入队（方向随机），否则四个方向等概率随机
     */
    private static boolean stepDeque(QueueContext ctx, int num, int round, int step) {
        if (ctx.myDeque.isEmpty()) {
            // 空队列只能入队，否则 poll 出来是 null，没有内容可对比
            if (Math.random() < 0.5) {
                ctx.myDeque.offerFromHead(num);
                ctx.stdDeque.offerFirst(num);
            } else {
                ctx.myDeque.offerFromTail(num);
                ctx.stdDeque.offerLast(num);
            }
            return true;
        }
        int action = (int) (Math.random() * 4);
        if (action == 0) {
            ctx.myDeque.offerFromHead(num);
            ctx.stdDeque.offerFirst(num);
        } else if (action == 1) {
            ctx.myDeque.offerFromTail(num);
            ctx.stdDeque.offerLast(num);
        } else if (action == 2) {
            Integer mine = ctx.myDeque.pollFromHead();
            Integer std = ctx.stdDeque.pollFirst();
            if (!Objects.equals(mine, std)) {
                return fail("第 " + round + " 轮第 " + step + " 步 pollFromHead 不一致：" + mine + "," + std);
            }
        } else {
            Integer mine = ctx.myDeque.pollFromTail();
            Integer std = ctx.stdDeque.pollLast();
            if (!Objects.equals(mine, std)) {
                return fail("第 " + round + " 轮第 " + step + " 步 pollFromTail 不一致：" + mine + "," + std);
            }
        }
        return true;
    }

    /**
     * 收尾：剩余元素全部弹出，顺序也必须和官方一致，最后确认三个自研队列已清空
     */
    private static boolean drainAll(QueueContext ctx, int round) {
        while (!ctx.stdQueue.isEmpty()) {
            if (!Objects.equals(ctx.myQueue.poll(), ctx.stdQueue.poll())) {
                return fail("第 " + round + " 轮收尾阶段 BasicQueue 顺序不一致");
            }
            if (!Objects.equals(ctx.myTailInHeadOut.poll(), ctx.stdLinkedList.poll())) {
                return fail("第 " + round + " 轮收尾阶段 TailInHeadOutQueue 顺序不一致");
            }
        }
        while (!ctx.stdDeque.isEmpty()) {
            if (!Objects.equals(ctx.myDeque.pollFromHead(), ctx.stdDeque.pollFirst())) {
                return fail("第 " + round + " 轮收尾阶段 DoubleEndedQueue 顺序不一致");
            }
        }
        if (!ctx.myQueue.isEmpty() || !ctx.myTailInHeadOut.isEmpty() || !ctx.myDeque.isEmpty()) {
            return fail("第 " + round + " 轮收尾后自研队列未清空");
        }
        return true;
    }

    /**
     * 打印失败原因并返回 false，方便各处直接 return fail(...)
     */
    private static boolean fail(String message) {
        System.out.println(message);
        return false;
    }
}
