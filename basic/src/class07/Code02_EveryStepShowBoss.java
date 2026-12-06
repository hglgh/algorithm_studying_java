package class07;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/**
 * @ClassName: Code02_EveryStepShowBoss
 * @Package: class07
 * @Description: 手动改写堆题目练习——Every Step Show Boss（每一步都显示"老板"）
 * <p>
 * 【故事】电商平台实时颁奖。每个客户有自己的"购买数"：买一件 +1，退一件 -1；
 * 你作为平台负责人，要在每个事件到来时给购买数前 K 的客户颁奖（得奖区，俗称老板榜），
 * 每发生一步操作就刷新一次。
 * <p>
 * 【输入】
 * int[] arr      arr[i] = 第 i 步操作的客户编号（约定编号 ∈ [1, N]，N 为操作总数；
 * 若编号不设上限，把计数数组换成哈希表即可）
 * boolean[] op   op[i] = true 表示买入一件，false 表示退回一件；arr 与 op 等长
 * int k          得奖区席位数量（每步最多 k 人得奖）
 * <p>
 * 【规则】（编号与课程幻灯片一致）
 * 1. 无效退货：购买数已为 0 还发生退货事件 → 该事件无效，不改变任何人的购买数，
 * 该步名单与上一步一致（脏数据步照常输出，输出长度必须等于 N）；
 * 2. 购买事件购买数 +1，退货事件购买数 -1；
 * 3. 每步最多 k 人得奖；按全部规则算完得奖人数确实不够 k，就按不够的情况输出；
 * 4. 系统分得奖区与候选区：购买数 > 0 的客户一定恰好在这两个区域之一；
 * 5. 得奖区容纳购买数最大的前 k 名：得奖区没满时，新客户（0 -> 1）直接进入得奖区；
 * 得奖区有人离开腾出空位后，由候选区购买数最大的客户（同数取最早进入候选区者）补位；
 * 6. 得奖区已满时，购买数不足以进入得奖区的新客户进入候选区；
 * 7. 晋级替换（大于才能替换）：候选区购买数最多的客户 > 得奖区购买数最少的客户 → 替换，
 * 同数不替换、在位者留席；被替换者降入候选区；
 * 得奖区最少者有多个 → 替换最早进入得奖区的那个；
 * 候选区最多者有多个 → 晋级机会给最早进入候选区的那个；
 * 8. 两套时间：每个客户只记当前所在区域的进入时间（事件下标 i），另一套不存在；
 * 换区时旧区域时间删除，新区域进入时间 = 当前事件时间；
 * 9. 购买数 == 0 → 彻底离开所在区域（区域时间删除），两个区都找不到他；
 * 下次再购买产生 > 0 的购买数 → 按规则 5/6/7 重新进入某个区域，进入时间重记。
 * <p>
 * 规则推论：得奖区的"数量构成"恒为前 min(k, 有效客户数) 名，但同数客户谁占边界席位
 * 由进入时间与替换历史唯一确定（同数不替换 + 最早进入者被换下），并非由堆内部随意决定；
 * 不约定的只是榜单的输出顺序。
 * <p>
 * 【输出】
 * List<List<Integer>>：长度 = N。第 i 项是第 i 步操作完成后的得奖区客户编号列表。
 * 注意：课程答案不保证得奖区内部有序，对拍时先把两层列表各自排序再比较。
 * <p>
 * 【样例 1】（课程原例）arr = [3,3,1,2,1,2,5]，op = [T,T,T,T,F,T,F]，k = 2
 * <pre>
 * 步骤  客户  操作  购买数变化      区域动作                              得奖区
 * 1     3     买    3: 0 -> 1      得奖区未满，3 进得奖区(t1)             [3]
 * 2     3     买    3: 1 -> 2      留在得奖区                             [3]
 * 3     1     买    1: 0 -> 1      得奖区未满，1 进得奖区(t3)             [3, 1]
 * 4     2     买    2: 0 -> 1      得奖区已满，2 进候选区(t4)；
 *                                  候选最大 1 == 得奖最小 1，同数不替换    [3, 1]
 * 5     1     退    1: 1 -> 0      1 彻底离开；空位由候选区 2 补位(t5)     [3, 2]
 * 6     2     买    2: 1 -> 2      留在得奖区                             [3, 2]
 * 7     5     退    5: 数 0 无效退货  事件无效，状态不变                    [3, 2]
 * </pre>
 * <p>
 * 【样例 2】（规则 7 同数抢席演示）arr = [1,1,2,2,3,3,3]，op 全 T，k = 2
 * <pre>
 * 步骤  客户  购买数     区域动作                                        得奖区
 * 1     1     0 -> 1    得奖区未满，1 进得奖区(t1)                       [1]
 * 2     1     1 -> 2    留在得奖区                                       [1]
 * 3     2     0 -> 1    得奖区未满，2 进得奖区(t3)                       [1, 2]
 * 4     2     1 -> 2    留在得奖区                                       [1, 2]
 * 5     3     0 -> 1    得奖区已满，3 进候选区(t5)；1 不大于 2            [1, 2]
 * 6     3     1 -> 2    候选最大 2 == 得奖最小 2，同数不替换              [1, 2]
 * 7     3     2 -> 3    候选最大 3 > 得奖最小 2 → 3 进得奖区(t7)；
 *                         得奖最小同数 1(t1)、2(t3) → 最早进入的 1 降候选(t7)  [2, 3]
 * 续：t8 4 买、t9 4 买（4:2，候选 t8），t10 2 退 → 2:1：
 * 候选最大同数 1(t7)、4(t8) 皆 2 > 1 → 机会给最早进候选区的 1：1 进得奖区(t10)、2 降候选(t10) → [3, 1]
 * </pre>
 * <p>
 * 【为什么必须手动改写堆】一句话：指标会变、元素要下榜，系统堆两样都干不了——
 * 两条短板的具体展开见类内块注释。
 * <p>
 * 约束：N = arr.length = op.length；客户编号 ∈ [1, N]；k ≥ 0；
 * 每一步都必须产出一份榜单（含脏数据步），答案长度恒为 N。
 * @Author HGL
 * @Create: 2026/12/2 16:22
 */
