package class04;

import java.util.Arrays;

/**
 * @ClassName: Code02_SmallSum
 * @Package: class04
 * @Description: 小和问题：
 * 在一个数组中，每一个数左边比当前数小的数累加起来，叫做这个数组的小和。
 * 求一个数组的小和。
 * 例如：[1,3,5,2,4,6]
 * 1左边比1小的数：没有 = 0
 * 3左边比3小的数：1 = 1
 * 5左边比5小的数：1,3 = 4
 * 2左边比2小的数：1 = 1
 * 4左边比4小的数：1,3,2 = 6
 * 6左边比6小的数：1,3,5,2,4 = 15
 * 所以小和为 0 + 1 + 4 + 1 + 6 + 15 = 27
 * <p>
 * 口诀：小和反着数——每个数看右边有几个比自己大的，自己就被加几次（自己 × 人数）。
 * <p>
 * 分治账单：小和 = 左半内部小和 + 右半内部小和 + 跨左右的小和。
 * 任意一对 (i &lt; j) 必落在且只落在其中一份账单里，三份加起来不重不漏。
 * <p>
 * 两种等价数法：smallSum 主视角（从左往右扫，结算左元素，"自己 × 右边比我高的人数"）；
 * smallSum2 对偶视角（从队尾往左扫，结算右元素，"左边所有严格比我小的元素之和"），
 * 结果恒等，由 main 的三方对数器保证。
 * @Author HGL
 * @Create: 2026/11/26 14:06
 */
public class Code02_SmallSum {
    /**
     * 入口：长度不足 2 时不存在"左边比自己小的数"，小和直接为 0；
     * 否则交给分治的 mergeSort 把三份账单算出来相加
     */
    public static int smallSum(int[] arr) {
        // 防御：null 或 0/1 个元素，没有配对可数，直接返回 0
        if (arr == null || arr.length < 2) {
            return 0;
        }
        return mergeSort(arr, 0, arr.length - 1);
    }

    /**
     * 分治核心：返回 arr[left..right] 内部所有配对的小和
     * <p>
     * 顺序固定为"先分到底、再合并回来"：merge 执行时左右两半一定各自有序，
     * 而"有序"正是 merge 能把逐个比较压成"数人头 × 身高"批量结算的前提；
     * 顺序写反（先 merge 后递归），合并的就不是两个有序段，结算公式全部失效
     */
    private static int mergeSort(int[] arr, int left, int right) {
        // 递归出口：区间只剩一个数，没有"别人"可以配对，小和必为 0
        if (left == right) {
            return 0;
        }
        // 防溢出写法：left + right 在极端下标下会溢出 int；>> 1 与 / 2 对非负数等价，且更快
        int mid = left + ((right - left) >> 1);
        // 账单 1：左半内部的小和（递归去算）
        int leftSum = mergeSort(arr, left, mid);
        // 账单 2：右半内部的小和（递归去算）
        int rightSum = mergeSort(arr, mid + 1, right);
        // 账单 3：跨左右的小和——一个在左、一个在右的配对，在本次合并里顺手算完
        int mergeSum = merge(arr, left, mid, right);
        // 任意一对 (i < j) 只可能同左、同右、跨左右，三份账单不重不漏
        return leftSum + rightSum + mergeSum;
    }

