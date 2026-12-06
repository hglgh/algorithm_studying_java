package class05;

import class05.Code03_DoubleLinkedListQuickSort.Node;

import static class05.Code03_DoubleLinkedListQuickSort.cloneDoubleLinkedList;
import static class05.Code03_DoubleLinkedListQuickSort.doubleLinkedListToString;
import static class05.Code03_DoubleLinkedListQuickSort.equal;
import static class05.Code03_DoubleLinkedListQuickSort.generateRandomDoubleLinkedList;
import static class05.Code03_DoubleLinkedListQuickSort.quickSort;
import static class05.Code03_DoubleLinkedListQuickSort.sort;

/**
 * @ClassName: Code04_DoubleLinkedListMergeSort
 * @Package: class05
 * @Description: LeetCode 148 排序链表的双向链表归并版（产出升序，正反两条链都保持完整）
 * @Author HGL
 * @Create: 2026/12/02
 * <p>
 * 现实类比：两摞已经按身高排好的卡片，每次比较两摞的顶卡，把矮的那张抽出来接到新摞的底部，
 * 直到某一摞抽空，再把另一摞剩下的整段接上 —— 这就是 merge（合并）。
 * 归并排序 = 先把整摞不断对半拆成单张卡（单张天然有序），再两两合并回一大摞。
 * 映射：卡片 = Node，抽卡接底 = cur.next = 选中节点 + 选中节点.last = cur，两摞 = h1/h2，新摞 = dummy 起的链。
 * 失真边界：双向链表每接一张卡必须拉两条边（next + last），只接 next 会断掉反向链
 * （实测见 equal 的双向校验：正向值序列相同，反向露馅）。
 * <p>
 * 两步口诀：拆到单节点天然有序，两两合并小数先接；
 * 自顶向下递归着拆，自底向上按段翻倍并。
 * <p>
 * 三组镜像对照：
 * - 与 class04 数组归并：数组靠下标 mid 拆 + help 数组合并（O(N) 额外空间）；
 *   链表靠断指针拆 + 原地接边合并（无 help 数组）。归并"先劈后合、合时结算"的账单完全同源。
 * - 与 Code03 链表快排：快排"劈时就位"（partition 干活，不稳定，最坏 O(N²)）；
 *   归并"合时结算"（merge 干活，稳定，恒 O(N log N)）。两者都返回新头，但归并的头不一定换人。
 * - 自顶向下 vs 自底向上：同一套 merge，拆法不同 —— 递归版快慢指针找中点（O(log N) 栈），
 *   迭代版 step 从 1 翻倍按段切（O(1) 额外空间，§7 标注的主流最优解）。
 * <p>
 * 复杂度：时间恒 O(N log N)（两版同，每层合并 O(N)，共 log N 层）；
 * 空间自顶向下 O(log N) 递归栈、自底向上 O(1)（dummy 哨兵是常数个临时节点，无递归栈、无 help）。
 * 稳定性：稳定 —— merge 用 <= 让左段（原序在前）优先，相等元素相对次序不变（与快排不稳定对照）。
 * <p>
 * LeetCode 148 说明：官方是单链表 ListNode{val, next}，本文件复用 Code03 的双向 Node{value, last, next}
 * 以便与链表快排做双向对拍；合并逻辑除多维护一条 last 边外与 LC148 完全一致，sortList 即提交入口名。
 */
public class Code04_DoubleLinkedListMergeSort {

    /**
     * 对外入口（LeetCode 148 提交名）：升序排序整条双向链表，返回排好序的新头。
     * 默认走自底向上迭代版 —— O(1) 额外空间，是 §7 标注的主流最优解。
     * 想对照递归版直接调 sortListTopDown。
     */
    public static Node sortList(Node head) {
        return sortListBottomUp(head);
    }

