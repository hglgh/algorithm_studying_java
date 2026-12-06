package class04;

/**
 * @ClassName: Code01_MergeSort
 * @Package: class04
 * @Description:
 * @Author HGL
 * @Create: 2026/11/27 9:44
 */
public class Code01_MergeSort {

    public static void mergeSortRecursive(int[] arr) {
        if (arr == null || arr.length < 2) {
            return;
        }
        // 辅助数组只申请一次，整趟排序的所有 merge 共用；长度取 N，保证任意 [left, right] 区间都装得下
        int[] help = new int[arr.length];
        process(arr, help, 0, arr.length - 1);
    }

    // help 从入口一路传到递归深处，就是为了每次 merge 都复用同一块内存，不再反复 new 小数组
    private static void process(int[] arr, int[] help, int left, int right) {
        // base case
        if (left == right) {
            return;
        }
        int mid = left + ((right - left) >> 1);
        process(arr, help, left, mid);
        process(arr, help, mid + 1, right);
        merge(arr, help, left, mid, right);
    }

    /**
     * 合并两个相邻的有序段：左段 [left, mid]，右段 [mid + 1, right]。
     * <p>
     * help 由调用方提供并复用，下标与 arr 对齐（同样用 [left, right] 这一段），
     * 写回时就能整段搬运；每次合并都是先覆盖再读取，所以复用前不需要清零。
     */
    private static void merge(int[] arr, int[] help, int left, int mid, int right) {
        int index = left; // 辅助数组的索引，和 arr 用同一套下标
        int p1 = left; // 左段的起始位置
        int p2 = mid + 1; // 右段的起始位置
        while (p1 <= mid && p2 <= right) {  // 当前左段和右段都有剩余元素时
            help[index++] = arr[p1] <= arr[p2] ? arr[p1++] : arr[p2++]; // 将较小的元素放入辅助数组
        }
/*        if (p1 > mid) {
            while (p2 <= right) {
                help[index++] = arr[p2++];
            }
        } else {
            while (p1 <= mid) {
                help[index++] = arr[p1++];
            }
        }*/
        while (p1 <= mid) {
            help[index++] = arr[p1++];
        }
        while (p2 <= right) {
            help[index++] = arr[p2++];
        }

        // help[left..right] 已是合并后的有序结果，整段搬回 arr；System.arraycopy 是内存块拷贝，比 for 循环更快
        System.arraycopy(help, left, arr, left, right - left + 1);
    }

    /**
     * 非递归版归并排序（自底向上）：不借递归栈，用"步长翻倍"的循环模拟递归的拆解过程。
     * <p>
     * 口诀：从"单人成组"起步，两两合并，步长翻倍。
     * <p>
     * 原理：递归版是把整个数组对半劈开，劈到只剩一个元素（天然有序）再往回合；
     * 非递归版反过来执行——先把相邻的 1 个元素看成有序段两两合并，
     * 再按 2 个、4 个、8 个的段长继续两两合并，直到整段覆盖整个数组。
     * 两者做的是同一批 merge，只是执行顺序从"从上往下劈"换成了"从下往上滚"。
     * <p>
     * 时间复杂度 O(N log N)：共 log N 轮，每轮所有 merge 加起来只扫 O(N) 个元素；
     * 额外空间 O(N)：辅助数组在入口处只申请一次，之后每轮每对 merge 都复用它。
     */
    public static void mergeSortIterative(int[] arr) {
        if (arr == null || arr.length < 2) {
            return;
        }
        int N = arr.length;
        // 辅助数组只申请一次（长度 N），后面每个 step 的每一对 merge 都复用它，避免反复 new 小数组触发 GC
        int[] help = new int[N];
        // step 是"当前认为已有序的段长"：初始为 1（单个元素天然有序），每轮翻倍 1->2->4->8...
        for (int step = 1; step < N; step <<= 1) {
            // left 是这一对要合并的"左段起点"，每合并完一对就跳过两段：(left += step * 2 这是下次 merge 的 left)
            // 条件为什么是 left < N - step 而不是 left < N：
            // 右段的起点是 mid + 1 = left + step，必须落在数组内才谈得上合并；
            // 写成 left < N 的话，left 逼近 N 时 mid 会越过数组尾部，merge 里访问 arr[p1] 直接越界
            for (int left = 0; left < N - step; left += step * 2) {
                int mid = left + step - 1; // 左段是 [left, mid]，长度恰好 step
                // 右段是 [mid + 1, right]，可能凑不满 step（数组尾巴），所以和 N - 1 取较小值截断
                int right = Math.min(left + step * 2 - 1, N - 1);
                merge(arr, help, left, mid, right);
            }
            // 本轮合并完，step 即将翻倍；若 step > N / 2，则下一步长 2 * step >= N，
            // 连"左段 + 右段"都凑不齐，后面几轮无事可做，直接收工；
            // 顺带把 step <<= 1 挡在溢出之前（超大数组上 step 左移可能翻成负数导致死循环）
            if (step > N / 2) {
                break;
            }
        }
    }

    /**
     * 非递归归并排序（while 对照写法）：外层步长翻倍，内层用 while 逐对合并。
     * <p>
     * 和 mergeSortIterative 是同一件事的另一种写法：
     * for 版用 left < N - step 在入口处控住循环，while 版则先进去、发现没右段再 break。
     * <p>
     * 口诀：步长翻倍、两两合并；右段不够、本轮收工。
     */
    public static void mergeSortIterative2(int[] arr) {
        if (arr == null || arr.length < 2) {
            return;
        }
        int N = arr.length;
        int[] help = new int[N]; // 同前一版：辅助数组只申请一次，所有 merge 复用
        for (int step = 1; step < N; step <<= 1) {
            int left = 0;
            while (left < N) {
                int mid = left + step - 1; // 左段是 [left, mid]
                // 右段从 mid + 1 开始；mid + 1 >= N 说明右段不存在，只剩一段无需合并，本轮直接收工。
                // 注意不能写成 mid > N：mid == N 时拦不住（如 N=5, step=2, left=4），merge 会读到 arr[N] 越界
                if (mid + 1 >= N) {
                    break;
                }

                // 右段从 mid + 1 开始、长度最多 step，所以终点 = (mid + 1) + step - 1 = mid + step，再夹回数组尾部
                int right = Math.min(mid + step, N - 1);
                merge(arr, help, left, mid, right);
                left += step * 2; // 跳过刚合并完的一对段，去下一对
            }
            // 同前一版：下一轮 2 * step >= N，无事可做，顺带挡住 step 左移溢出
            if (step > N / 2) {
                break;
            }
        }
    }
}
