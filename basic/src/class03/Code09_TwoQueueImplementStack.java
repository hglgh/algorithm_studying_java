package class03;

import java.util.LinkedList;
import java.util.Queue;

/**
 * @ClassName: Code09_TwoQueueImplementStack
 * @Package: class03
 * @Description: 用两个队列拼出栈（后进先出）。两个队列轮着当主队列：
 * 1. queue 是当前主队列，push 直接排到队尾——队尾就是栈顶
 * 2. 要弹栈顶：把前 n-1 个元素搬到 help，剩下的最后一个就是栈顶，直接弹掉
 * 3. 弹完不搬回去，把 queue 和 help 的引用一交换——旧的 help 就地升级为主队列，
 *    这一交换省掉了第二遍 O(n) 搬运
 * 生活类比：一队人排队，栈却要求最后来的先走。做法：前面的人先去旁边候车区，最后一人先上车；
 * 然后不用让候车区的人重新排回来，直接把"主队伍"的牌子挂到候车区那队上
 * 复杂度：push O(1)；pop / peek O(n)——每次都要搬 n-1 个元素
 * 边界提醒：poll / peek 会先判空，空栈直接抛异常；不会返回 null，
 * 也不会出现"空 peek 把 null 塞回队列"这种状态污染
 * @Author HGL
 * @Create: 2026/11/25 16:34
 */
public class Code09_TwoQueueImplementStack {
    /**
     * 两个队列轮着当主队列：queue 是当前主队列，help 只在搬运时临时存东西。
     * 不变量：help 在非搬运时刻恒为空——搬完立刻交换身份，旧的 queue 变成新的 help（本来就空）
     */
    public static class TwoQueueStack<T> {
        private Queue<T> queue; // 主队列：push 排到它队尾，所以队尾就是栈顶
        private Queue<T> help; // 搬运区：只暂存前 n-1 个元素，搬完就交换身份

        public TwoQueueStack() {
            queue = new LinkedList<>();
            help = new LinkedList<>();
        }

        /**
         * 入栈：直接排到主队列队尾。队尾就是栈顶，所以 push 永远 O(1)
         * @param value 入栈元素
         */
        public void push(T value) {
            queue.offer(value);
        }
        /**
         * 出栈：把前 n-1 个搬到 help，留在主队列的最后一个就是栈顶，弹掉它。
         * 最后交换两个队列的引用：help 里那 n-1 个直接升级为主队列，不用再搬回来
         * @return 弹出的元素
         * @throws RuntimeException 栈为空时
         */
        public T poll() {
            if (isEmpty()) {
                throw new RuntimeException("Your stack is empty.");
            }
            while (queue.size() > 1) {
                help.offer(queue.poll()); // 前 n-1 个先挪走，只留队尾（栈顶）
            }
            T result = queue.poll(); // 最后一个就是栈顶
            Queue<T> temp = queue; // 交换引用而不是搬元素，省掉第二遍 O(n)
            queue = help;
            help = temp;
            return result;
        }
        /**
         * 取栈顶：搬运方式同 poll，只是拆下来的栈顶要再放回 help，保证元素一个不丢
         * @return 栈顶元素
         * @throws RuntimeException 栈为空时
         */
        public T peek() {
            if (isEmpty()) {
                throw new RuntimeException("Your stack is empty.");
            }
            while (queue.size() > 1) {
                help.offer(queue.poll()); // 前 n-1 个先挪到 help
            }
            T result = queue.poll(); // 拆出栈顶
            help.offer(result); // 再放回去，peek 不改内容
            Queue<T> temp = queue;
            queue = help;
            help = temp;
            return result;
        }
        /**
         * 栈是否为空：只看主队列就行，help 恒为空
         * @return 是否为空
         */
        public boolean isEmpty() {
            return queue.isEmpty();
        }
        /**
         * 栈大小：就是主队列里的元素个数
         * @return 元素个数
         */
        public int size() {
            return queue.size();
        }
    }
}
