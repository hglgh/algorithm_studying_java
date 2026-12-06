package class06;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * 堆：优先级队列的底层结构。逻辑上是完全二叉树，存储上就是一个数组。
 * <p>
 * 堆 = 完全二叉树（管形状）+ 堆序（管次序），缺一不可：
 * - 完全二叉树：除最后一层外层层填满，最后一层从左往右连续排，中间不许有空位；
 * - 大根堆：父 ≥ 子，根最大；小根堆：父 ≤ 子，根最小。
 * 只比父子，不比兄弟；堆是"半有序"，不是整体有序。
 * <p>
 * 数组即树：按层从上到下、从左到右编号，编号就是下标，父子关系靠公式现算：
 * <pre>
 *        0              左孩子 = 2*i + 1
 *      /   \            右孩子 = 2*i + 2
 *     1     2           父节点 = (i - 1) / 2
 *    / \   /
 *   3   4 5
 * </pre>
 * 口诀：左孩子双倍加一，右孩子再加一，父节点减一除二。
 * <p>
 * 两个边界坑：
 * 1. i=0 时父公式 (0-1)/2 = 0 指向自己，上浮循环靠 arr[0] > arr[0] 恒 false 自停；
 * 2. 树不"完全"则按层编号跳号、公式全废——这是堆必须用完全二叉树的原因。
 *
 * @Author HGL
 * @Create: 2026/11/30 16:17
 */
public class Code02_Heap {

    /**
     * 大根堆：一个数组 + 三个下标公式，撑起一棵完全二叉树。
     * 口诀：push 上浮，pop 下沉，两端都只动父子链。
     */
    public static class MyMaxHeap {

        private int[] heap;      // 数组即树：下标就是按层编号
        private final int limit; // 容量上限
        private int size;        // 当前元素个数，也是"下一个空位"的下标

        public MyMaxHeap(int limit) {
            heap = new int[limit];
            this.limit = limit;
            size = 0;
        }

        public boolean isEmpty() {
            return size == 0;
        }

        public boolean isFull() {
            return size == limit;
        }

        /**
         * 入堆 = 先落座，再上浮。
         * 落座到末尾空位，形状天然合法；唯一可能违规的边是"新节点↔父亲"，交给 heapInsert 修。
         */
        public void push(int value) {
            if (size == limit) {
                throw new RuntimeException("堆满了，不要再塞了");
            }
            heap[size] = value;     // 落座：放到下一个空位
            heapInsert(heap, size); // 上浮：沿父链修次序
            size++;                 // heapInsert 不读 size，先后只为语义清晰
        }

        /**
         * 上浮。口诀：比爹大就换，一路顶到顶不动为止。
         * 只和父亲比：其余部分已是合法堆，违规只可能出现在父链上。
         * 不必写 index > 0：顶到 0 号位时父公式指向自己，arr[0] > arr[0] 恒 false 自停。
         * 复杂度 O(log n)：最多沿一条路径走树高步。
         */
        public void heapInsert(int[] arr, int index) {
            while (arr[index] > arr[(index - 1) / 2]) {
                swap(arr, index, (index - 1) / 2);
                index = (index - 1) / 2;
            }
        }

        /**
         * 弹出堆顶最大值。口诀：顶先存下，末尾顶上根，规模减一，新根下沉。
         * 不整体前移补位（O(n)），"末尾顶上 + 下沉"只要 O(log n)，且数组保持紧凑。
         */
        public int pop() {
            int ans = heap[0];       // 1. 记下堆顶最大值
            swap(heap, 0, --size);   // 2. 先减规模，末尾元素顶到根上（原根换去废弃末格）
            heapify(heap, 0, size);  // 3. 新根下沉，修堆序
            return ans;
        }

        /**
         * 下沉。口诀：孩子里挑大的，比我大就换，一路沉到没孩子为止。
         * 前提：index 的左右子树已是合法堆，只有 index 自己可能违规。
         * 两个出口：没孩子（left >= heapSize）；孩子都不比我大（largest == index）。
         * 复杂度 O(log n)：只沿一条路径向下。
         */
        private void heapify(int[] arr, int index, int heapSize) {
            int left = index * 2 + 1; // 左孩子下标
            // 下标判存在用 < 不用 <=：合法下标是 [0, heapSize)，left == heapSize 即孩子不存在；
            // 写 <= 建堆时数组越界，排序时更阴险——会把已归位的末尾元素捞回堆里，排序白做
            while (left < heapSize) { // 完全二叉树里没左孩子即没孩子，沉到底了
                int largest = left + 1 < heapSize && arr[left + 1] > arr[left]
                        ? left + 1 : left; // 挑大孩子：选右之前先确认右孩子存在
                largest = arr[largest] > arr[index] ? largest : index; // 再和我比
                if (largest == index) {
                    break; // 孩子都不比我大，位置合法
                }
                swap(arr, largest, index); // 和较大的孩子换位
                index = largest;           // 我下沉一层
                left = index * 2 + 1;      // 重算左孩子，继续往下看
            }
        }