    /**
     * 合并两段相邻的有序区间 arr[left..mid] 与 arr[mid+1..right]，
     * 顺手把"跨组小和"一次算完并返回
     * <pre>
     * arr = [1, 3, 5 | 2, 4, 6]   left=0  mid=2  right=5
     *        p1↑        p2↑
     *
     * 每步只看两个队头：
     *   1 < 2 → 右组剩下 3 人（2,4,6）全比 1 大 → 入账 1×3=3，1 进 help
     *   3 > 2 → 右组这人不比 3 大，不入账 → 2 进 help
     *   3 < 4 → 右组剩下 2 人（4,6）全比 3 大 → 入账 3×2=6，3 进 help
     *   5 > 4 → 不入账 → 4 进 help
     *   5 < 6 → 右组只剩 1 人 → 入账 5×1=5，5 进 help
     *   右组走空，6 收尾
     * 本次跨组小和 = 3 + 6 + 5 = 14
     * </pre>
     * <p>
     * 现实类比：左组、右组各是一支按身高排好队的队伍。左组每人出列问一句
     * "右组比我高的人有多少？"——右组有序，找到第一个比我高的人之后，
     * 他后面的人必然都比我高，直接数人头 × 我的身高，一笔结清，不用挨个问。
     * 账问完，两支队伍还顺路合成一支新的有序队伍（回填 arr），供上一层接着用。
     * <p>
     * 类比失效边界：身高相同的人"没有比我高，不欠积分"——
     * 遇到一样高的必须先绕开对方，不能顺手把他也算进"比我高"的人头里（见下方两处严格 &lt;）
     * <p>
     * 时间 O(区间长度)：两个指针各自单向前进；空间 O(区间长度)：help 中转数组
     *
     * @param arr   待合并的数组，合并后 arr[left..right] 整体有序
     * @param left  左组起点（含）
     * @param mid   左组终点（含），右组从 mid + 1 开始
     * @param right 右组终点（含）
     * @return 本次合并产生的跨组小和
     */
    private static int merge(int[] arr, int left, int mid, int right) {
        // 中转数组：只装当前这段区间，长度 = 左组人数 + 右组人数
        int[] help = new int[right - left + 1];
        int i = 0;          // help 的写入位置
        int p1 = left;      // 左组指针：从左组队头往队尾扫（左组已有序）
        int p2 = mid + 1;   // 右组指针：从右组队头往队尾扫（右组已有序）
        int res = 0;        // 本次合并的跨组小和：左组每人 × 右组里严格比他高的人数
        while (p1 <= mid && p2 <= right) {
            // 结算行（本题的灵魂）：左组队头严格小于右组队头时，
            // 右组从 p2 到 right 全都 >= arr[p2] > arr[p1]，即剩下 (right - p2 + 1) 人都比 arr[p1] 高，
            // 一人贡献一次 arr[p1]，所以一次性入账 arr[p1] × 人数——不挨个比，这是 O(N log N) 的来源。
            // 必须严格 <：一样高的人不欠账；写成 <= 会把相等的也算成"更高"，多算。
            res += arr[p1] < arr[p2] ? (right - p2 + 1) * arr[p1] : 0;
            // 谁矮谁先进 help；一样高时先放右组（右边那人先"过桥"，不欠账也不挡路），
            // 左边的人留在原地继续和右组更后面的人比——两处判断必须同为严格 <，
            // 若这里写成 <= 让左边先走，左边的人就再没机会遇到右组后面真正比他高的人，会漏算。
            help[i++] = arr[p1] < arr[p2] ? arr[p1++] : arr[p2++];
        }
        // 收尾：一方走空后，另一方剩下的直接整段扣进 help（该组本来就有序）。
        // 这里绝不累加 res：剩下的人右边已经没有元素了，连"跨组配对"的资格都没有
        while (p1 <= mid) {
            help[i++] = arr[p1++];
        }
        while (p2 <= right) {
            help[i++] = arr[p2++];
        }
        // 回填原区间：合并结果必须留在 arr 里——"我这段已经有序"是上一层 merge 批量结算的前提
        for (i = 0; i < help.length; i++) {
            arr[left + i] = help[i];
        }
        return res;
    }

