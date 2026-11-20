package class01.binary;

/**
 * @ClassName: Code07_BSNearRight
 * @Package: class01.binary
 * @Description:
 * @Author HGL
 * @Create: 2026/11/20 11:11
 */
public class Code07_BSNearRight {

    // 有序数组上，找到最右边等于 value 的下标，如果不存在返回 -1
    public static int nearestIndex(int[] arr, int value) {
        if (arr == null || arr.length == 0) {
            return -1;
        }
        int left = 0;
        int right = arr.length - 1;
        int ans = -1;
        while (left <= right) {
            int mid = left + ((right - left) >> 1);
            if (arr[mid] == value) {
                ans = mid;
                left = mid + 1;
            } else if (arr[mid] > value) {
                right = mid - 1;
            } else {
                left = mid + 1;
            }
        }
        return ans;
    }

    public static void main(String[] args) {
        int[] arr = {1, 2, 3, 3, 3, 6, 7, 8, 9, 10};
        System.out.println(nearestIndex(arr, 3));
    }
}
