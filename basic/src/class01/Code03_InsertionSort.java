package class01;

import java.util.Arrays;

/**
 * @ClassName: Code03_InsertionSort
 * @Package: class01
 * @Description: 插入排序两实现：挪位版 insertionSort + swap 版 insertionSort2，同原理不同搬运方式
 * @Author HGL
 * @Create: 2026/11/19 17:42
 */
public class Code03_InsertionSort {

    public static void insertionSort(int[] arr) {
        if (arr == null || arr.length < 2) {
            return;
        }
        // 0~0 天然有序
        // 0~1 有序 → 把 1 位置的牌插进左手
        // ...
        // 0~i 有序 → 把 i 位置的牌插进 0~i-1
        // 为什么外层从 i = 1 开始：0 位置是第一张牌，天然有序，没有可插入的对象；
        // i = 1 起左手 0~i-1 才非空，"插进左手"这个动作才成立
        for (int i = 1; i < arr.length; i++) { // 外层：右手抽第 i 张牌 (固定右手牌元素)
            int insertValue = arr[i]; // 抽出待插的牌：不暂存的话，下面右移会把它覆盖
            int j = i - 1;            // 从左手最后一张开始往左比
            // 为什么用挪位而不是 swap：一次 swap 是 3 次赋值，插 K 步就 3K 次；
            // 挪位版大的右移 1 次赋值、最后落位 1 次，共 K+1 次，
            // 而且挪位更贴"插入"原理——插牌是给新牌腾位子，不是相邻两张互换
            // 为什么边界是 j >= 0 而不是 j > 0：j = 0 时 arr[0] 也必须比——
            // 待插牌最小就靠这一次右移，j 变成 -1 退出后插到 0 位置；
            // 写成 j > 0 的话 arr[0] 永远比不到，[2, 1] 会原样排成 [2, 1]
            // 停靠点两个：arr[j] <= insertValue（位置找到，停在它右边）/ j < 0（比到头，插 0 位置）
            while (j >= 0 && arr[j] > insertValue) {
                arr[j + 1] = arr[j]; // 比待插牌大的右移一位，空位跟着往左走
                j--;
            }
            arr[j + 1] = insertValue; // 空位落牌：循环停在哪，j + 1 就是那个空位
        }
    }


    // swap 版：不暂存待插牌，靠相邻互换让它一路"挤"到正确位置
    // 为什么和上面挪位版等价：j 往左扫时，arr[j + 1] 就是待插牌此刻驻留的位置，
    // 所以 arr[j] > arr[j + 1] 和 arr[j] > insertValue 比较的是同一个值——
    // 停止点相同，每轮结束后的数组状态必然相同，只是中间过程长得不一样
    // 两版赋值次数差异：swap 一步 3 次赋值，挪位一步 1 次右移（末尾再 1 次落位），
    // 插 K 步时 swap 版 3K 次、挪位版 K + 1 次——这就是挪位版少搬运的原因
    public static void insertionSort2(int[] arr) {
        if (arr == null || arr.length < 2) {
            return;
        }
        for (int i = 1; i < arr.length; i++) { // 外层：从 1 位置开始，i 位置的牌需要和左手的牌比较
            for (int j = i - 1; j >= 0 && arr[j] > arr[j + 1]; j--) { // 内层：从 i-1 位置开始，向左比较，直到左边邻居不再比它大（相等也停）
                swap(arr, j, j + 1);
            }
        }
    }

    private static void swap(int[] arr, int i, int j) {
        int temp = arr[j];
        arr[j] = arr[i];
        arr[i] = temp;
    }


    public static void main(String[] args) {
        // 1. 小样例：排序前后对比
        int[] arr = {5, 3, 8, 1, 2};
        System.out.println("排序前: " + Arrays.toString(arr));
        insertionSort(arr);
        System.out.println("排序后: " + Arrays.toString(arr)); // 期望 [1, 2, 3, 5, 8]

        // 2. 守边界样例：待插牌比 arr[0] 还小，检验 j 能比到 0 位置
        int[] arr2 = {2, 1};
        insertionSort(arr2);
        System.out.println("[2,1] 后: " + Arrays.toString(arr2)); // 期望 [1, 2]；若写成 j > 0 这里必错

        // 3. 最坏样例：完全逆序，每张牌都要挪到底
        int[] arr3 = {5, 4, 3, 2, 1};
        insertionSort(arr3);
        System.out.println("逆序后: " + Arrays.toString(arr3)); // 期望 [1, 2, 3, 4, 5]

        // 4. 边界：null / 空数组 / 单元素 直接返回
        insertionSort(null);
        insertionSort(new int[]{});
        insertionSort(new int[]{7});
        System.out.println("边界通过：null / 空数组 / 单元素无异常");
    }
}
