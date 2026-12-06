package class08;

import java.util.Arrays;
import java.util.Stack;

/**
 * @ClassName: Code02_PartitionAndQuickSort
 * @Package: class08
 * @Description: 荷兰国旗分区（两路 / 三路）与三路快速排序；固定基准入口 quickSort(int[])/递归 process，随机基准入口 quickSort3(int[])/递归 process2，显式栈版 quickSort2
 * @Author HGL
 * @Create: 2026/11/18 16:18
 */
public class Code02_PartitionAndQuickSort {

    /**
     * 荷兰国旗 · 两路分区：以最后一个元素为基准 p，把数组分成 [≤ p | > p] 两段
     * <pre>
     * arr = [5, 4, 1, 2, 3]   p = arr[4] = 3
     *
     * 帧   index  arr[index]   判断/动作                        less  arr
     * 1    0      5            5 > 3，跳过                      -1   [5,4,1,2,3]
     * 2    1      4            4 > 3，跳过                      -1   [5,4,1,2,3]
     * 3    2      1            1 ≤ 3，换到 less+1=0              0   [1,4,5,2,3]
     * 4    3      2            2 ≤ 3，换到 less+1=1              1   [1,2,5,4,3]
     * 5    4      3            基准自己 ≤ 自己，换到 less+1=2     2   [1,2,3,4,5]
     * </pre>
     * <p>
     * 现实类比：安检分流。≤ p 的人进左侧通道，每来一个就站到通道末尾的下一位；
     * > p 的人原地不动。lessEqualRight 就是“左通道里最后一个人的位置”，
     * 初值 -1 表示通道还是空的。
     * <p>
     * 三根指针：
     * - index：当前检查的位置，从左往右扫一遍
     * - lessEqualRight：≤ 区最后一个元素的下标（-1 表示空区）
     * - lessEqualRight + 1：下一个 ≤ p 的元素该去的位置
     * <p>
     * 时间 O(N)：index 恰好走 N 步
     * 空间 O(1)：三个整型变量
     * <p>
     * 注意：index 走到末尾（也是基准所在位置）时，基准自己会被换进 ≤ 区，
     * 所以函数结束时“基准的原始位置”已经不是基准了——它只负责分区，
     * 不负责把基准放到最终位置（那是 partition 的事）
     *
     * @param arr 待分区的数组，以 arr[arr.length - 1] 为基准
     */
    public static void splitNumber1(int[] arr) {
        int lessEqualRight = -1;              // ≤ 区右边界，-1 表示空区
        int right = arr.length - 1;           // 基准下标（只用来取基准值）
        // 等价的 for 写法（与下面的 while 完全同构）：
        // for (int i = 0; i < arr.length; i++) {
        //     if (arr[i] <= arr[right]) {
        //         swap(arr, i, lessEqualRight + 1);
        //         lessEqualRight++;
        //     }
        // }
        int index = 0;
        while (index < arr.length) {
            // 注意：index < right 时 swap 的目标 lessEqualRight+1 一定 ≤ index，不会碰到基准；
            // index == right 时条件恒真，正好把基准换进 ≤ 区
            if (arr[index] <= arr[right]) {
                swap(arr, index, lessEqualRight + 1);
                lessEqualRight++;             // ≤ 区扩张一位
            }
            index++;
        }
    }

