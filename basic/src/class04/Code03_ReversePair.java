package class04;

import java.util.Arrays;

/**
 * @ClassName: Code03_ReversePair
 * @Package: class04
 * @Description: 逆序对问题：
 * 在一个数组中，每一个数左边比当前数大的数，叫作逆序对。
 * 求一个数组的逆序对数量。
 * 例如：[1,3,5,2,4,6]，满足 i < j 且 arr[i] > arr[j] 的配对有：
 * (3,2)、(5,2)、(5,4)，共 3 个逆序对
 * <p>
 * 口诀：逆序对反着数——每个数看左边有几个比自己大的，自己就被计几次。
 * <p>
 * 分治账单：逆序对 = 左半内部 + 右半内部 + 跨左右。
 * 任意一对 (i < j) 必落在且只落在其中一份账单里，三份加起来不重不漏。
 * <p>
 * 两种等价数法：reversePairs 主视角（从左往右扫，结算右元素）；
 * reversePairs2 对偶视角（从队尾往左扫，结算左元素），结果恒等，由 main 的三方对数器保证。
 * @Author HGL
 * @Create: 2026/11/26 16:56
 */
public class Code03_ReversePair {
    /**
     * 入口：长度不足 2 时凑不成 (i < j) 的配对，逆序对直接为 0；
     * 否则交给分治的 mergeSort 把三份账单算出来相加
     */
    public static int reversePairs(int[] arr) {
        // 防御：null 或 0/1 个元素，没有配对可数，直接返回 0
        if (arr == null || arr.length < 2) {
            return 0;
        }
        return mergeSort(arr, 0, arr.length - 1);
    }

    /**
     * 分治核心：返回 arr[left..right] 内部所有配对构成的逆序对个数
     * <p>
     * 顺序固定为"先分到底、再合并回来"：merge 执行时左右两半一定各自升序，
     * 而"升序"正是 merge 能一次数清"左边还有几个比我大"的前提；
     * 顺序写反（先 merge 后递归），合并的就不是两个有序段，结算公式全部失效
     */
    private static int mergeSort(int[] arr, int left, int right) {
        // 递归出口：区间只剩一个数，凑不成配对，逆序对必为 0
        if (left == right) {
            return 0;
        }
        // 防溢出写法：left + right 在极端下标下会溢出 int；>> 1 与 / 2 对非负数等价，且更快
        int mid = left + ((right - left) >> 1);
        // 账单 1：左半内部的逆序对（递归去算）
        int leftPairs = mergeSort(arr, left, mid);
        // 账单 2：右半内部的逆序对（递归去算）
        int rightPairs = mergeSort(arr, mid + 1, right);
        // 账单 3：跨左右的逆序对——一个在左、一个在右的配对，在本次合并里顺手数完
        int mergePairs = merge(arr, left, mid, right);
        // 任意一对 (i < j) 只可能同左、同右、跨左右，三份账单不重不漏
        return leftPairs + rightPairs + mergePairs;
    }

    /**
     * 合并两段相邻的升序区间 arr[left..mid] 与 arr[mid+1..right]，
     * 顺手把"跨组逆序对"一次数完并返回
     * <pre>
     * arr = [1, 3, 5 | 2, 4, 6]   left=0  mid=2  right=5
     *        p1↑        p2↑
     *
     * 每步只看两个队头（谁矮谁先走）：
     *   1 < 2 → 左队头都不比 2 高，2 的贡献 0 → 1 进 help
     *   3 > 2 → 左组剩下 2 人（3,5）全都比 2 高 → 入账 (mid-p1+1)=2，2 进 help
     *   3 < 4 → 4 的贡献 0 → 3 进 help
     *   5 > 4 → 左组剩下 1 人（5）比 4 高 → 入账 1，4 进 help
     *   5 < 6 → 6 的贡献 0，5 进 help
     *   左组走空，6 收尾
     * 本次跨组逆序对 = 2 + 1 = 3
     * </pre>
     * <p>
     * 现实类比：左组、右组各是一支按身高从矮到高排好的队伍。右组每人出列问一句
     * "左组还有几个比我高？"——左组有序，队头是最矮的一个：
     * 队头不比我高就先放他过桥、接着看下一个；一旦队头比我高，
     * 他后面的人只会更高，直接数人头，一次结清，不用挨个问。
     * <p>
     * 类比失效边界："一样高"不算比我高——相等时必须先放左边的人过桥，
     * 把我留在原地，等我遇到左组后面真正比我高的人再结算（见拷贝行的 &lt;=）。
     * 这是和小和问题相反的一个细节：小和相等时先走右边，逆序对相等时先走左边。
     * 记忆口径：谁被结算，谁留在场上等后面的人——小和结算左元素，逆序对结算右元素。
     * <p>
     * 时间 O(区间长度)：两个指针各自单向前进；空间 O(区间长度)：help 中转数组
     *
     * @param arr   待合并的数组，合并后 arr[left..right] 整体升序
     * @param left  左组起点（含）
     * @param mid   左组终点（含），右组从 mid + 1 开始
     * @param right 右组终点（含）
     * @return 本次合并产生的跨组逆序对个数
     */
    private static int merge(int[] arr, int left, int mid, int right) {
        // 中转数组：只装当前这段区间，长度 = 左组人数 + 右组人数
        int[] help = new int[right - left + 1];
        int i = 0;          // help 的写入位置
        int p1 = left;      // 左组指针：从左组队头往队尾扫（左组已升序）
        int p2 = mid + 1;   // 右组指针：从右组队头往队尾扫（右组已升序）
        int res = 0;        // 本次合并的跨组逆序对：右组每人 × 左组里严格比他高的人数
        while (p1 <= mid && p2 <= right) {
            // 结算行：左组队头严格大于右组队头时，左组剩余从 p1 到 mid 全都 >= arr[p1] > arr[p2]
            // （左组升序，队头是剩余里最矮的），即剩下 (mid - p1 + 1) 人都比 arr[p2] 高，
            // 每人给 arr[p2] 贡献一个逆序对，一次入账——批量结算，这是 O(N log N) 的来源。
            // 必须严格 >：一样高不构成逆序对；写成 >= 会把相等的也算进来，多算。
            res += arr[p1] > arr[p2] ? (mid - p1 + 1) : 0;
            // 谁矮谁先进 help（保持升序）；相等时必须先放左组！
            // 右边这人留在原地，才能继续等左组后面真正比他高的人来配对；
            // 若照抄小和题的写法（相等先放右组），他会提前过桥，后面的逆序对全部漏算。
            help[i++] = arr[p1] <= arr[p2] ? arr[p1++] : arr[p2++];
        }
        // 收尾：一方走空后，另一方剩下的直接整段扣进 help（该组本来就有序）。
        // 这里绝不累加 res：剩下的都是没配到对的单方，凑不成跨组逆序对
        while (p1 <= mid) {
            help[i++] = arr[p1++];
        }
        while (p2 <= right) {
            help[i++] = arr[p2++];
        }
        // 回填原区间：合并结果必须留在 arr 里——"我这段已经升序"是上一层 merge 批量结算的前提
        for (i = 0; i < help.length; i++) {
            arr[left + i] = help[i];
        }
        return res;
    }

