package class06;

/**
 * @ClassName: Code02_SameTree
 * @Package: class06
 * @Description: 相同的树 <link><a href="https://leetcode.cn/problems/same-tree/description/">...</a></link>
 * @Author HGL
 * @Create: 2026/11/11 10:42
 */
public class Code02_SameTree {

    /**
     * 树节点：val 是"这一格"里的内容，left / right 是它的左右两个分支
     */
    public static class TreeNode {
        public int val;
        public TreeNode left;
        public TreeNode right;
    }

    /**
     * 判断两棵树是否完全相同：结构一样，且每个位置上的值都一样
     * <p>
     * 现实类比：逐章核对两本手册的目录。
     * 拿到两个"章节位置"，先看它们存不存在：
     *   - 一本有这一章、另一本没有 -> 结构已经不一致，直接判定不同
     *   - 两本都没有这一章 -> 这一段一起走到头了，对得上
     *   - 两本都有 -> 再看章节标题（val）是否相同，然后递归核对左、右两个子目录
     * <p>
     * 三行判断的映射：
     *   恰好一个空 = 形状对不上；都空 = 同时到底，对得上；都不空 = 比内容 + 比左右
     * <p>
     * 时间 O(min(N, M))：一旦某处不同就立即返回，不会白跑完整棵树
     * 空间 O(min(H1, H2))：递归栈深度不超过较矮那棵树的高度
     */
    public boolean isSameTree(TreeNode p, TreeNode q) {
        // "^" 是异或：两个布尔值不一样时为 true、一样时为 false
        // 所以它恰好在"一个为空、另一个不空"时为 true -> 形状已经不同，直接 false
        // 两边都不空时：false ^ false = false，不进入这里
        // 两边都空时：  true  ^ true  = false，也不进入这里（留给下面那个 if 处理）
        if (p == null ^ q == null) {
            return false;
        }
        // 能走到这里，"一个空一个不空"已被排除，剩下的可能就是两个都空
        // 两边同时到底，说明这一支完全对得上，不用再往下比了
        if (p == null && q == null) {
            return true;
        }
        // 两个节点都在：本格内容要相同，并且左枝、右枝也要分别完全相同
        // && 有短路效果：val 一旦不同，后面两次递归根本不会执行
        return p.val == q.val && isSameTree(p.left, q.left) && isSameTree(p.right, q.right);
    }

    public static void main(String[] args) {

    }
}
