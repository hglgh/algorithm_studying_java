package class03;

/**
 * @ClassName: Code01_ReverseList
 * @Package: class03
 * @Description: 反转链表：把整条链的方向倒过来。文件里两个版本：
 * 单链表版只把 next 掉头；双链表版 next、prev 两条边一起掉头
 * 核心原理：反转 = 每条边掉头。指针只能一个个改，所以要三个角色配合：
 * prev 守已反转段，head 守未反转段，next 临时存原后继——改边前必须先备份，否则改完就找不到路
 * 生活类比：一排人手拉手、每人只搭着下一个人的肩。整队掉头：每人改成搭前一个人的肩，
 * 松手前必须先记住原来搭的是谁；队伍中途被分成两截——已掉头的（头是 prev）和没掉头的（头是 head）
 * 类比失效边界：链表不是整队同时转身，是逐个节点处理；处理过的节点不能再顺旧 next 走，
 * 原后继只存在于 next 这个临时变量里
 * 复杂度：时间 O(n)，每个节点过一遍；空间 O(1)，只用 prev、next 两个指针
 * @Author HGL
 * @Create: 2026/11/24 15:43
 */
public class Code01_ReverseList {

    /**
     * 反转单链表：1 -> 2 -> 3 -> 4 -> 5 -> 6 -> 7 -> 8 -> null
     * 变成 8 -> 7 -> 6 -> 5 -> 4 -> 3 -> 2 -> 1 -> null
     * <p>
     * 四步舞（每轮处理一个节点）：
     * 1. 存后继：next = head.next，改边前先备份，否则原后继就丢了
     * 2. 掉头：head.next = prev，原来的"向后"改成"向前"
     * 3. prev 前进：当前节点并入已反转段，成为它的新头
     * 4. head 前进：走到备份好的原后继
     * 循环不变式：prev 是以往节点反转后的新头，head 是还未处理那段的头
     *
     * @param head 原链表头，可以为 null
     * @return 反转后的新头（原尾节点）；空链表返回 null
     */
    public static Node<Integer> reverseLinkedList(Node<Integer> head) {
        Node<Integer> prev = null; // 已反转段的头；初始 null 正好让原头掉头后指向 null，成为新尾
        Node<Integer> next;
        while (head != null) {
            next = head.next; // 1. 存后继
            head.next = prev; // 2. 掉头
            prev = head;      // 3. prev 前进
            head = next;      // 4. head 前进
        }
        return prev; // head 走空时，prev 停在原尾节点，它就是新头
    }

    /**
     * 反转双链表：next 和 prev 两条边都掉头，互换方向
     * 例：1 <-> 2 <-> 3 <-> null  变成  3 <-> 2 <-> 1 <-> null
     * <p>
     * 跟单链表同一套四步舞，只是"掉头"要多改一条边：
     * head.next = prev（原来的后向边改指前驱）、head.prev = next（原来的前向边改指原后继）
     *
     * @param head 原链表头，可以为 null
     * @return 反转后的新头（原尾节点）；空链表返回 null
     */
    public static DoubleNode<Integer> reverseDoubleLinkedList(DoubleNode<Integer> head) {
        DoubleNode<Integer> prev = null;
        DoubleNode<Integer> next;
        while (head != null) {
            next = head.next; // 先备份原后继：下面两条边都要被覆盖
            head.next = prev; // next 边掉头，指向前驱
            head.prev = next; // 双链表多的一条：prev 边也掉头，指向原后继
            prev = head;
            head = next;
        }
        return prev;
    }

