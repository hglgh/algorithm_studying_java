package class07;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @ClassName: Code05_PathSumII
 * @Package: class07
 * @Description: <link><a href="https://leetcode.cn/problems/path-sum-ii">113. 路径总和 II</a></link>
 * @Author HGL
 * @Create: 2026/11/18 9:30
 */
public class Code05_PathSumII {
    public record TreeNode(int val, TreeNode left, TreeNode right) {
    }
    /**
     * 113. 路径总和 II：找出“所有”根到叶子且和等于 targetSum 的路径
     * <pre>
     *              5
     *             / \
     *            4   8
     *           /   / \
     *          11  13  4
     *         /  \    / \
     *        7    2  5   1
     *
     * targetSum = 22 → [[5,4,11,2], [5,8,4,5]]
     * 和 112 的区别：112 只问“有没有”（命中就能收工），
     * 113 要“全都要”（必须把整棵树走完，一条都不能漏）
     * </pre>
     * <p>
     * 现实类比：和 112 同一趟出差报账，这次不是问“有没有一条刚好花完预算的路线”，
     * 而是要把“所有恰好花完预算的路线”都抄进本子。
     * 本子只有一条（path 是所有分支共用的同一条列表），
     * 每走进一个城市就记一笔，退出来必须擦掉，否则下一条路线会带上上一条的痕迹。
     * <p>
     * 思路（前序记路径 + 回溯擦除 + 叶子处拷快照）：
     * 1. path 全程只有一份：进入节点 add，离开节点 removeLast，净变化恒为 0
     * 2. 只有走到叶子且剩余目标归零，才把 path 的“快照”抄进答案
     * <p>
     * 时间 O(N) 主流程（每个节点进出各一次）+ 拷贝快照的开销；
     *            最坏是链状树 O(N²)（每条叶子路径都要拷 O(N)），平衡树为 O(N log N)
     * 空间 O(H)：递归栈 + 回溯用的 path；答案集本身不算额外空间
     * <p>
     * 常见误区：
     * - res.add(path)：存的是引用，后续回溯会把已记录的答案改脏，必须 new ArrayList<>(path) 拷快照
     * - 忘记 removeLast：残留值带进兄弟分支，出现 [5,4,8,4,1] 这类脏路径
     * - 用 112 的“命中就剪枝”思路：113 要找全部，不能提前收工
     * - 空树返回 null：应返回空列表，调用方可以直接遍历
     */
    public List<List<Integer>> pathSum(TreeNode root, int targetSum) {
        // 空树返回空列表（不是 null），调用方可以直接 for 遍历，不必判空
        if (root == null){
            return Collections.emptyList();
        }
        List<List<Integer>> res = new ArrayList<>();
        // path 只 new 这一次，全程靠 add / removeLast 维护
        process(root, targetSum, new ArrayList<>(), res);
        return res;
    }

    /**
     * path 是所有递归分支共用的同一条可变列表，不是每层一份副本。
     * 进出契约：进入节点 add 一次，离开节点 removeLast 一次，函数净变化为 0，
     * 这样兄弟分支拿到的 path 永远是干净的（像一张共用的路线图，走出去要擦掉自己那一笔）。
     * <p>
     * 为什么不让每层 new ArrayList<>(path) 免去回溯：
     * 那样每层都要 O(H) 拷贝，链状树会退化到 O(N²)；共享 + 撤销则是每步 O(1)。
     *
     * @param node      当前节点
     * @param targetSum 走到本节点时还差多少
     * @param path      当前路径（所有递归层共用同一份）
     * @param res       收集所有合法路径
     */
    private void process(TreeNode node, int targetSum, List<Integer> path, List<List<Integer>> res) {
        path.add(node.val);                 // 进节点：把自己写进当前路径
        int remain = targetSum - node.val;
        // 叶子且剩余目标恰好被当前节点值抵消，说明 path 就是一条合法路径
        if (node.left == null && node.right == null && remain == 0) {
            // 必须拷贝快照：path 之后还会被回溯修改，直接存引用会被改脏
            res.add(new ArrayList<>(path));
        }
        if (node.left != null) {
            process(node.left, remain, path, res);
        }
        if (node.right != null) {
            process(node.right, remain, path, res);
        }
        // 出节点：擦掉第一行写下的那一笔，与 add 严格配对；
        // 若省略此行，残留值会带进兄弟分支，答案出现 [5,4,8,4,1] 这类脏路径
        path.removeLast();
    }
}