public class Code02_EveryStepShowBoss {

    public static class Customer {
        public int id; // 客户标识
        public int buy; // 购买数
        public int enterTime; // 进入时间

        public Customer(int id, int buy, int enterTime) {
            this.id = id;
            this.buy = buy;
            this.enterTime = enterTime;
        }
    }

    /**
     * 候选区比较器（配 HeapGreater 使用）：让"买货最多、同数最早进入候选区"的客户浮在堆顶。
     * 堆顶就是规则 7 的晋级候选人：候选区最多者 > 得奖区最少者时才替换。
     * 口诀：buy 反着减，大者上顶；enterTime 正着减，早者上顶——前者管买货数优先，后者管同数谁先晋级。
     * 对照：得奖区比较器（BossComparator）只把 buy 的减法方向翻过来，enterTime 规矩不变。
     */
    public static class CandidateComparator implements Comparator<Customer> {
        @Override
        public int compare(Customer o1, Customer o2) {
            return o1.buy != o2.buy
                    ? (o2.buy - o1.buy) // 反着减：buy 越大返回值越小，越优先上浮到堆顶
                    : (o1.enterTime - o2.enterTime); // 同数：enterTime 越小（越早进候选区）越优先
        }
    }

    /**
     * 得奖区比较器（配 HeapGreater 使用）：让"买货最少、同数最早进入得奖区"的客户浮在堆顶。
     * 堆顶就是规则 7 的待替换者：候选区最多者严格大于它时才替换；最少者同数有多个时，最早进得奖区的排最前。
     * 口诀：buy 正着减，小者上顶；enterTime 正着减，早者上顶。
     */
    public static class BossComparator implements Comparator<Customer> {
        @Override
        public int compare(Customer o1, Customer o2) {
            return o1.buy != o2.buy
                    ? (o1.buy - o2.buy) // 正着减：buy 越小返回值越小，越优先上浮到堆顶
                    : (o1.enterTime - o2.enterTime); // 同数：enterTime 越小（越早进得奖区）越优先
        }
    }


    /**
     * 两个堆的分工：得奖区（领奖台）+ 候选区（候补席）。
     * bossHeap 小根堆随时回答"谁最该被换下"，candHeap 大根堆随时回答"谁最有资格上台"。
     * 每步操作只做两件事：记账（改 buy）与结算（bossMove 统一处理补位/换位）。
     */
    public static class WhoIsYourBoss {
        private final HashMap<Integer, Customer> customers; // 客户编号 -> 客户
        private final HeapGreater<Customer> candHeap; // 候选区堆
        private final HeapGreater<Customer> bossHeap; // 得奖区堆
        private final int bossLimit; // 得奖区限制数量

        public WhoIsYourBoss(int bossLimit) {
            this.customers = new HashMap<>();
            this.candHeap = new HeapGreater<>(new CandidateComparator());
            this.bossHeap = new HeapGreater<>(new BossComparator());
            this.bossLimit = bossLimit;
        }

        /**
         * 获取当前得奖区客户编号列表
         *
         * @return 得奖区客户编号列表
         */
        public List<Integer> getBoss() {
            List<Integer> ans = new ArrayList<>();
            for (Customer customer : bossHeap.getAllElements()) {
                ans.add(customer.id);
            }
            return ans;

        }

