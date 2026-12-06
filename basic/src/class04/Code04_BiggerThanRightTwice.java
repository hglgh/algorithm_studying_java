package class04;

/**
 * @ClassName: Code04_BiggerThanRightTwice
 * @Package: class04
 * @Description: <link><a href="https://leetcode.cn/problems/reverse-pairs/">493. 翻转对</a></link>
 * 给定一个数组 nums ，如果 i < j 且 nums[i] > 2*nums[j] 我们就将 (i, j) 称作一个重要翻转对。
 * 你需要返回给定数组中的重要翻转对的数量。
 * @Author HGL
 * @Create: 2026/11/26 17:33
 */
public class Code04_BiggerThanRightTwice {
    public static int reversePairs(int[] nums) {
        if (nums == null || nums.length < 2) {
            return 0;
        }
        return mergeSort(nums, 0, nums.length - 1);
    }
    private static int mergeSort(int[] nums, int left, int right) {
        if (left == right){
            return 0;
        }
        int mid = left + ((right - left) >> 1);
        int leftPairs = mergeSort(nums, left, mid);
        int rightPairs = mergeSort(nums, mid + 1, right);
        int mergePairs = merge(nums, left, mid, right);
        return leftPairs + rightPairs + mergePairs;
    }

    private static int merge(int[] nums, int left, int mid, int right) {
        int windowR = mid + 1;
        int mergePairs = 0;
        // windowR 是窗口右边界，初始窗口为空,左闭右开的
        for (int i = left; i <= mid; i++) { // 固定 左组，右组窗口去匹配
            while (windowR <= right && (long) nums[i] > 2 * (long) nums[windowR]) {
                windowR++;
            }
            mergePairs += windowR - mid - 1;
        }
        int[] help = new int[right - left + 1];
        int p1 = left;
        int p2 = mid + 1;
        int i = 0;
        while (p1 <= mid && p2 <= right) {
            help[i++] = nums[p1] <= nums[p2] ? nums[p1++] : nums[p2++];
        }
        while (p1 <= mid) {
            help[i++] = nums[p1++];
        }
        while (p2 <= right) {
            help[i++] = nums[p2++];
        }
        for (i = 0; i < help.length; i++) {
            nums[left + i] = help[i];
        }
        return mergePairs;
    }

    public static void main(String[] args) {
        int[] nums = {5, 4, 3, 2, 1};
        System.out.println(reversePairs(nums));
    }
}