    /**
     * 自顶向下递归版：快慢指针找中点 → 断开成两半 → 各自递归排好 → merge 合并。
     * 契约：head.last == null（独立段头），返回的新头 last 也为 null、尾 next 为 null。
     * <p>
     * 为什么 fast 从 head.next 起步而不是 head：偶数个节点时让 slow 停在"前半段的尾"，
     * 这样 mid = slow.next 恰好是后半段头，两半尽量均分（左半 ≤ 右半），递归深度 O(log N)。
     * 若 fast 从 head 起步，slow 会停在后半段头，左半比右半多一个，虽仍正确但分割偏斜。
     */
    public static Node sortListTopDown(Node head) {
        if (head == null || head.next == null) {
            return head; // 空链或单节点天然有序，也是递归的终止边界
        }
        Node slow = head;
        Node fast = head.next; // fast 先走一步，保证 slow 停在前半段尾
        while (fast != null && fast.next != null) {
            slow = slow.next;      // 慢指针一次一步
            fast = fast.next.next; // 快指针一次两步，快到尾时慢恰在中点
        }
        Node mid = slow.next; // 后半段头
        slow.next = null;     // 断前半段尾：不切断的话左半递归会拖着右半一起走
        mid.last = null;      // 后半段新头松手：否则右半反向遍历会拖回左半（双向契约）
        Node left = sortListTopDown(head);  // 递归排左半
        Node right = sortListTopDown(mid);  // 递归排右半
        return merge(left, right);          // 合时结算：两条有序链并成一条
    }

    /**
     * 自底向上迭代版（O(1) 额外空间）：step 从 1 开始每轮翻倍，
     * 每轮把整条链按 step 切段、相邻两段 merge，再串回一条；log N 轮后整体有序。
     * <p>
     * 为什么不需要递归栈：拆分不再"先劈到底再回合并"，而是"先并相邻单节点成对，
     * 再并相邻对成四元组……"自底向上滚雪球，用 step 显式表达当前段长，省掉 O(log N) 栈。
     * 循环条件 step < N 不计算 2*step，避免 step 接近上限时左移溢出翻负（项目迭代归并约定）。
     */
    public static Node sortListBottomUp(Node head) {
        if (head == null || head.next == null) {
            return head; // 空链或单节点天然有序
        }
        int N = length(head); // 链表没有 length 字段，先走一遍数出 N 决定翻倍轮数
        Node dummy = new Node(0); // 哨兵头：统一"第一段往哪接"的特判，值 0 不参与比较
        dummy.next = head;
        for (int step = 1; step < N; step <<= 1) {
            Node prev = dummy;     // 本轮已合并输出链的尾，初始是哨兵
            Node cur = dummy.next; // 本轮待处理段的起点
            while (cur != null) {
                Node left = cur;            // 左段：从 cur 起切 step 个
                Node right = split(left, step); // 切下左段后，right 是剩余起点（右段头）
                cur = split(right, step);       // 再切 step 个作右段，cur 跳到下一轮待处理起点
                Node merged = merge(left, right); // 合并相邻两段（右段可能不足 step 或为空）
                prev.next = merged;  // 把合并结果接到输出链尾：两条边都要拉
                merged.last = prev;
                while (prev.next != null) {
                    prev = prev.next; // prev 走到 merged 的尾，作下一段的接入点
                }
            }
            // 本轮结束，dummy.next 已是"按 step 段两两合并"后的新头，下一轮在此基础上翻倍
        }
        Node h = dummy.next;
        h.last = null; // 去掉哨兵的反手：新头 last 必须为 null（双向契约）
        return h;
    }