        /**
         * 调试视图：只截取 [0, size)，不打已弹出后留在尾部的废弃格
         */
        public String state() {
            return Arrays.toString(Arrays.copyOf(heap, size));
        }

        /**
         * 堆排序版本一：上浮建堆 + 弹出归位。只操作传入的 arr，不碰本实例的堆。
         * 口诀：先建大根堆，顶尾互换缩一格，新根下沉再重来。
         * 阶段1 建堆：逐个 heapInsert，不变量"前缀 [0..i] 始终是合法大根堆"，O(N log N)。
         * 阶段2 排序：最大值换到未排序区末尾，缩规模踢出堆，新根下沉，O(N log N)。
         * 必须先缩再沉：不缩的话 heapify 会把已归位的最大值再捞回堆里，排序白做。
         * 整体 O(N log N)，额外空间 O(1)。
         */
        public void heapSortByHeapInsert(int[] arr) {
            if (arr == null || arr.length < 2) {
                return; // 空 / 单元素天然有序
            }
            // 阶段1：逐个上浮建堆
            for (int i = 0; i < arr.length; i++) {
                heapInsert(arr, i);
            }
            // 阶段2：顶尾互换 + 缩规模 + 新根下沉，尾部逐渐积累已排序区
            int heapSize = arr.length;
            while (heapSize > 0) {
                swap(arr, 0, --heapSize);  // 先缩：最大值归位并被踢出堆
                heapify(arr, 0, heapSize); // 再沉：修复剩余的堆
            }
        }

        /**
         * 堆排序版本二：下沉建堆 + 弹出归位。排序阶段与版本一逐行相同，差异只在建堆。
         * 建堆必须从右往左（自底向上）：heapify 要求子树先合法，逆序保证轮到谁时子树已修好；
         * 正序不行——父亲下沉时子树还乱，子树修好后父亲又可能违规。
         * 建堆 O(N)：一半节点是叶子走 0 步，越往上人越少、步越多，加权求和收敛于 N；
         * 对比版本一 O(N log N)：人数最多的叶子反而要爬满树高。
         * 整体仍是 O(N log N)（排序阶段主导），额外空间 O(1)。
         */
        public void heapSortByHeapify(int[] arr) {
            if (arr == null || arr.length < 2) {
                return; // 空 / 单元素天然有序
            }
            // 阶段1：逆序 heapify，自底向上建堆
            for (int i = arr.length - 1; i >= 0; i--) {
                heapify(arr, i, arr.length);
            }
            // 阶段2：与版本一逐行相同
            int heapSize = arr.length;
            while (heapSize > 0) {
                swap(arr, 0, --heapSize);  // 先缩：最大值归位并被踢出堆
                heapify(arr, 0, heapSize); // 再沉：修复剩余的堆
            }
        }

        private static void swap(int[] arr, int i, int j) {
            int tmp = arr[i];
            arr[i] = arr[j];
            arr[j] = tmp;
        }
    }

    /**
     * 小根堆：与 MyMaxHeap 镜像对照——形状、下标公式、流程全部相同，只把比较方向反过来。
     * 口诀：push 比爹小就往上顶，pop 挑小孩子往下沉；堆顶是全堆最小值。
     */
    public static class MyMinHeap {
        private int[] heap;      // 数组即树：下标就是按层编号
        private final int limit; // 容量上限
        private int size;        // 当前元素个数，也是"下一个空位"的下标

        public MyMinHeap(int limit) {
            heap = new int[limit];
            this.limit = limit;
            size = 0;
        }

        public boolean isEmpty() {
            return size == 0;
        }

        public boolean isFull() {
            return size == limit;
        }

        /**
         * 入堆 = 先落座，再上浮。与大根堆唯一差异：比父亲小才换。
         */
        public void push(int value) {
            if (size == limit) {
                throw new RuntimeException("堆满了，不要再塞了");
            }
            heap[size] = value;     // 落座：放到下一个空位
            heapInsert(heap, size); // 上浮：沿父链修次序
            size++;                 // heapInsert 不读 size，先后只为语义清晰
        }

