package class06;

import java.util.Comparator;
import java.util.PriorityQueue;


/**
 * @ClassName: Code01_mergeKLists
 * @Package: class06
 * @Description: 合并 K 个升序链表  <link><a href="https://leetcode.cn/problems/merge-k-sorted-lists/description/">...</a></link>
 * @Author HGL
 * @Create: 2026/11/11 10:13
 */
public class Code01_mergeKLists {

    /**
     * 链表节点：就是一个"排队的人"
     * val  = 他的号码（排序只看这个）
     * next = 排在他身后的下一个人
     */
    public static class ListNode {
        public ListNode() {
        }

        public ListNode(int val) {
            this.val = val;
        }

        public int val;
        public ListNode next;
    }

    /**
     * 合并 K 个升序链表
     * <p>
     * 现实类比：K 个窗口前各排了一条队（K 个链表），你要按号码从小到大依次叫号，
     * 排成一条新队伍（结果链表）。你手里只有一个小本子，记着"每条队当前的排头"；
     * 每次从小本子里挑号码最小的叫走，叫走后让同一队的下一个人补进小本子。
     * <p>
     * 映射：小本子 = 小根堆；叫号 = heap.poll()；补位 = heap.add(cur.next)。
     * 因为小本子只记排头，所以堆里最多 K 个节点，而不是全部 N 个节点。
     * <p>
     * 时间 O(N log K)：N 个节点各进堆、出堆一次，每次堆操作花费 log K
     * 空间 O(K)：堆最多同时存 K 个节点（只存指针，不复制节点）
     */
    public ListNode mergeKLists(ListNode[] lists) {
        // 连队都没有，自然没有可合并的东西
        if (lists == null || lists.length == 0) {
            return null;
        }
        // 小根堆：堆顶永远是 val 最小的节点，相当于"小本子上号码最小的那个排头"
        PriorityQueue<ListNode> heap = new PriorityQueue<>(Comparator.comparingInt(a -> a.val));
        // 开局：每条非空链表把第一个节点（排头）登记到小本子上
        // 空链表直接跳过，否则会堆出一个 null，还怎么比大小
        for (ListNode list : lists) {
            if (list != null) {
                heap.add(list);
            }
        }
        // 小本子还是空的，说明 K 条链表全是空的
        if (heap.isEmpty()) {
            return null;
        }
        // 第一次叫号：叫出的就是全局最小的节点，它当新链表的头，之后不会再变
        ListNode head = heap.poll();
        ListNode cur = head;
        // 叫走之后马上补位：他身后如果还有人，让下一个人进小本子
        // 这一步要是漏了，他所在的这条队就彻底"断线"了
        if (cur.next != null) {
            heap.add(cur.next);
        }
        // 之后每轮固定三件事，顺序不能乱：叫号 -> 接链 -> 补位
        while (!heap.isEmpty()) {
            cur.next = heap.poll();     // 叫号：拿走所有排头里最小的那个
            cur = cur.next;             // 接链：结果链表的尾巴挪到新节点上
            if (cur.next != null) {     // 补位：同一队的下一个人进小本子
                heap.add(cur.next);
            }
        }
        return head;
    }


    public static void main(String[] args) {
        ListNode listNode1 = new ListNode(1);
        listNode1.next = new ListNode(3);
        listNode1.next.next = new ListNode(5);
        listNode1.next.next.next = new ListNode(7);
        ListNode listNode2 = new ListNode(2);
        listNode2.next = new ListNode(4);
        listNode2.next.next = new ListNode(6);
        listNode2.next.next.next = new ListNode(8);
        ListNode listNode3 = new ListNode(0);
        listNode3.next = new ListNode(9);
        listNode3.next.next = new ListNode(12);
        listNode3.next.next.next = new ListNode(15);
        ListNode[] lists = {listNode1, listNode2, listNode3};
        Code01_mergeKLists code01_mergeKLists = new Code01_mergeKLists();
        ListNode listNode = code01_mergeKLists.mergeKLists(lists);
        while (listNode != null) {
            System.out.print(listNode.val + " ");
            listNode = listNode.next;
        }
    }
}

