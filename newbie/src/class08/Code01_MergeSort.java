package class08;

import java.util.Arrays;

/**
 * @ClassName: Code01_MergeSort
 * @Package: class08
 * @Description: 归并排序：递归版（分治）与迭代版（步长倍增），时间均为 O(N log N)
 * @Author HGL
 * @Create: 2026/11/18 11:07
 */
public class Code01_MergeSort {

    /**
     * 归并排序（递归版）：分治——对半切到单元素，再两两合并回来
     * <pre>
     * 以 [5, 3, 8, 1, 2] 为例，先一直对半分：
     *
     *               [5, 3, 8, 1, 2]
     *            /                  \
     *        [5, 3]               [8, 1, 2]
     *        /    \               /      \
     *      [5]    [3]           [8]     [1, 2]
     *                                   /    \
     *                                 [1]    [2]
     *
     * 再自底向上合并（merge 保证每次合并后有序）：
     *   [5]+[3]          → [3, 5]
     *   [1]+[2]          → [1, 2]
     *   [8]+[1, 2]       → [1, 2, 8]
     *   [3, 5]+[1, 2, 8] → [1, 2, 3, 5, 8]
     * </pre>
     * <p>
     * 现实类比：两摞已经排好的扑克牌合成一摞。
     * 每次只比较两摞最上面那张，小的先放进新牌堆；
     * 一摞拿空了，另一摞剩下的直接整段扣上去（它们本来就有序，且都比已放入的大）。
     * 而“每摞怎么先排好”？把牌对半切开，各自重复同一件事，切到只剩一张——一张牌天然有序。
     * <p>
     * 思路（两步）：
     * 1. 分：process(arr, left, right) 把区间对半切成 arr[left..mid] 和 arr[mid+1..right]，
     *    切到 left == right（单元素）触底
     * 2. 合：左右两半各自有序后，merge 用双指针线性合并，回填原数组
     * <p>
     * 时间 O(N log N)：递归树高 log N 层，每层所有 merge 合计搬运 N 个元素
     * 空间 O(N)：merge 的 help 辅助数组；另有 O(log N) 递归调用栈
     * <p>
     * 常见误区：
     * - mid 写成 (left + right) / 2：left + right 可能溢出 int，必须写 left + (right - left) / 2
     * - 合并时比较只写严格小于（丢了等号）：相等时先拿右边，稳定性被破坏
     * - 试图原地合并：直接写回 arr 会覆盖还没来得及比较的元素，必须借助 help
     *
     * @param arr 待排序的数组
     */
    public static void mergeSortRecursive(int[] arr) {
        // null 或 0/1 个元素：没有排序的必要，也避开 process 里 right < left 的非法区间
        if (arr == null || arr.length < 2) {
            return;
        }
        process(arr, 0, arr.length - 1);
    }

    /**
     * 分治核心：让 arr[left..right] 范围整体有序
     * <p>
     * 顺序固定为“先分到底、再合并回来”，所以 merge 执行时左右两半一定已经有序——
     * 这是 merge 双指针能工作的前提；顺序写反（先 merge 后递归）合并的就不是两个有序段
     *
     * @param arr   待排序的数组
     * @param left  区间左边界（含）
     * @param right 区间右边界（含）
     */
    private static void process(int[] arr, int left, int right) {
        // 递归出口：区间只剩一个元素，天然有序
        if (left == right) {
            return;
        }
        // 防溢出写法：left + right 在极端下标下会溢出 int，
        // 写成 left + (right - left) / 2 才安全；>> 1 与 / 2 对非负数等价，且更快
        int mid = left + ((right - left) >> 1);
        // 先让左半有序、再让右半有序，最后把两段有序区间合并
        process(arr, left, mid);
        process(arr, mid + 1, right);
        merge(arr, left, mid, right);
    }

