package class07;

/**
 * @ClassName: Code02_BalancedBinaryTree
 * @Package: class07
 * @Description: <link><a href="https://leetcode.cn/problems/balanced-binary-tree">110. 平衡二叉树</a></link>
 * @Author HGL
 * @Create: 2026/11/16 16:01
 */
public class Code02_BalancedBinaryTree {

    public static class TreeNode {
        public int val;
        public TreeNode left;
        public TreeNode right;

        TreeNode(int val) {
            this.val = val;
        }
    }

    /*
     * =========================================================================
     * 110. 平衡二叉树 —— 两种解法对照
     * =========================================================================
     *
     * 题意：判断整棵树是否“高度平衡”——对每一个节点都要求左右子树高度差 ≤ 1，
     *      不是只查根。空树算平衡。
     *
     * 例 1（平衡，返回 true）：
     *        3
     *       / \
     *      9  20
     *         /  \
     *        15   7
     *   根处 |h(9) - h(20)| = |1 - 2| = 1，其余节点都是叶子
     *
     * 例 2（不平衡，返回 false）：
     *        1
     *       / \
     *      2   3
     *       \   \
     *        4   5
     *       /
     *      6
     *   根处 |h(2) - h(3)| = |3 - 2| = 1 也过关，
     *   但节点 2 是 |h(null) - h(4)| = |0 - 2| = 2 → 整树不平衡
     *
     * 核心观察：“平衡”的定义本身是递归的，等价于三个条件同时成立：
     *   1. 根处高度差 ≤ 1
     *   2. 左子树整体平衡
     *   3. 右子树整体平衡
     * 只查第 1 条会漏（例 2 就是反例）；只查第 2、3 条也会漏（根可以一边高一边低）。
     *
     * 现实类比：体检。
     * “这棵子树合不合格”不能只看它自己这一节的关节差，
     * 还得把左右两边的体检报告都收上来一起看。
     *   自顶向下的写法 = 每到一个科室就把整条胳膊重新拍一遍片子；
     *   自底向上的写法 = 下级先交报告，上级只汇总一次。
     *
     * -------------------------------------------------------------------------
     * 版本一 与 版本二/三 的根本差别：同一份信息，取了几次
     * -------------------------------------------------------------------------
     * 每个节点身上只有两份信息：高度、是否平衡。
     *   版本一：height() 取高度、isBalanced() 取结论，是两趟递归分别去拿；
     *           而 isBalanced() 在每个节点上又要各调一次 height()，
     *           于是同一个节点被反复经过 —— 这就是版本一更慢的来源。
     *   版本二/三：让一个函数一次递归把两份信息一起带回，
     *           每个节点只经过一次 —— 这就是 O(N) 的来源。
     *
     * 三个版本的复杂度对比：
     * 版本一 isBalanced   自顶向下，不携带信息，每层重算    时间 O(N log N) 最坏    空间 O(H)
     * 版本二 isBalanced2  自底向上，-1 哨兵压进一个 int     时间 O(N)，左废可剪枝   空间 O(H)
     * 版本三 isBalanced3  自底向上，new Info 装两个字段     时间 O(N)，无短路走满   空间 O(H)+O(N) 个 Info
     *
     * 其中 H 为树高；链状树时三个版本的空间都退化为 O(N)。
     *
     * 版本二 vs 版本三：语义完全等价，只差“怎么把两份信息带回”
     *   版本二把 -1 压进 int —— 省内存、能剪枝，但只在“值域非负 + 只有一个哨兵”时才成立；
     *   版本三光明正大地开个对象 —— 每节点一次 new，但多问一件事只需加一个字段。
     *   前者是技巧，后者是骨架；面试先说清版本三的“要汇报什么”，思路不容易散。
     *
     * -------------------------------------------------------------------------
     * 一个重要纠正：版本一是 O(N log N)，不是常说的 O(N²)
     * -------------------------------------------------------------------------
     * 很多题解说“每个节点都要调一次 height()，所以 O(N²)”，这个说法忽略了 && 短路：
     * 根处差一旦 > 1，左右子树根本不会被递归进入。
     *   1. 被真正进入的节点（记为集合 R）一定满足：它所有祖先都通过了差 ≤ 1 的检查，
     *      于是 R 本身就是一棵高度平衡的树，深度只有 O(log N)。
     *   2. 进入节点 v 的开销正好是 size(v)（两次 height 合起来把整棵子树走全）。
     *   3. 总开销 = Σ size(v) ≤ N × O(log N) = O(N log N)。
     * 极端反例最能说明问题：左斜链在根处差就是 N-1 > 1，直接短路返回，只花 O(N)。
     * 穷举 n ≤ 11 的全部二叉树形状（共 58786 个），最大访问次数依次为：
     *   1, 3, 5, 8, 11, 14, 18, 22, 26, 30, 33
     * 与 n·log2(n) 同量级，远低于 n²/2 = 60.5；而“最大形状”基本就是尽量完整的树。
     * 面试若按套路答 O(N²)，要知道那是“忽略短路”得到的粗上界，不是紧确界。
     */