        /**
         * 上浮（小根堆版）。口诀：比爹小就换，一路顶到顶不动为止。
         * 到根自停机制不变：(0-1)/2=0，heap[0] < heap[0] 恒 false。
         */
        private void heapInsert(int[] heap, int index) {
            while (heap[index] < heap[(index - 1) / 2]){ // 小根堆：比父亲小就换，一路顶到顶不动为止
                swap(heap, index, (index - 1) / 2);
                index = (index - 1) / 2; // 上到父亲位，继续和新父亲比；不比父亲小则循环自停
            }
        }

        /**
         * 弹出堆顶最小值。三步与大根堆逐行相同：顶先存下，末尾顶上根，规模减一，新根下沉。
         */
        public int pop() {
            int ans = heap[0];       // 1. 记下堆顶最小值
            swap(heap, 0, --size);   // 2. 先减规模，末尾元素顶到根上
            heapify(heap, 0, size);  // 3. 新根下沉，修堆序
            return ans;
        }

        /**
         * 下沉（小根堆版）。口诀：孩子里挑小的，比我小就换，一路沉到没孩子为止。
         * 前提不变：左右子树已是合法小根堆，只有 index 自己可能违规。
         */
        private void heapify(int[] heap, int index, int heapSize) {
            int left = index * 2 + 1; // 左孩子下标
            // 下标判存在用 < 不用 <=：合法下标是 [0, heapSize)，left == heapSize 即孩子不存在；
            // 写 <= 会越界或把堆外元素捞回堆里——边界只认下标范围，与大小堆方向无关
            while (left < heapSize) { // 完全二叉树里没左孩子即没孩子，沉到底了
                int smallest = left + 1 < heapSize && heap[left + 1] < heap[left]
                        ? left + 1 : left; // 挑小孩子：选右之前先确认右孩子存在
                smallest = heap[smallest] < heap[index] ? smallest : index; // 再和我比
                if (smallest == index) {
                    break; // 孩子都不比我小，位置合法
                }
                swap(heap, smallest, index); // 和较小的孩子换位
                index = smallest;            // 我下沉一层
                left = index * 2 + 1;        // 重算左孩子，继续往下看
            }
        }

        /**
         * 堆排序版本一（小根堆）：上浮建堆 + 弹出归位，流程与大根堆版逐行相同。
         * 关键差异：每轮归位的是最小值，最小值逐个落到末尾 → 结果是降序数组！
         * 口诀：堆顶是谁谁往末尾走——大根堆排升序，小根堆排降序。
         * 建堆 O(N log N) + 排序 O(N log N)，整体 O(N log N)，额外空间 O(1)。
         */
        public void heapSortByHeapInsert(int[] arr) {
            if (arr == null || arr.length < 2) {
                return; // 空 / 单元素天然有序
            }
            // 阶段1：逐个 heapInsert，不变量"前缀 [0..i] 始终是合法小根堆"，O(N log N)。
            for (int i = 0; i < arr.length; i++) {
                heapInsert(arr, i);
            }
            // 阶段2：顶尾互换 + 缩规模 + 新根下沉，尾部从最小值开始积累 → 降序
            int heapSize = arr.length;
            while (heapSize > 0) {
                swap(arr, 0, --heapSize);  // 先缩：最小值归位并被踢出堆
                heapify(arr, 0, heapSize); // 再沉：修复剩余的堆
            }
        }

        /**
         * 堆排序版本二（小根堆）：下沉建堆 + 弹出归位。排序阶段与版本一逐行相同。
         * 建堆从右往左（自底向上）保证子树先合法，O(N)；同样产出降序数组。
         * 整体仍是 O(N log N)（排序阶段主导），额外空间 O(1)。
         */
        public void heapSortByHeapify(int[] arr) {
            if (arr == null || arr.length < 2) {
                return; // 空 / 单元素天然有序
            }
            // 阶段1：逆序 heapify，自底向上建堆
            for (int i = arr.length - 1; i >= 0; i--) {
                heapify(arr, i, arr.length);
            }
            // 阶段2：与版本一逐行相同，最小值逐个归位到末尾 → 降序
            int heapSize = arr.length;
            while (heapSize > 0) {
                swap(arr, 0, --heapSize);  // 先缩：最小值归位并被踢出堆
                heapify(arr, 0, heapSize); // 再沉：修复剩余的堆
            }
        }