    /**
     * 荷兰国旗 · 三路分区：以最后一个元素为基准 p，把数组分成 [< p | == p | > p] 三段
     * <p>
     * 为什么从两路升级到三路：两路分区遇到大量重复值时，== p 的元素会被甩进某一侧，
     * 下一轮还要重新比较；三路把它们聚成一段，一次归位后不再参与后续处理
     * （全相同的数组一趟扫完，O(N)）
     * <pre>
     * arr = [3, 5, 3, 1, 3]   p = arr[4] = 3
     *
     * 帧   index  arr[index]   动作                                less  more  arr
     * 1    0      3            == p，index++                        -1    4    [3,5,3,1,3]
     * 2    1      5            > p，换到 --more=3，index 不动        -1    3    [3,1,3,5,3]
     * 3    1      1            < p，换到 ++less=0，index++            0    3    [1,3,3,5,3]
     * 4    2      3            == p，index++                         0    3    [1,3,3,5,3]
     * 5    3      —            index == more，循环结束               0    3    [1,3,3,5,3]
     * 6    —      —            最后一刀 swap(more=3, 4)：基准归位     0    3    [1,3,3,3,5]
     * </pre>
     * <p>
     * 现实类比：安检分三条通道（小于 / 等于 / 大于）。
     * 等于基准的人本来就站在正确的中间通道，原地不动；
     * 小于的去左通道末尾，大于的去右通道最前面（所以右边从 more-1 开始往前长）。
     * <p>
     * 三根指针：
     * - less：< p 区右边界，初值 -1
     * - more：> p 区左边界，初值 N - 1（基准先占住末尾）
     * - index：当前检查位置
     * <p>
     * 关键细节：循环条件写 index < more 而不是 index < N - 1，
     * 因为 more 左侧才是“未检查区”，more 右边已经都是 > p，不用再看；
     * 循环中 swap 的目标最多到 more - 1，始终不会碰到末尾的基准 arr[N-1]
     * <p>
     * 时间 O(N)，空间 O(1)
     *
     * @param arr 待分区的数组，以 arr[arr.length - 1] 为基准
     */
    public static void splitNumber2(int[] arr) {
        // 防御：空数组时 moreEqualLeft = -1，最后一刀 swap(-1, -1) 会越界
        if (arr == null || arr.length < 2) {
            return;
        }
        int N = arr.length;
        int lessEqualRight = -1;          // < p 区右边界
        int moreEqualLeft = N - 1;        // > p 区左边界，基准先占住末尾
        int index = 0;
        while (index < moreEqualLeft) {   // 只扫未检查区，碰到 > 区就停
            if (arr[index] < arr[N - 1]) {
                swap(arr, index, lessEqualRight + 1);
                lessEqualRight++;
                index++;
            } else if (arr[index] > arr[N - 1]) {
                // 换过来的是从未检查过的元素，index 不能前进，要留在原地再看
                swap(arr, index, moreEqualLeft - 1);
                moreEqualLeft--;
            } else {
                index++;                  // == p：留在中间区
            }
        }
        // 最后一刀：把基准从末尾换到 == 区右端，三段同时成立
        swap(arr, moreEqualLeft, N - 1);
    }

    /**
     * 三路分区（快排的引擎）：以 arr[right] 为基准，把 arr[left..right] 分成
     * [< p | == p | > p]，返回 == 区的左右端点
     * <pre>
     * 返回 int[]{eqLeft, eqRight}：== p 的元素全部就位，递归时整段跳过
     * 例：[3,5,3,1,3] (left=0, right=4) → [1,3,3,3,5]，返回 {1, 3}
     * </pre>
     * <p>
     * 三个指针（和 splitNumber2 同构，只是作用在子区间上）：
     * - less：< p 区右边界，初值 left - 1
     * - more：> p 区左边界，初值 right（基准先占住 arr[right]）
     * - index：当前检查位置
     * <p>
     * 三种情况的更新规则，以及“为什么 index 有时不前进”：
     * - arr[index] < p：和 ++less 交换，index 前进。
     *   换过来的是 index 自己或 == p 区的值，已检查过，安全
     * - arr[index] > p：和 --more 交换，index 不动。
     *   换过来的是从未检查过的元素，必须留在原地再看一次
     * - == p：index 前进，元素留在中间区
     * <p>
     * 边界返回值：
     * - left > right：空区间，返回 {-1, -1}（调用方据此不再递归）
     * - left == right：单元素，天然就位，返回 {left, right}
     * <p>
     * 时间 O(right - left + 1)，空间 O(1)
     *
     * @param arr   数组
     * @param left  区间左边界（含）
     * @param right 区间右边界（含），同时是基准值所在位置
     * @return == p 区的左右端点 {eqLeft, eqRight}
     */
    public static int[] partition(int[] arr, int left, int right) {
        // 防御：这两个分支在 quickSort 路径下不会触发（外层已挡 left >= right），
        // 但 partition 是 public，允许被单独调用
        if (left > right) {
            return new int[]{-1, -1};
        }
        if (left == right) {
            return new int[]{left, right};
        }
        int p = arr[right];      // 先把基准存进变量，循环中比较都用 p
        int less = left - 1;     // < p 区右边界，初值 left - 1 表示空区
        int more = right;        // > p 区左边界，基准先占住末尾
        int index = left;
        while (index < more) {
            if (arr[index] < p) {
                swap(arr, ++less, index++); // < p，换到 ++less，index 前进
            } else if (arr[index] > p) {
                // 把未知元素从右区前沿换过来，index 不动，下一帧重新检查
                swap(arr, --more, index); // > p，换到 --more，index 不动
            } else {
                index++;             // == p，留在中间区继续往前
            }
        }
        // 循环结束时：[left..less] < p，[less+1..more-1] == p，[more..right-1] > p，
        // arr[right] 还是基准；把它换到 == 区最右端，三段同时闭合
        swap(arr, more, right);
        return new int[]{less + 1, more}; // == 区的左右端点
    }