    /**
     * 合并两条各自有序的双向链表，返回合并后的新头（升序，正反链完整）。
     * 这是归并排序唯一"干活结算"的地方，两版排序共用同一段 merge。
     * <p>
     * 口诀：两摞顶卡比一比，小的抽出接新底；一摞抽空剩整段，直接接上不用比。
     * 关键：每接一个节点拉两条边（cur.next = 选中 + 选中.last = cur），<= 让 h1 优先保证稳定。
     */
    public static Node merge(Node h1, Node h2) {
        if (h1 == null) {
            return h2; // 一方为空，另一方整段就是结果（其 head.last 已为 null）
        }
        if (h2 == null) {
            return h1;
        }
        Node dummy = new Node(0); // 哨兵：省去"新头是谁"的特判，最后 dummy.next 即真头
        Node cur = dummy;
        while (h1 != null && h2 != null) {
            if (h1.value <= h2.value) { // <= 而非 <：相等时取 h1（原序在前）→ 稳定
                cur.next = h1; // 接 next
                h1.last = cur; // 接 last：忘这条反向链就断（§5 坑⑰）
                h1 = h1.next;  // h1 顶卡抽走，露出下一张
            } else {
                cur.next = h2;
                h2.last = cur;
                h2 = h2.next;
            }
            cur = cur.next; // cur 始终停在已合并链的尾
        }
        Node rest = h1 != null ? h1 : h2; // 某摞抽空，另一摞剩下的整段（内部已有序）
        cur.next = rest;     // 整段接上：rest 内部 last 本就正确，只需修首节点的 last
        if (rest != null) {
            rest.last = cur;
        }
        Node head = dummy.next;
        head.last = null; // 真头松掉指向哨兵的反手
        return head;      // 尾 next 天然为 null：rest 是某段的后缀，其尾早已断（split/递归切断）
    }

    /**
     * 从 head 起切下前 step 个节点成为独立段（尾 next 断），返回第 step+1 个节点（剩余段头）。
     * 不足 step 个就把整段切下、返回 null。自底向上版用它把链按段长切开。
     * 为什么剩余段头要 rest.last = null：切下来的段和剩余段必须各自独立，否则反向遍历会互相拖。
     */
    public static Node split(Node head, int step) {
        if (head == null) {
            return null;
        }
        Node cur = head;
        for (int i = 1; i < step && cur.next != null; i++) {
            cur = cur.next; // 走 step-1 步停在第 step 个节点（段尾）
        }
        Node rest = cur.next; // 剩余段头
        cur.next = null;      // 断段尾：不切断 merge 会把下一段也拖进来
        if (rest != null) {
            rest.last = null; // 剩余段新头松手
        }
        return rest;
    }

    /** 数链表长度：链表没有 length 字段，自底向上版靠它决定 step 翻倍到何时停。 */
    public static int length(Node head) {
        int n = 0;
        while (head != null) {
            n++;
            head = head.next;
        }
        return n;
    }

    /**
     * 对数器主入口：四方双向对拍，10000 轮。
     * 四个版本各拿独立深拷贝（归并/快排都原地改指针，共享节点会互相污染）：
     * 自顶向下归并 / 自底向上归并 / Code03 链表快排 / 绝对正确法 sort（收集排序再重建）。
     * 用 Code03 的 equal 做"正向字符串 | 反向字符串"双向比对，同时验 next 链和 last 链。
     * size ∈ [0,499]、V=500 窄值域造大量重复，专攻 merge 的 <= 稳定分支与等于值次序。
     */
    public static void main(String[] args) {
        int N = 500;
        int V = 500;
        int testTime = 10000;
        System.out.println("测试开始");
        for (int i = 0; i < testTime; i++) {
            int size = (int) (Math.random() * N);
            Node head0 = generateRandomDoubleLinkedList(size, V); // 原始输入，留作失败现场
            Node head1 = cloneDoubleLinkedList(head0);
            Node head2 = cloneDoubleLinkedList(head0);
            Node head3 = cloneDoubleLinkedList(head0);
            Node head4 = cloneDoubleLinkedList(head0);
            Node r1 = sortListTopDown(head1);
            Node r2 = sortListBottomUp(head2);
            Node r3 = quickSort(head3); // Code03 链表快排
            Node r4 = sort(head4);      // 绝对正确法
            if (!equal(r1, r4) || !equal(r2, r4) || !equal(r3, r4)) {
                System.out.println("出错了!");
                System.out.println("原始输入  : " + doubleLinkedListToString(head0));
                System.out.println("自顶向下  : " + doubleLinkedListToString(r1));
                System.out.println("自底向上  : " + doubleLinkedListToString(r2));
                System.out.println("Code03快排: " + doubleLinkedListToString(r3));
                System.out.println("绝对正确  : " + doubleLinkedListToString(r4));
                break;
            }
        }
        System.out.println("测试结束");
    }

}