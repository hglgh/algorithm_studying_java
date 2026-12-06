package class03;

import java.util.*;

/**
 * @ClassName: Code03_DoubleLinkedListImplementationStack
 * @Package: class03
 * @Description: 用链表实现栈（后进先出），两个版本对比：
 * MyStack 单链表栈：入栈头插、出栈摘头，只动 head 一个指针；
 * DoubleLinkedListStack 双链表栈：同样头插头出，只是节点多一条 prev，插拔时多维护一条边
 * 口诀：栈只认"最上面"，所以永远动 head，不用碰尾巴
 * 空栈语义：pop / peek 返回 null，不抛异常（与 Deque 的 poll / peek 对齐）
 * @Author HGL
 * @Create: 2026/11/24 17:21
 */
public class Code03_DoubleLinkedListImplementationStack {

    /**
     * 单链表栈：push 头插、pop 摘头，永远只动 head
     */
    public static class MyStack<T> {
        private Node<T> head;
        private int size;

        /**
         * 判断栈是否为空
         * @return 是否为空
         */
        public boolean isEmpty() {
            return size == 0;
        }
        /**
         * 获取栈的大小
         * @return 栈的大小
         */
        public int size() {
            return size;
        }

        /**
         * 入栈：头插，新节点直接顶到最前面
         * @param value 入栈元素
         */
        public void push(T value) {
            Node<T> node = new Node<>(value);
            node.next = head; // 新节点接上原栈顶
            head = node; // head 前移，新节点成为新栈顶
            size++;
        }

        /**
         * 出栈：摘掉头节点，下一个顶上
         * @return 栈顶元素；空栈返回 null
         */
        public T pop() {
            if (head == null) {
                return null;
            }
            T value = head.value;
            head = head.next; // 摘掉栈顶，head 前移
            size--;
            return value;
        }

        /**
         * 查看栈顶：只看不摘
         * @return 栈顶元素；空栈返回 null
         */
        public T peek() {
            if (head == null) {
                return null;
            }
            return head.value;
        }
    }

    /**
     * 双链表栈：同样头插头出，只在 head 一端操作。
     * 与单链表栈的区别：节点多一条 prev，入栈要接两条边，出栈后要把新栈顶的 prev 断开
     */
    public static class DoubleLinkedListStack<T> {
        private DoubleNode<T> head;
        private int size;

        /**
         * 判断栈是否为空
         * @return 是否为空
         */
        public boolean isEmpty() {
            return size == 0;
        }

        /**
         * 获取栈的大小
         * @return 栈的大小
         */
        public int size() {
            return size;
        }

        /**
         * 入栈
         * @param value 入栈元素
         */
        public void push(T value) {
            DoubleNode<T> node = new DoubleNode<>(value);
            if (head != null) {
                // 头插连两条边：新节点.next 指旧栈顶，旧栈顶.prev 回指新节点
                node.next = head;
                head.prev = node;
            }
            head = node;
            size++;
        }

        /**
         * 出栈：摘掉头节点，再断新栈顶的 prev
         * @return 栈顶元素；空栈返回 null
         */
        public T pop() {
            if (head == null) {
                return null;
            }
            T value = head.value;
            head = head.next;
            // 新栈顶.prev 断开，否则还反向指着已出栈的旧栈顶
            if (head != null) {
                head.prev = null;
            }
            size--;
            return value;
        }

        /**
         * 查看栈顶：只看不摘
         * @return 栈顶元素；空栈返回 null
         */
        public T peek() {
            if (head == null) {
                return null;
            }
            return head.value;
        }
    }