    /**
     * 版本一：自顶向下 —— 每个节点都重新问一次高度，O(N log N)，不是 O(N²)
     * <p>
     * 写法最直白：先看本节点差是否 ≤ 1，再把左右子树各自递归判一次。
     * 代价是 height() 不记忆，每个节点的高度会被反复重算。
     * 但 && 短路会让歪树在根处就返回，所以真实上界是 O(N log N)，
     * 而不是“每个节点都走一遍”推出来的 O(N²) —— 完整推导见文件顶部。
     * <p>
     * 时间 O(N log N) 最坏；空间 O(H)
     *
     * @param root 根节点
     * @return 整棵树是否高度平衡
     */
    public boolean isBalanced(TreeNode root) {
        // 空树 / 单节点：没有左右可差，直接算平衡
        if (root == null) {
            return true;
        }
        // 三个条件用 && 串起来，短路真的有用：
        //   根处已经差超过 1 时，后面两次递归根本不执行；
        //   左子树已经不平衡时，右子树也不会再去看
        // 漏写任何一个 isBalanced(...) 都会把“根处合格但内部歪掉”的树误判为平衡
        return Math.abs(height(root.left) - height(root.right)) <= 1 && isBalanced(root.left) && isBalanced(root.right);
    }

    /**
     * 版本一的高度函数（自顶向下版专用）
     * <p>
     * 口径：按“节点数”算，空树 0、叶子 1。
     * 换成“边数”口径（空树 -1、叶子 0）结论完全一样——
     * 因为左右相减时那个常数会互相抵消——但整套代码必须口径统一，不能一边节点数一边边数。
     *
     * @param root 子树根节点
     * @return 子树高度；空树返回 0
     */
    private int height(TreeNode root) {
        if (root == null) {
            return 0;
        }
        // 本层 1 + 左右两边更高的那一支。Math.max 少写一边就只能算出半边高度
        return 1 + Math.max(height(root.left), height(root.right));
    }

    /**
     * 版本二：自底向上（最优）—— 高度与平衡结论一次带回，O(N)
     * <p>
     * 关键动作：把 depth() 的返回值复用成两条通道
     * <pre>
     * 返回 >= 0 ：这棵子树的真实高度
     * 返回 -1   ：这棵子树已经不平衡，别再用它算高度
     * </pre>
     * -1 可以安全当哨兵，因为真实高度永远非负。
     * <p>
     * 顺序必须是“先递归、后判断”：只有把左右两份报告都收上来，
     * 才知道本节点的差是多少、以及左右各自是否已经废了。
     * 这和版本一“先判断、后递归”的顺序正好相反，也正是省掉重复计算的原因。
     * <p>
     * 时间 O(N)：每个节点恰好进入一次 depth()；
     *             left 已返回 -1 时提前 return，右边那棵子树连走都不走，属于额外剪枝。
     * 空间 O(H)：递归栈深度，链状树退化到 O(N)
     *
     * @param root 根节点
     * @return 整棵树是否高度平衡
     */
    public boolean isBalanced2(TreeNode root) {
        // 顶层只需要一个“是不是 -1”的结论，高度本身用完就丢
        return depth(root) != -1;
    }

    /**
     * 版本二核心：求高度，顺带检查平衡（返回值一值两用）
     *
     * @param node 子树根节点
     * @return 子树真实高度（非负）；一旦发现不平衡返回 -1
     */
    private int depth(TreeNode node) {
        if (node == null) {
            return 0;
        }
        // 先要左报告；左报告是 -1 说明左边已经废了，右边根本不用算
        int left = depth(node.left);
        if (left == -1) {
            return -1;
        }
        int right = depth(node.right);
        if (right == -1) {
            return -1;
        }
        // 注意顺序：-1 必须在“比高度差”之前就排掉。
        // 假设去掉上面两处提前返回，直接算 Math.abs(left - right)：
        // left = -1、right = 0 时得到 1，不满足 > 1，
        // 于是会向上返回一个假的“高度”，那棵坏掉的子树就被悄悄漏掉了
        if (Math.abs(left - right) > 1) {
            return -1;
        }
        // 两份报告都健康，才轮到算本层高度（和版本一的 height() 完全同一行逻辑）
        return 1 + Math.max(left, right);
    }

