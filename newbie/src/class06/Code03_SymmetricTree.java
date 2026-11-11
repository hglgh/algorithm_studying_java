package class06;

/**
 * @ClassName: Code03_SymmetricTree
 * @Package: class06
 * @Description: 对称二叉树 <link><a href="https://leetcode.cn/problems/symmetric-tree/description/">...</a></link>
 * @Author HGL
 * @Create: 2026/11/11 11:01
 */
public class Code03_SymmetricTree {

    /**
     * 树节点：val 是"这一格"里的内容，left / right 是它的左右两个分支
     */
    public static class TreeNode {
        public int val;
        public TreeNode left;
        public TreeNode right;
    }

    /**
     * 判断整棵树是否左右对称（沿竖直中轴对折能完全重合）
     * <p>
     * 现实类比：把树沿中轴对折，像折纸一样。
     * 折过去以后，左右两边的人要"脸对脸"贴上：
     *   - 我的右肩贴你的左肩 -> 我的 right 对应你的 left
     *   - 我的左肩贴你的右肩 -> 我的 left  对应你的 right
     * 所以镜像递归是"交叉"比，这一点恰好和"判断两棵树相同"反过来。
     * <p>
     * 时间 O(N)：每个节点最多访问一次
     * 空间 O(H)：递归栈深度，H 为树高（树退化成链表时是 O(N)）
     */
    public boolean isSymmetric(TreeNode root) {
        // 拿根节点和自己互相比：自己 vs 自己，左右两边必须互为镜像
        // 空树也自然成立，isMirror(null, null) 会返回 true
        // return isMirror(root,root);
        return root == null || isMirror(root.left, root.right);
    }

    /**
     * 判断 t1 和 t2 是否互为镜像
     * <p>
     * 三步和"相同的树"一模一样，只有最后一行不同：
     *   恰好一个空 -> 形状对不上
     *   两个都空   -> 这一支对齐了
     *   都不空     -> 值相同 + 交叉递归
     */
    public boolean isMirror(TreeNode t1, TreeNode t2) {
        // 一边有节点一边没节点，对折时对不上，结构已经不同
        if (t1 == null ^ t2 == null) {
            return false;
        }
        // 两边都空：这一支同时走到头，算对上
        if (t1 == null && t2 == null) {
            return true;
        }
        // 都不空：本节点值要相同，然后交叉比对
        //   t1.right 对 t2.left —— 对折后右边的人用右肩贴左边人的左肩
        //   t1.left  对 t2.right
        // 如果写成 t1.left 对 t2.left，那就变成"判断两棵子树是否相同"，镜像关系会被漏掉
        // && 仍然短路：值不同就直接返回，不再递归
        return (t1.val == t2.val)
                && isMirror(t1.right, t2.left)
                && isMirror(t1.left, t2.right);
    }

    public static void main(String[] args) {

    }
}
