package class03;

import java.util.Stack;

/**
 * @ClassName: Code08_TwoStacksImplementQueue
 * @Package: class03
 * @Description: 用两个栈拼出队列（先进先出）。分工只有两个栈：
 * stackPush 负责入队（新元素压它顶上），stackPop 负责出队（队头在它顶上）。
 * 栈本身是先进后出，把 stackPush 整体倒进 stackPop，顺序反转一次，负负得正就是先进先出
 * 生活类比：一摞盘子整体搬到另一摞，原本压在最底下的盘子跑到最上面，正好先被拿走
 * 两条铁律：1) stackPop 不空时绝不往里倒，否则新元素会压住老队头，顺序乱掉；
 *           2) 要倒就一次倒完，倒一半会把同一批元素拆成两段，前后顺序错
 * 复杂度：push 均摊 O(1)，最坏一次 O(n)（正好赶上把 n 个元素全倒过去）；
 * pop / peek 均摊 O(1)——每个元素一生最多被搬一次
 * @Author HGL
 * @Create: 2026/11/25 16:23
 */
public class Code08_TwoStacksImplementQueue {
    /**
     * 两个栈分工：stackPush 只进（入队），stackPop 只出（出队），整体倒一次方向刚好反过来
     */
    public static class TwoStacksQueue<T> {
        private final Stack<T> stackPush; // 入队口：新元素一律压这里
        private final Stack<T> stackPop; // 出队口：队头就在它的栈顶

        public TwoStacksQueue() {
            this.stackPush = new Stack<>();
            this.stackPop = new Stack<>();
        }

        /**
         * 入队：新元素压进 stackPush。
         * 顺手倒一次只是让数据尽早就位，不调也不影响正确性——pop / peek 里还会兜底
         * @param num 入队元素
         */
        public void push(T num) {
            this.stackPush.push(num);
            pushToPop();
        }

        /**
         * 倒数据：把 stackPush 全部倒进 stackPop，顺序反转一次（负负得正，先进变先出）。
         * 只在 stackPop 为空时才能倒：它非空说明里面还压着更早的队头，此时倒了会把老队头埋到下面去
         */
        private void pushToPop() {
            if (this.stackPop.isEmpty()) {
                // 必须一次倒完，中途停下会让同一批元素被拆成两段，前后顺序错乱
                while (!this.stackPush.isEmpty()) {
                    this.stackPop.push(this.stackPush.pop());
                }
            }
        }

        /**
         * 出队：弹掉 stackPop 栈顶，它就是队头。
         * 判空必须两个栈一起看：数据可能还全在 stackPush 里没倒过来
         * @return 出队元素
         * @throws RuntimeException 队列为空时
         */
        public T pop() {
            if (this.stackPop.isEmpty() && this.stackPush.isEmpty()) {
                throw new RuntimeException("Your queue is empty.");
            }
            pushToPop();
            return this.stackPop.pop();
        }

        /**
         * 看队头：和 pop 一样，只是只看不拿
         * @return 队头元素
         * @throws RuntimeException 队列为空时
         */
        public T peek() {
            if (this.stackPop.isEmpty() && this.stackPush.isEmpty()) {
                throw new RuntimeException("Your queue is empty.");
            }
            pushToPop();
            return this.stackPop.peek();
        }

        /**
         * 队列是否为空：两个栈都空才算空
         * @return 是否为空
         */
        public boolean isEmpty() {
            return this.stackPush.isEmpty() && this.stackPop.isEmpty();
        }
    }
}