        /**
         * 处理一个事件，四步走：守门 → 记账 → 归位 → 结算。
         * 口诀：无效退货直接返航；买 +1 退 -1；数归零就出名册；
         * 然后 reposition 把客户放回该在的位置，最后 bossMove 统一结算补位与换位。
         *
         * @param time        操作时间（事件下标）
         * @param id          操作客户编号
         * @param buyOrRefund 操作类型，true 表示购买，false 表示退货
         */
        public void operate(int time, int id, boolean buyOrRefund) {
            if (!buyOrRefund && !customers.containsKey(id)) { // 规则 1：数已为 0 还退货，事件无效，状态不动
                return;
            }
            if (!customers.containsKey(id)) { // 名册里没有 = 新面孔，先挂号（区和时间等到入区时再记）
                customers.put(id, new Customer(id, 0, 0));
            }
            Customer customer = customers.get(id);
            customer.buy += buyOrRefund ? 1 : -1; // 规则 2：买 +1，退 -1
            if (customer.buy == 0) { // 规则 9：数归零，两个区都不留他
                customers.remove(id);
            }
            reposition(customer, time); // 归位：新面孔入区；老客户买数变了，重新排队或离场
            // 结算必须无条件跑：候选区客户涨分也可能晋级，不能只挂在得奖区分支上
            bossMove(time);
        }

        /**
         * 归位：客户现在该待在哪，一步到位。
         * 口诀：数归零就从所在区摘掉；老客户原地重排；两个区都没有的是新面孔，按规则入区。
         */
        private void reposition(Customer customer, int time) {
            if (customer.buy == 0) { // 规则 9：数归零，两个区都不留他（变动前他在某个区里）
                if (bossHeap.contains(customer)) {
                    bossHeap.remove(customer); // 得奖区腾出的空位，交给 bossMove 补
                } else if (candHeap.contains(customer)) {
                    candHeap.remove(customer);
                }
            } else if (bossHeap.contains(customer)) { // 得奖区老客户：跌分可能跌成"最该被换下"的人
                bossHeap.resign(customer); // 指标变了：上浮/下沉各试一次
            } else if (candHeap.contains(customer)) { // 候选区老客户：涨分者可能窜到堆顶等晋级
                candHeap.resign(customer);
            } else { // 两区都没有 = 买数刚从 0 涨上来的新面孔
                customer.enterTime = time; // 规则 8：进哪个区，就记哪个区的进入时间
                if (bossHeap.size() < bossLimit) {
                    bossHeap.push(customer); // 规则 5：未满，直接上台
                } else {
                    candHeap.push(customer); // 规则 6：满员，进候补席
                }
            }
        }

        /**
         * 结算得奖区与候选区：先看空位，再看擂台。
         * 口诀：候选区没人就无事可做；得奖区缺人就从候选区请最大者上台；
         * 不缺人则只有候选区最大者【严格大于】得奖区最小者才换人——同数在位者留席。
         */
        private void bossMove(int time) {
            if (candHeap.isEmpty()) {
                return; // 候选区没人：补位与换位都无从谈起
            }
            if (bossHeap.size() < bossLimit) {
                // 补位：候选区最大者（同数最早进候选区者）直接上台
                Customer customer = candHeap.pop();
                customer.enterTime = time; // 规则 8：换到得奖区，进入时间重记
                bossHeap.push(customer);
            } else if (!bossHeap.isEmpty() && candHeap.peek().buy > bossHeap.peek().buy) {
                // 换位：严格大于才换（规则 7）；bossHeap 为空只可能是 k = 0，短路跳过
                Customer newBoss = candHeap.pop(); // 候选区最多者
                Customer oldBoss = bossHeap.pop(); // 得奖区最少者，同数最早进得奖区者（最该被换下的）
                newBoss.enterTime = time; // 规则 8：两个人都换了区，各自重记进入时间
                oldBoss.enterTime = time;
                bossHeap.push(newBoss);
                candHeap.push(oldBoss);
            }
        }
    }

    /**
     * @param arr 操作数组
     * @param op  操作类型数组
     * @param k   得奖区限制数量
     * @return 每步操作后的得奖区客户编号列表
     */
    public static List<List<Integer>> topK(int[] arr, boolean[] op, int k) {
        List<List<Integer>> ans = new ArrayList<>();
        WhoIsYourBoss boss = new WhoIsYourBoss(k);
        for (int i = 0; i < arr.length; i++) {
            boss.operate(i, arr[i], op[i]);
            ans.add(boss.getBoss());
        }
        return ans;
    }
    /*
    手动改写堆（非常重要）！
    系统提供的堆无法做到的事情：
    1）已经入堆的元素，如果参与排序的指标方法变化，系统提供的堆无法做到时间复杂度O（logN）调整！都是O（N）的调整！
    2）系统提供的堆只能弹出堆顶，做不到自由删除任何一个堆中的元素，或者说，无法在时间复杂度O（logN）内完成！
        一定会高于O（logN）根本原因：无反向索引表
     */
}