    /**
     * 交换 arr[i] 与 arr[j]
     * <p>
     * 为什么不用异或交换（a ^= b; b ^= a; a ^= b）：
     * i == j 时同一个位置会被清零。本文件大量出现 swap(i, i) 的自交换，
     * 用临时变量版本才安全
     */
    public static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    /**
     * 三路快速排序（对外入口）：排好整个数组，调用方只管传数组
     * <p>
     * 为什么拆出入口和 process 两层：
     * - 调用方不需要知道区间边界，传 0 和 arr.length - 1 容易出错
     *   （空数组时右边界是 -1，忘了挡会越界）
     * - process 只关心“排 arr[left..right]”，职责单一，方便递归
     * <p>
     * 时间 O(N log N) 平均 / O(N²) 最坏，空间 O(log N) 期望（递归栈）
     *
     * @param arr 待排序数组，允许 null 和空数组
     */
    public static void quickSort(int[] arr) {
        if (arr == null || arr.length < 2) {
            return;   // null / 空 / 单元素：天然有序，也避免把 right = -1 传下去
        }
        process(arr, 0, arr.length - 1);
    }

    /**
     * 三路快排的递归过程：排好 arr[left..right]，== 区整段跳过
     * <pre>
     * arr = [3, 5, 3, 1, 3] → partition 返回 {1, 3}
     *   → 只递归 [0..0] 和 [4..4]，中间 [1..3] 的 3 再也不参与计算
     *
     * 全相同数组 [7,7,7,7]：一次 partition，== 区覆盖全数组，零递归，O(N)
     * </pre>
     * <p>
     * 递归结构：
     * - 终止：left >= right（0 个或 1 个元素天然有序）
     * - 分解：partition 把区间分成三段，中间 == p 段已就位，不必再排
     * - 递归：只对 < 区和 > 区各调一次 process
     * <p>
     * 复杂度：
     * - 平均 O(N log N)：每层合计处理 N 个元素，期望分 log N 层
     * - 最坏 O(N²)：数组已有序时每次拿最大值当基准，分区成 1 : N-1 退化成链表
     *   （生产中改用随机基准或中位数基准）
     * - 空间 O(log N) 期望 / O(N) 最坏：递归栈
     * - 不稳定：swap 会跨越相等元素
     * <p>
     * 和归并的取舍：
     * - 归并：稳定 + 最坏也 O(N log N)，但要 O(N) 辅助数组
     * - 快排：原地（只要 O(log N) 栈），平均更快，但不稳定、最坏 O(N²)
     * - 三路快排额外擅长“大量重复键”：== 区一次归位，不再参与递归
     * <p>
     * 常见误区：
     * - 递归写成 process(arr, left, p[0])：== 区左端又被包进来，遇到重复值会无限递归
     * - 递归写成 process(arr, p[1], right)：同理，== 区右端必须跳过（用 p[1] + 1）
     * - 丢掉 left >= right 判断：单元素区间会继续分区并越界
     *
     * @param arr   待排序数组
     * @param left  区间左边界（含）
     * @param right 区间右边界（含）
     */
    public static void process(int[] arr, int left, int right) {
        if (left >= right) {
            return; // 0 或 1 个元素天然有序
        }
        int[] p = partition(arr, left, right);
        process(arr, left, p[0] - 1);   // 只排 < 区
        process(arr, p[1] + 1, right);  // 只排 > 区
    }

