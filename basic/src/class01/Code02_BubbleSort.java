package class01;

import java.util.Arrays;

/**
 * @ClassName: Code02_BubbleSort
 * @Package: class01
 * @Description: 冒泡排序：相邻两两比较，大的往后换，每轮把当前最大值沉到未排序区末尾
 * @Author HGL
 * @Create: 2026/11/19 17:12
 */
public class Code02_BubbleSort {

    public static void bubbleSort(int[] arr) {
        if (arr == null || arr.length < 2) {
            return;
        }
        // 0~N-1 相邻两两比较，大的往右换 → 最大值沉到 N-1
        // 0~N-2 相邻两两比较 → 第二大的沉到 N-2
        // ...
        // 0~end 相邻两两比较 → 当前最大值沉到 end
        // 为什么每轮能少比一个：end 位置上一轮已被最大值占住，它在最终位置，
        // 本轮只需管 0~end-1；右边界每轮收缩 1，比较次数就每轮少 1
        // 为什么外层只到 N-1：N 个元素每轮沉 1 个，沉完 N-1 个后，0 位置剩下的
        // 那个自然就位；end = 0 时内层 i < 0 一次都不跑，是纯空转，所以条件写 end > 0
        for (int end = arr.length - 1; end > 0; end--) { // 外层循环 决定 本轮沉底的位置
            for (int i = 0; i < end; i++) { // 内层循环 相邻比较 大的右换
                if (arr[i] > arr[i + 1]) {
                    swap(arr, i, i + 1);
                }
            }
        }
    }

    // 为什么用临时变量而不是异或交换：异或交换的前提是两个下标指向不同位置，
    // i == j 时 a^=a 会把元素清零。冒泡传的是 i 和 i+1，天生不同，异或"碰巧安全"，
    // 但安全条件藏在调用点；temp 版对 i == j 也正确，接口无前提，换个调用方也稳
    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    public static void main(String[] args) {
        // 1. 小样例：排序前后对比
        int[] arr = {5, 3, 8, 1, 2};
        System.out.println("排序前: " + Arrays.toString(arr));
        bubbleSort(arr);
        System.out.println("排序后: " + Arrays.toString(arr)); // 期望 [1, 2, 3, 5, 8]

        // 2. 最坏样例：完全逆序，每对相邻都要换
        int[] arr2 = {5, 4, 3, 2, 1};
        bubbleSort(arr2);
        System.out.println("逆序后: " + Arrays.toString(arr2)); // 期望 [1, 2, 3, 4, 5]

        // 3. 边界：null / 空数组 / 单元素 直接返回
        bubbleSort(null);
        bubbleSort(new int[]{});
        bubbleSort(new int[]{7});
        System.out.println("边界通过：null / 空数组 / 单元素无异常");
    }
}
