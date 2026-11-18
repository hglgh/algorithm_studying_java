package class07;

import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

/**
 * @ClassName: Code01_BinaryTreeLevelOrderTraversalII
 * @Package: class07
 * @Description: <link><a href="https://leetcode.cn/problems/binary-tree-level-order-traversal-ii/">107. 二叉树的层序遍历 II</a></link>
 * @Author HGL
 * @Create: 2026/11/16 14:49
 * <p>
 * 注意结构：levelOrderBottom、demoStackImplementations、main 都写在嵌套类 TreeNode 里。
 * 直接运行外层类会提示“找不到 main 方法”，真实入口是 class07.Code01_BinaryTreeLevelOrderTraversalII$TreeNode。
 * LeetCode 提交时，levelOrderBottom 应放回外层类。
 */
public class Code01_BinaryTreeLevelOrderTraversalII {
    public static class TreeNode {
        public int val;
        public TreeNode left;
        public TreeNode right;

        TreeNode(int val) {
            this.val = val;
        }

        /**
         * 层序遍历 II：自底向上，逐层返回节点值
         * <pre>
         *          3
         *         / \
         *        9   20
         *           /  \
         *         15    7
         *
         * 第 0 层 [3]，第 1 层 [9, 20]，第 2 层 [15, 7]
         * 输出 [[15, 7], [9, 20], [3]]，和普通层序遍历正好上下颠倒
         * </pre>
         * <p>
         * 现实类比：奶茶店按“批”叫号。
         * 店员先点清这一批有几个人（size），就只叫这么多人；
         * 这批人点单时，新来的顾客（左右孩子）只能排到队尾，等下一批再叫。
         * 所以关键动作是“先点人、再叫号”——
         * 一旦边叫边数，队伍会一边变长，批次就混成一锅了。
         * <p>
         * 思路（两步）：
         * 1. 定格本层人数：每轮循环开头取 size = queue.size()，本轮只消费这 size 个节点；
         *    它们的孩子入队后属于下一层，不会被本轮碰到
         * 2. 头部插入：本层走完，把这一层从结果链表“头部”塞进去；
         *    从上往下一层层前插，最终自然就是自底向上的顺序
         * <p>
         * 时间 O(N)：每个节点入队一次、出队一次，val 只读一次；LinkedList 的 addFirst 是 O(1)
         * 空间 O(N)：队列最宽时存最后一层节点（完全二叉树约 N/2），结果集存全部 N 个值
         *
         * @param root 根节点
         * @return 自底向上的逐层节点值
         */
        public static List<List<Integer>> levelOrderBottom(TreeNode root) {
            // 类型必须声明成 LinkedList：下面要用 addFirst 头插。
            // ArrayList 头插是 O(n)（整体后移），LinkedList 头插是 O(1)，这正是本题“倒序”几乎免费的实现
            List<List<Integer>> linkedList = new LinkedList<>();
            // 空树返回空列表而不是 null，调用方可以直接 for 循环，不必判空
            if (root == null) {
                return linkedList;
            }
            // 队列只放“还没处理的节点”，入队顺序天然就是层序：左孩子先于右孩子入队
            LinkedList<TreeNode> queue = new LinkedList<>();
            queue.add(root);
            // 外循环每转一圈 = 处理完一整层
            while (!queue.isEmpty()) {
                // 关键一行：先定格本层人数，size 取出后本轮不再变
                // 若写成 for (int i = 0; i < queue.size(); i++)，队列边循环边长，批次直接混掉
                int size = queue.size();
                // 本层只是尾部追加，ArrayList 也完全正确；这里用 LinkedList 只为和结果集保持同一套写法
                List<Integer> level = new LinkedList<>();
                // 只消费本轮开头定格的那 size 个节点
                for (int i = 0; i < size; i++) {
                    // 进循环前队列非空且 size 已定格，poll 一定拿得到节点
                    // 注意 assert 默认不生效，要加 JVM 参数 -ea 才真正检查，这里只是给读代码的人一个承诺
                    TreeNode node = queue.poll();
                    assert node != null;
                    level.add(node.val);
                    // 孩子入队后排到队尾，属于下一层，本轮 for 循环碰不到它们
                    if (node.left != null) {
                        queue.add(node.left);
                    }
                    if (node.right != null) {
                        queue.add(node.right);
                    }
                }
                // 用头插代替“最后整体 reverse”：边遍历边倒序，省掉最后那次 O(N) 翻转
                linkedList.addFirst(level);
            }
            return linkedList;
        }