    /**
     * 尾扫版（对偶视角）：返回 arr[left..right] 内部的逆序对总数，
     * 合并时从两段队尾（各自最大值端）往左扫
     * <p>
     * 与 reversePairs 数的是同一批配对，只是记账方向相反：
     * - 主视角（reversePairs）：每个数看左边还剩几个比我大 → 结算右元素，相等走左；
     * - 对偶视角（本方法）：每个数看右边还剩几个比我小 → 结算左元素，相等走右。
     * 两版都严格满足"谁被结算，谁留场"，结果必然相同。
     * <p>
     * 顺序同样固定"先分到底、再合并回来"：merge2 执行时两半各自升序，
     * 队尾（最大值端）是剩余里的最大者，"队尾都比对面大"才能推出"剩余全体都大"
     */
    public static int reversePairs2(int[] arr) {
        // 防御：null 或 0/1 个元素，凑不成配对，直接返回 0
        if (arr == null || arr.length < 2) {
            return 0;
        }
        return mergeSort2(arr, 0, arr.length - 1);
    }

    private static int mergeSort2(int[] arr, int left, int right) {
        // 递归出口：区间只剩一个数，逆序对必为 0
        if (left == right) {
            return 0;
        }
        // 防溢出写法：left + right 在极端下标下会溢出 int
        int mid = left + ((right - left) >> 1);
        // 三份账单：左半内部 + 右半内部 + 跨左右
        int leftPairs = mergeSort2(arr, left, mid);
        int rightPairs = mergeSort2(arr, mid + 1, right);
        int mergePairs = merge2(arr, left, mid, right);
        return leftPairs + rightPairs + mergePairs;
    }

