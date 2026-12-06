package class05;

import java.util.Arrays;

/**
 * @ClassName: Code02_PartitionAndQuickSort
 * @Package: class05
 * @Description: 荷兰国旗分区（快排的分区引擎）：两路 [≤ p | > p] 与三路 [< p | == p | > p]；只负责切分并返回边界，排序由调用方递归
 * @Author HGL
 * @Create: 2026/11/30 9:06
 */
public class Code02_PartitionAndQuickSort {

    /**
     * 交换 arr[i] 与 arr[j]
     * <p>
     * 为什么不用异或交换（a ^= b; b ^= a; a ^= b）：i == j 时同一个位置会被清零。
     * 下面两个分区里 self-swap 很常见（如 index == less + 1 时），临时变量版本才安全
     */
    private static void swap(int[] arr, int i, int j) {
        int tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
    }

    /**
     * 两路分区（荷兰国旗简化版）：以 arr[R] 为枢轴，把 arr[L..R] 分成 [≤ p | > p] 两段
     * <p>
     * 口诀：小的过来贴左边，大的原地不挪窝
     * <p>
     * 两根指针：
     * - lessEqual：≤ 区右端（闭），初值 L - 1 表示空区；下一个 ≤ p 的元素落在 lessEqual + 1
     * - index    ：当前检查位置，从左往右扫一遍
     * <p>
     * 关键一帧：index 走到 R 时，arr[R] <= arr[R] 恒真，枢轴自己也被换进 ≤ 区，
     * 所以循环结束时枢轴恰好停在 lessEqual 上——返回值既是 ≤ 区右边界，也是枢轴的最终下标
     * <p>
     * 为什么不满足于两路：≤ p 里没有再按 == p 细分，大量重复值会被甩进同一侧，
     * 下一轮还要重新比较；三路把它们聚成一段，一次归位后整段跳过（全相同数组一趟排完）
     * <p>
     * 时间 O(R - L + 1)，空间 O(1)
     *
     * @param arr 待分区数组
     * @param L   区间左边界（含）
     * @param R   区间右边界（含），同时是枢轴位置
     * @return ≤ p 区右边界，也是枢轴的最终下标；L > R 时返回 -1
     */
    public static int partitionByTwoWay(int[] arr, int L, int R) {
        if (L > R) { // 当前区域无效
            return -1;
        }
        if (L == R) { // 当前区域只有一个元素
            return L;
        }

        int lessEqual = L - 1; // 小于等于区域的右边界
        int index = L; // 当前元素的索引
        while (index <= R) {
            if (arr[index] <= arr[R]) {
                // 枢轴为 R，当前元素小于等于枢轴，交换当前元素和小于等于区域的下一个位置
                swap(arr, index, lessEqual + 1);
                // 小于等于区域右边界右移
                lessEqual++;
            }
            index++;
        }
        return lessEqual;
    }

