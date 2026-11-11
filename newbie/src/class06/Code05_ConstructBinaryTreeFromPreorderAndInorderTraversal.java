package class06;

import java.util.HashMap;

/**
 * @ClassName: Code05_ConstructBinaryTreeFromPreorderAndInorderTraversal
 * @Package: class06
 * @Description: 105. 从前序与中序遍历序列构造二叉树 <link><a href="https://leetcode.cn/problems/construct-binary-tree-from-preorder-and-inorder-traversal/description/">...</a></link>
 * @Author HGL
 * @Create: 2026/11/11 13:24
 */
public class Code05_ConstructBinaryTreeFromPreorderAndInorderTraversal {
    /**
     * 树节点：val 是"这一格"里的内容，left / right 是它的左右两个分支
     */
    public static class TreeNode {
        public int val;
        public TreeNode left;
        public TreeNode right;

        TreeNode(int val) {
            this.val = val;
        }
    }

    /**
     * 105. 从前序与中序遍历序列构造二叉树
     * <p>
     * 现实类比：根据两份记录重建一个公司的组织架构。
     *   前序 = 入职名单：领导总比下属先入职，所以名单第一个就是这棵子树的"总经理"
     *   中序 = 座位表：左部门的人坐左半边，右部门的人坐右半边
     * 重建步骤：
     *   1. 入职名单的第一个 -> 造出根节点
     *   2. 去座位表里找他在第几位 mid -> 他左边坐着的人，全都属于左子树
     *   3. 左子树有几个人，就去入职名单里紧跟着取几个人，剩下的一律留给右子树
     *   4. 两段各自递归，重复上面过程
     * <p>
     * 下标怎么切（全题唯一需要记住的推导）：
     *   中序  [il ........ mid-1 | mid | mid+1 ........ ir]
     *                            ↑根
     *         左子树节点数 = mid - il
     * <p>
     *   前序  [pl | pl+1 ......... pl+(mid-il) | pl+(mid-il)+1 ...... pr]
     *          ↑根      左子树（mid-il 个）              右子树
     * <p>
     * 时间 O(N^2) 最坏：找 mid 靠扫描，树退化成链时每层扫描越来越长
     *      （本题 N ≤ 3000，这个量级能过；面试通常要求优化到 O(N)，见 buildTree2）
     * 空间 O(H)：递归栈深度等于树高，全程传下标、不复制数组
     */
    public TreeNode buildTree(int[] preorder, int[] inorder) {
        // 长度对不上说明输入本身就不是一对合法序列，直接返回 null
        if (preorder == null || inorder == null || preorder.length != inorder.length) {
            return null;
        }
        // 传区间下标而不是每次剪切出新数组：省内存，也省复制时间
        return construct(preorder, 0, preorder.length - 1, inorder, 0, inorder.length - 1);
    }

    /**
     * 构造一棵子树并返回它的根
     * pl/pr = 前序区间 [pl, pr]，il/ir = 中序区间 [il, ir]
     * 不变量：两个区间长度永远相等，且描述的是同一棵子树
     */
    private TreeNode construct(int[] preorder, int pl, int pr, int[] inorder, int il, int ir) {
        // 区间空了 = 这棵子树不存在，返回 null 让父节点挂上去
        if (pl > pr) {
            return null;
        }
        // 前序区间的第一个，必然是这棵子树的根
        TreeNode head = new TreeNode(preorder[pl]);
        // 区间里只有一个元素：叶子节点，左右一定为空，提前返回（省掉后面找 mid 的功夫）
        if (pl == pr) {
            return head;
        }
        // 去中序区间里找根的位置：扫描范围是 [il, ir]，一旦找到 mid 就可以算左右子树各多少人
        int mid = il;
        while (inorder[mid] != preorder[pl]) {
            mid++;
        }
        // 左子树：中序取 [il, mid-1]，共 mid-il 个节点
        //         前序紧跟根后面取同样多个：[pl+1, pl+(mid-il)]
        head.left = construct(preorder, pl + 1, pl + mid - il, inorder, il, mid - 1);
        // 右子树：中序取 [mid+1, ir]，前序从 pl+(mid-il)+1 一直取到 pr
        head.right = construct(preorder, pl + mid - il + 1, pr, inorder, mid + 1, ir);
        return head;
    }


    /**
     * 优化版：用哈希表把"找根在中序里的位置"从 O(N) 扫描降到 O(1) 查表
     * <p>
     * 预处理：把中序的 值 -> 下标 全存进 Map。
     * 前提：题目保证节点值互不相同；若有重复值，后写入的会覆盖先写入的，定位就错了。
     * <p>
     * 时间 O(N)：每个节点只处理一次，查 mid 是 O(1)
     * 空间 O(N)：Map 存 N 个键值对，再加上递归栈
     */
    public TreeNode buildTree2(int[] preorder, int[] inorder) {
        if (preorder == null || inorder == null || preorder.length != inorder.length) {
            return null;
        }
        // 一次预处理：值和下标绑定，后面就不需要再扫描了
        HashMap<Integer, Integer> inorderMap = new HashMap<>();
        for (int i = 0; i < inorder.length; i++) {
            inorderMap.put(inorder[i], i);
        }
        return construct2(preorder, 0, preorder.length - 1, inorder, 0, inorder.length - 1, inorderMap);
    }

    /**
     * 和 construct 完全同构，唯一区别：mid 用查表代替扫描
     * <p>
     * 小冗余：inorder 数组在这里已经用不上了（只要 Map），保留只是为了和上面保持同一套参数，
     * 实际可以删掉，少传一个参数。
     */
    private TreeNode construct2(int[] preorder, int pl, int pr, int[] inorder, int il, int ir, HashMap<Integer, Integer> inorderMap) {
        // 空区间 = 子树不存在
        if (pl > pr) {
            return null;
        }
        // 前序第一个就是根
        TreeNode head = new TreeNode(preorder[pl]);
        // 只剩一个元素，直接当叶子返回
        if (pl == pr) {
            return head;
        }
        // 唯一改动：O(1) 查根在中序中的下标
        int mid = inorderMap.get(preorder[pl]);
        // 切分规则和上面一字不差：左区间大小 mid-il，前序跟着取同样多个
        head.left = construct2(preorder, pl + 1, pl + mid - il, inorder, il, mid - 1, inorderMap);
        head.right = construct2(preorder, pl + mid - il + 1, pr, inorder, mid + 1, ir, inorderMap);
        return head;
    }

    public static void main(String[] args) {
    }
}
