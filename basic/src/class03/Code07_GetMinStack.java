package class03;

import java.util.Stack;

/**
 * @ClassName: Code07_GetMinStack
 * @Package: class03
 * @Description: 用两个栈实现 O(1) 取最小值的栈，文件里放两个版本做对比：
 * 版本一 MyGetMinStack：每来一个元素 min 栈都压一层，两栈永远等长，pop 同步弹，不用比较；
 * 版本二 MyGetMinStack2：只有更小（或持平）才压 min 栈，min 栈更矮、更省空间，但 pop 要多一次比较
 * 注意：每个版本的 push 和 pop 必须成套使用，混搭会让 min 栈残留旧记录或误弹
 * 生活类比：货架旁贴"到这件为止的最低进价签"，撤走商品就连签一起撕
 * @Author HGL
 * @Create: 2026/11/25 15:59
 */
public class Code07_GetMinStack {
    /**
     * 版本一：同步压、同步弹，两个栈永远一样高。
     * min 栈每层记"到这一层为止的最小值"：更小就压新元素，否则把旧最小值再抄一份。
     * 代价是 min 栈也占一份空间；换来 pop 无脑同步弹，不用比较
     */
    public static class MyGetMinStack {
        private final Stack<Integer> stackData;
        private final Stack<Integer> stackMin;

        public MyGetMinStack() {
            this.stackData = new Stack<>();
            this.stackMin = new Stack<>();
        }
        /**
         * 压入：先压 min 栈一层"到这一层为止的最小值"，再把元素压进 data 栈
         * @param newNum 入栈元素
         */
        public void push(int newNum) {
            if (this.stackMin.isEmpty()) {
                // 空栈：第一个元素就是最小值
                this.stackMin.push(newNum);
            } else if (newNum < this.getMin()) {
                // 更小：它成为这一层的最小值
                this.stackMin.push(newNum);
            } else {
                // 没有更小：把旧最小值再抄一份，占住这一层
                this.stackMin.push(this.getMin());
            }
            this.stackData.push(newNum);
        }

        /**
         * 弹出：两栈等长，一起弹，弹完自动露出上一层的最小值
         * @return 弹出的元素
         * @throws RuntimeException 栈为空时
         */
        public int pop() {
            if (this.stackData.isEmpty()) {
                throw new RuntimeException("Your stack is empty.");
            }
            this.stackMin.pop();
            return this.stackData.pop();
        }

        /**
         * 取最小值：min 栈顶就是当前全体元素的最小值，O(1)
         * @return 当前栈内最小值
         * @throws RuntimeException 栈为空时
         */
        public int getMin() {
            if (this.stackMin.isEmpty()) {
                throw new RuntimeException("Your stack is empty.");
            }
            return this.stackMin.peek();
        }
    }

    /**
     * 版本二：只在"更小或持平"时才压 min 栈，min 栈通常比 data 栈矮，省空间。
     * 代价：pop 要先比较"弹出来的值 == min 栈顶"，相等才弹 min，否则会误弹后面的最小值。
     * push 必须用 <=（持平也压）：否则重复的最小值只记一份，弹掉一个后 getMin 就错
     */
    public static class MyGetMinStack2 {
        private final Stack<Integer> stackData;
        private final Stack<Integer> stackMin;

        public MyGetMinStack2() {
            this.stackData = new Stack<>();
            this.stackMin = new Stack<>();
        }

        /**
         * 压入：只有刷新最小值（或持平）才记进 min 栈，min 栈可能比 data 栈矮
         * @param newNum 入栈元素
         */
        public void push(int newNum) {
            if (this.stackMin.isEmpty() || newNum <= this.getMin()) {
                this.stackMin.push(newNum);
            }
            this.stackData.push(newNum);
        }

        /**
         * 弹出：弹掉的正好是最小值那一层，min 栈才跟着弹
         * @return 弹出的元素
         * @throws RuntimeException 栈为空时
         */
        public int pop() {
            if (this.stackData.isEmpty()) {
                throw new RuntimeException("Your stack is empty.");
            }
            int value = this.stackData.pop();
            if (value == this.getMin()) {
                this.stackMin.pop();
            }
            return value;
        }

        /**
         * 取最小值：min 栈顶就是当前最小值，O(1)
         * @return 当前栈内最小值
         * @throws RuntimeException 栈为空时
         */
        public int getMin() {
            if (this.stackMin.isEmpty()) {
                throw new RuntimeException("Your stack is empty.");
            }
            return this.stackMin.peek();
        }
    }
}
