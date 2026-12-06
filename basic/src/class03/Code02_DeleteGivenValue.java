package class03;

/**
 * @ClassName: Code02_DeleteGivenValue
 * @Package: class03
 * @Description: 删除单链表中所有等于给定值的节点。
 * 例：1 -> 2 -> 3 -> 2 -> 4 -> 2 -> 5 -> 2 -> null，num = 2，删除后 1 -> 3 -> 4 -> 5 -> null
 * 核心原理：删一个节点，靠的是让它的前驱直接指向它的后继（绕过它），所以每个待删节点都要先找到前驱
 * 1. 头节点没有前驱，特殊处理：头等于 num 就往后移一位，直到头不匹配或链表空
 * 2. 其余节点用"前驱视角"扫：cur 站在前驱位置，只看 cur.next
 * 3. 命中就绕过（cur.next = cur.next.next），cur 原地不动——新的后继可能还要删（连续重复）
 * 4. 没命中才前移。能当上 cur 的节点都已确认不等于 num，不用再判它自己
 * 生活类比：踢掉队伍里所有戴红帽的人。队首连续几个戴红帽的，没人站在他们前面，
 * 只能让队伍从第一个不戴红帽的人开始点名；中间的人，站在后面看"你下一个戴不戴"，
 * 戴就让他后面的人直接接上，自己不挪窝，继续看新接上的人
 * 类比失效边界：被绕过的人还牵着原来后面的人，只是从头再也点不到他；
 * Java 有 GC 不用管，C/C++ 必须手动 free，否则内存泄漏
 * 坑点提醒：num 是 int，head.value == num 会自动拆箱按值比较；若把 num 改成 Integer，
 * == 就变成比引用，必须换 equals
 * 复杂度：时间 O(n)（每个节点最多被检查一次），空间 O(1)（只用 head、cur 两个指针）
 * @Author HGL
 * @Create: 2026/11/24 16:34
 */
public class Code02_DeleteGivenValue {

    /**
     * 删除所有值等于 num 的节点，返回新的头
     *
     * @param head 原链表头，可以为 null
     * @param num  要删除的值
     * @return 删除后的新头；全部删光时返回 null
     */
    public static Node<Integer> removeValue(Node<Integer> head, int num) {
        // 阶段一：头没有前驱，只能让 head 自己往后走
        while (head != null && head.value == num) {
            head = head.next;
        }
        // 阶段二：cur 站在"已确认保留"的节点上，只看它的下一个
        Node<Integer> cur = head;
        // cur == null：整条链表都被删光了；cur.next == null：后面没东西可看了
        while (cur != null && cur.next != null) {
            if (cur.next.value == num) {
                // 命中：绕过 cur.next。cur 原地不动，因为新的 cur.next 可能还要删（连续重复）
                cur.next = cur.next.next;
            } else {
                // 没命中：cur 前移。新 cur 刚才已被检查过，不用再判它自己
                cur = cur.next;
            }
        }
        return head;
    }
}