    /**
     * 随机基准三路快排（对外入口）：和 quickSort 排的都是整个数组，区别只在基准从哪来
     * <p>
     * 为什么还要多造一个入口：quickSort 的基准固定取 arr[right]，已排序或逆序数组
     * 每次分区都退化成 1 : N-1，必然 O(N²)；更糟的是这个退化由“输入决定”，
     * 谁看过实现都能构造出打爆它的数组（2011 年 Java Arrays.sort 就因此被算法级 DoS 攻击）。
     * 随机基准把同一份最坏情况从“输入决定”挪进“随机数决定”的概率里，
     * 于是对任意输入，期望都是 O(N log N)。
     * <p>
     * 口诀：基准每层抽签，最坏交给概率
     * <p>
     * 边界防御和 quickSort 逐字相同：null / 空 / 单元素直接返回，
     * 不让 right = -1 这种右边界流进 process2 的随机下标表达式
     *
     * @param arr 待排序数组，允许 null 和空数组
     */
    public static void quickSort3(int[] arr) {
        if (arr == null || arr.length < 2) {
            return;   // null / 空 / 单元素：天然有序，也避免把 right = -1 传下去
        }
        process2(arr, 0, arr.length - 1);
    }

    /**
     * 随机基准三路快排的递归过程：排好 arr[left..right]，每层先随机换基准再 partition
     * <p>
     * 口诀：先掷骰子换基准，递归只认 process2
     * <p>
     * 和 process 只差三行，但这三行互相扣死，缺一不可：
     * - 随机下标 left + random * (right - left + 1)：+1 不能少，
     *   因为 Math.random() 取不到 1，少了 +1 区间右端 right 永远抽不中，随机性有偏差
     * - swap 到 arr[right]：复用 partition “基准放末尾”的约定，分区引擎一行不用改
     * - 递归调用 process2 而不是 process：随机必须覆盖每一层。只随第一层等于只随一刀，
     *   对方仍能构造“第一刀切完后左右子区间恰好有序”的数组，退化照旧发生
     * <p>
     * 现实类比：每层换一个抽签出来的队长。
     * 固定队长（process）时，坏人把队伍事先按队长身高排好，每次分组必一头沉；
     * 抽签队长（process2）时，坏人没法提前安排，分组比例只能听天由命。
     * 类比失效的边界：抽签保证的是“期望”不坏，不保证每一次都分得好，
     * 单次依然可能抽到极值切成 0 : N-1，只是概率极低
     * <p>
     * 复杂度：期望 O(N log N) / 最坏 O(N²)，但最坏概率约 2^(-N)，实际碰不到；
     * 空间 O(log N) 期望（递归栈），不稳定
     *
     * @param arr   待排序数组
     * @param left  区间左边界（含）
     * @param right 区间右边界（含）
     */
    public static void process2(int[] arr, int left, int right) {
        if (left >= right) {
            return; // 0 或 1 个元素天然有序
        }
        // 抽签：从 [left, right] 里随机挑一个下标，换到末尾当基准
        //right - left + 1 是区间 [left, right] 的长度，Math.random() * (right - left + 1) 是 [0, right - left + 1)
        // left + (int) (Math.random() * (right - left + 1)) 是 [left, right] 范围内随机一个下标
        swap(arr, left + (int) (Math.random() * (right - left + 1)), right);
        int[] p = partition(arr, left, right);   // 分区引擎与固定基准版完全复用
        process2(arr, left, p[0] - 1);           // 递归回随机版，随机性才能覆盖每一层
        process2(arr, p[1] + 1, right);          // 只排 > 区，== 区整段跳过
    }

    /**
     * 待排序区间任务：一个 Job 代表“arr[left..right] 还没排好”
     * <p>
     * 为什么用 record：只装两个 int、创建后不再修改，record 自动生成
     * 构造器、访问器、toString 和 equals，零样板代码
     * <p>
     * 规范访问方式是 job.left() / job.right()（record 组件的同名访问器）。
     * quickSort2 里直接写 job.left 也能编译，是因为 Job 嵌套在同一个外层类里，
     * 同一 nest 内允许访问 private 字段；一旦把 Job 挪到顶层类，job.left 就会编译失败
     */
    public record Job(int left, int right) {
    }

