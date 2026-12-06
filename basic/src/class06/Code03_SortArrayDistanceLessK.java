package class06;

import java.util.Arrays;
import java.util.PriorityQueue;

/**
 * @ClassName: Code03_SortArrayDistanceLessK
 * @Package: class06
 * @Description: 已知一个几乎有序的数组。几乎有序是指，如果把数组排好顺序的话，每个元素移动的距离一定不超过k，并且k相对于数组长度来说是比较小的。
 * 请选择一个合适的排序策略，对这个数组进行排序。
 * <p>
 * 核心观察：排好序后落在 0 号位的全局最小值，移动距离不超过 k，原下标最远在 k，
 * 所以它一定藏在前 k+1 个元素里；同理 i 号位的正确答案原下标落在 [i-k, i+k]。
 * 于是只需一个容量 k+1 的小根堆当"滑动候选窗口"，不必让全部 N 个元素互相比较。
 * 口诀：先进 k+1 个，弹一个补一个；堆顶就是下一个该归位的人。
 * <p>
 * 现实类比：医院叫号——每个病人最多站错 k 个位置，导诊台只把眼前 k+1 个人
 * 登记进优先级队列，每次叫最急的（堆顶），叫走一个就从队伍后面补登记一个，
 * 窗口始终罩住"下一位正确答案"的全部候选。
 * 失真边界：窗口能罩住候选靠的是"站错不超过 k"这一承诺；完全乱序的数组没有这承诺，用此法会漏人。
 * <p>
 * 时间 O(N log k)：每个元素恰好入堆、出堆各一次，堆规模始终不超过 k+1；额外空间 O(k)。
 * 对比直接 Arrays.sort 的 O(N log N)，k 远小于 N 时更划算。
 *
 * @Author HGL
 * @Create: 2026/12/1 16:08
 */
public class Code03_SortArrayDistanceLessK {

    /**
     * 升序排序。一步推导：小根堆堆顶是窗口最小值，从左往右依次弹出归位，产出自然升序。
     * 不变量：准备写 i 号位时，堆里恰好是原下标 [i, min(i+k, N-1)] 的元素；
     * i 号位正确答案的原下标在 [i-k, i+k]，其中小于 i 的已被前面弹走，剩下的全在堆里，不会漏。
     */
    public static void sortArrayDistanceLessK(int[] arr, int k) {
        if (arr == null || arr.length < 2 || k <= 0) {
            return; // 空/单元素天然有序；k=0 即谁都没动过，已经有序
        }
        PriorityQueue<Integer> heap = new PriorityQueue<>(); // 默认小根堆：要从小到大产出，堆顶必须是最小值
        int index = 0;
        // 灌满初始窗口：前 k+1 个（下标 0..k）。写 k-1 只装 k 个会漏掉下标 k——
        // 最小值恰好站错满 k 步时弹错人（实测反例 [2,3,1], k=2 输出 [2,1,3]）；
        // Math.min 兜底 k >= 数组长度时装完全部即止，防越界
        for (; index <= Math.min(arr.length - 1, k); index++) {
            heap.add(arr[index]);
        }
        int i = 0;
        for (; index < arr.length; i++, index++) {
            arr[i] = heap.poll();  // 弹窗口最小值，归位到 i
            heap.add(arr[index]);  // 补一个新人，窗口右移罩住 i+1 号位的候选；
                                   // 此刻 index = i+k+1 > i，读的不是刚被覆盖的格子
        }
        while (!heap.isEmpty()) {
            arr[i++] = heap.poll(); // 收尾：右边没新人可补了，把堆里剩的依次弹完
        }
    }

    public static void main(String[] args) {
        // ① 历史 bug 回归关卡：最小值恰好站错满 k 步，专打初始窗口 k-1 的差一缺陷
        int[] regress = {2, 3, 1};
        sortArrayDistanceLessK(regress, 2);
        if (!Arrays.equals(regress, new int[]{1, 2, 3})) {
            System.out.println("回归反例 [2,3,1] k=2 失败: " + Arrays.toString(regress));
            return;
        }
        System.out.println("回归反例 [2,3,1] k=2 通过");

        // ② 边界关卡：null / 空 / 单元素 / 全相同 / k=0 / k>=N，随机样本难恰好凑齐，先手动补测
        int[][] boundaries = {null, {}, {5}, {7, 7, 7, 7, 7}, {1, 2}, {2, 1}, {3, 2, 1}};
        int[] ks = {1, 1, 1, 2, 0, 1, 5}; // 与 boundaries 一一对应；k=0 的承诺是输入已有序，{2,1} 只能配 k>=1；k>=N 退化为整堆排序
        for (int b = 0; b < boundaries.length; b++) {
            if (!check(boundaries[b], ks[b])) {
                System.out.println("边界用例失败, k=" + ks[b] + ":");
                Code02_Heap.printArray(boundaries[b]);
                return;
            }
        }

        // ③ 随机对拍：合法"几乎有序"样本 vs Arrays.sort，两个生成器每轮随机二选一补盲区
        int testTime = 500000;
        int maxSize = 100;
        int maxValue = 100;
        boolean succeed = true;
        for (int t = 0; t < testTime; t++) {
            int n = (int) (Math.random() * (maxSize + 1));
            int k = (int) (Math.random() * (n + 3)); // 0..n+2，覆盖 k=0 与 k>=N（课程版 k 取 [1,maxSize] 抽不中 0）
            int[] arr = Math.random() < 0.5
                    ? generateNearlySortedArray(n, k, maxValue)   // 窗口洗牌版：能造多元环
                    : randomArrayNoMoveMoreK(n, k, maxValue);     // 单次交换版：能造跨窗口边界交换
            if (!check(arr, k)) {
                succeed = false;
                System.out.println("对拍失败! n=" + n + ", k=" + k);
                Code02_Heap.printArray(arr);
                break;
            }
        }
        System.out.println(succeed ? "Nice!" : "Fucking fucked!");
    }