    /**
     * 尾扫版（对偶视角）：从两段队尾往左扫，结算右元素——
     * 问"我左边还剩哪些人严格比我小"，把他们各自的值加进来
     * <p>
     * 与 smallSum 数的是同一批配对，只是记账方向相反：
     * - 主视角（smallSum）：每个数看右边还剩几个比我大 → 结算左元素，自己 × 人数，相等走右；
     * - 对偶视角（本方法）：每个数看左边还剩几个比我小 → 结算右元素，把小元素的值求和，相等走左。
     * 两版都严格满足"谁被结算，谁留场"，结果必然相同。
     * <p>
     * 注意与逆序对尾扫版的本质差异：逆序对结算的是"人数"（p2 - mid，一人计 1），
     * 小和结算的是"左边小元素的和"——权值散落在每个左元素身上，不能数人头乘一个人，
     * 所以用 leftRestSum 滚动维护"左组剩余 [left..p1] 之和"，p1 每过桥一人就扣掉他的值
     */
    public static int smallSum2(int[] arr) {
        // 防御：null 或 0/1 个元素，没有配对可数，直接返回 0
        if (arr == null || arr.length < 2) {
            return 0;
        }
        return mergeSort2(arr, 0, arr.length - 1);
    }

    private static int mergeSort2(int[] arr, int left, int right) {
        // 递归出口：区间只剩一个数，没有"别人"可以配对，小和必为 0
        if (left == right) {
            return 0;
        }
        // 防溢出写法：left + right 在极端下标下会溢出 int
        int mid = left + ((right - left) >> 1);
        // 三份账单：左半内部 + 右半内部 + 跨左右
        int leftSum = mergeSort2(arr, left, mid);
        int rightSum = mergeSort2(arr, mid + 1, right);
        int mergeSum = merge2(arr, left, mid, right);
        return leftSum + rightSum + mergeSum;
    }

    /**
     * 尾扫版的 merge：从两段队尾往左扫，谁大谁先进 help 末尾（help 从后往前填，回填后仍升序）
     * <pre>
     * arr = [1, 3, 5 | 2, 4, 6]   left=0  mid=2  right=5
     *               p1↑  p2↑
     *
     * 左组剩余和初始 = 1+3+5 = 9
     * 每步只看两个队尾（各自最大值）：
     *   5 < 6 → p2 走：左边剩下 (1,3,5) 全比 6 小 → 入账 9，6 进 help 末尾
     *   5 > 4 → p1 走：4 的账还没定（左边可能还有比它小的）→ 不入账，5 跟进，剩余和 9-5=4
     *   3 < 4 → p2 走：左边剩 (1,3) 全比 4 小 → 入账 4，4 跟进
     *   3 > 2 → p1 走：不入账，3 跟进，剩余和 4-3=1
     *   1 < 2 → p2 走：左边剩 (1) 比 2 小 → 入账 1，2 跟进
     *   右组走空，1 收尾
     * 本次跨组小和 = 9 + 4 + 1 = 14
     * </pre>
     */
    private static int merge2(int[] arr, int left, int mid, int right) {
        // 左组剩余和：维护"左组还没过桥的人之和"，初始为整段左组的和
        int leftRestSum = 0;
        for (int k = left; k <= mid; k++) {
            leftRestSum += arr[k];
        }

        // 中转数组：长度 = 左组人数 + 右组人数
        int[] help = new int[right - left + 1];
        int i = help.length - 1; // 大者扛到最后：help 从末尾往前填
        int p1 = mid;            // 左组从队尾（最大值端）出发，往左扫
        int p2 = right;          // 右组从队尾（最大值端）出发，往左扫
        int res = 0;             // 本次合并的跨组小和：右元素 × 左边里所有严格比它小的元素之和
        while (p1 >= left && p2 >= mid + 1) {
            // 结算行：左队尾严格小于右队尾时（左组升序，队尾是剩余最大者），
            // 左组剩余 [left..p1] 全都 <= arr[p1] < arr[p2]，人人严格比 arr[p2] 小，
            // 他们把各自的值贡献给 arr[p2]，和恰好是 leftRestSum——一次整段入账。
            // 必须严格 <：一样高的人不欠账；写成 <= 会把相等的也算进来，多算。
            res += arr[p1] < arr[p2] ? leftRestSum : 0;
            // 谁大谁先进 help 末尾；相等时必须先放左组！
            // 右元素是结算对象，相等说明左边可能还有严格更小的人没数完，它必须留场；
            // 若照抄主视角的相等走右，右元素提前过桥，左组更小的人就永远漏算。
            // 注意：p1 过桥要把他的值从左组剩余和里扣掉，sum 才始终等于 [left..p1] 之和
            if (arr[p1] >= arr[p2]) {
                help[i--] = arr[p1];
                leftRestSum -= arr[p1];
                p1--;
            } else {
                help[i--] = arr[p2--];
            }
        }
        // 收尾：一方走空后，另一方剩下的直接整段扣进 help（该组本来就有序）。
        // 这里绝不累加 res：剩下的人对面已经没有元素，连"跨组配对"的资格都没有
        while (p1 >= left) {
            help[i--] = arr[p1--];
        }
        while (p2 >= mid + 1) {
            help[i--] = arr[p2--];
        }
        // 回填原区间：合并结果必须留在 arr 里——"我这段已经有序"是上一层 merge 批量结算的前提
        for (i = 0; i < help.length; i++) {
            arr[left + i] = help[i];
        }
        return res;
    }