    /**
     * 三路快速排序（显式栈迭代版）：用栈代替递归，逻辑和 process 一一对应
     * <p>
     * 递归为什么能换成栈：process 每次递归只做两件事——
     * 1. 记住“还有哪个区间没排”
     * 2. 这一层处理完后按顺序处理下一个区间
     * 而且它从不向调用方返回任何东西，所以不需要“保存现场再回来”。
     * 这样的递归本质上就是一张待办清单：把区间写进栈，循环取出一张处理即可。
     * <pre>
     * process 递归版                          quickSort2 栈版
     * ----------------------------------------------------------------
     * 启动：process(arr, 0, N-1)              stack.push(new Job(0, N-1))
     * 递归：process(l, eq[0]-1)               stack.push(new Job(l, eq[0]-1))
     * 递归：process(eq[1]+1, r)               stack.push(new Job(eq[1]+1, r))
     * 出口：left >= right 直接 return          if 判断不成立就不压栈
     * </pre>
     * <p>
     * 逐帧推演（arr = [3, 5, 3, 1, 3]，栈顶画在右边）：
     * <pre>
     * 步骤  栈内任务              动作                                   == 区端点
     * 初始  [(0,4)]               pop (0,4) → partition                  {1,3}
     * 1     [(0,0), (4,4)]        压 < 区 (0,0)，再压 > 区 (4,4)           —
     * 2     [(0,0)]               pop (4,4) → partition 返回 {4,4}         {4,4}
     *                             两个 if 都不成立，不再压栈
     * 3     []                    pop (0,0) → partition 返回 {0,0}         {0,0}
     * 4     栈空 → 结束              arr = [1,3,3,3,5]
     * </pre>
     * <p>
     * 压栈条件（保证不漏区间）：
     * - eq[0] > job.left  ⇒ < 区 [job.left, eq[0]-1] 至少 1 个元素
     * - eq[1] < job.right ⇒ > 区 [eq[1]+1, job.right] 至少 1 个元素
     * 单元素区间即使被压进来，pop 后 partition(l, l) 直接返回 {l, l}，
     * 两个 if 都不成立，自然终止，所以条件写成 > 而不是 > +1 也安全。
     * 想省掉这次空转，可收紧为 eq[0] > job.left + 1，收益可忽略。
     * <p>
     * 先压左再压右 ⇒ 右区先被处理；压栈顺序不影响正确性，只影响处理顺序。
     * <p>
     * 复杂度和递归版对比：
     * <pre>
     *            时间                      空间
     * 递归版     平均 O(N log N)/最坏 O(N²)   O(log N) 期望 / O(N) 最坏，栈太深会 StackOverflowError
     * 栈版       平均 O(N log N)/最坏 O(N²)   O(log N) 期望 / O(N) 最坏，存在堆里，只受内存限制
     * </pre>
     * 最坏 O(N²) 的成因不变：有序数组 + 末尾作基准，分区比例 1 : N-1。
     * 稳定性：不稳定，和递归版一致。
     * <p>
     * 常见误区：
     * - 栈里装元素值而不是区间：那变成遍历了，装不下“左边界 + 右边界”这层信息
     * - 两个 if 写成 if-else：左右两区都要排，漏一个就少排一半区间
     * - pop 后仍用上一轮的变量：必须用当前 job 的 left/right，否则区间错位
     *
     * @param arr 待排序数组，允许 null 和空数组
     */
    public static void quickSort2(int[] arr) {
        if (arr == null || arr.length < 2) {
            return;   // null / 空 / 单元素：天然有序，也避免把 right = -1 传下去
        }
        Stack<Job> stack = new Stack<>();
        stack.push(new Job(0, arr.length - 1));
        while (!stack.isEmpty()) {
            Job job = stack.pop();
            int[] eq = partition(arr, job.left, job.right);   // == 区的左右端点
            if (eq[0] > job.left) {
                stack.push(new Job(job.left, eq[0] - 1));     // < 区还有得排
            }
            if (eq[1] < job.right) {
                stack.push(new Job(eq[1] + 1, job.right));    // > 区还有得排
            }
        }
    }