        /**
         * 调试视图：只截取 [0, size)，不打已弹出后留在尾部的废弃格
         */
        public String state() {
            return Arrays.toString(Arrays.copyOf(heap, size));
        }

        /**
         * 交换元素。与大根堆版逐行相同，交换与堆方向无关
         */
        private void swap(int[] heap, int i, int j) {
            int tmp = heap[i];
            heap[i] = heap[j];
            heap[j] = tmp;
        }
    }

    /**
     * 演示 + 对数器验证。
     * 口诀：小样本看过程，大样本对结果，失败留样好复查。
     */
    public static void main(String[] args) {
        // ① 小样本演示：push 建堆 + pop 逐个弹最大值，再对照系统 PriorityQueue
        MyMaxHeap heap = new MyMaxHeap(15);
        int[] values = {5, 4, 3, 1, 6, 2, 7, 5, 6, 7, 8, 9, 10};
        for (int value : values) {
            heap.push(value);
            System.out.println("push(" + value + ") 后: " + heap.state());
        }
        System.out.println("-".repeat(30));
        while (!heap.isEmpty()) {
            System.out.println("pop() = " + heap.pop() + "，剩余: " + heap.state());
        }
        System.out.println("PriorityQueue 演示：");
        testSystemHeap(values);

        // ② 对数器：四个排序版本 + 双堆随机操作序列，全部对上才算过
        int testTime = 500000;
        int maxSize = 100;
        int maxValue = 100;
        MyMaxHeap maxTool = new MyMaxHeap(maxSize); // 排序方法不碰实例状态，实例只当方法载体
        MyMinHeap minTool = new MyMinHeap(maxSize);
        // 边界关卡：null / 空 / 单元素 / 全相同，随机样本难以恰好凑齐，先手动补测
        int[][] boundaries = {null, {}, {5}, {7, 7, 7, 7, 7}};
        for (int[] boundary : boundaries) {
            if (!checkHeapSort(boundary, maxTool, minTool)) {
                System.out.println("边界用例失败：");
                printArray(boundary);
                return;
            }
        }
        boolean succeed = true;
        for (int i = 0; i < testTime; i++) {
            int[] arr = generateRandomArray(maxSize, maxValue);
            if (!checkHeapSort(arr, maxTool, minTool)
                    || !checkHeapOperations(maxSize, maxValue)) {
                succeed = false;
                printArray(arr); // 失败留样：打印出错样本，方便缩小规模手动复现
                break;
            }
        }
        System.out.println(succeed ? "Nice!" : "Fucking fucked!");

        // ③ 打印一个样本：排序前后各看一眼
        int[] arr = generateRandomArray(maxSize, maxValue);
        printArray(arr);
        maxTool.heapSortByHeapify(arr);
        printArray(arr);
    }

    /**
     * 关卡1：四个堆排序版本 vs Arrays.sort（绝对正确方法，慢点没关系，对就行）。
     * 口诀：大根堆产出升序对正序，小根堆产出降序对反序。
     */
    private static boolean checkHeapSort(int[] arr, MyMaxHeap maxTool, MyMinHeap minTool) {
        if (arr == null) { // null 只要求不抛异常，四个版本都应直接返回
            maxTool.heapSortByHeapInsert(null);
            maxTool.heapSortByHeapify(null);
            minTool.heapSortByHeapInsert(null);
            minTool.heapSortByHeapify(null);
            return true;
        }
        int[] right = copyArray(arr);
        Arrays.sort(right); // 标准答案：升序
        int[] a = copyArray(arr);
        maxTool.heapSortByHeapInsert(a);
        if (!isEqual(a, right)) {
            return false;
        }
        a = copyArray(arr);
        maxTool.heapSortByHeapify(a);
        if (!isEqual(a, right)) {
            return false;
        }
        // 小根堆产出降序：把标准答案倒过来当对照
        int[] desc = new int[right.length];
        for (int i = 0; i < right.length; i++) {
            desc[i] = right[right.length - 1 - i];
        }
        a = copyArray(arr);
        minTool.heapSortByHeapInsert(a);
        if (!isEqual(a, desc)) {
            return false;
        }
        a = copyArray(arr);
        minTool.heapSortByHeapify(a);
        return isEqual(a, desc);
    }

