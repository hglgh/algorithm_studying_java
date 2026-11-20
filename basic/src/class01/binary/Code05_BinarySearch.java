package class01.binary;

/**
 * @ClassName: Code05_BinarySearch
 * @Package: class01.binary
 * @Description: 二分查找：有序数组上每次砍一半，命中返回下标，找不到返回 -1，时间 O(log N)
 * @Author HGL
 * @Create: 2026/11/20 10:34
 */
public class Code05_BinarySearch {

    // 原理：跟猜数字游戏一样——范围 [left, right] 内先猜 mid，比 value 大就砍掉右半，
    // 比 value 小就砍掉左半，每步砍一半，log N 步砍完
    // 前提：arr 必须有序！二分全靠"比中点大 → 答案只可能在左边"这个单调性，
    // 无序数组上这条推理直接失效（本方法不做有序性校验——校验是 O(N)，比二分本身还贵，不值）
    public static int binarySearch(int[] arr, int value) {
        if (arr == null || arr.length == 0) {
            return -1;
        }
        // 三处约定必须成套（闭区间玩法）：right = length - 1（右端是候选）/
        // while 用 <=（单元素区间也要查）/ 收缩用 mid ± 1（mid 已排除）
        // 改任何一处都要三处一起改，否则不是漏元素就是死循环
        int left = 0;
        int right = arr.length - 1;
        // 为什么是 <= 不是 <：闭区间下 left == right 还剩最后一个元素没查，
        // 必须进循环查它；写成 < 的话 [7] 找 7 进不了循环，直接返回 -1
        while (left <= right) {
            // 防溢出：left + right 在极端下标下会溢出 int，切成 left + 偏移量
            // 外层括号不能省：>> 优先级低于 +，写成 left + (right - left) >> 1
            // 会被解析成 (left + (right - left)) >> 1，即 right >> 1，偏移量整个丢掉
            int mid = left + ((right - left) >> 1);
            if (arr[mid] == value) {
                return mid;
            } else if (arr[mid] > value) {
                // mid 已经比过了，不可能是答案 → 排除 mid 本身，是 mid - 1 不是 mid
                // （写成 right = mid 区间可能原地不动：[1, 3] 找 2 会死循环）
                right = mid - 1;
            } else {
                left = mid + 1; // 同理：mid 已排除，left 至少走到 mid + 1
            }
        }
        // 区间压成空（left > right）还没命中 → 数组里没有 value
        return -1;
    }

    // 写法变体：while 用 <，把"最后一格"的检查欠着，留到循环外补——
    // 和主方法（<= 在循环内查完、末尾 return -1）是两套自洽搭配，各自闭环；混搭才错：
    // < 且末尾不补查，[7] 找 7 进不了循环，直接错
    public static int binarySearch2(int[] arr, int value) {
        if (arr == null || arr.length == 0) {
            return -1;
        }
        int left = 0;
        int right = arr.length - 1;
        // 不变式：循环内 mid < right 恒成立（整数除法向下取整），所以 left = mid + 1 <= right，
        // left 永远不越过 right；配合退出条件 left >= right，终态只剩两种：
        // ① left == right（还剩最后一格没查） ② left == right + 1（区间被 mid - 1 压穿）
        while (left < right){
            int mid = left + ((right - left) >> 1);
            if (arr[mid] == value) {
                return mid;
            } else if (arr[mid] > value) {
                right = mid - 1;
            } else {
                left = mid + 1;
            }
        }
        // 两种终态都补查 arr[left]：
        // ① left == right：arr[left] 就是唯一没查的候选；
        // ② left == right + 1：此时 left == mid（刚查过、arr[mid] > value），比较必 false，安全返回 -1
        // 为什么不是 arr[right]：终态② 的 right 是过期指针，最小可为 -1——
        // 反例 [3, 5] 找 2：mid=0、3 > 2 → right=-1 退出，left=0、right=-1，
        // arr[right] = arr[-1] 直接越界崩溃（"逻辑上该返回 -1"救不了非法下标）；
        // 而 left 由不变式保证恒在 [0, length-1]，零守卫可用
        return arr[left] == value ? left : -1;
    }

    public static void main(String[] args) {
        // 1. 常规样例：有序数组里找存在的值
        int[] arr = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        System.out.println("找 7 → 下标: " + binarySearch(arr, 7)); // 期望 6

        // 2. 守边界样例：单元素找到，检验 while 的 <= 等号（写成 < 这里必错）
        System.out.println("单元素 [7] 找 7 → 下标: " + binarySearch(new int[]{7}, 7)); // 期望 0

        // 3. 找不到的三种形状：比最小还小 / 比最大还大 / 中间缺失
        System.out.println("找 0 → " + binarySearch(arr, 0));                        // 期望 -1
        System.out.println("找 11 → " + binarySearch(arr, 11));                     // 期望 -1
        System.out.println("找 3 → " + binarySearch(new int[]{1, 2, 4, 5}, 3));     // 期望 -1

        // 4. 边界：null / 空数组
        System.out.println("null → " + binarySearch(null, 1));                      // 期望 -1
        System.out.println("空数组 → " + binarySearch(new int[]{}, 1));             // 期望 -1

        // 5. binarySearch2（< 版）守边界：两种终态各走一遍
        System.out.println("binarySearch2 找 7 → " + binarySearch2(arr, 7));                       // 期望 6（终态①）
        System.out.println("binarySearch2 [3,5] 找 2 → " + binarySearch2(new int[]{3, 5}, 2));     // 期望 -1（终态②，right 已到 -1）
    }
}