    /**
     * 尾扫版的 merge：从两段队尾往左扫，谁大谁先进 help 末尾（help 从后往前填，回填后仍升序）
     * <pre>
     * arr = [1, 3, 5 | 2, 4, 6]   left=0  mid=2  right=5
     *               p1↑  p2↑
     *
     * 每步只看两个队尾（各自最大值）：
     *   5 < 6 → 6 先扛到最后，不入账
     *   5 > 4 → 右组剩余 (p2-mid)=2 人（2,4）全比 5 小 → 入账 2，5 跟进
     *   3 < 4 → 4 跟进，不入账
     *   3 > 2 → 右组剩 1 人 → 入账 1，3 跟进
     *   1 < 2 → 2 跟进，不入账
     *   右组走空，1 收尾
     * 跨组逆序对 = 2 + 1 = 3
     * </pre>
     */
    private static int merge2(int[] arr, int left, int mid, int right) {
        // 中转数组：长度 = 左组人数 + 右组人数
        int[] help = new int[right - left + 1];
        int i = help.length - 1; // 大者扛到最后：help 从末尾往前填
        int p1 = mid;            // 左组从队尾（最大值端）出发，往左扫
        int p2 = right;          // 右组从队尾（最大值端）出发，往左扫
        int res = 0;             // 本次合并的跨组逆序对：左元素 × 右组里严格比它矮的人数
        while (p1 >= left && p2 >= mid + 1) {
            // 结算行：左队尾严格大于右队尾时（左组升序，队尾是剩余最大者），
            // 右组剩余从 mid+1 到 p2 全都 <= arr[p2] < arr[p1]，即 (p2 - mid) 人全比 arr[p1] 矮，
            // 每人给 arr[p1] 贡献一个逆序对，一次入账——批量结算。
            // 必须严格 >：一样高不构成逆序对；写成 >= 会把相等的也算进来，多算。
            res += arr[p1] > arr[p2] ? (p2 - mid) : 0;
            // 谁大谁先进 help 末尾；相等时必须先放右组！
            // 左元素留在原地，才能继续等右组更小的人来配对（结算对象在左，谁被结算谁留场）；
            // 若照抄主视角的相等走左，左元素提前过桥，后面比它矮的右组元素全部漏算。
            help[i--] = arr[p1] > arr[p2] ? arr[p1--] : arr[p2--];
        }
        // 收尾：一方走空后，另一方剩下的直接整段扣进 help（该组本来就有序）。
        // 这里绝不累加 res：剩下的都是没配到对的单方
        while (p1 >= left) {
            help[i--] = arr[p1--];
        }
        while (p2 >= mid + 1) {
            help[i--] = arr[p2--];
        }
        // 回填原区间：结果留在 arr 里，供上层继续使用
        for (i = 0; i < help.length; i++) {
            arr[left + i] = help[i];
        }
        return res;
    }

    /**
     * 对数器：暴力解当裁判，主视角版与尾扫版三方对拍
     * <p>
     * 注意：两个归并解都会原地排序 arr，所以每一路都要拿独立副本——
     * 若把 reversePairs 排完序的数组直接喂给 reversePairs2，它会对着升序数组数出 0，误报失败
     */
    public static void check() {
        int testTimes = 5000;  // 每种场景各测多少轮
        int maxLen = 100;      // 数组最大长度
        int maxValue = 100;    // 随机值范围 [-maxValue, maxValue]
        int kinds = 3;         // 相等场景：值只从 0、1、2 里取
        for (int t = 0; t < testTimes; t++) {
            if (!checkOne(randomArray(maxLen, maxValue), "随机数组", t)) {
                return;
            }
            if (!checkOne(randomArrayWithFewKinds(maxLen, kinds), "大量相等元素", t)) {
                return;
            }
        }
        System.out.println("对数器 OK：暴力解 + 主视角 + 尾扫版三方对拍，两种数据各 " + testTimes + " 轮，全部一致");
    }

    // 单次三方对拍：暴力解是裁判；两个归并解各拿独立副本（它们都会原地排序）
    private static boolean checkOne(int[] arr, String scene, int t) {
        int[] copy = Arrays.copyOf(arr, arr.length); // 现场数据，失败时打印（两份归并都会改数组）
        int expected = bruteForce(arr);
        int actualMain = reversePairs(Arrays.copyOf(arr, arr.length));
        int actualTail = reversePairs2(Arrays.copyOf(arr, arr.length));
        if (expected != actualMain || expected != actualTail) {
            System.out.println("对拍失败！（" + scene + "，第 " + t + " 轮）");
            System.out.println("数据   = " + Arrays.toString(copy));
            System.out.println("暴力解 = " + expected);
            System.out.println("主视角 = " + actualMain);
            System.out.println("尾扫版 = " + actualTail);
            return false;
        }
        return true;
    }

    /**
     * 暴力解（裁判）：严格按定义数所有 i < j 且 arr[i] > arr[j] 的配对，O(N^2)
     * 没有任何视角转换，天然不会错，而且不修改数组
     */
    private static int bruteForce(int[] arr) {
        int cnt = 0;
        for (int i = 0; i < arr.length; i++) {
            for (int j = i + 1; j < arr.length; j++) {
                if (arr[i] > arr[j]) {
                    cnt++;
                }
            }
        }
        return cnt;
    }

    // 生成器 1：长度 [0, maxLen]，值 [-maxValue, maxValue] 的随机数组
    private static int[] randomArray(int maxLen, int maxValue) {
        int[] arr = new int[(int) (Math.random() * (maxLen + 1))];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = (int) (Math.random() * (2 * maxValue + 1)) - maxValue;
        }
        return arr;
    }

    // 生成器 2：值只从 [0, kinds) 里取——值域窄，相等元素自然大量出现
    private static int[] randomArrayWithFewKinds(int maxLen, int kinds) {
        int[] arr = new int[(int) (Math.random() * (maxLen + 1))];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = (int) (Math.random() * kinds);
        }
        return arr;
    }

    public static void main(String[] args) {
        // 主视角：期望输出 3，与类头手算结果一致
        System.out.println(reversePairs(new int[]{1, 3, 5, 2, 4, 6}));
        // 尾扫版（对偶视角）：同一份数据，期望同样是 3
        System.out.println(reversePairs2(new int[]{1, 3, 5, 2, 4, 6}));
        // 对数器：暴力解 + 主视角 + 尾扫版三方对拍
        check();
    }
}
