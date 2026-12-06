package class03;

/**
 * @ClassName: Code06_UseArrayImplementQueue
 * @Package: class03
 * @Description: 用定长数组实现队列（先进先出），核心思路是"环形跑道"：
 * 1. 普通数组出队后，前面腾出的格子会一直空着，数组越用越"靠后"。解决办法是让指针走到
 *    末尾后绕回 0 号格，把线性数组当成环形跑道，腾出来的格子重新利用
 * 2. pushi 指向"下一个要写入的空格子"，polli 指向"下一个要取走的数"，
 *    入队、出队各推着自己那个指针走，走到末尾都靠 nextIndex 绕回 0
 * 3. 两个指针各绕各的圈，光看它们的位置既分不清空也分不清满（空和满时位置关系可能一模一样），
 *    所以另外用一个 size 记账：判空看 size == 0，判满看 size == capacity
 * 4. 入队：填 pushi 格 → pushi 走一格 → size++；出队：取 polli 格 → polli 走一格 → size--
 * 生活类比：回转寿司的环形传送带。pushi 是厨师放新盘子的位置，polli 是客人取盘子的位置，
 * 两个位置各自绕圈，只看两个位置撞不撞并不知道带上有几盘，必须靠 size 记账
 * 类比失效边界：真实传送带可以一直往上补盘子（相当于扩容），本实现长度固定，满了直接报错
 * 小例子（容量 3）：push 1、2、3 后 pushi 已绕回 0，polli 还在 0；
 * 此时 poll 取出 1，polli 走到 1；再 push 4 会写进 0 号格，
 * 从 polli=1 顺着绕一圈读，队列是 2、3、4——4 排在最后，说明腾出来的格子被正确复用了
 * @Author HGL
 * @Create: 2026/11/25 15:05
 */
public class Code06_UseArrayImplementQueue {
    public static class MyQueue {
        private final int[] arr; // 固定长度的"跑道"，建好后长度不再变
        private int pushi; // 入队指针：指向下一个要写入的空格子，走到末尾会绕回 0
        private int polli; // 出队指针：指向下一个要取走的数，同样会绕回 0
        private int size; // 当前元素个数，判空判满只信它，别去推两个指针的位置关系
        private final int capacity; // 跑道长度 = arr.length，判满时拿来和 size 比

        public MyQueue(int capacity) {
            // 两个指针都从 0 号格出发；size 为 0 表示还没有元素
            this.arr = new int[capacity];
            this.pushi = 0;
            this.polli = 0;
            this.size = 0;
            this.capacity = capacity;
        }

        /**
         * 判断队列是否满：只看 size == capacity，不靠两个指针的位置关系（理由见类头第 3 条）
         * @return 是否满
         */
        public boolean isFull() {
            return this.size == this.capacity;
        }
        /**
         * 判断队列是否为空：一个元素都没有
         * @return 是否为空
         */
        public boolean isEmpty() {
            return this.size == 0;
        }

        /**
         * 入队：把新值写进 pushi 指向的空格子，pushi 绕圈前进一格，size 加一
         * @param value 入队的值
         * @throws RuntimeException 队列已满（size == capacity）
         */
        public void push(int value) {
            if (isFull()) {
                // 满了还硬写会盖掉旧数据，所以直接报错，不静默丢元素
                throw new RuntimeException("Queue is full");
            }
            arr[pushi] = value; // 1. 填当前空位
            pushi = nextIndex(pushi); // 2. 入队指针绕圈前进
            size++; // 3. 记账
        }

        /**
         * 出队：取走 polli 指向的数，polli 绕圈前进一格，size 减一。
         * 出队后不清理那一格：int 只是挪了个下标，它已经"逻辑上不属于队列"，
         * 下次被 pushi 覆盖前即使读到也无害（换成对象数组时最好置 null 帮 GC 回收）
         * @return 出队的值
         * @throws RuntimeException 队列为空
         */
        public int poll() {
            if (isEmpty()) {
                // 空队列取不到东西：返回 0 会和真实数据混淆，所以报错
                throw new RuntimeException("Queue is empty");
            }
            int value = arr[polli]; // 1. 读当前队头
            polli = nextIndex(polli); // 2. 出队指针绕圈前进
            size--; // 3. 记账
            return value;
        }

        /**
         * 指针"绕圈"：没到末尾就加一，到了末尾就回到 0，pushi、polli 共用这一份规则
         * @param index 当前下标
         * @return 绕圈后的下一个下标
         */
        private int nextIndex(int index) {
            // 等价写法是取模 (index + 1) % capacity，但取模要做除法，
            // 条件判断更快，工程实现里多用这种写法
//            return (index + 1) % capacity;
            return index < capacity - 1 ? index + 1 : 0; // 循环队列
        }
    }
}
