package class07;

/**
 * @ClassName: Code04_PathSum
 * @Package: class07
 * @Description: <link><a href="https://leetcode.cn/problems/path-sum">112. 路径总和</a></link>
 * @Author HGL
 * @Create: 2026/11/17 14:33
 */
public class Code04_PathSum {

    public record TreeNode(int val, TreeNode left, TreeNode right) {
        // 便捷构造器：只给 val 时左右孩子默认为空，main 里搭树更简洁
        public TreeNode(int val) {
            this(val, null, null);
        }
    }

    // 版本二的“全局打勾板”。static 是隐患而不是特性：
    // 它属于整个类而不是某一次调用，多次调用、多线程之间会互相污染，
    // 所以 hasPathSum2 每次进来都必须先重置成 false
    private static boolean isSum = false;

    /**
     * 112. 路径总和：是否存在一条“根到叶子”的路径，节点值之和等于 targetSum
     * <pre>
     *          5
     *         / \
     *        4   8
     *       /   / \
     *      11  13  4
     *     /  \      \
     *    7    2      1
     *
     * targetSum = 22：5 → 4 → 11 → 2 恰好为 22 → true
     * targetSum = 26：5 → 8 → 13 恰好为 26 → true
     * targetSum = 1 ：没有任何根到叶子的路径和为 1 → false
     * </pre>
     * <p>
     * 现实类比：出差报账，预算 targetSum。
     * 每到一个城市就扣掉本段花费（targetSum - node.val 往下传剩余预算），
     * 只有“走到终点城市（叶子）且预算刚好归零”这趟行程才算数；
     * 中途预算归零不算 —— 必须住到叶子，不能在中转站提前收工。
     * <p>
     * 思路（版本一：返回值就是答案）：
     * 1. 剩余预算往下传：每层把 targetSum - node.val 交给孩子
     * 2. 叶子是唯一出口：叶子只回答“我的 val 是否刚好等于剩下的预算”
     * <p>
     * 时间 O(N) 最坏：每个节点访问一次；`left || right` 短路，左边命中就不走右边
     * 空间 O(H)：递归栈深度，链状树退化为 O(N)
     * <p>
     * 常见误区：
     * - 在“任意节点”判断累计和是否等于 targetSum：本题路径定义为根到叶子，必须在叶子收口
     * - 空树直接进 process 会 NPE：入口用 root != null && 短路兜住
     * - 两种记账方向（传剩余预算 / 传已走和）都对，但同一份代码只能选一种，
     *   混用会出现“多减一次 / 少减一次”的差一错误
     */
    public boolean hasPathSum(TreeNode root, int targetSum) {
        // root 为 null 时短路返回 false，process 内部就不必再判空
        return root != null && process(root, targetSum);
    }

    /**
     * 版本一核心：带着“剩余预算”往下走，叶子处收口
     *
     * @param root      当前节点（调用方保证非空）
     * @param targetSum 走到本节点时还差多少
     * @return 这条路上是否存在合法的叶子
     */
    private boolean process(TreeNode root, int targetSum) {
        // 叶子是唯一收口处：只有这里才能回答“剩下的是否刚好等于我”
        // 经典错误：写成 if (root == null) return targetSum == 0; ——
        // 走到空孩子不等于走到叶子，[1,2] 配 targetSum=1 会被误判为 true
        if (root.left == null && root.right == null) {
            return root.val == targetSum;
        }
        // 左右各自带“扣掉本节点后的剩余预算”下去；孩子为空直接 false，避免 NPE
        boolean left = root.left != null && process(root.left, targetSum - root.val);
        boolean right = root.right != null && process(root.right, targetSum - root.val);
        // || 短路：左路已经找到就不用再走右路
        return left || right;
    }

    /**
     * 版本二：前缀和 + 全局标记（另一种记账方向：记“已经花了多少”）
     * <p>
     * 与版本一的差别只在两处：
     * - 版本一传“剩余预算”，返回值直接带回答案（无共享状态，天然可并行）
     * - 版本二传“已经走过的和”，答案写进外部 isSum（有共享状态，必须重置）
     * <p>
     * 两种记账方向数学上等价：已走和 + 剩余预算 = 原始 targetSum。
     * <p>
     * 时间 O(N)：没有短路，即使左路已经命中，整棵树依然会走完
     * 空间 O(H)：递归栈
     * <p>
     * 陷阱：isSum 是 static 字段，不清零就会被上一次调用的结果污染
     */
    public boolean hasPathSum2(TreeNode root, int targetSum) {
        if (root == null) {
            return false;
        }
        // 每次调用先清场：static 字段的生命周期是整个类，不清零就带着上次的答案进来
        isSum = false;
        process(root, 0, targetSum);
        return isSum;
    }

    /**
     * 版本二核心：带着“已走和”往下走，到叶子核对总额
     *
     * @param node      当前节点（调用方保证非空）
     * @param preSum    进入本节点之前，路径上已经累计的和
     * @param targetSum 题目要求的目标和，全程只读
     */
    public static void process(TreeNode node, int preSum, int targetSum) {
        // 记上本段花费，得到走到本节点为止的总和
        int sum = preSum + node.val;
        if (node.left == null && node.right == null) {
            // 一旦某条路径命中，结果就要锁定为 true：
            // 若只写 isSum = sum == targetSum，后面再走到不命中的叶子会把它覆盖回 false
            // （官方样例里最后访问的叶子是 1，不命中，会把前面 22 的命中结果覆盖掉）
            isSum = isSum || sum == targetSum;
            return;
        }
        if (node.left != null) {
            process(node.left, sum, targetSum);
        }
        if (node.right != null) {
            process(node.right, sum, targetSum);
        }
    }

    public static void main(String[] args) {
        Code04_PathSum solution = new Code04_PathSum();
        // 官方样例：
        //          5
        //         / \
        //        4   8
        //       /   / \
        //      11  13  4
        //     /  \      \
        //    7    2      1
        TreeNode root = new TreeNode(5,
                new TreeNode(4, new TreeNode(11, new TreeNode(7), new TreeNode(2)), null),
                new TreeNode(8, new TreeNode(13), new TreeNode(4, null, new TreeNode(1))));
        // 22 = 5+4+11+2，26 = 5+8+13，两个版本都应为 true
        System.out.println("targetSum=22 : v1=" + solution.hasPathSum(root, 22)
                + ", v2=" + solution.hasPathSum2(root, 22));
        System.out.println("targetSum=26 : v1=" + solution.hasPathSum(root, 26)
                + ", v2=" + solution.hasPathSum2(root, 26));
        // 没有任何根到叶子的路径和为 1，两个版本都应为 false
        System.out.println("targetSum=1  : v1=" + solution.hasPathSum(root, 1)
                + ", v2=" + solution.hasPathSum2(root, 1));
        // 空树：两个版本都应返回 false，而不是抛 NPE
        System.out.println("空树        : v1=" + solution.hasPathSum(null, 0)
                + ", v2=" + solution.hasPathSum2(null, 0));
        // v2 连续调用两次同一个用例：验证 isSum 的重置逻辑（第二次结果必须仍是 true）
        System.out.println("v2 连调 22  : " + solution.hasPathSum2(root, 22)
                + ", " + solution.hasPathSum2(root, 22));
    }
}
