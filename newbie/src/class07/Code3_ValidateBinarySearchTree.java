package class07;

/**
 * @ClassName: Code3_ValidateBinarySearchTree
 * @Package: class07
 * @Description: <link><a href="https://leetcode.cn/problems/validate-binary-search-tree">98. 验证二叉搜索树</a></link>
 * @Author HGL
 * @Create: 2026/11/17 14:38
 */
public class Code3_ValidateBinarySearchTree {
    public record TreeNode(int val, TreeNode left, TreeNode right) {
        public TreeNode(int val) {
            this(val, null, null);
        }
    }

    /**
     * 子树向上汇报的“报告单”：三件事一次带回
     * - isBST：这棵子树自身是否已经是合法 BST
     * - min / max：这棵子树里所有节点的最小值、最大值，供父节点做跨子树比较
     * <p>
     * record 的字段天然是 final：报告单一经生成就只读，父节点只能看不能改
     */
    public record Info(boolean isBST, int min, int max) {
    }

    /**
     * 98. 验证二叉搜索树：判断整棵树是否满足 BST 定义
     * <pre>
     *         5
     *        / \
     *       1   4
     *          / \
     *         3   6
     *
     * 每个“父子”局部都合法（1 < 5、3 < 4、6 > 4），
     * 但整棵树不是 BST：3 在 5 的右子树里，却比 5 小
     * </pre>
     * <p>
     * 现实类比：查家谱辈分。
     * 只问“你比你爸小吗”是不够的（父子局部合法），
     * 要问“你是不是比整个左家谱所有人都大、比整个右家谱所有人都小”（祖先划的全局上下界）。
     * 所以每个节点向上汇报三件事：我这支是不是 BST、我这支的最小值、最大值；
     * 父节点用“左家谱 max < 我 < 右家谱 min”做终审。
     * <p>
     * 思路（后序 + 报告单，两步）：
     * 1. 空子树返回 null = “没有信息”，父节点跳过这一侧的检查；
     *    不能用 new Info(true, Integer.MAX_VALUE, Integer.MIN_VALUE) 当哨兵 —— 会和合法值撞号
     * 2. 左右报告收齐后，先合并 min/max，再用“左 max < 我 && 右 min > 我”判本层
     * <p>
     * 时间 O(N)：每个节点进入 process 一次，汇报、比对都是常数工作
     * 空间 O(H) 递归栈 + O(N) 个 Info 短命对象（每个非空节点一个）
     * <p>
     * 常见误区：
     * - 写成 node.left.val < node.val && node.right.val > node.val：上面的树会被误判为 true，
     *   因为父子比较看不到“祖先划的界”
     * - 空树用 int 极值当哨兵：节点值恰为极值时比较会误判（本题 val 可达 int 全域）
     * - 判等方向写反：BST 要求严格关系，leftInfo.max >= node.val 就必须判 false
     * <p>
     * 变式：BST 的中序遍历严格递增，也可以“中序遍历 + 记住前一个值”验证，
     *       时间 O(N)、空间 O(H)，不需要 Info 报告单
     */
    public boolean isValidBST(TreeNode root) {
        // 空树也是合法 BST；LeetCode 98 保证节点数 >= 1，这里兜底只是防御
        // process(null) 返回 null，没有报告单 = 没有违规记录，按合法处理
        Info info = process(root);
        return info == null || info.isBST;
    }

    /**
     * 后序核心：先收左右两份报告，再交自己这份
     * <p>
     * 顺序不能颠倒：本层能不能通过，取决于左子树的 max 和右子树的 min，
     * 这两份数据必须先由子树带上来
     *
     * @param node 子树根节点
     * @return 这棵子树的报告单；空子树返回 null 表示“没有信息”
     */
    public Info process(TreeNode node) {
        if (node == null) {
            // 空子树返回 null 表示"没有信息"。
            // 错误写法：return new Info(true, Integer.MAX_VALUE, Integer.MIN_VALUE);
            // 哨兵与合法 int 值撞号，node.val 恰为极值时比较会误判
            return null;
        }
        Info leftInfo = process(node.left);
        Info rightInfo = process(node.right);
        // 范围先算上自己，再把左右两支的范围并进来
        int min = node.val;
        int max = node.val;
        if (leftInfo != null) {
            min = Math.min(min, leftInfo.min);
            max = Math.max(max, leftInfo.max);
        }
        if (rightInfo != null) {
            min = Math.min(min, rightInfo.min);
            max = Math.max(max, rightInfo.max);
        }
        boolean isBST = true;
        // 左子树整体必须是 BST，且其最大值严格小于当前值；右子树对称
        if (leftInfo != null && (!leftInfo.isBST || leftInfo.max >= node.val)) {
            isBST = false;
        }
        if (rightInfo != null && (!rightInfo.isBST || rightInfo.min <= node.val)) {
            isBST = false;
        }
        // 即使 isBST 已经为 false，min/max 依然如实汇报：
        // 上游靠 isBST 通道知道“下面坏了”，靠 min/max 自己判本层，两条通道互不干扰
        return new Info(isBST, min, max);
    }

    public static void main(String[] args) {
        Code3_ValidateBinarySearchTree solution = new Code3_ValidateBinarySearchTree();
        // 单节点取 int 极值：修复前都会误判为 false
        System.out.println(solution.isValidBST(new TreeNode(Integer.MAX_VALUE)));
        System.out.println(solution.isValidBST(new TreeNode(Integer.MIN_VALUE)));
        // 正常用例：合法 BST
        System.out.println(solution.isValidBST(new TreeNode(2, new TreeNode(1), new TreeNode(3))));
        // 结构非法：右子树最小值 4 不大于根 5
        System.out.println(solution.isValidBST(
                new TreeNode(5, new TreeNode(1), new TreeNode(4, new TreeNode(3), new TreeNode(6)))));
    }
}
