package class01.binary;

/**
 * @ClassName: Code08_BSAwesome
 * @Package: class01.binary
 * @Description: 二分查找的进阶应用, 局部最小值问题
 * @Author HGL
 * @Create: 2026/11/20 11:13
 */
public class Code08_BSAwesome {
    /**
     * 局部最小值问题：在无序数组里找一个谷底，O(log N) 二分解决——靠的不是有序，是坡向的单调性
     * <p>
     * 题设前提：只要求"相邻元素不相等"，不要求全局互异——重复值可以出现在不相邻的位置；
     * 相邻不相等 + 数组有限 ⟹ 必存在至少一个局部最小值（题目保证存在）
     * <p>
     * 局部最小值定义（三种位置）：
     * 左端点 arr[0] < arr[1]；右端点 arr[n-1] < arr[n-2]；
     * 中间点 arr[i] < arr[i-1] 且 arr[i] < arr[i+1]
     *
     * @param arr 待查找数组，题设保证相邻元素不相等
     * @return 某个局部最小值的下标；null 或空数组返回 -1
     */
    public static int findLocalMinimum(int[] arr) {
        if (arr == null || arr.length == 0) {
            return -1;
        }
        // 收敛型二分：不变量是"区间 [left, right] 内必有局部最小"——
        // 把数组外部视为 +∞ 墙（比内部任何数都大），两端就都是"向外下坡"的入口，区间内必有谷底；
        // 端点自己是局部最小的情况不用特判：趋势判断会往那一侧一路收敛，收敛点自动落到端点
        int left = 0;
        int right = arr.length - 1;
        // 和查找型二分（Code05）的范式对照：查找型是"mid 已检查 → 排除，用 mid ± 1"，
        // 收敛型是"mid 只是坡向路标 → right = mid 保留它，它自己还可能是谷底"
        while (left < right) {
            // mid + 1 恒不越界：left < right 且整数除法向下取整 ⟹ mid < right ⟹ mid + 1 <= right
            int mid = left + ((right - left) >> 1);
            if (arr[mid] < arr[mid + 1]) {
                // 上坡：谷底在 mid 或其左侧——mid 本身可能就是谷底，所以保留 mid
                right = mid;
            } else {
                // 下坡：mid 比右邻大，不可能是谷底 → 排除；谷底在 mid + 1 及其右侧
                left = mid + 1;
            }
        }
        // left == right：不变量保证这个点必是局部最小——它是"答案"，不是"候选"
        return left;
    }

    /**
     * 局部最小值问题 · 写法二：显式特判两端 + "左邻证伪"排除型二分（左神原版 getLessIndex）
     * <p>
     * 与 findLocalMinimum 的核心区别只有一处：判断 mid 时看哪只邻居、以及 mid 能不能被排除——
     * 写法一只看右邻 arr[mid] 与 arr[mid+1]：知道右侧上坡，但左侧未知，mid 仍可能是谷底 → right = mid 保留；
     * 写法二先看左邻再排除：arr[mid] > arr[mid-1] 说明 mid 站在坡上，铁定不是谷底 → right = mid - 1 直接砍掉。
     * <p>
     * 结论先行：mid 被"证伪"才能砍，砍不动的必须保留，这决定循环条件的配对——
     * 保留型（right = mid）必须配 left < right，否则 left == right 时区间原地打转（死循环）；
     * 排除型（right = mid - 1）配 left < right 也安全，因为砍的都是被证明不是答案的点，单点即答案。
     * <p>
     * 题设前提：相邻元素不相等；数组有限 ⟹ 局部最小必存在
     *
     * @param arr 待查找数组，题设保证相邻元素不相等
     * @return 某个局部最小值的下标；null 或空数组返回 -1
     */
    public static int findLocalMinimum2(int[] arr) {
        if (arr == null || arr.length == 0) {
            return -1;
        }
        // 单元素没有邻居，天生是局部最小；与左端点判断合并靠 || 短路，n == 1 时不会访问 arr[1] 越界
        if (arr.length == 1 || arr[0] < arr[1]) {
            return 0;
        }
        // 右端点特判：arr[n-1] < arr[n-2]，右端点自己已是谷底
        if (arr[arr.length - 1] < arr[arr.length - 2]) {
            return arr.length - 1;
        }
        // 两个端点都不是谷底 ⟹ arr[0] > arr[1] 且 arr[n-1] > arr[n-2]（相邻不等，"<" 的否定即 ">"），
        // 两端都朝里下坡，所以真实内部区间 [1, n-2] 内必有谷底 —— 双墙不变量：
        // 左墙 arr[left-1] > arr[left]，右墙 arr[right] < arr[right+1]；开局成立，每次收缩后仍成立
        int left = 1;
        int right = arr.length - 2;
        int mid;
        // 排除型 + left < right：区间缩到单点时，它由双墙不变量保证是谷底，不需要再进循环判断
        while (left < right) {
            //  mid = (left + right) / 2 加法溢出隐患写法：n 接近 2^30 时 left + right 可能溢出成负数（JDK 二分查找栽过这个坑）；
            mid = left + ((right - left) >> 1);
            if (arr[mid] > arr[mid - 1]) {
                // 上坡：mid 比左邻大，站在坡上铁定不是谷底 → 直接排除 mid，谷底在 mid 左侧
                // 不越界的关键：mid == left 时此式要求 arr[left] > arr[left-1]，与左墙矛盾、根本不会命中，
                // 所以 right = mid - 1 最坏退到 left，永远不会越成 right < left 的空区间
                right = mid - 1;
            } else if (arr[mid] > arr[mid + 1]) {
                // 下坡：mid 比右邻大，同样不是谷底 → 排除 mid，谷底在 mid + 1 及其右侧
                left = mid + 1;
            } else {
                // 既不比左邻大、也不比右邻大 ⟹ 严格小于两侧（相邻不等已排除相等），mid 就是谷底
                return mid;
            }
        }
        // left == right：双墙保证这个单点必是谷底——它是"答案"，不是"候选"
        return left;
    }


    public static void main(String[] args) {
        // 1. 常规样例：中间谷底
        int[] arr = {3, 1, 2, 4, 5};
        System.out.println("中间谷底 [3,1,2,4,5] → 下标: " + findLocalMinimum(arr)); // 期望 1

        // 2. 端点局部最小：唯一谷底在左端点（验证虚拟 +∞ 墙，端点特判被折叠后这里不能错）
        System.out.println("左端点 [1,3,5,7] → 下标: " + findLocalMinimum(new int[]{1, 3, 5, 7})); // 期望 0

        // 3. 端点局部最小：唯一谷底在右端点
        System.out.println("右端点 [5,4,3,2,1] → 下标: " + findLocalMinimum(new int[]{5, 4, 3, 2, 1})); // 期望 4

        // 4. 单元素：天然就是局部最小（不进循环，直接返回 0）
        System.out.println("单元素 [7] → 下标: " + findLocalMinimum(new int[]{7})); // 期望 0

        // 5. 边界：null / 空数组
        System.out.println("null → " + findLocalMinimum(null));           // 期望 -1
        System.out.println("空数组 → " + findLocalMinimum(new int[]{}));  // 期望 -1
    }
}
