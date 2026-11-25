package class02;

/**
 * @ClassName: Code01_Swap 交换两个数的值
 * @Package: class02
 * @Description: 如何不用额外变量交换两个数的值
 * @Author HGL
 * @Create: 2026/11/23 10:43
 */
public class Code01_Swap {
    // 不用第三变量，靠 a^b^b=a：记原值为 a0、b0，每行都写出此刻 a、b 的状态
    // 坑: 参数是副本，方法内换完调用方不变; 对数组同一下标 i==j 会清零
    public static void swap(int a, int b) {
        a = a ^ b; // 此时 a = a0^b0，b = b0
        b = a ^ b; // 此时 a = a0^b0，b = (a0^b0)^b0 = a0    b0 自己抵消掉
        a = a ^ b; // 此时 a = (a0^b0)^a0 = b0，b = a0       原 a 自己抵消掉
        System.out.println("a = " + a + ", b = " + b);
    }

    public static void swap2(int[] arr, int i, int j) {
        if (i == j) { // 同一格时两步里的 v=v^v 会把唯一原值盖成 0，后面只会 0^0=0，直接返回
            return;
        }
        arr[i] = arr[i] ^ arr[j];
        arr[j] = arr[i] ^ arr[j];
        arr[i] = arr[i] ^ arr[j];
    }

    public static void main(String[] args) {
        swap(1, 2);

        int[] arr = {1, 2, 3, 4, 5};
        swap2(arr, 1, 2);
        for (int i : arr) {
            System.out.print(i + " ");
        }
        System.out.println();
        swap2(arr, 4,4);
        for (int i : arr) {
            System.out.print(i + " ");
        }
    }
}
