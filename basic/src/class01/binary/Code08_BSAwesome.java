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
     * 找到数组中的某个局部最小值(通过二分查找实现)
     *
     * @param arr 无序数组，但数组中相邻的元素不相等且保证存在局部最小值
     *            局部最小值定义：
     *            在边界处，如果第一个元素小于第二个元素，则第一个元素是局部最小值；arr[0] < arr[1]
     *            在边界处，如果最后一个元素小于倒数第二个元素，则最后一个元素是局部最小值；arr[n-2] > arr[n-1]
     *            在中间位置，如果某个元素小于它的左右相邻元素，则这个元素是局部最小值； arr[i-1] > arr[i] < arr[i+1]
     * @return 数组中某个局部最小值的下标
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