    /**
     * 合并两段相邻的有序区间：arr[left..mid] 与 arr[mid+1..right]
     * <pre>
     * arr = [3, 5, 8 | 2, 4, 9]   left=0  mid=2  right=5
     *        p1↑          p2↑
     *
     * 每步比较 p1、p2 指向的值，小的进 help：
     *   2（右）→ 3（左）→ 4（右）→ 5（左）→ 8（左）→ 9（右）
     * help = [2, 3, 4, 5, 8, 9]，再整体回填 arr[left..right]
     * </pre>
     * <p>
     * 为什么必须有 help：直接往 arr 里写会覆盖 p1/p2 还没比较到的元素；
     * 归并排序不是原地排序，O(N) 的 help 就是它的固定开销
     *
     * @param arr   待排序的数组
     * @param left  左段起点（含）
     * @param mid   左段终点（含），右段从 mid + 1 开始
     * @param right 右段终点（含）
     */
    private static void merge(int[] arr, int left, int mid, int right) {
        // help 只装当前这段区间，长度 = 左段 + 右段
        int[] help = new int[right - left + 1];
        int i = 0;          // help 的写入位置
        int p1 = left;      // 左段指针
        int p2 = mid + 1;   // 右段指针
        // 关键：比较符带等号（相等时优先拿左边）。左边的元素原本就在前面，
        // 先来后到的相对顺序不被打破——归并排序是稳定排序，靠的就是这个等号
        while (p1 <= mid && p2 <= right) {
            help[i++] = arr[p1] <= arr[p2] ? arr[p1++] : arr[p2++];
        }
        // 退出上个循环时，p1、p2 必然恰好一个越界（不可能同时越界：
        // 一方耗尽的瞬间另一方还有剩），剩下的那一段本来就有序且不小于已放入的值，直接整段扣上去
        while (p1 <= mid) {
            help[i++] = arr[p1++];
        }
        while (p2 <= right) {
            help[i++] = arr[p2++];
        }
        // 把 help 回填到原数组的同一区间：排序结果必须留在 arr 里，上一层 merge 还要接着用
        for (i = 0; i < help.length; i++) {
            arr[left + i] = help[i];
        }
    }

    /**
     * 归并排序（迭代版）：不递归，从“每组 1 个”开始，步长翻倍把相邻两组两两合并
     * <pre>
     * arr = [5, 3, 8, 1, 2]   N = 5
     *
     * step = 1：相邻单元素两两合并
     *   [5][3] → [3,5]    [8][1] → [1,8]    [2] 落单不动
     *   → [3, 5, 1, 8, 2]
     * step = 2：相邻两元素段合并
     *   [3,5][1,8] → [1,3,5,8]    [2] 落单不动
     *   → [1, 3, 5, 8, 2]
     * step = 4：最后两段合并
     *   [1,3,5,8][2] → [1,2,3,5,8]
     * </pre>
     * <p>
     * 和递归版的关系：递归版是“自顶向下切分、自底向上合并”，
     * 迭代版直接模拟“自底向上”那一半——把递归栈省掉，合并逻辑完全一样。
     * <pre>
     *            时间         额外空间                    稳定性   写法
     * 递归版     O(N log N)   O(N) help + O(log N) 递归栈  稳定     分治直白
     * 迭代版     O(N log N)   O(N) help + O(1) 调用栈       稳定     步长模拟
     * </pre>
     * <p>
     * 结构拆成两层，各管一件事：
     * 1. 本方法：只控制步长 step = 1 → 2 → 4 → …，每轮调一次 mergeOneRound
     * 2. mergeOneRound：在一轮内从左往右，把相邻两组配对合并（三种边界情形在那里展开）
     * 两层各自只有两个条件分支，认知复杂度从 16 降到 5，逻辑没变。
     * <p>
     * 时间 O(N log N)：step 从 1 翻倍到 N 共 log N 轮，每轮合计搬运 N 个元素
     * 空间 O(N)：help 辅助数组；没有递归栈（这就是迭代版相对递归版唯一的优势）
     * <p>
     * 常见误区：
     * - left 跳转写成 left = mid + 1：mid 是左段终点，会重复处理右段元素，
     *   必须写 left = right + 1（整对消耗，跳到下一对分组的起点）
     * - 只剩一组还去 merge：会拿 [left..N-1] 跟自己合并，结果不变但白做一次，
     *   应先判断 rest <= step 直接收工（情形 A）
     * - right 不夹到 N - 1：右段不足 step 个时会越界（情形 B）
     * - 删掉 step > N / 2 的 break：最后一次合并完成后 step 继续左移会溢出成负数，循环退不出去
     *
     * @param arr 待排序的数组
     */
    public static void mergeSortIterative(int[] arr) {
        if (arr == null || arr.length < 2) {
            return;
        }
        int N = arr.length;
        int step = 1; // 当前每组的大小：1 → 2 → 4 → 8 ……
        while (step < N) {
            mergeOneRound(arr, step);
            // 防御：step > N/2 时全数组已在这一轮合并完，再翻倍会让 <<= 1 溢出成负数
            if (step > N / 2) {
                break;
            }
            step <<= 1;  // 步长翻倍，等价于 step *= 2
        }
    }

