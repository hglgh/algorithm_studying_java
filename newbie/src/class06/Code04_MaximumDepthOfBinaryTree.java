package class06;

/**
 * @ClassName: Code04_MaximumDepthOfBinaryTree
 * @Package: class06
 * @Description: 104. 二叉树的最大深度 <link><a href="https://leetcode.cn/problems/maximum-depth-of-binary-tree/description/">...</a></link>
 * @Author HGL
 * @Create: 2026/11/11 11:27
 */
public class Code04_MaximumDepthOfBinaryTree {

    /**
     * 树节点：val 是"这一格"里的内容，left / right 是它的左右两个分支
     */
    public static class TreeNode {
        public int val;
        public TreeNode left;
        public TreeNode right;
    }

    /**
     * 二叉树的最大深度：从根节点到最远叶子节点经过的节点个数
     * <p>
     * 现实类比：你是总楼长，要报整栋楼有多少层，但只管得着左右两个副楼长。
     * 不用亲自跑到顶，只需要做三件事：
     *   1. 问左副楼长：你那边最高几层？
     *   2. 问右副楼长：你那边最高几层？
     *   3. 取两人里更大的那个，再加上自己站的这一层
     * <p>
     * 映射：自己这层 = 1；两位副楼长 = 两次递归；取大 = Math.max；空楼 = 0 层
     * <p>
     * 时间 O(N)：每个节点都要被问一次，每次只做常数运算
     * 空间 O(H)：递归栈深度等于树高，H 最坏为 N（树退化成一条链）
     */
    public int maxDepth(TreeNode root) {
        // 没人了就是 0 层。这是递归的"底座"，没有它就会一直往 null 里钻
        // 注意是 0 而不是 -1：题目数的是节点个数，空位置贡献 0 层
        if (root == null) {
            return 0;
        }
        // 两位副楼长各自报数，取更高的那一边；
        // 外面的 +1 是把自己站的这一层算上（组装步骤）
        return 1 + Math.max(maxDepth(root.left), maxDepth(root.right));
    }

    public static void main(String[] args) {

    }
}
