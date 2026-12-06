package class07;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * @ClassName: Code01_CoverMax
 * @Package: class07
 * @Description: 最大线段重合问题（用堆的实现）
 * 给定很多线段，每个线段都有两个数组[start,end]，表示线段开始位置和结束位置，左右都是闭区间规定：
 * 1）线段的开始和结束位置一定都是整数值
 * 2）线段重合区域的长度必须 >= 1
 * 返回线段最多重合区域中，包含了几条线段
 * <p>
 * 统一图景：一根竖线从左往右推，数"此刻压在竖线上的横线段"最多有几条。
 * 两个解法只是竖线的两种停法：
 * - maxCover1 暴力：停遍每一个格心 x+0.5，逐点重数——慢但绝对可靠，当标准答案；
 * - maxCover2 堆：只停"起点右侧一丝丝"，排序 + 小根堆事件驱动——快，O(N log N)。
 * 端点全为整数，是"格心采样永不踩端点"和"弹出条件写 >= 甩掉端点接触"共同的前提。
 * <p>
 * 现实类比：一排长椅，N 个人各占一段连续座位（可重叠），问最挤的那"一格"上叠了几个人。
 * 失真边界：端点若不是整数，"点命中 ⟺ 整格被罩"的等价性破裂——两条线段可以在采样点附近
 * 只交叠 0.8 长（如 [0.2,1.4] 与 [0.6,1.8]），格心采样与堆解法都会把"点重合"高估成
 * "长度 ≥ 1 的重合"（TraceCover08 实测两法都返回 2，正确答案是 1），两法同时失效。
 * @Author HGL
 * @Create: 2026/12/2 10:54
 */
public class Code01_CoverMax {
    /**
     * 暴力解（标准答案）：竖线停遍所有格心，每个格心重数一遍相交数。
     * 口诀：格心采样，永不踩端点；数点即数格，一个不漏。
     * <p>
     * 与 maxCover2 的竖线图景对照（同一根竖线，两种停法）：
     * <pre>
     * 对照项       maxCover1 暴力             maxCover2 堆
     * 竖线停哪     每个格心 x+0.5             每个起点右侧 start_i+ε
     * 为何不漏     枚举全部候选格             排序保证事件点就够
     * 相交数来源   每个点重扫全部线段         堆里剩几条就是几条
     * 端点歧义     采样点永不踩端点           弹出条件 >= 甩掉端点接触
     * 复杂度       O((max-min) * N)          O(N log N)
     * </pre>
     * <p>
     * 正确性依据两条，缺一不可：
     * 1. 端点全为整数，故任何重合区域都可用整数端点 [A, B] 表示；
     *    长度 ≥ 1 即 B - A >= 1，其中必含一个完整单位格 [x, x+1]；
     * 2. 线段 [s, e] 罩住整格 ⟺ s < p < e（p 为格心），所以"点覆盖数"与"格覆盖数"严格一致。
     * <p>
     * 复杂度 O((max - min) * N)：外层次数取决于坐标跨度（不是线段数 N），
     * 坐标范围大（如差 10^6）时直接爆炸。额外空间 O(1)。
     *
     * @param lines 线段数组
     * @return 最多重合区域中包含的线段数量
     */
    public static int maxCover1(int[][] lines) {
        if (lines == null || lines.length == 0) {
            return 0; // 没有线段就没有重合区；加守卫主要防 null（空数组靠下面初值也能兜出 0），顺便和 maxCover2 行为对称
        }
        int min = Integer.MAX_VALUE; // 初值取边界值：第一次 Math.min / Math.max 必然被覆盖，不用特判首条
        int max = Integer.MIN_VALUE;
        // 先圈定坐标跨度：采样必须从最左可能的格心起步，而且能走到最右
        for (int i = 0; i < lines.length; i++) {
            min = Math.min(min, lines[i][0]);
            max = Math.max(max, lines[i][1]);
        }
        int cover = 0;
        // 起点 min+0.5 是第一个可能单位格 [min, min+1] 的格心（为何取格心见方法头口诀）；
        // 终止 p < max：最后一个可能格心是 max-0.5，再往后已没有长度 ≥ 1 的格（写 <= max 只会多采一次空点）
        for (double p = min + 0.5; p < max; p += 1) {
            int cur = 0;
            for (int i = 0; i < lines.length; i++) {
                // 线段罩住整格 ⟺ 格心严格落在段内。p 是半整数时写 < 与 <= 数值等价，
                // 但语义必须理解成"整格被罩住"：采样点若误用整数，[s, p] 这种只碰右边的线段
                // 会被错误计入，而长度 1 的格其实没被完整覆盖
                if (lines[i][0] < p && lines[i][1] > p) {
                    cur++;
                }
            }
            cover = Math.max(cover, cur);
        }
        return cover;
    }