    /**
     * 对数器：两个自研栈 vs 两个官方栈，同一条随机操作流对拍
     * - MyStack 对照 ArrayDeque（当栈用），DoubleLinkedListStack 对照 java.util.Stack
     * 出栈步核对 pop 返回值；每步核对 peek 栈顶、size、isEmpty；每轮结束把剩余元素全部弹出比对顺序
     * <p>
     * 官方侧取值方法不一样，是因为空栈语义不同（Stack 抛异常、Deque 返回 null），具体见 stepStacks 行内注释；
     * 顺带一句：Stack 继承 Vector、方法带 synchronized 还泄露 List 操作，业务代码应用 Deque 取代它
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
     * 一轮对拍的上下文：两个自研栈各配一个官方栈——mySingle 对照 stdDeque，myDouble 对照 stdStack
     */
    private static class StackContext {
        MyStack<Integer> mySingle = new MyStack<>();
        DoubleLinkedListStack<Integer> myDouble = new DoubleLinkedListStack<>();
        Deque<Integer> stdDeque = new ArrayDeque<>();
        Stack<Integer> stdStack = new Stack<>();
    }

    /**
     * 跑一轮：随机 oneTestDataNum 步操作，每步核对 size/isEmpty，最后清空两个栈做收尾比对
     *
     * @return 本轮是否全部一致，不一致时已打印原因
     */
    private static boolean runOneRound(int round, int oneTestDataNum, int value) {
        StackContext ctx = new StackContext();
        for (int step = 0; step < oneTestDataNum; step++) {
            int num = (int) (Math.random() * value);
            if (!stepStacks(ctx, num, round, step)) {
                return false;
            }
            if (ctx.mySingle.size() != ctx.stdDeque.size()
                    || ctx.myDouble.size() != ctx.stdStack.size()
                    || ctx.mySingle.isEmpty() != ctx.stdDeque.isEmpty()
                    || ctx.myDouble.isEmpty() != ctx.stdStack.isEmpty()) {
                return fail("第 " + round + " 轮第 " + step + " 步 size/isEmpty 不一致");
            }
        }
        return drainAll(ctx, round);
    }

    /**
     * 两个栈各走一步：空栈只许入栈，否则 50% 入栈、50% 出栈；pop 与 peek 都按配对核对
     */
    private static boolean stepStacks(StackContext ctx, int num, int round, int step) {
        if (ctx.mySingle.isEmpty() || Math.random() < 0.5) {
            ctx.mySingle.push(num);
            ctx.myDouble.push(num);
            ctx.stdDeque.push(num);
            ctx.stdStack.push(num);
        } else {
            // ArrayDeque.pop 与 Stack.pop 空栈时都会抛异常，ArrayDeque 侧改用 pollFirst：非空时行为一致，空时返回 null
            Integer a = ctx.mySingle.pop();
            Integer b = ctx.myDouble.pop();
            Integer c = ctx.stdDeque.pollFirst();
            Integer d = ctx.stdStack.pop();
            // Integer 是引用类型，不能用 != 比较，大数超出缓存范围会误报
            if (!Objects.equals(a, b) || !Objects.equals(a, c) || !Objects.equals(b, d)) {
                return fail("第 " + round + " 轮第 " + step + " 步 pop 不一致：" + a + "," + b + "," + c + "," + d);
            }
        }
        // Stack.peek 空栈会抛 EmptyStackException，空栈时用 null 代表栈顶，对齐自研栈"返回 null"的语义
        Integer stdTop = ctx.stdStack.isEmpty() ? null : ctx.stdStack.peek();
        if (!Objects.equals(ctx.mySingle.peek(), ctx.stdDeque.peek())
                || !Objects.equals(ctx.myDouble.peek(), stdTop)) {
            return fail("第 " + round + " 轮第 " + step + " 步 peek 不一致");
        }
        return true;
    }

    /**
     * 收尾：剩余元素全部弹出，后进先出的顺序也必须和官方一致
     */
    private static boolean drainAll(StackContext ctx, int round) {
        while (!ctx.stdDeque.isEmpty()) {
            Integer a = ctx.mySingle.pop();
            Integer b = ctx.myDouble.pop();
            Integer c = ctx.stdDeque.pollFirst();
            Integer d = ctx.stdStack.pop();
            if (!Objects.equals(a, c) || !Objects.equals(b, d)) {
                return fail("第 " + round + " 轮收尾阶段出栈顺序不一致：" + a + "," + b + "," + c + "," + d);
            }
        }
        if (!ctx.mySingle.isEmpty() || !ctx.myDouble.isEmpty()) {
            return fail("第 " + round + " 轮收尾后自研栈未清空");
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