    /**
     * 对数器：暴力解当"标准答案"，主视角版与尾扫版三方对拍
     * <p>
     * 思路：
     * 1. 随机生成一批数组，分两种口味——全随机值 / 值域只有 3 个数（制造大量相等元素）
     * 2. 同一份数据先喂暴力解（严格按定义数，慢但绝不会错），再喂两个归并解（各拿独立副本）
     * 3. 任一路结果不一致就打印现场数据并停下；全部一致才打印 OK
     * <p>
     * 为什么要专测"大量相等"：本题两处判断都是严格小于，相等时谁先过桥
     * 是最容易写错、也最不容易被随机数据撞到的分支——值域宽时相等几乎不出现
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

    /**
     * 暴力解（标准答案）：严格按题目定义，O(N^2)
     * 对每个数回头扫左边，比自己小就累加——没有任何视角转换，天然不会错，
     * 这正是它适合当裁判的原因
     */
    private static int smallSumBruteForce(int[] arr) {
        if (arr == null || arr.length < 2) {
            return 0;
        }
        int sum = 0;
        for (int i = 1; i < arr.length; i++) {
            for (int j = 0; j < i; j++) {
                if (arr[j] < arr[i]) {
                    sum += arr[j];
                }
            }
        }
        return sum;
    }

    /**
     * 单次三方对拍：暴力解当裁判；两个归并解都会原地排序 arr，所以各拿独立副本；
     * 且必须先算暴力解（它不改数组）再算两个归并解
     */
    private static boolean checkOne(int[] arr, String scene, int t) {
        int[] copy = Arrays.copyOf(arr, arr.length); // 现场数据，失败时打印（两份归并都会改数组）
        int expected = smallSumBruteForce(arr);
        int actualMain = smallSum(Arrays.copyOf(arr, arr.length));
        int actualTail = smallSum2(Arrays.copyOf(arr, arr.length));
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

    // 生成器 1：长度 [0, maxLen]，值 [-maxValue, maxValue] 的随机数组
    private static int[] randomArray(int maxLen, int maxValue) {
        int[] arr = new int[(int) (Math.random() * (maxLen + 1))];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = (int) (Math.random() * (2 * maxValue + 1)) - maxValue;
        }
        return arr;
    }

    // 生成器 2：值只从 [0, kinds) 里取，长度最多 maxLen——值域窄，相等元素自然大量出现
    private static int[] randomArrayWithFewKinds(int maxLen, int kinds) {
        int[] arr = new int[(int) (Math.random() * (maxLen + 1))];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = (int) (Math.random() * kinds);
        }
        return arr;
    }

    public static void main(String[] args) {
        // 主视角：期望输出 27，与类头手算结果一致
        System.out.println(smallSum(new int[]{1, 3, 5, 2, 4, 6}));
        // 尾扫版（对偶视角）：同一份数据，期望同样是 27
        System.out.println(smallSum2(new int[]{1, 3, 5, 2, 4, 6}));
        // 对数器：暴力解 + 主视角 + 尾扫版三方对拍
        check();
    }
}