    public record Line(int start, int end) {
    }

    /**
     * 堆解法（扫描线）：竖线逐起点推过去，小根堆是一张"死亡时间表"。
     * 口诀：竖线逐起点扫，死掉的出堆；堆里剩几条，竖线上就压着几条线段。
     * <p>
     * 竖线图景三件事：
     * 1. 竖线不连续滑，只停"某个起点右侧一丝丝"——相交数只在撞起点/过终点时变化，其间恒定，滑动是白查；
     * 2. 已入堆线段的起点必 ≤ 当前竖线位置（排序保证），所以"还相交吗"只看终点——每条线段被压成一个死亡时间；
     * 3. 端点接触不算：重合长度必须 ≥ 1，终点恰好等于竖线位置的线段已经死透，
     *    弹出条件必须写 >= 而不是 >——[0,1] 与 [1,2] 的答案是 1 不是 2，就是这么来的。
     * <p>
     * 正确性依据：任何一个长度 ≥ 1 的最大重合区，必含某条线段的起点（取重合集合里最右的起点）；
     * 处理到第 i 条时，堆里恰好是"起点 ≤ start_i 且终点 > start_i"的线段——正是罩住 start_i 的那些。
     * <p>
     * 复杂度 O(N log N)：排序 + 每条线段进出堆各一次；额外空间 O(N)。
     * 注意：会原地排序 lines（对拍前必须深拷贝）；前提是每条线段 start < end（a == b 时拾成 a+1），
     * 零长度段不满足"重合长度 ≥ 1"，堆会把它当活线段多数一次。
     */
    public static int maxCover2(int[][] lines) {
        if (lines == null || lines.length == 0) {
            return 0; // 不兜底的话下面直接取下标，空数组当场越界
        }
        Line[] linesObj = new Line[lines.length];
        for (int i = 0; i < lines.length; i++) {
            linesObj[i] = new Line(lines[i][0], lines[i][1]);
        }
        // 按起点排序；用 comparingInt 而不是 a[0]-b[0]，后者在极端坐标下溢出会排错
        Arrays.sort(linesObj, Comparator.comparingInt(a -> a.start));
        PriorityQueue<Integer> heap = new PriorityQueue<>(); // 小根堆只存终点，堆顶是最早断掉的那条
        int maxCover = 0;
        // 循环必须从 i=0 开始且在每轮后更新答案：单条线段也要能把答案抬到 1
        for (int i = 0; i < lines.length; i++) {
            // 终点 <= 当前起点的线段已经断掉：它与以 start_i 开头的重合区交集长度为 0，不再罩住任何人
            while (!heap.isEmpty() && linesObj[i].start >= heap.peek()) {
                heap.poll();
            }
            heap.add(linesObj[i].end); // 当前线段入堆；堆里只剩"终点 > 当前起点"的活线段
            maxCover = Math.max(maxCover, heap.size()); // 此刻相交数与历史最大打擂台
        }
        return maxCover;
    }