    public static void main(String[] args) {
        // 1. 小样例演示

        // 两路分区：p = 3，≤ 3 全部换到左边
        int[] a = {5, 4, 1, 2, 3};
        splitNumber1(a);
        System.out.println("两路分区: " + Arrays.toString(a));

        // 三路分区：结果一定是 [<3 | 3,3,3 | >3]
        int[] b = {3, 5, 3, 1, 3};
        splitNumber2(b);
        System.out.println("三路分区: " + Arrays.toString(b));

        // 2. 对数器：随机案例跑 2000 轮，和 Arrays.sort 对拍
        int testTime = 2000;    // 测试轮数
        int maxLen = 100;       // 随机数组长度范围 [0, maxLen)
        int maxValue = 1000;    // 随机值范围 (-maxValue, maxValue)
        boolean succeed = true;
        int round = 0;
        while (round < testTime && succeed) {
            int[] origin = lenRandomValueRandom(maxLen, maxValue);
            int[] arr = copyArray(origin);
            int[] arr2 = copyArray(origin);
            int[] arr3 = copyArray(origin);
            int[] expected = copyArray(origin);
            quickSort(arr);
            quickSort2(arr2);
            quickSort3(arr3);
            Arrays.sort(expected);   // 系统方法当“标准答案”
            if (!isEqual(arr, expected) || !isEqual(arr2, expected) || !isEqual(arr3, expected)) {
                succeed = false;
                // 出问题立刻打印现场，方便定位
                System.out.println("出错了！原始数组: " + Arrays.toString(origin));
                System.out.println("递归版结果: " + Arrays.toString(arr));
                System.out.println("栈版结果  : " + Arrays.toString(arr2));
                System.out.println("随机版结果: " + Arrays.toString(arr3));
                System.out.println("正确结果  : " + Arrays.toString(expected));
            }
            round++;
        }
        System.out.println(succeed
                ? "对数器通过：" + testTime + " 轮随机用例，quickSort / quickSort2 / quickSort3 均与 Arrays.sort 完全一致"
                : "对数器失败，已打印上面的出错现场");

        // 3. 全相同数组：三路快排的看家场景，partition 一趟就应该排完
        int[] d = {7, 7, 7, 7};
        quickSort(d);
        System.out.println("全相同  : " + Arrays.toString(d));

        // 4. 边界：null / 空数组 / 单元素
        quickSort(null);
        quickSort2(null);
        quickSort3(null);
        quickSort(new int[]{});
        quickSort2(new int[]{});
        quickSort3(new int[]{});
        quickSort(new int[]{7});
        quickSort2(new int[]{7});
        quickSort3(new int[]{7});
        System.out.println("边界通过：null / 空数组 / 单元素无异常");
    }

    /**
     * 对数器 · 数据生成器：长度 [0, maxLen)，值域 (-maxValue, maxValue) 的随机数组
     * <p>
     * 两个随机数相减，自然带上负数；长度也随机，才能覆盖空数组、
     * 单元素、全相同（小值域时大概率出现）这些边界
     *
     * @param maxLen   数组长度上限（不包含）
     * @param maxValue 值域上限（不包含）
     * @return 随机数组
     */
    public static int[] lenRandomValueRandom(int maxLen, int maxValue) {
        int len = (int) (Math.random() * maxLen);
        int[] ans = new int[len];
        for (int i = 0; i < len; i++) {
            ans[i] = (int) (Math.random() * maxValue) - (int) (Math.random() * maxValue);
        }
        return ans;
    }

    /**
     * 对数器 · 拷贝：算法和标准答案各拿一份，互相不干扰
     *
     * @param arr 原数组
     * @return 逐位复制的新数组
     */
    public static int[] copyArray(int[] arr) {
        if (arr == null) {
            return null;
        }
        return Arrays.copyOf(arr, arr.length);
    }

    /**
     * 对数器 · 比对：逐位相等才算通过；null 只和 null 相等
     *
     * @param a 数组 a
     * @param b 数组 b
     * @return 完全相等返回 true
     */
    public static boolean isEqual(int[] a, int[] b) {
        if (a == null || b == null) {
            return a == b;
        }
        return Arrays.equals(a, b);
    }
}
