package class02;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

/**
 * @ClassName: Code03_KM
 * @Package: class02
 * @Description: 一个数组中有一种数出现K次，其他数都出现了M次，M > 1, K < M,找到出现了K次的数;要求，额外空间复杂度O(1)，时间复杂度O(N)
 * @Author HGL
 * @Create: 2026/11/23 13:49
 */
public class Code03_KM {

    /**
     * 找出那个"出现 k 次"的数（题设：其他数都恰好出现 m 次，且 1 <= k < m）
     * <p>
     * 思路一句话：把每个数都拆成 32 个二进制位, 逐位统计"这一位上一共有多少个 1"。
     *   其他数每种出现 m 次, 所以它们在任何一位上贡献的 1 都是 m 的整数倍;
     *   把这些 m 的倍数抹掉(取余), 剩下的那点零头就只可能是特殊数的。
     * <p>
     * 例: k=2, m=3, 特殊数=6(二进制 110), 普通数 5(101) 和 3(011) 各出现 3 次
     *   第0位: 6 贡献 0 次, 5 贡献 3 次, 3 贡献 3 次 -> 共 6, 6 % 3 = 0     -> 特殊数这一位是 0
     *   第1位: 6 贡献 2 次, 5 贡献 0 次, 3 贡献 3 次 -> 共 5, 5 % 3 = 2 = k -> 是 1
     *   第2位: 6 贡献 2 次, 5 贡献 3 次, 3 贡献 0 次 -> 共 5, 5 % 3 = 2 = k -> 是 1
     *   拼起来 110 = 6 ✓
     * <p>
     * 时间 O(32*N)=O(N)，额外空间 O(1)(32 长度固定)
     *
     * @param arr: the array
     * @param k:   the K
     * @param m:   the M
     * @return: 出现 k 次的数；若数据不合题设(某位余数既不是 0 也不是 k, 或 0 的个数不是 k)，返回 -1
     */
    public static int findK(int[] arr, int k, int m) {
        int[] count = new int[32];
        // count[i] 记录所有数的第i位出现1的次数
        for (int num : arr) {
            for (int i = 0; i < 32; i++) {
                count[i] += (num >> i) & 1; // (num>>i)&1 取出 num 第 i 位的值(0/1)累加上去
            }
        }
        int res = 0;
        for (int i = 0; i < 32; i++) {
            int rem = count[i] % m; // 抹掉其他数的"m 的整数倍"后, 剩下的零头
            if (rem == 0) {
                continue;           // 抹干净了 -> 特殊数这一位是 0
            }
            if (rem != k) {
                return -1;          // 剩下 1~m-1 却不是 k -> 数据不合题设, 报错
            }
            res |= (1 << i);        // 正好剩 k 个 -> 特殊数这一位是 1
//            res |= ((count[i] % m) << i); // 仅 k==1 时才对；k>1 时余数就是 k(可能占多位)，左移会写坏相邻位，故注掉
        }
        // 位统计算出来是 0, 说明特殊数就是 0(或压根没有特殊数); 而 0 在位层面不留痕迹,
        // 只能退回数组里数一遍 —— 为什么数、为什么它不拖慢复杂度, 都写在 countZero 的注释里
        if (res == 0 && countZero(arr) != k) {
            return -1;
        }
        return res;
    }

    /**
     * 数一数数组里 0 的个数 —— 专门补按位统计看不见 0 的那个洞
     * <p>
     * 为什么 0 要单独数一遍:
     *   按位统计靠"每个数在二进制位上留下多少 1"来认人, 而 0 的 32 位全是 0,
     *   来 1 次和来 100 次留下的痕迹一模一样 —— 都是零, 跟没来过一样。
     *   所以只要位统计算出来 res == 0, 就分不清是下面哪种情况:
     *     1) 特殊数就是 0, 次数刚好 k   -> 合法, 答案就是 0
     *     2) 特殊数就是 0, 次数不是 k   -> 坏数据, 应该报错
     *     3) 数组里根本没有特殊数        -> 坏数据, 应该报错
     *   位上看不出来, 就退一步直接去数组里数: 0 必须正好 k 个, 否则就是坏数据。
     * <p>
     * 为什么它不破坏 O(N):
     *   只有 res == 0 才会调用它; 就算调了, 也只是把数组从头再扫一遍。
     *   总工作量 = 32N(逐位统计) + N(数 0) = 33N, 还是 O(N); 只用了几个计数变量, 空间仍是 O(1)。
     */
    private static int countZero(int[] arr) {
        int count = 0;
        for (int num : arr) {
            if (num == 0) {
                count++;
            }
        }
        return count;
    }

    /**
     * 测试
     */
    public static int test(int[] arr, int k, int m) {
        HashMap<Integer, Integer> map = new HashMap<>();
        for (int num : arr) {
            map.put(num, map.getOrDefault(num, 0) + 1);
        }
        for (int num : map.keySet()) {
            if (map.get(num) == k) {
                return num;
            }
        }
        return -1;
    }