    public static void main(String[] args) {
        // ① 回归关卡：这两个反例曾把 maxCover2 打挂——空数组越界、单线段答案停在 0（实测 28677/100000 轮失败）
        int[][][] regressCases = {{}, {{0, 1}}};
        int[] regressExpected = {0, 1};
        for (int r = 0; r < regressCases.length; r++) {
            if (!check(regressCases[r], regressExpected[r])) {
                System.out.println("回归反例失败, 期望 " + regressExpected[r] + ": " + Arrays.deepToString(regressCases[r]));
                return;
            }
        }
        System.out.println("回归反例（空数组 / 单线段）通过");

        // ② 边界关卡：null / 空 / 两条相同 / 端点接触 / 同起点 / 互不相交 / 负坐标
        int[][][] boundaries = {
                null,
                {},
                {{0, 1}, {0, 1}},
                {{0, 1}, {1, 2}},
                {{0, 2}, {0, 1}},
                {{0, 1}, {5, 6}},
                {{-5, -1}, {-3, 0}}
        };
        int[] expected = {0, 0, 2, 1, 2, 1, 2}; // 端点接触（{0,1},{1,2}）重合长度只有 0，答案是 1 不是 2
        for (int b = 0; b < boundaries.length; b++) {
            if (!check(boundaries[b], expected[b])) {
                System.out.println("边界用例失败, 期望 " + expected[b] + ": " + Arrays.deepToString(boundaries[b]));
                return;
            }
        }
        System.out.println("边界用例 " + boundaries.length + " 个全部通过");

        // ③ 随机对拍：合法样本双份深拷贝，maxCover1 当标准答案
        int testTime = 200000;
        int maxLen = 50;
        int maxValue = 50;
        boolean succeed = true;
        for (int t = 0; t < testTime; t++) {
            int[][] lines = generateLines(maxLen, maxValue);
            int right = maxCover1(deepCopy(lines));  // 标准答案：暴力采样，简单到一眼能验对错
            int answer = maxCover2(deepCopy(lines)); // 被测：会原地排序，必须喂独立拷贝
            if (right != answer) {
                succeed = false;
                System.out.println("对拍失败! 期望(maxCover1)=" + right + ", maxCover2=" + answer);
                System.out.println(Arrays.deepToString(lines));
                break;
            }
        }
        System.out.println(succeed ? "Nice!" : "Fucking fucked!");
    }

    /**
     * 单例校验：两个解法必须都等于手算答案，谁错都当场暴露。
     */
    private static boolean check(int[][] lines, int expected) {
        return maxCover1(deepCopy(lines)) == expected && maxCover2(deepCopy(lines)) == expected;
    }

    /**
     * 深拷贝线段数组：maxCover2 会原地排序，喂同一个引用两个方法会互相污染
     */
    public static int[][] deepCopy(int[][] lines) {
        if (lines == null) {
            return null;
        }
        int[][] copy = new int[lines.length][];
        for (int i = 0; i < lines.length; i++) {
            copy[i] = lines[i].clone();
        }
        return copy;
    }

    /**
     * 合法样本生成器。口诀：长度随机含 0，端点随机先排序，撞点拾成 a+1。
     * 为什么必须起点 < 终点：题目要求重合区域长度 ≥ 1，零长度段不参与任何合规重合，
     * 但堆解法会把它当活线段留在堆里（见 maxCover2 方法头注释），拿非法样本对拍会误报。
     */
    public static int[][] generateLines(int maxLen, int maxValue) {
        int[][] lines = new int[(int) (Math.random() * (maxLen + 1))][2]; // +1 让 maxLen 本身也抽得中
        for (int i = 0; i < lines.length; i++) {
            int a = (int) (Math.random() * (2 * maxValue + 1)) - maxValue;
            int b = (int) (Math.random() * (2 * maxValue + 1)) - maxValue;
            if (a > b) { // 先摆正方向：start <= end
                int tmp = a;
                a = b;
                b = tmp;
            }
            if (a == b) {
                b = a + 1; // 撞点就拾一格：题目承诺的重合长度 ≥ 1 等价于要求 start < end
            }
            lines[i][0] = a;
            lines[i][1] = b;
        }
        return lines;
    }
}