    /**
     * 迭代版的一轮：把数组按 step 分组，相邻两组两两合并
     * <p>
     * 从左往右扫，每一对分组只可能落在三种情形（rest = N - left 为剩余元素数）：
     * <pre>
     * 情形 A  rest <= step               只剩一组，没有右段可配 → 直接收工
     * 情形 B  rest > step 且右段不够长   right 夹到 N - 1，合并后自然扫到末尾
     * 情形 C  rest > step 且两段都满     正常合并，left = right + 1 继续
     * </pre>
     * 终止性：B、C 都满足 left = right + 1，而 right >= mid = left + step - 1 >= left，
     * 所以 left 严格递增，循环必终止；A 直接 return。
     *
     * @param arr  待排序的数组
     * @param step 本轮每组的长度（左段、右段各最多 step 个）
     */
    private static void mergeOneRound(int[] arr, int step) {
        int N = arr.length;
        int left = 0;  // 本轮从数组最左边开始扫
        while (left < N) {
            int rest = N - left;
            // 情形 A：剩余不足或刚好一组 —— 没有右段可配，这组本身有序，本轮收工
            if (rest <= step) {
                return;
            }
            // 走到这里 rest > step，左段必定满 step 个，mid 不会越过 N - 1
            int mid = left + step - 1;
            // 情形 B / C：右段理论终点是 mid + step，超出 N - 1 说明右段不够长
            int right = mid + step;
            if (right > N - 1) {
                right = N - 1;   // 情形 B：右段不足 step 个，夹到数组末尾
            }
            merge(arr, left, mid, right);
            // 整对消耗，跳到下一对起点（不是 mid + 1）；
            // 若 right 已是 N - 1，left 变成 N，while 条件自然结束，不需要额外 break
            left = right + 1;
        }
    }

    public static void main(String[] args) {
        // 1. 小样例演示：两个版本用同一组输入，输出应当完全一致
        int[] arr1 = {9, 8, 7, 6, 5, 4, 3, 2, 1};
        mergeSortRecursive(arr1);
        System.out.println("递归版: " + Arrays.toString(arr1));
        int[] arr2 = {9, 8, 7, 6, 5, 4, 3, 2, 1};
        mergeSortIterative(arr2);
        System.out.println("迭代版: " + Arrays.toString(arr2));

        // 2. 对数器：随机案例跑 2000 轮，和 Arrays.sort 对拍
        int testTime = 2000;    // 测试轮数
        int maxLen = 100;       // 随机数组长度范围 [0, maxLen)
        int maxValue = 1000;    // 随机值范围 (-maxValue, maxValue)
        boolean succeed = true;
        int round = 0;
        while (round < testTime && succeed) {
            int[] origin = lenRandomValueRandom(maxLen, maxValue);
            int[] a = copyArray(origin);
            int[] b = copyArray(origin);
            int[] expected = copyArray(origin);
            mergeSortRecursive(a);
            mergeSortIterative(b);
            Arrays.sort(expected);   // 系统方法当“标准答案”
            if (!isEqual(a, expected) || !isEqual(b, expected)) {
                succeed = false;
                // 出问题立刻打印现场，方便定位
                System.out.println("出错了！原始数组: " + Arrays.toString(origin));
                System.out.println("递归版结果: " + Arrays.toString(a));
                System.out.println("迭代版结果: " + Arrays.toString(b));
                System.out.println("正确结果  : " + Arrays.toString(expected));
            }
            round++;
        }
        System.out.println(succeed
                ? "对数器通过：" + testTime + " 轮随机用例，两版本均与 Arrays.sort 完全一致"
                : "对数器失败，已打印上面的出错现场");

        // 3. 边界：null / 空数组 / 单元素
        mergeSortRecursive(null);
        mergeSortIterative(null);
        mergeSortRecursive(new int[]{});
        mergeSortIterative(new int[]{});
        mergeSortRecursive(new int[]{7});
        mergeSortIterative(new int[]{7});
        System.out.println("边界通过：null / 空数组 / 单元素无异常");
    }

    /**
     * 对数器 · 数据生成器：长度 [0, maxLen)，值域 (-maxValue, maxValue) 的随机数组
     * <p>
     * 两个随机数相减，自然带上负数；长度也随机，才能覆盖空数组、
     * 单元素、奇数长度（mergeOneRound 会落单）这些边界
     *
     * @param maxLen   数组长度上限（不包含）
     * @param maxValue 值域上限（不包含）
     * @return 随机数组
     */
    public static int[] lenRandomValueRandom(int maxLen, int maxValue) {
        int len = (int) (Math.random() * maxLen);
        int[] ans = new int[len];
        for (int i = 0; i < len; i++) {
            ans[i] = (int) (Math.random() * maxValue) - (int) (Math.random() * maxValue);
        }
        return ans;
    }

    /**
     * 对数器 · 拷贝：每个算法各拿一份，互相不干扰
     * （如果传同一个数组给两个算法，第一个排完后第二个就没得测了）
     *
     * @param arr 原数组
     * @return 逐位复制的新数组
     */
    public static int[] copyArray(int[] arr) {
        if (arr == null) {
            return null;
        }
        return Arrays.copyOf(arr, arr.length);
    }

    /**
     * 对数器 · 比对：逐位相等才算通过；null 只和 null 相等
     *
     * @param a 数组 a
     * @param b 数组 b
     * @return 完全相等返回 true
     */
    public static boolean isEqual(int[] a, int[] b) {
        if (a == null || b == null) {
            return a == b;
        }
        return Arrays.equals(a, b);
    }
}
