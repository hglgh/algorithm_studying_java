package class02;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName: Code02_EvenTimesOddTimes
 * @Package: class02
 * @Description:
 * 1. 一个数组中有一种数出现了奇数次，其他数都出现了偶数次，怎么找到并打印这种数？
 *      例如：数组[1, 2, 2, 1, 3, 3, 3, 4, 4, 4, 4]中，数字 3 出现了 3 次(奇数次)，
 *      数字 1、2 各出现 2 次，数字 4 出现 4 次(都是偶数次)。因此，输出 3。
 * <p>
 * 2. 一个数组中有两种数出现了奇数次，其他数都出现了偶数次，怎么找到并打印这两种数？
 *
 * @Author HGL
 * @Create: 2026/11/23 11:16
 */
public class Code02_EvenTimesOddTimes {
    // 方法1：使用 HashMap(哈希表统计)
    public static int findOddTimes(int[] arr) {
        Map<Integer, Integer> map = new HashMap<>();
        for (int num : arr) {
            if (map.containsKey(num)) {
                map.put(num, map.get(num) + 1);
            } else {
                map.put(num, 1);
            }
        }
        for (int key : map.keySet()) {
            if (map.get(key) % 2 != 0) {
                return key;
            }
        }
        return -1;
    }

    // 方法2：使用位运算(异或运算)，时间 O(n)、额外空间 O(1)
    // 依据三条性质：a^a=0 相同抵消、a^0=a 不影响、交换律/结合律可任意重排
    // 把整个数组重排成相邻配对(以上述数组为例)：
    //   (1^1) ^ (2^2) ^ (3^3) ^ 3 ^ (4^4) ^ (4^4) = 0 ^ 0 ^ 0 ^ 3 ^ 0 ^ 0 = 3
    // 偶数次的数配成对全部抵消成0，奇数次的那个抵消完还剩一个，所以全异或的结果就是它
    // 逐帧 res (依次读 1,2,2,1,3,3,3,4,4,4,4)：1 -> 3 -> 1 -> 0 -> 3 -> 0 -> 3 -> 7 -> 3 -> 7 -> 3
    // 与方法1对比：时间都是 O(n)，但哈希表要 O(n) 额外空间，异或版只要 O(1)
    public static int findOddTimes2(int[] arr) {
        int res = 0; // 借 0^x=x 完成初始化，第一次读入不用特判
        for (int num : arr) {
            res ^= num;
        }
        return res;
    }

    // 怎么把一个int类型的数，提取出最右侧的1来
    // 例：12=1100 -> 0100=4，只保留最右那个1，其余位全清零
    // 原理(设最右的1在位置k，右边有k个0)：
    //   ~num      位置k变0，右边k个0全变1
    //   ~num+1    右边的1全部进位归0，进位正好落在位置k，把它变回1
    //   num & -num 位置k左边的位在~num里与原值相反，相与必为0，于是只剩位置k这个1
    // -num == ~num+1 是补码的定义，所以 num & (-num) 等价于 num & (~num+1)
    // 例(8位视角) 12=00001100: ~num=11110011 -> +1=11110100 -> 12&-12=00000100=4
    // 用途：把数组按这一位分为两组，可分离两个出现奇数次的数；树状数组的 lowbit 也是它
    public static int getRightestOne(int num) {
        return num & (-num); // -num 由补码定义等于 ~num+1
    }

    // 两个数出现奇数次的版本：先拿到 a^b，再按"a、b 必然不同的那一位"把数组分成两组
    //   1) 全数组异或 = a^b(其他数偶数次全抵消)，记为 eor；因为 a != b 所以 eor != 0
    //   2) 取 eor 最右侧的 1：这一位上 a 和 b 必然一个是 1、一个是 0 (只有这样它们才不会被抵消)
    //   3) 按"这一位是否为 1"分组：a、b 必定分到不同组；其余数都是偶数次，
    //      成对落进同一组，组内照样抵消成 0
    //   4) 两组各自异或，剩下来的就是 a 和 b
    // 例 arr=[1,1,2,2,3,3,3,6,6,6]: eor=3^6=5(101)，rightestOne=1
    //   该位为0的组: 2,2,6,6,6 -> result[0]=6     该位为1的组: 1,1,3,3,3 -> result[1]=3
    //   所以返回 [6,3]，与书写顺序无关，只看 a、b 在该位上是 0 还是 1
    // 注意：返回顺序由分组决定，不保证与原始顺序对应；前提是恰好两个数出现奇数次，
    //      不满足时 eor 可能为 0，两组结果会退化成 0
    public static int[] findTwoOddTimes(int[] arr) {
        // 找到两个奇数次出现的数的异或结果
        int eor = findOddTimes2(arr);
        System.out.println("两个奇数次出现的数的异或结果是：" + eor);
        //此时eor是两个奇数次出现的数的异或结果，肯定不是0，找到最右侧的1
        int rightestOne = getRightestOne(eor);
        int[] result = {0, 0};
        for (int num : arr) {
            if ((num & rightestOne) == 0) {
                result[0] ^= num;
            } else {
                // num & rightestOne != 0：说明 num 在"最右1"那一位上也是 1
                result[1] ^= num;
            }
        }
        return result;
    }

    // 与 findTwoOddTimes 同思路，但只累加"该位为1"的那一组，第二个数用 eor ^ onlyOne 反推：
    //   eor = a^b，onlyOne = a(或b) -> eor ^ onlyOne = (a^b)^a = b，省掉一个累加变量
    // 注意：两者返回顺序相反 —— 本方法返回 [该位为1的数, 该位为0的数]，
    //      findTwoOddTimes 返回 [该位为0的数, 该位为1的数]，调用方不要按下标硬编码
    public static int[] findTwoOddTimes2(int[] arr) {
        int eor = 0; // 全数组异或 = a^b，其他数偶数次全抵消
        for (int num : arr) {
            eor ^= num;
        }
        int rightestOne = getRightestOne(eor); // 取 a、b 必然不同的那一位作分组依据
        int onlyOne = 0;
        for (int num : arr) {
            if ((num & rightestOne) != 0) { // 只累加该位为1的一组，另一组不进循环
                onlyOne ^= num;
            }
        }
        return new int[]{onlyOne, eor ^ onlyOne}; // 第二个数直接反推
    }


    public static void main(String[] args) {
        int[] arr = {1, 2, 2, 1, 3, 3, 3, 4, 4, 4, 4};
        System.out.println(findOddTimes(arr)); // 输出 3
        System.out.println(findOddTimes2(arr)); // 输出 3

        int[] arr2 = {1, 1, 2, 2, 3, 3, 3, 6, 6, 6};
        int[] result = findTwoOddTimes(arr2);
        System.out.println("两个奇数次出现的数：" + result[0] + " " + result[1]); // 输出 6 3
    }
}
