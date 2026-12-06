package class05;

/**
 * @ClassName: Code01_CountOfRangeSum
 * @Package: class05
 * @Description: <link><a href="https://leetcode.cn/problems/count-of-range-sum">327. 区间和的个数</a></link>
 * @Author HGL
 * @Create: 2026/11/29 19:31
 */
public class Code01_CountOfRangeSum {

    /**
     * 327. 区间和的个数：统计有多少个连续子数组 [i, j]，其和落在 [lower, upper] 内
     * <p>
     * 口诀：区间和化成前缀差；分治归并，右组固定、左组夹窗口。
     * <p>
     * 现实类比：把前缀和想成"每一级台阶上的海拔标记"。
     * 区间 [i, j] 的和 = 两个人的海拔差，于是"数区间"变成"数点对"：
     * 有多少对（前，后），后面的海拔减前面的海拔落在 [lower, upper]。
     * 分治把数组切成左右两半后，右组出一个人当"区间右端"，
     * 左组用两扇门夹出"海拔差刚好合格"的那一段人，门里的每个人对应一个合格区间。
     * 类比的失效边界：两扇门只进不退，依赖"左组有序 + 右组值递增使边界单调变大"这个数学前提。
     * <p>
     * 实现思路，两步：
     *   1. 分（process）：把前缀和数组切成左右两半，先递归数"区间完全落在左半 / 完全落在右半"的答案；
     *      递归返回时，左右两半已各自升序（merge 的后半段负责把子段排好）
     *   2. 合（merge）：利用"两半各自有序"，双指针滑窗数"横跨左右两半"的答案，再把两半归并成一个有序段
     * <p>
     * 双视角等价：跨组统计既可以"固定右组"枚举（按区间右端分组），也可以"固定左组"枚举（按区间左端分组）。
     * 两者统计的是同一批点对，只有移项方向镜像：固定右端时边界用减法，固定左端时边界用加法；
     * 成立的前提是"两半各自有序 + 边界随扫描值单调"，差值型条件天然满足，乘积型条件则不满足。
     * <p>
     * 为什么叶子节点要单独判断 sums[left]：
     *   这里的前缀和定义是 sums[j] = nums[0] + ... + nums[j]，没有额外的 0 哨兵，
     *   所以 sums[left] 自己恰好就是区间 [0, left] 的和；
     *   递归树的每个下标恰好是一个叶子，且叶子统计发生在任何归并重排它之前，
     *   于是"以 nums[0] 开头的区间"全部由叶子各统计一次，
     *   其余区间 [l + 1, r] 由 merge 用 sums[r] - sums[l] 统计一次，不漏不重。
     *   （标准写法是加 0 哨兵让所有区间统一成两个前缀和之差，这里用叶子补丁，效果等价）
     * <p>
     * 时间 O(N log N)：每层归并对所有段合计扫 O(N)，共 log N 层
     * 空间 O(N)：递归栈 O(log N)，加上 merge 的 help 数组
     */
    public int countRangeSum(int[] nums, int lower, int upper) {
        // 默认视角：固定右组（与 LeetCode 提交入口保持一致，等价于 fixedLeftGroup = false）
        return countRangeSum(nums, lower, upper, false);
    }

    /**
     * 可切换视角的重载入口：fixedLeftGroup = true 时跨组统计用"固定左组"，false 时用"固定右组"
     * <p>
     * 两个视角统计的是同一批跨组点对，只是按不同维度分组枚举，结果必然相同：
     *   固定右组：拿右组元素当"区间右端"，在左组里找左端，边界用减法 sums[i] - upper / - lower
     *   固定左组：拿左组元素当"区间左端"，在右组里找右端，边界用加法 sums[i] + lower / + upper
     * 保留两种写法是为了对照理解"移项方向随固定对象镜像"，两个 merge 方法只影响统计，不影响归并保序
     */
    public int countRangeSum(int[] nums, int lower, int upper, boolean fixedLeftGroup) {
        if (nums == null || nums.length == 0) {
            return 0;
        }
        // 前缀和：sums[j] = nums[0] + ... + nums[j]
        // 必须用 long：n 最多 1e5、元素最多 1e5 量级，总和最高到 10^10，int 会溢出回绕；
        // 一旦溢出，值正负翻转、大小关系错乱，后面"窗口只进不退"的单调性前提直接失效
        long[] sums = new long[nums.length];
        sums[0] = nums[0];
        for (int i = 1; i < nums.length; i++) {
            sums[i] = sums[i - 1] + nums[i];
        }

        // 整个数组交给分治：process 在递归中同时完成"统计"和"排序"两件事
        return process(sums, 0, sums.length - 1, lower, upper, fixedLeftGroup);
    }

