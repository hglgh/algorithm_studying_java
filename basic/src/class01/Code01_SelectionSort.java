package class01;

/**
 * @ClassName: Code01_SelectionSort
 * @Package: class01
 * @Description: 选择排序：每轮从未排序区选出最小值，换到已排序区末尾
 * @Author HGL
 * @Create: 2026/11/19 16:22
 */
public class Code01_SelectionSort {

    public static void selectionSort(int[] arr) {
        if (arr == null || arr.length < 2) {
            return;
        }
        // 0~N-1 找最小值的索引 把它和0位置的元素交换
        // 1~N-1 找最小值的索引 把它和1位置的元素交换
        // ...
        // i~N-1 找最小值的索引 把它和i位置的元素交换
        // 为什么 i 只到 N-2：最后一轮剩单个元素天然有序，不用再选
        for (int i = 0; i < arr.length - 1; i++) { // 外层循环 决定 要确定的索引位置
            int minIndex = i; // 先假设 i 位置就是最小；j 从 i+1 起，自己不跟自己比
            for (int j = i + 1; j < arr.length; j++) { // 内层循环 找到最小值的索引
                minIndex = arr[j] < arr[minIndex] ? j : minIndex;
            }
            swap(arr, i, minIndex);
        }
    }
    // 为什么用临时变量而不是异或交换：i 和 j 相同时，异或交换会把元素清零
    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
}
