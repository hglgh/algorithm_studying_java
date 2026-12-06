package class03;

/**
 * @ClassName: Code05_UseArrayImplementStack
 * @Package: class03
 * @Description: 用定长数组实现栈（后进先出）。核心思路是"叠盘子"：
 * 1. 栈只有一个出入口（栈顶），元素永远紧挨着压在 0 号格往上，中间不会出现空洞。
 *    所以既不需要像 Code06 的循环队列那样绕圈复用，也不需要额外的 size 计数——index 本身就说明了有几层
 * 2. index 指向"下一个空位"，数值上正好等于当前元素个数：0 表示空栈，arr.length 表示满栈；
 *    栈顶元素的位置是 index - 1
 * 3. 入栈：写 index 格 → index 加一；出栈：index 减一 → 取 index 格（先减后取，取到的就是原栈顶）
 * 4. 判空看 index == 0，判满看 index == arr.length；因为不留"空一格"，容量能完整吃满
 * 生活类比：往弹夹里压子弹，最先压进去的最后一颗才打出来；或者叠盘子，只能从最上面放、也只能从最上面拿
 * 类比失效边界：真实弹夹能一直加压（相当于扩容），本实现长度固定，满了必须报错，不能默默丢掉新元素
 * 与同目录 Code06 队列对照：队列两头进出，出队会在数组前面留下空洞，必须绕圈 + size 记账；
 * 栈一头进出，天然连续无洞，一个 index 就够了
 * 方法一览（MyStack 里都已实现）：
 *   push(int)              入栈，满则抛 RuntimeException
 *   pop()                  弹出并返回栈顶，空则抛 RuntimeException
 *   peek()                 只看栈顶不弹出，空同样抛 RuntimeException
 *   isEmpty() / isFull()   只查询，不抛异常
 * @Author HGL
 * @Create: 2026/11/25 15:04
 */
public class Code05_UseArrayImplementStack {
    public static class MyStack {
        private int[] arr; // 固定长度的"容器"，建好后长度不再变
        private int index; // 栈顶指针：指向下一个空位，也就是当前元素个数；0 为空栈，arr.length 为满栈

        public MyStack(int size) {
            arr = new int[size];
            index = 0;
        }
        /**
         * 入栈：写 index 格，再让 index 前进一格
         *
         * @param value 入栈元素
         * @throws RuntimeException 栈已满（index == arr.length）
         */
        public void push(int value) {
            if (index == arr.length) {
                throw new RuntimeException("Stack is full");
            }

            // 下面两行 等价  arr[index++] = value;
            arr[index] = value;
            index++;
        }
        /**
         * 出栈：index 先退一格再取值，取到的就是原栈顶
         *
         * @return 弹出的栈顶元素
         * @throws RuntimeException 栈为空（index == 0）
         */
        public int pop() {
            if (index == 0) {
                throw new RuntimeException("Stack is empty");
            }
            // 下面两行 等价 return arr[-- index];
            index--;
            return arr[index];
        }
        /**
         * 看栈顶：只看不弹，index 不动
         *
         * @return 栈顶元素（位于 index - 1）
         * @throws RuntimeException 栈为空（index == 0）
         */
        public int peek() {
            if (index == 0) {
                throw new RuntimeException("Stack is empty");
            }
            return arr[index - 1];
        }
        /**
         * 判空
         *
         * @return index 是否为 0
         */
        public boolean isEmpty() {
            return index == 0;
        }
        /**
         * 判满
         *
         * @return index 是否等于 arr.length
         */
        public boolean isFull() {
            return index == arr.length;
        }
    }
}