    /**
     * 三路分区（荷兰国旗）：以 arr[R] 为枢轴，把 arr[L..R] 分成 [< p | == p | > p] 三段，
     * 返回 == 区的左右端点
     * <p>
     * 口诀：小于左甩，大于右甩，等于原地留守
     * <p>
     * 枢轴的处理——排除的是“位置”，不是“值”：
     * arr[R] 从循环开始到结束从不被写入（所有 swap 目标最大为 more - 1 ≤ R - 1），
     * 它只是“寄存”在队尾，每次比较都在读它的值；循环结束后才用 swap(arr, more, R) 归位
     * <p>
     * 三根指针（初值都取“可写区外侧一格”）：
     * - less ：< p 区右端（闭），初值 L - 1，下一个 < p 元素落在 less + 1
     * - more ：> 区左端（闭），同时兼任“未检查区右端 + 1”；初值取 R 而不是 R + 1——
     * R 那格住着枢轴，> 区第一块地砖只能从 R - 1 开始，而分支是“先 more-- 再写”，
     * 初值若为 R + 1，第一次落点就是 R，会把枢轴换走
     * - index：当前检查位置，与 more 配合：未检查区 = [index, more - 1]，每轮至少缩一格
     * <p>
     * 循环不变量（每帧都成立）：
     * [L..less] < p   [less+1..index-1] == p   [more..R-1] > p   [index..more-1] 未检查
     * <p>
     * 逐帧推演 arr = [2, 1, 2]，L = 0，R = 2，枢轴 p = 2：
     * <pre>
     * 帧  index  arr[index]  分支                    less  more  arr
     * 1   0      2           == p，原地留守            -1    2    [2,1,2]   ← 这个 2 是未来 == 区成员
     * 2   1      1           < p，换到 less+1=0         0    2    [1,2,2]
     * 3   2      —           index == more = 2，停      0    2    [1,2,2]
     * 4   —      —           swap(more=2, R=2)，枢轴补位  0    2    [1,2,2]
     * </pre>
     * 返回 {less + 1, more} = {1, 2}：下标 1 是留守的 2，下标 2 是枢轴
     * <p>
     * 为什么 > p 分支 index 不前进：换过来的 arr[more-1] 是刚进入视野的未知元素，
     * 必须原地重看；而 < p 分支换回来的是 == 区的元素（已确认过），所以能放心前进
     * <p>
     * 时间 O(R - L + 1)（index 与 more 合计走一遍），空间 O(1)
     *
     * @param arr 待分区数组
     * @param L   区间左边界（含）
     * @param R   区间右边界（含），同时是枢轴位置
     * @return == 区的左右端点 {eqLeft, eqRight}；L > R 返回 {-1, -1}，L == R 返回 {L, R}
     */
    public static int[] partitionByThreeWay(int[] arr, int L, int R) {
        if (L > R) {
            return new int[]{-1, -1}; // 空区间，调用方据此不再递归
        }
        if (L == R) {
            return new int[]{L, R};   // 单元素天然就位，== 区就是它自己
        }
        int less = L - 1;   // < p 区右端（闭），L - 1 = 左外侧一格
        int more = R;       // > 区左端；R 是枢轴的寄存器，> 区只能从 R - 1 开始铺
        int index = L;      // 当前检查位置
        while (index < more) {              // index == more 时未检查区为空，停
            if (arr[index] < arr[R]) {
                // < p：换到 < 区下一格；换回来的已在 == 区确认过，可放心前进
                swap(arr, index, less + 1);
                less++;
                index++;
            } else if (arr[index] == arr[R]) {
                index++;                    // == p：原地留守，它就是未来 == 区的成员
            } else if (arr[index] > arr[R]) {
                // > p：从 > 区前沿换一个未知元素过来，index 不前进，下一帧重新看
                swap(arr, index, more - 1);
                more--;
            }
        }
        // 枢轴归位：more 是 > 区第一格（也是 == 区右端 + 1），把枢轴从队尾换进来补位
        swap(arr, more, R);
        // == 区 = [less + 1, more]：more - 1 及其左边是循环中原地留守的相等元素，
        // more 是刚补位的枢轴；另两段：< 区 [L, less]，> 区 [more + 1, R]
        return new int[]{less + 1, more};
    }

    public static void quickSortByTwoWay(int[] arr, int L, int R) {
        if (L >= R) {
            return;
        }
        int p = partitionByTwoWay(arr, L, R);
        // 左半 = [L, p-1]：p 上的枢轴已落到最终位置（左边全 ≤ 它，右边全 > 它），不再是待排序元素
        // 反例 (L, p)：枢轴恰好是左半的最大值，下一刀会原样把整个区间送回→区间不缩小→无限递归
        quickSortByTwoWay(arr, L, p - 1);
        quickSortByTwoWay(arr, p + 1, R);
    }

    public static void quickSortByThreeWay(int[] arr, int L, int R) {
        if (L >= R) {
            return;
        }
        int[] p = partitionByThreeWay(arr, L, R);
        quickSortByThreeWay(arr, L, p[0] - 1);
        quickSortByThreeWay(arr, p[1] + 1, R);
    }

    public static void quickSort(int[] arr) {
        if (arr == null || arr.length < 2) {
            return;
        }
        process(arr, 0, arr.length - 1);
    }

    private static void process(int[] arr, int L, int R) {
        if (L >= R) {
            return;
        }
        swap(arr, L + (int) (Math.random() * (R - L + 1)), R);
        int[] partition = partitionByThreeWay(arr, L, R);
        process(arr, L, partition[0] - 1);
        process(arr, partition[1] + 1, R);
    }

    public static void main(String[] args) {
        // 1. 随机对拍：三个版本各拿一份拷贝，与 Arrays.sort 四方比对
        int testTime = 5000; // 测试次数
        int maxSize = 100;   // 数组最大长度
        int maxValue = 100;  // 数组元素最大值
        boolean succeed = true;
        for (int i = 0; i < testTime && succeed; i++) {
            succeed = checkAllVersions(generateRandomArray(maxSize, maxValue));
        }
        System.out.println(succeed
                ? "随机对拍通过：" + testTime + " 轮，两路 / 三路 / 随机版均与 Arrays.sort 一致"
                : "随机对拍失败，已打印出错现场");

        // 2. 针对性用例：随机数组撞不到的结构化输入，手动构造补齐
        int n = 50;
        int[] up = new int[n];     // 严格递增：固定基准的最坏输入，分区退化成 1 : n-1
        int[] down = new int[n];   // 严格递减：同上
        int[] flat = new int[n];   // 全相同：三路分区的主场，两路版会退化 O(n²)
        for (int i = 0; i < n; i++) {
            up[i] = i;
            down[i] = n - 1 - i;
            flat[i] = 7;
        }
        boolean boundaryOk = true;
        boundaryOk &= checkAllVersions(up);     // 用 &= 而非 &&：三个用例都要跑，不短路
        boundaryOk &= checkAllVersions(down);
        boundaryOk &= checkAllVersions(flat);
        System.out.println(boundaryOk
                ? "针对性用例通过：有序 / 逆序 / 全相同"
                : "针对性用例失败，已打印出错现场");
    }