    /**
     * 分治：统计 sums[left..right] 内所有合格区间的总数，返回时该段升序
     * <p>
     * 答案来自三个互不重叠的部分：左半内部的区间 + 右半内部的区间 + 横跨左右两半的区间
     */
    private int process(long[] sums, int left, int right, int lower, int upper, boolean fixedLeftGroup) {
        // 叶子：只有一个前缀和。它自己就是区间 [0, left] 的和，直接看落不落在 [lower, upper]
        // 此刻 sums[left] 还没被任何归并重排过（归并发生在叶子返回之后），所以它仍代表 [0, left]
        if (left == right) {
            return sums[left] >= lower && sums[left] <= upper ? 1 : 0;
        }
        int mid = left + ((right - left) >> 1);
        // 先递归：等左右两半各自统计完并排好序，才能用双指针在有序那一半上夹窗口
        int leftCount = process(sums, left, mid, lower, upper, fixedLeftGroup);
        int rightCount = process(sums, mid + 1, right, lower, upper, fixedLeftGroup);
        // 跨组统计必须在归并之前：归并一执行，左右两半的分界就没了，l < r 的分组关系不再可辨
        // 视角只影响"按谁的维度分组枚举点对"，不改变要统计的集合，所以两种视角的结果必然一致
        int mergeCount = fixedLeftGroup
                ? mergeByFixedLeftGroup(sums, left, mid, right, lower, upper)
                : mergeByFixedRightGroup(sums, left, mid, right, lower, upper);
        return leftCount + rightCount + mergeCount;
    }

    /**
     * 统计横跨左右两半的合格点对（固定右组视角），并把 [left..right] 归并成升序
     * <p>
     * 与 mergeByFixedLeftGroup 互为镜像：本方法固定右端、解左端，边界用减法；另一个固定左端、解右端，边界用加法
     * <p>
     * 调用时保证：左段 [left, mid] 和右段 [mid + 1, right] 各自已升序（递归返回值保证了这一点），
     * 所以左段上的"合法区域"是一段连续区间，才能用双指针夹出来
     */
    private int mergeByFixedRightGroup(long[] sums, int left, int mid, int right, int lower, int upper) {
        // windowLeft 和 windowRight 是窗口的左右边界，初始窗口为空，左闭右开的  [windowLeft, windowRight)
        // 两个指针在整个 for 里只进不退：右组 i 递增 -> 上下界一起变大 -> 左组有序 -> 曾经的"太小"永远太小
        int windowLeft = left;
        int windowRight = left;
        int mergeCount = 0;
        // 固定右组：以 sums[i] 当"区间右端"，去左组里找能配对的"左端"
        // 固定右组而不是左组，是因为左组下标都小于右组，l < r 天然成立，区间 [l + 1, r] 才合法
        for (int i = mid + 1; i <= right; i++) {
            // 要统计的是 lower <= sums[i] - sums[l] <= upper，移项得到 sums[l] 的合法区间：
            //   sums[i] - upper <= sums[l] <= sums[i] - lower
            // 也就是 [currentMinBoundary, currentMaxBoundary]
            long currentMinBoundary = sums[i] - upper;
            long currentMaxBoundary = sums[i] - lower;
            // 左边界右移：赶走所有"低于下界"的，停在第一个 >= 下界的元素上
            // 这里必须是 <（不能写成 >=）：写反会把合格元素也一起赶走，窗口左端混进不合格的，
            // 左指针甚至可能冲过 windowRight、冲过 mid，mergeCount 出现负数
            while (windowLeft <= mid && sums[windowLeft] < currentMinBoundary) {
                windowLeft++;
            }
            // 右边界右移：放行所有"不超过上界"的，停在第一个 > 上界的元素上；上界是闭区间，所以用 <=
            // windowRight 最多停在 mid + 1，此时窗口一直延伸到左段末尾，说明左段全部合格
            while (windowRight <= mid && sums[windowRight] <= currentMaxBoundary) {
                windowRight++;
            }
            // [windowLeft, windowRight) 里的每个 sums[l] 都合格，窗口长度就是本轮贡献
            // windowRight >= windowLeft 恒成立：第一个 >= 下界的位置，不会晚于第一个 > 上界的位置
            mergeCount += windowRight - windowLeft;
        }

        // 归并排序的 merge 部分：同一套"比较 + 搬运"逻辑，顺手把两段变成有序
        // help 也必须是 long[]：否则从 sums 拷进 int 时会把刚修好的 64 位值再次截断
        long[] help = new long[right - left + 1];
        int leftGroupIndex = left;
        int rightGroupIndex = mid + 1;
        int helpIndex = 0;
        while (leftGroupIndex <= mid && rightGroupIndex <= right) {
            // 相等时优先取左边，保证归并排序的稳定性；对本题统计结果没有影响，但与归并排序的写法保持一致
            help[helpIndex++] = sums[leftGroupIndex] <= sums[rightGroupIndex] ? sums[leftGroupIndex++] : sums[rightGroupIndex++];
        }
        while (leftGroupIndex <= mid) {
            help[helpIndex++] = sums[leftGroupIndex++];
        }
        while (rightGroupIndex <= right) {
            help[helpIndex++] = sums[rightGroupIndex++];
        }
        for (int i = 0; i < help.length; i++) {
            sums[left + i] = help[i];
        }
        // 整段搬回 sums：上一层和更上层都假设这两段已经有序，才能继续夹窗口
        return mergeCount;
    }