    /**
     * 关卡2：双堆随机操作序列 vs PriorityQueue。
     * 口诀：同一串随机 push/pop 喂两边，每一步都比，不只比最后。
     * 数据结构对拍与排序不同：输入是"操作序列"，中间状态错一步就算错。
     */
    private static boolean checkHeapOperations(int maxSize, int maxValue) {
        int limit = (int) (Math.random() * maxSize) + 1; // 容量至少 1，避免 0 容量堆一 push 就炸
        MyMaxHeap myMax = new MyMaxHeap(limit);
        MyMinHeap myMin = new MyMinHeap(limit);
        PriorityQueue<Integer> stdMax = new PriorityQueue<>(new MyComparator());
        PriorityQueue<Integer> stdMin = new PriorityQueue<>(); // 默认小根堆
        int ops = maxSize * 2; // 操作次数盖过容量，保证"push 到满 / pop 到空"都出现过
        for (int i = 0; i < ops; i++) {
            // 每步先比空态 / 满态，状态判断错也是错
            if (myMax.isEmpty() != stdMax.isEmpty() || myMin.isEmpty() != stdMin.isEmpty()
                    || myMax.isFull() != (stdMax.size() == limit)) {
                return false;
            }
            double decide = Math.random();
            if (decide < 0.5) { // push：满了两边一起跳过，保持操作序列一致
                if (!myMax.isFull()) {
                    int value = generateRandomValue(maxValue);
                    myMax.push(value);
                    myMin.push(value);
                    stdMax.add(value);
                    stdMin.add(value);
                }
            } else { // pop：空了两边一起跳过
                if (!myMax.isEmpty()) {
                    if (myMax.pop() != stdMax.poll() || myMin.pop() != stdMin.poll()) {
                        return false;
                    }
                }
            }
        }
        while (!myMax.isEmpty()) { // 收尾清空，逐个比对，不留死角
            if (myMax.pop() != stdMax.poll() || myMin.pop() != stdMin.poll()) {
                return false;
            }
        }
        return true;
    }

    /**
     * 随机样本生成器。口诀：长度随机含空数组，数值随机含负数。
     * 长度 [0, maxSize]、数值 [-maxValue, maxValue]，小规模边界靠随机天然覆盖。
     */
    public static int[] generateRandomArray(int maxSize, int maxValue) {
        int[] arr = new int[(int) (Math.random() * (maxSize + 1))]; // +1 让 maxSize 本身也能抽中
        for (int i = 0; i < arr.length; i++) {
            arr[i] = generateRandomValue(maxValue);
        }
        return arr;
    }

    /**
     * 随机值：两个随机数相减，天然覆盖正数、负数和 0
     */
    public static int generateRandomValue(int maxValue) {
        return (int) (Math.random() * (maxValue + 1)) - (int) (Math.random() * (maxValue + 1));
    }

    /**
     * 深拷贝样本：两份独立数组喂两个方法，防止被测方法原地修改污染对照输入
     */
    public static int[] copyArray(int[] arr) {
        if (arr == null) {
            return null;
        }
        int[] res = new int[arr.length];
        for (int i = 0; i < arr.length; i++) {
            res[i] = arr[i];
        }
        return res;
    }

    /**
     * 逐位比对：null 情况、长度、每个位置的值都必须一致
     */
    public static boolean isEqual(int[] arr1, int[] arr2) {
        if ((arr1 == null && arr2 != null) || (arr1 != null && arr2 == null)) {
            return false;
        }
        if (arr1 == null) {
            return true; // 两边都 null 算相等
        }
        if (arr1.length != arr2.length) {
            return false;
        }
        for (int i = 0; i < arr1.length; i++) {
            if (arr1[i] != arr2[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * 打印样本：失败留样和排序前后对照都用它
     */
    public static void printArray(int[] arr) {
        if (arr == null) {
            System.out.println("null");
            return;
        }
        System.out.println(Arrays.toString(arr));
    }

    /**
     * 大根堆比较器：o2 - o1 让大数排前面
     */
    public static class MyComparator implements Comparator<Integer> {
        @Override
        public int compare(Integer o1, Integer o2) {
            return o2 - o1; // 降序
        }
    }

    /**
     * 对照系统堆：默认小根堆，传入比较器即变大根堆
     */
    private static void testSystemHeap(int[] values) {
//        PriorityQueue<Integer> heap2 = new PriorityQueue<>(); // 默认是小根堆
        PriorityQueue<Integer> heap2 = new PriorityQueue<>(new MyComparator()); // 这就变成了大根堆
        System.out.println("-".repeat(30));
        for (int value : values) {
            heap2.add(value);
            System.out.println("add(" + value + ") 后: " + heap2);
        }
        System.out.println("-".repeat(30));
        while (!heap2.isEmpty()) {
            System.out.println("poll() = " + heap2.poll() + "，剩余: " + heap2);
        }
    }
}