    /**
     * 对数器：随机造一个数组, 里面只有两种角色
     *   特殊数 1 种, 出现 targetTimes 次
     *   普通数 otherKinds 种, 每种都恰好出现 m 次
     * <p>
     * targetTimes 是故意随机的:
     *   50% 概率 = k        -> 合法数据, findK 应该算出特殊数本身
     *   50% 概率 = 1 ~ m-1  -> 故意造的坏数据, findK 应该识别出"不合题设"并返回 -1
     *   两种都要测: 合法数据验"算得对", 坏数据验"看得出数据有问题"
     * <p>
     * 好比打包一个礼盒(数组):
     *   特殊奖品放 targetTimes 份, 每种普通奖品放 m 份
     *   盒子格数 = targetTimes + otherKinds * m, 一格不多一格不少
     * <p>
     * 数值取 [-maxVal, maxVal]: 负数补码高位全是 1, 才能暴露第 31 位/符号位处理的 bug
     *
     * @param maxKinds 数组里不同数的总种数上限(特殊数 + 普通数)，至少为 2
     * @param maxVal   数值绝对值上限，所有数都从 [-maxVal, maxVal] 里取
     * @param k        题目要求的"特殊数出现次数"
     * @param m        每个普通数的出现次数
     * @return: 随机数组(约一半合法、一半不合题设)
     */
    public static int[] getRandomArray(int maxKinds, int maxVal, int k, int m) {
        // 值的取值范围是 [-maxVal, maxVal], 一共 2*maxVal+1 个整数, 抽不出足够的"不同值"就会死循环
        // 按最坏情况 maxKinds 校而不按随机出的种数校: 否则同一组参数会时抛时不抛, 更难排查
        if (maxKinds < 2) {
            throw new IllegalArgumentException("maxKinds 至少为 2: 至少要有 1 个特殊数 + 1 种普通数");
        }
        int distinct = 2 * maxVal + 1;
        if (maxKinds > distinct) {
            throw new IllegalArgumentException(
                    "值域不足: maxVal=" + maxVal + " 只有 " + distinct + " 个不同整数, 但 maxKinds=" + maxKinds + " 需要 " + maxKinds + " 个");
        }

        // 1. 特殊数出现几次(一半合法一半故意非法), 以及它是谁
        int targetTimes = Math.random() < 0.5
                ? k                                     // 合法: 正好 k 次
                : (int) (Math.random() * (m - 1)) + 1;  // 非法: 1 ~ m-1 次, 永远取不到 k
        // 特殊数可以直接取 0: findK 末尾会专门数一遍 0 的个数, 补上按位统计看不见 0 的盲区,
        // 所以"0 出现次数不对"这种坏数据也能被识别, 这里不必回避 0
        int target = randomVal(maxVal);

        // 2. 普通数有几种(至少 1 种, 否则"其他数都出现 m 次"就没人了)
        // 取 [1, maxKinds-1] 而不是 [1, maxKinds]: 加上特殊数后总种数不能突破 maxKinds 这个上限
        int otherKinds = (int) (Math.random() * (maxKinds - 1)) + 1;

        // 3. 一次把空间分到位: 特殊数 targetTimes 格 + 每种普通数 m 格
        int[] arr = new int[targetTimes + otherKinds * m];
        int index = 0;
        for (int i = 0; i < targetTimes; i++) {
            arr[index++] = target;
        }

        // 4. 逐个挑普通数, 每个都填 m 个; 用过的值不能再用, 否则两种数会被合并统计
        HashSet<Integer> used = new HashSet<>();
        used.add(target);
        for (int kind = 0; kind < otherKinds; kind++) {
            int cur;
            do {
                cur = randomVal(maxVal);
            } while (used.contains(cur)); // 重了就重抽
            used.add(cur);
            for (int i = 0; i < m; i++) {
                arr[index++] = cur;
            }
        }

        // 5. 打乱位置: 次数信息不变, 顺序随机了才能证明 findK 和数的位置无关
        shuffle(arr);
        return arr;
    }

    /**
     * 打乱数组位置(Fisher-Yates 洗牌)
     * 第 i 位只和"i 及它后面"的位置交换, 每种排列才是等概率的
     * (若跟整个数组任意位置换, n^n 条路径除不尽 n! 种排列, 分布会偏)
     */
    private static void shuffle(int[] arr) {
        for (int i = 0; i < arr.length; i++) {
            int j = i + (int) (Math.random() * (arr.length - i));
            int tmp = arr[i];
            arr[i] = arr[j];
            arr[j] = tmp;
        }
    }

    // 返回 [-maxVal, maxVal] 的随机整数：两个 [0, maxVal] 的数相减，保证负数也被覆盖
    private static int randomVal(int maxVal) {
        return (int) (Math.random() * (maxVal + 1)) - (int) (Math.random() * (maxVal + 1));
    }

    public static void main(String[] args) {
        int maxKinds = 10;
        int maxVal = 100;
        int testTimes = 100000;
        int max = 9;
        System.out.println("测试开始！");
        boolean success = true; // 用标记区分"跑满 testTimes 全过"和"中途 break", 否则两种结局都打印同一句"测试结束"
        int done = 0;           // 实际跑完的组数, 失败时用来看卡在第几组
        for (int i = 0; i < testTimes; i++) {
            done = i + 1;
            int k;
            int m;
            do {
                k = (int) (Math.random() * max) + 1;
                m = (int) (Math.random() * max) + 1;
            } while (k >= m); // 题目要求 1 <= k < m：k 若是 m 的倍数，count[i] % m 会把目标数的 1 位误判成 0
            int[] arr = getRandomArray(maxKinds, maxVal, k, m);
            int res1 = findK(arr, k, m);
            int res2 = test(arr, k, m);
            if (res1 != res2) {
                success = false;
                System.out.printf("Test failed! 🐶 第 %d 组, arr: %s, k: %d, m: %d, res1: %d, res2: %d%n",
                        done, Arrays.toString(arr), k, m, res1, res2);
                break;
            }
        }
        if (success) {
            System.out.println("测试全部通过！🐾 共 " + done + " 组");
            System.out.println("(其中约一半是故意造的坏数据, 用来验 findK 能返回 -1 报错)");
        } else {
            System.out.println("测试失败, 在第 " + done + " 组中止");
        }
    }
}