    /**
     * 统计横跨左右两半的合格点对（固定左组视角），并把 [left..right] 归并成升序
     * <p>
     * 与 mergeByFixedRightGroup 互为镜像写法：
     *   固定右组：拿右组元素当"区间右端"，窗口在左组，边界 = 固定值 - upper / - lower（减法）
     *   固定左组：拿左组元素当"区间左端"，窗口在右组，边界 = 固定值 + lower / + upper（加法）
     * <p>
     * 为什么固定左组时边界是加法——回到小学方程"被减数 - 减数 = 差"：
     *   区间和式子是 lower <= sums[j] - sums[i] <= upper，sums[j] 是被减数，sums[i] 是减数：
     *   a) 固定右组，固定的是被减数 sums[j]，要解的是减数 sums[i]：
     *      lower <= j - i <= upper  =>  j - upper <= i <= j - lower，解减数用减
     *   b) 固定左组，固定的是减数 sums[i]，要解的是被减数 sums[j]：
     *      lower <= j - i <= upper  =>  i + lower <= j <= i + upper，解被减数用加
     *   一句话：固定右端解左端 -> 减；固定左端解右端 -> 加
     * <p>
     * 调用时保证：左段 [left, mid] 和右段 [mid + 1, right] 各自已升序（递归返回值保证了这一点），
     * 所以右段上的"合法区域"是一段连续区间，才能用双指针夹出来
     */
    private int mergeByFixedLeftGroup(long[] sums, int left, int mid, int right,
                                      int lower, int upper) {

        // 统计阶段：固定左组，扫描右组
        // 窗口是右组里的一段，左闭右开 [windowLeft, windowRight)，初始为空窗口
        // 两个指针在整个 for 里只进不退：左组 i 递增 -> 上下界一起变大 -> 右组有序 -> 曾经的"太小"永远太小
        int windowLeft = mid + 1;
        int windowRight = mid + 1;

        int mergeCount = 0;

        // 固定左组元素：以 sums[i] 当"区间左端"，去右组里找能配对的"右端"
        // 左组下标都小于右组，j > i 天然成立，所以窗口只在右组 [mid + 1, right] 里滑
        for (int i = left; i <= mid; i++) {

            // 右组元素需要满足：
            // lower <= sums[j] - sums[i] <= upper
            // 固定减数 sums[i]，把被减数 sums[j] 解出来（两边同时加 sums[i]）：
            // sums[i] + lower <= sums[j] <= sums[i] + upper
            // 对照固定右组版：那边固定被减数、解减数，所以是"减"；这边固定减数、解被减数，所以是"加"

            long currentMinBoundary = sums[i] + lower;
            long currentMaxBoundary = sums[i] + upper;

            // 排除右组中小于下界的元素：停在第一个 >= 下界的元素上
            // 这里必须是 <（不能写成 >=）：写反会把合格元素也一起赶走，窗口左端混进不合格的，
            // 左指针甚至可能冲过 windowRight、冲过 right，mergeCount 出现负数
            while (windowLeft <= right
                    && sums[windowLeft] < currentMinBoundary) {
                windowLeft++;
            }

            // 找到第一个大于上界的位置：放行所有"不超过上界"的，上界是闭区间，所以用 <=
            // windowRight 最多停在 right + 1，此时窗口一直延伸到右段末尾，说明右段全部合格
            while (windowRight <= right
                    && sums[windowRight] <= currentMaxBoundary) {
                windowRight++;
            }

            // 当前左组元素对应的合法右组元素数量：[windowLeft, windowRight) 的长度
            // windowRight >= windowLeft 恒成立：第一个 >= 下界的位置，不会晚于第一个 > 上界的位置
            mergeCount += windowRight - windowLeft;
        }

        // 归并阶段：普通归并，恢复整个区间的升序
        // 与固定右组版的归并段逐行相同——视角只影响"统计"如何枚举点对，归并负责保序，与视角无关
        long[] help = new long[right - left + 1];

        int p1 = left;
        int p2 = mid + 1;
        int i = 0;

        while (p1 <= mid && p2 <= right) {
            // 相等时优先取左边，保证稳定性（对本题计数无影响）
            help[i++] = sums[p1] <= sums[p2]
                    ? sums[p1++]
                    : sums[p2++];
        }

        while (p1 <= mid) {
            help[i++] = sums[p1++];
        }

        while (p2 <= right) {
            help[i++] = sums[p2++];
        }

        for (i = 0; i < help.length; i++) {
            sums[left + i] = help[i];
        }

        return mergeCount;
    }

}