    /**
     * 版本三的“报告单”：每棵子树向父节点汇报的两件事
     * <p>
     * 这就是“返回值封装成对象”的通用骨架 —— 树形 DP 的标准起手式。
     * 以后题目若还要多问一件事（子树大小、是否 BST、最大路径和……），
     * 往这里加一个字段就行，递归骨架完全不用动。
     * <p>
     * 代价：每个节点都会 new 一个 Info，共 N 个短命对象；
     * 换来的是一份谁都能看懂、谁都能扩展的接口。
     * <p>
     * 字段全加 final：报告单一旦生成就只读。
     * 递归里一份报告会被父节点拿去算高度差，若这时谁还能改它，排查起来非常痛苦；
     * final 把这种可能性从源头直接掐掉。
     */
    public static class Info {
        public final boolean isBalanced;
        public final int height;

        public Info(boolean isBalanced, int height) {
            this.isBalanced = isBalanced;
            this.height = height;
        }
    }

    /**
     * 版本三：返回值封装成“报告单”—— 树形 DP 的通用写法，O(N)
     * <p>
     * 和版本二的差别只在“怎么把两份信息带回”：
     * 版本二用一个 -1 哨兵把两份信息压进一个 int（技巧，省资源但不可扩展）；
     * 版本三光明正大地开个对象，两个字段各存一份（直白，可扩展但每节点一次 new）。
     * 两者语义完全等价，同一棵树上的结论必然一致。
     * <p>
     * 现实类比：版本二是“暗号”，版本三是“填表”。
     * 暗号只报一个数，事先约定 -1 代表“出事了”，传得快，但只能表达一件事；
     * 表格有几栏填几栏，多问一项就多印一栏，慢一点但什么都能装。
     * 失效边界：暗号成立的前提是“两份信息不会撞车”（高度永远非负，所以 -1 可以当标记）。
     * 一旦这个前提不成立，压缩编码就不能用，只能老老实实开对象。
     * <p>
     * 时间 O(N)：每个节点恰好被 process 进入一次。
     *            注意这里**没有短路**：左边已经不平衡，右边仍然会走完，
     *            所以是“稳定 N 次”，而不是版本二的“最多 N 次”。
     * 空间 O(H) 递归栈 + O(N) 个 Info 短命对象（版本二只有栈）
     */
    public boolean isBalanced3(TreeNode root) {
        return process(root).isBalanced;
    }

    /**
     * 版本三核心：后序收左右两份报告，再交自己这份
     * <p>
     * 递归顺序和版本二完全一样（先递归、后判断），只是不再提前返回。
     * 声明成 private：它只是 isBalanced3 的内部递归，对外不需要暴露，
     * 也不应该让调用方绕过 isBalanced3 直接拿到 Info。
     *
     * @param node 子树根节点
     * @return 这棵子树的报告单：是否平衡 + 高度
     */
    private static Info process(TreeNode node) {
        if (node == null) {
            // 空树：高度 0、天然平衡。和版本二 depth(null) 返回 0 是同一个约定
            return new Info(true, 0);
        }
        // 先收齐左右两份报告
        Info left = process(node.left);
        Info right = process(node.right);
        // 本层高度：1 + 两边更高的那支（与版本一、二完全同一行逻辑）
        int height = 1 + Math.max(left.height, right.height);
        // 三个条件：左边自己平衡、右边自己平衡、本层差不超 1 —— 与版本一的三条件一一对应
        // Math.abs(...) < 2 就是 <= 1，两种写法等价，别当成两个不同的判据
        boolean isBalanced = left.isBalanced && right.isBalanced && Math.abs(left.height - right.height) < 2;
        return new Info(isBalanced, height);
    }

    public static void main(String[] args) {
        Code02_BalancedBinaryTree solution = new Code02_BalancedBinaryTree();

        // 例 1：平衡树，三个版本都应为 true
        TreeNode balanced = new TreeNode(3);
        balanced.left = new TreeNode(9);
        balanced.right = new TreeNode(20);
        balanced.right.left = new TreeNode(15);
        balanced.right.right = new TreeNode(7);
        System.out.println("例1 平衡树        : v1=" + solution.isBalanced(balanced)
                + ", v2=" + solution.isBalanced2(balanced)
                + ", v3=" + solution.isBalanced3(balanced));

        // 例 2：根处差 1 但节点 2 歪了，三个版本都应为 false
        // 只把根处差当唯一判据的写法，会在这棵树上错报 true
        TreeNode skewedInside = new TreeNode(1);
        skewedInside.left = new TreeNode(2);
        skewedInside.right = new TreeNode(3);
        skewedInside.left.right = new TreeNode(4);
        skewedInside.right.right = new TreeNode(5);
        skewedInside.left.right.left = new TreeNode(6);
        System.out.println("例2 根合格内部歪   : v1=" + solution.isBalanced(skewedInside)
                + ", v2=" + solution.isBalanced2(skewedInside)
                + ", v3=" + solution.isBalanced3(skewedInside));
    }
}