    /**
     * 对数器：随机造链 → 反转 → 三个角度逐项核对
     * - 单链表查值序列：反转后的顺序必须等于原数组逆序
     * - 双链表加查双向一致：每步后继的 prev 必须指回来
     * - 双链表加查尾回头：从新尾沿 prev 走，步数和值都要对得上
     * 为什么不用官方容器对拍：JDK 没有链表反转 API（Collections.reverse 只改 List 的元素次序，
     * 不碰节点指针），所以标准答案换成"原数组逆序"——它独立可推导，不依赖被测代码
     */
    public static void main(String[] args) {
        // 边界先过一遍：null 链、空链、单节点、双节点、三节点
        if (!checkCase(null, "边界：null 链")) {
            return;
        }
        if (!checkCase(new int[]{}, "边界：空链")) {
            return;
        }
        if (!checkCase(new int[]{1}, "边界：单节点")) {
            return;
        }
        if (!checkCase(new int[]{1, 2}, "边界：双节点")) {
            return;
        }
        if (!checkCase(new int[]{1, 2, 3}, "边界：三节点")) {
            return;
        }

        int testTimes = 100000;
        int maxLen = 100;
        int value = 10000;
        for (int i = 0; i < testTimes; i++) {
            // 长度 0 ~ maxLen，0 也要随机造出来，它对应空链
            int len = (int) (Math.random() * (maxLen + 1));
            int[] arr = new int[len];
            for (int j = 0; j < len; j++) {
                arr[j] = (int) (Math.random() * value);
            }
            if (!checkCase(arr, "第 " + i + " 轮")) {
                return;
            }
        }
        System.out.println("对数器验证全部通过");
    }

    /**
     * 跑一个用例：先造标准答案，再让单链表、双链表各查一遍
     * 标准答案 = 原数组逆序，不经过任何被测代码，天然独立可信
     *
     * @param arr 原链表的值序列，null 表示空链
     * @param tag 出错时打印的用例描述
     * @return 本例是否全部一致，不一致时已打印原因
     */
    private static boolean checkCase(int[] arr, String tag) {
        // 标准答案：原数组逆序，不经过任何被测代码
        int[] expected = new int[arr == null ? 0 : arr.length];
        for (int i = 0; i < expected.length; i++) {
            expected[i] = arr[arr.length - 1 - i];
        }
        // 两个容器各查一遍；单链表失败就不必再查双链表（&& 短路）
        return checkSingleList(arr, expected, tag) && checkDoubleList(arr, expected, tag);
    }

    /**
     * 单链表角度：建链 → 反转 → 顺着 next 核对值序列和节点数
     *
     * @param arr      原值序列（null 表示空链）
     * @param expected 标准答案（arr 的逆序）
     * @param tag      出错时的用例描述
     * @return 本例是否一致
     */
    private static boolean checkSingleList(int[] arr, int[] expected, String tag) {
        Node<Integer> head = null;
        for (int i = (arr == null ? -1 : arr.length - 1); i >= 0; i--) {
            // 从后往前插，每插一个就成为新头，插完正好是 arr 的顺序
            head = new Node<>(arr[i], head);
        }
        Node<Integer> newHead = reverseLinkedList(head);
        int index = 0;
        int guard = 0;
        for (Node<Integer> cur = newHead; cur != null; cur = cur.next) {
            if (index >= expected.length || cur.value != expected[index]) {
                return fail(tag, "单链表第 " + index + " 个值不对");
            }
            index++;
            // guard 比标准答案还长还不结束，说明链成环了
            if (++guard > expected.length) {
                return fail(tag, "单链表疑似成环");
            }
        }
        if (index != expected.length) {
            return fail(tag, "单链表节点数不对：期望 " + expected.length + "，实际 " + index);
        }
        return true;
    }

    /**
     * 双链表角度：建链 → 反转 → 查新头 prev → 交给 checkDoubleNextChain 顺 next 核对
     *
     * @param arr      原值序列（null 表示空链）
     * @param expected 标准答案（arr 的逆序）
     * @param tag      出错时的用例描述
     * @return 本例是否一致
     */
    private static boolean checkDoubleList(int[] arr, int[] expected, String tag) {
        DoubleNode<Integer> newHead = reverseDoubleLinkedList(buildDoubleList(arr));
        if (newHead != null && newHead.prev != null) {
            return fail(tag, "双链表新头的 prev 应为 null");
        }
        return checkDoubleNextChain(newHead, expected, tag);
    }