    /**
     * 对拍：被测方法 vs Arrays.sort（绝对正确方法，慢点没关系，对就行）。
     * 注意 check 会原地修改传入数组，失败留样要在调用前拷贝。
     */
    private static boolean check(int[] arr, int k) {
        if (arr == null) { // null 只要求不抛异常
            sortArrayDistanceLessK(null, k);
            return true;
        }
        int[] right = Code02_Heap.copyArray(arr);
        Arrays.sort(right); // 标准答案：升序
        int[] a = Code02_Heap.copyArray(arr);
        sortArrayDistanceLessK(a, k);
        return Code02_Heap.isEqual(a, right);
    }

    /**
     * 合法样本生成器。口诀：先排好序，再在互不重叠的 k+1 窗口内部洗牌。
     * 为什么这样生成：窗口长 k+1，内部任意置换的最大位移恰为 k，天然满足题目承诺；
     * 若直接对整个随机数组洗牌，位移会超 k，拿非法输入去测是无效测试。
     * k=0 时不洗牌（谁都不许动）；k>=n-1 时只有一个窗口，退化为全数组洗牌。
     */
    public static int[] generateNearlySortedArray(int n, int k, int maxValue) {
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) {
            arr[i] = Code02_Heap.generateRandomValue(maxValue);
        }
        Arrays.sort(arr);
        if (k <= 0) {
            return arr; // k=0：位移为 0，必须原样有序
        }
        for (int start = 0; start < n; start += k + 1) {
            int end = Math.min(start + k, n - 1); // 窗口 [start, end]，长度 <= k+1
            for (int i = end; i > start; i--) {   // 窗口内 Fisher-Yates，每个位置等概率
                int j = start + (int) (Math.random() * (i - start + 1)); // 区间 [start, i]，+1 让 i 自己也抽得中
                int tmp = arr[i];
                arr[i] = arr[j];
                arr[j] = tmp;
            }
        }
        return arr;
    }

    /**
     * 课程版生成器，与窗口洗牌版互补。口诀：排序后每个位置最多换一次，isSwap 标记防二次参与。
     * 位移承诺的依据：每个元素至多参与一次交换，且 j - i <= k，单次移动距离不超 k。
     * 覆盖差异：能造出跨窗口边界的交换（窗口版造不出），但造不出多元环（如 [2,3,1] 的 3-环）。
     */
    public static int[] randomArrayNoMoveMoreK(int n, int k, int maxValue) {
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) {
            arr[i] = Code02_Heap.generateRandomValue(maxValue);
        }
        Arrays.sort(arr); // 先排好序，后面只做受限交换
        boolean[] isSwap = new boolean[n]; // isSwap[i]=true 表示 i 位置已参与过交换
        for (int i = 0; i < n; i++) {
            // j 落在 [i, min(i+k, n-1)]：偏移 0..k，Math.min 防越界
            int j = Math.min(i + (int) (Math.random() * (k + 1)), n - 1);
            if (!isSwap[i] && !isSwap[j]) { // 双方都没换过才换，保证每元素至多动一次
                isSwap[i] = true;
                isSwap[j] = true;
                int tmp = arr[i];
                arr[i] = arr[j];
                arr[j] = tmp;
            }
        }
        return arr;
    }

    /*
     * 草稿对照（原 main 思路，已废弃）：为什么"随机数组 + isSorted"这套对拍不行？
     * 1. generateRandomArray 生成完全乱序数组，位移远超 k，违反题目承诺——
     *    被测方法漏排是合法行为，拿非法输入去测，报错了也分不清是方法错还是输入错；
     * 2. isSorted 只验"有序"不验"还是原来那些数"，丢元素/改值后依然有序，照样全绿；
     *    必须逐位对照 Arrays.sort 的标准答案（见上方 check）。
     * 3. 附注：k 取 [1, n] 永远抽不中 k=0，边界要手动补测（见上方边界关卡）。
     */
}