        public static void main(String[] args) {
            TreeNode root = new TreeNode(3);
            root.left = new TreeNode(9);
            root.right = new TreeNode(20);
            root.right.left = new TreeNode(15);
            root.right.right = new TreeNode(7);
            List<List<Integer>> result = levelOrderBottom(root);
            System.out.println(result);

            demoStackImplementations();
        }

        /**
         * 栈的三种实现方式对照演示：同一条 LIFO 规则，三种不同的落地
         * <pre>
         * 操作        Stack(Vector)        LinkedList          int[] 数组
         * 压栈        push(e) / add(e)     addLast(e)          arr[index++] = e
         * 弹栈        pop()                pollLast()          arr[--index]
         * 读栈顶      peek()               peekLast()          arr[index - 1]
         * 判空        isEmpty()            isEmpty()           index == 0
         * 空栈弹栈    抛 EmptyStackException   返回 null         抛 ArrayIndexOutOfBoundsException
         * 线程安全    是（方法全加锁）       否                   否
         * 底层结构    可扩容数组           双向链表              定长数组
         * </pre>
         * <p>
         * 现实类比：一口只有一个开口的竖井。
         * 往里扔（压栈）和往外拿（弹栈）都只能发生在同一个口，
         * 所以“最后扔进去的最先被拿出来”是这口井的物理规律，不是敲代码的人定的。
         * 三种实现只是井的材料不同（水泥 / 塑料 / 现挖），规则一模一样，
         * 差别只在哪里更省力、更安全。
         * <p>
         * 选型建议：
         * - Stack：语义最清楚，但每个方法都带 synchronized，单线程下白付锁开销，属于老代码常见写法
         * - LinkedList：不用付锁开销，但每个元素要包一层 Node（对象头 + 前后指针），
         *   内存比数组实现贵好几倍，节点散落还会拉低 CPU 缓存命中率
         * - int[]：最朴素的思路，手写时只要把 index 的“后自增 / 前自减”配对就没错
         * - 生产代码首选 ArrayDeque：数组实现 + 无同步，是 Java 官方推荐的栈实现
         */
        public static void demoStackImplementations() {
            // ===== 方式一：Stack —— JDK 1.0 的老式栈 =====
            // 底层是可扩容数组，语义最直白；代价是所有方法都带 synchronized，单线程下白付锁开销
            Stack<Integer> stack1 = new Stack<>();
            stack1.add(1);                  // 等价于 push(1)，Vector 留下的同一个方法
            stack1.add(2);
            stack1.add(3);
            System.out.println(stack1);     // [1, 2, 3]：打印顺序 = 入栈顺序，栈顶排在最后
            stack1.pop();                   // 弹出 3；对空栈调 pop() 会抛 EmptyStackException
            stack1.pop();                   // 弹出 2
            System.out.println(stack1);     // [1]

            // ===== 方式二：LinkedList 当栈 —— 把链表的“尾巴”当栈顶 =====
            // addLast 和 pollLast 都在链表尾操作，都是 O(1)，而且不用付同步开销
            // 代价：每个元素额外包一层 Node，内存比数组实现贵几倍，缓存也不友好
            LinkedList<Integer> stack2 = new LinkedList<>();
            stack2.addLast(1);              // 压栈：从尾部进
            stack2.addLast(2);
            stack2.addLast(3);
            System.out.println(stack2);     // [1, 2, 3]：同样栈顶在最后
            stack2.pollLast();              // 弹栈：从尾部出，返回被弹出的元素
            stack2.pollLast();              // 空表时 pollLast() 返回 null，不像 pop() 那样抛异常
            System.out.println(stack2);     // [1]

            // ===== 方式三：int[] 手写栈 —— 最朴素，也是常数最快的思路 =====
            // 先把 index 的含义钉死：它不是“元素个数”，而是“下一个空位的下标”
            // 有了这个定义，两行的正负号就唯一确定了，不需要背：
            //   压栈 arr[index++] = v —— 先往 arr[index] 写，再 index + 1（后自增）
            //   弹栈 arr[--index]    —— 先 index - 1，再读 arr[index]（前自减）
            // 一处后自增配一处前自减，正好抵净；写成 index-- 或 ++index 就会读到脏值或越界
            int[] arr = new int[10];
            int index = 0;
            arr[index++] = 10;                  // arr[0] = 10，index → 1
            arr[index++] = 20;                  // arr[1] = 20，index → 2
            arr[index++] = 30;                  // arr[2] = 30，index → 3
            System.out.println(arr[--index]);   // index → 2，读 arr[2] = 30
            System.out.println(arr[--index]);   // index → 1，读 arr[1] = 20
            System.out.println(arr[--index]);   // index → 0，读 arr[0] = 10
        }
    }
}