    /**
     * 一次完整对拍：三个快排版本各拿一份拷贝，与 Arrays.sort 的答案逐位比较
     * <p>
     * 为什么必须各复制一份：三个版本都是原地排序，共享同一个数组会让后跑的版本
     * 在别人排好的结果上干活，等于开卷考试，测不出任何东西
     * <p>
     * 失败时打印完整现场：原始输入 + 三位考生答卷 + 标准答案，缺一不可——
     * 只报“失败”等于没测，现场才能拿去单独复现和逐帧手推
     *
     * @param origin 原始数组（本方法内不修改它）
     * @return 三个版本全部正确返回 true
     */
    private static boolean checkAllVersions(int[] origin) {
        int[] arr1 = copyArray(origin);     // 两路版
        int[] arr2 = copyArray(origin);     // 三路固定基准版
        int[] arr3 = copyArray(origin);     // 随机基准版
        int[] expected = copyArray(origin); // 标准答案
        quickSortByTwoWay(arr1, 0, arr1.length - 1);
        quickSortByThreeWay(arr2, 0, arr2.length - 1);
        quickSort(arr3);
        Arrays.sort(expected);
        boolean ok = isEqual(arr1, expected) && isEqual(arr2, expected) && isEqual(arr3, expected);
        if (!ok) {
            System.out.println("出错了！原始数组: " + Arrays.toString(origin));
            System.out.println("两路版结果: " + Arrays.toString(arr1));
            System.out.println("三路版结果: " + Arrays.toString(arr2));
            System.out.println("随机版结果: " + Arrays.toString(arr3));
            System.out.println("正确结果  : " + Arrays.toString(expected));
        }
        return ok;
    }

    /**
     * 对数器 · 比对：逐位相等才算通过，null 只和 null 相等
     * <p>
     * 四道关卡，顺序不能换：
     * 1. 一空一非空 → 不等（先挡 null，后面才能安全取 length）
     * 2. 两个都 null → 相等
     * 3. 长度不同 → 不等（长度一致才能放心逐位比）
     * 4. 逐位比较，发现不同立刻返回（早退，不数完）
     * <p>
     * 比的是“完全相等”而不是“元素相同”：排序对拍场景里正确结果必然逐位一致，
     * 不需要再做多重集判断
     *
     * @param arr1 数组 1
     * @param arr2 数组 2
     * @return 完全相等返回 true
     */
    private static boolean isEqual(int[] arr1, int[] arr2) {
        // 第一步挡 null：一空一非空直接不等，否则下一步取 length 会 NPE
        if ((arr1 == null && arr2 != null) || (arr1 != null && arr2 == null)) {
            return false;
        }
        if (arr1 == null && arr2 == null) {
            return true;
        }
        // 长度不同直接判死，循环里就不用再担心越界
        if (arr1.length != arr2.length) {
            return false;
        }
        for (int i = 0; i < arr1.length; i++) {
            if (arr1[i] != arr2[i]) {
                return false;   // 早退：发现第一处不同就没必要继续比
            }
        }
        return true;
    }

    private static int[] copyArray(int[] arr1) {
        int[] arr2 = new int[arr1.length];
        for (int i = 0; i < arr1.length; i++) {
            arr2[i] = arr1[i];
        }
        return arr2;
    }

    private static int[] generateRandomArray(int maxSize, int maxValue) {
        // 生成随机数组，长度随机，值随机 长度区间 [0, maxSize]，值区间 [-maxValue, maxValue]
        int[] arr = new int[(int) (Math.random() * (maxSize + 1))];
        for (int i = 0; i < arr.length; i++) {
            // rand * (2*maxValue + 1) 取到 [0, 2*maxValue] 共 2*maxValue+1 个整数，减 maxValue 后对称落在 [-maxValue, maxValue]
            arr[i] = (int) (Math.random() * (2 * maxValue + 1)) - maxValue;
        }
        return arr;
    }
}