    /**
     * 按 arr 从后往前插出双链表：每插一个就成为新头，插完正好是 arr 的顺序
     *
     * @param arr 原值序列（null 表示空链）
     * @return 建好的链表头
     */
    private static DoubleNode<Integer> buildDoubleList(int[] arr) {
        DoubleNode<Integer> head = null;
        for (int i = (arr == null ? -1 : arr.length - 1); i >= 0; i--) {
            DoubleNode<Integer> node = new DoubleNode<>(arr[i]);
            node.next = head;
            if (head != null) {
                head.prev = node; // 新节点插到前面，旧头的 prev 要回指它
            }
            head = node;
        }
        return head;
    }

    /**
     * 顺 next 核对双链表：值序列 → 双向一致 → 节点数 → 交给 checkDoublePrevChain 尾回头
     *
     * @param newHead  反转后的新头
     * @param expected 标准答案（arr 的逆序）
     * @param tag      出错时的用例描述
     * @return 本例是否一致
     */
    private static boolean checkDoubleNextChain(DoubleNode<Integer> newHead, int[] expected, String tag) {
        int index = 0;
        int guard = 0;
        DoubleNode<Integer> last = null;
        for (DoubleNode<Integer> cur = newHead; cur != null; cur = cur.next) {
            if (index >= expected.length || cur.value != expected[index]) {
                return fail(tag, "双链表第 " + index + " 个值不对");
            }
            // 双向一致：cur.next 的 prev 必须指回 cur，否则两条边各说各话
            if (cur.next != null && cur.next.prev != cur) {
                return fail(tag, "双链表第 " + index + " 条的 prev 边没指回来");
            }
            last = cur;
            index++;
            if (++guard > expected.length) {
                return fail(tag, "双链表疑似成环");
            }
        }
        if (index != expected.length) {
            return fail(tag, "双链表节点数不对：期望 " + expected.length + "，实际 " + index);
        }
        return checkDoublePrevChain(last, expected, tag);
    }

    /**
     * 尾回头：只靠 prev 从新尾一路走回新头，值必须与 expected 倒着对上
     *
     * @param last     反转后正向走的最后一个节点（即新尾）
     * @param expected 标准答案（arr 的逆序）
     * @param tag      出错时的用例描述
     * @return 本例是否一致
     */
    private static boolean checkDoublePrevChain(DoubleNode<Integer> last, int[] expected, String tag) {
        int steps = 0;
        for (DoubleNode<Integer> cur = last; cur != null; cur = cur.prev) {
            // 先判范围再取值：若 prev 链成环，这里会提前拦住，而不是让 expected 下标越界
            if (steps >= expected.length) {
                return fail(tag, "双链表 prev 链疑似成环");
            }
            if (cur.value != expected[expected.length - 1 - steps]) {
                return fail(tag, "双链表 prev 链第 " + steps + " 步值不对");
            }
            steps++;
        }
        if (steps != expected.length) {
            return fail(tag, "双链表 prev 链长度不对：期望 " + expected.length + "，实际 " + steps);
        }
        return true;
    }

    /**
     * 打印用例描述和失败原因，方便各处直接 return fail(...)
     */
    private static boolean fail(String tag, String reason) {
        System.out.println(tag + "：" + reason);
        return false;
    }

    public static <T> Node<T> insertNode(Node<T> head, T value) {
        if (head == null) {
            return new Node<>(value); // 空链：新人就是队头，也是队尾，不必再找尾
        }
        Node<T> last = head;
        while (last.next != null) {
            last = last.next;
        }
        last.next = new Node<>(value); // 非空：走到真尾，挂上去
        return head;
    }


    public static <T> Node<T> insertNode2(Node<T> head, T value) {
        Node<T> node = new Node<>(value);
        node.next = head;
        head = node;
        return head;
    }
}
