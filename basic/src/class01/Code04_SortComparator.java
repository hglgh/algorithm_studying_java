package class01;

import java.util.Arrays;

/**
 * @ClassName: Code04_SortComparator
 * @Package: class01
 * @Description: 对数器：选择/冒泡/插入两版共四个实现与 Arrays.sort 随机对拍，失败打印现场
 * @Author HGL
 * @Create: 2026/11/19 18:05
 */
public class Code04_SortComparator {

    public static void main(String[] args) {
        // 1. 随机对拍：5000 轮，每轮现场随机生成输入
        int testTime = 5000;   // 测试轮数：轮数够多，小概率边界（空、单元素）也能被随机撞到
        int maxLen = 100;      // 长度范围 [0, maxLen)：len 随机取 0 就能撞到空数组
        int maxValue = 1000;   // 值域 (-maxValue, maxValue)
        boolean succeed = true;
        int round = 0;
        while (round < testTime && succeed) {
            int[] origin = lenRandomValueRandom(maxLen, maxValue);
            succeed = checkAndReport(origin);
            round++;
        }
        System.out.println(succeed
                ? "随机对拍通过：" + testTime + " 轮，选择/冒泡/插入两版均与 Arrays.sort 一致"
                : "随机对拍失败，见上方现场");

        // 2. 固定用例：显式覆盖空数组、单元素，不依赖随机碰中
        boolean edgeOk = checkAndReport(new int[]{}) && checkAndReport(new int[]{7});
        System.out.println(edgeOk ? "固定用例通过：空数组 / 单元素" : "固定用例失败，见上方现场");
    }

    /**
     * 一组对拍：origin 各拷一份交给四个实现和期望值，谁不对就打印现场
     * <p>
     * 为什么要拷贝：原数组只有一份，第一个算法排完，后面的算法就没得测了
     * <p>
     * 为什么期望值用 Arrays.sort：系统实现当"标准答案"，多方对拍不信任任何一方
     *
     * @param origin 原始输入
     * @return 四个实现全部与期望一致返回 true
     */
    private static boolean checkAndReport(int[] origin) {
        int[] a = copyArray(origin);
        int[] b = copyArray(origin);
        int[] c = copyArray(origin);
        int[] d = copyArray(origin);
        int[] expected = copyArray(origin);
        try {
            Code01_SelectionSort.selectionSort(a);
            Code02_BubbleSort.bubbleSort(b);
            Code03_InsertionSort.insertionSort(c);
            Code03_InsertionSort.insertionSort2(d);
            Arrays.sort(expected);
        } catch (Exception e) {
            // 崩溃也是失败现场：至少把输入和异常打出来，否则连哪组数据崩的都不知道
            System.out.println("========== 对拍崩溃 ==========");
            System.out.println("原始数组: " + Arrays.toString(origin));
            System.out.println("异常信息: " + e);
            return false;
        }
        boolean ok = isEqual(a, expected) && isEqual(b, expected) && isEqual(c, expected) && isEqual(d, expected);
        if (!ok) {
            // 四个实际结果都打出来，一眼看出是哪个实现错了
            System.out.println("========== 对拍失败 ==========");
            System.out.println("原始数组    : " + Arrays.toString(origin));
            System.out.println("选择排序结果: " + Arrays.toString(a));
            System.out.println("冒泡排序结果: " + Arrays.toString(b));
            System.out.println("插入排序结果: " + Arrays.toString(c));
            System.out.println("插入swap结果: " + Arrays.toString(d));
            System.out.println("期望结果    : " + Arrays.toString(expected));
        }
        return ok;
    }

    /**
     * 数据生成器：长度 [0, maxLen)、值域 (-maxValue, maxValue) 的随机数组
     * <p>
     * 三个"随机"各有分工：
     * - 长度随机：覆盖空数组、单元素、奇数长度
     * - 两个随机数相减：结果自然带负数，且正负抵消处天然产生重复值
     * （若只生成非负数，负数和重复值这两个高频坑就测不到）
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
     * 拷贝：每个算法各拿一份，互相不干扰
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
     * 比对：逐位相等才算通过；null 只和 null 相等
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
