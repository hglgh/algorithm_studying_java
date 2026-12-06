package class03.recursion;

/**
 * @ClassName: Code10_GetMax
 * @Package: class03.recursion
 * @Description: 求数组最大值，用四种写法回答同一个问题：递归展开后到底在干什么、递归序如何一步步化成循环。
 * 1. 遍历版 getMax：立一个"当前最高纪录"，从头扫到尾，见高就换——时间 O(n)，空间 O(1)
 * 2. 递归版 process：分治——把区间从中间劈成两半，两半各自求最大，再取较大者逐层向上汇报。
 * 递归树 T(n) = 2T(n/2) + O(1)，按 Master 公式算出 O(n)，和遍历一样快
 * 3. 尾递归版 processTail：单链 + 累加器——递归序里后序位置只剩"原样往上递"，没有任何活可干
 * 4. 循环版 getMaxByTailLoop：尾递归的机械翻译——两个参数直接变两个循环变量
 * 生活类比：找全班最高的人。遍历版是班主任从第一排挨个看到最后一排；
 * 递归版是班长把全班分两半，两个组长各自再分……直到每组只剩一个人（天然是本组最高），
 * 再把左右组的冠军两两比高矮，一层层报上去，最后站出来的就是全班最高
 * 类比失效边界：现实中"分头去问"不花时间，程序里每次递归调用都有压栈开销——
 * 同样是 O(n)，递归版常数更大、还多花 O(log n) 的栈空间，它在这里赢的是表达力，不是性能
 * 真正的教学点：递归三问——base case 是谁？子问题怎么拆？结果怎么合？
 * @Author HGL
 * @Create: 2026/11/25 17:59
 */
public class Code10_GetMax {
    /**
     * 遍历求最大值：打擂台——max 是现任擂主，每个元素轮流上台挑战
     *
     * @param arr 非空且长度至少为 1（读 arr[0] 时就会校验，空数组 / null 直接抛异常）
     * @return 数组中的最大值
     */
    public static int getMax(int[] arr) {
        // 擂主先立第一个数：别初始化成 0——全是负数时 0 会"赢"，返回错误答案
        int max = arr[0];
        for (int i = 0; i < arr.length; i++) {
            // i = 0 时是自己跟自己比，必不成立、无害；从 1 开始也等价
            if (arr[i] > max) {
                max = arr[i]; // 见高就换擂主
            }
        }
        return max;
    }

    /**
     * 递归求最大值入口：把整个数组 [0, length - 1] 交给 process
     *
     * @param arr 非空且长度至少为 1
     * @return 数组中的最大值
     */
    public static int getMaxByRecursion(int[] arr) {
        return process(arr, 0, arr.length - 1);
    }

    /**
     * 求 arr[left..right] 上的最大值（左闭右闭）
     * 递归三问：
     * 1. base case：区间只剩一个数时，它自己就是本区间最大，直接返回
     * 2. 怎么拆：从中间一劈两半——左 [left, mid]、右 [mid + 1, right]，不重叠也不遗漏
     * 3. 怎么合：两半的最大值再比一次，胜者就是本区间的最大
     * 复杂度：T(n) = 2T(n/2) + O(1)，按 Master 公式（a = 2, b = 2, d = 0，log_2(2) = 1 > d）得 O(n)——
     * 递归只是换了种写法，并没有变快（展开推导见同目录 Master公式学习笔记.md）
     *
     * @param arr   目标数组
     * @param left  区间左边界（含）
     * @param right 区间右边界（含）
     * @return arr[left..right] 上的最大值
     */
    public static int process(int[] arr, int left, int right) {
        // base case：只剩一个数，没得挑，它自己就是本区间最大
        if (left == right) {
            return arr[left];
        }
        // 防溢出：left + right 可能超出 int 范围；>> 1 等价除 2，比 / 2 少一点开销
        int mid = left + ((right - left) >> 1);
        // 递归心法：把子调用当"黑盒"——信它已经算对了左半的最大值，不要急着往下展开想象
        int leftMax = process(arr, left, mid);
        int rightMax = process(arr, mid + 1, right);
        // 合并：左右两半的冠军再打一场
        return Math.max(leftMax, rightMax);
    }

    /**
     * 尾递归入口：累加器初值立成 Integer.MIN_VALUE——任何元素上台都能挑战成功
     *
     * @param arr 非空且长度至少为 1
     * @return 数组中的最大值
     */
    public static int getMaxByTailRecursion(int[] arr) {
        return processTail(arr, 0, Integer.MIN_VALUE);
    }

    /**
     * 尾递归版：单链 + 累加器——递归形状从"分治树"压成"一条链"
     * 用递归序看：进入时把下一层的参数算好交出去（前序位置唯一的活），
     * 返回时只剩"把孩子的答案原样往上递"——不加工返回值、不用本层状态、无副作用，
     * 后序位置没有活，这份帧无事可存
     * 代价警示：Java/JVM 默认不做尾调用优化，这里的栈深度是 O(n)，
     * 比上面分治版的 O(log n) 更深——尾递归在 Java 里赢的不是空间，而是"易机械翻译成循环"
     *
     * @param arr 非空且长度至少为 1
     * @param i   当前处理到的下标
     * @param max 累加器：arr[0..i-1] 上的最大值
     * @return arr[i..] 与累加器合并后的最大值
     */
    public static int processTail(int[] arr, int i, int max) {
        // base case：元素处理完了，累加器就是全场最大
        if (i == arr.length) {
            return max;
        }
        // 唯一的活在前序位置：算好 (i + 1, max') 交给下一层；返回时无事可做
        return processTail(arr, i + 1, Math.max(max, arr[i]));
    }

    /**
     * 尾递归的机械翻译：参数直接变循环变量，base case 变循环条件
     * 翻译后的循环就是打擂台——递归形状一旦压成单链，它就退回了最朴素的遍历
     *
     * @param arr 非空且长度至少为 1
     * @return 数组中的最大值
     */
    public static int getMaxByTailLoop(int[] arr) {
        int i = 0;                   // 原参数 i
        int max = Integer.MIN_VALUE; // 原参数 max：累加器
        while (i < arr.length) {       // 原 base case 的反面
            max = Math.max(max, arr[i]);
            i++;
        }
        return max;                  // 循环退出时，累加器就是答案
    }
}
