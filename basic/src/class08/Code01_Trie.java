package class08;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName: Code01_Trie
 * @Package: class08
 * @Description: <link><a href="https://leetcode.cn/problems/implement-trie-ii-prefix-tree/">实现 Trie (前缀树) II </a></link>
 * <p>
 * 核心思想：按字符分叉的多叉树，每个节点挂两本账——
 * pass 记"多少词经过这里"（前缀账本），end 记"多少词在此收尾"（整词账本）。
 * 口诀：查前缀读 pass，查整词读 end；增删都是沿路打点、一站一站记账。
 * <p>
 * 为什么账本要分两本：前缀查询和整词查询是两个问题——"以 ab 开头有多少词"问的是路过，
 * "ab 这个词出现几次"问的是收尾，一本账回答不了两个问题。
 * 典型记反事故：插了 "ab" 后 search("a") 若误读 pass 会得到 1，而正确答案是 0（"a" 从未在此收尾）。
 * <p>
 * 方法对照（左程云命名 ↔ LeetCode 1804 命名）：
 * insert ↔ insert，search ↔ countWordsEqualTo，prefixNumber ↔ countWordsStartingWith，delete ↔ erase。
 * <p>
 * 复杂度：增/查/删均为 O(L)，L 为单词长度，与树里已存多少词无关；
 * 空间 O(总字符数 × 26)，用固定 26 路数组换 O(1) 寻路，字符集变大时再换 HashMap。
 * @Author HGL
 * @Create: 2026/12/3 13:50
 */
public class Code01_Trie {
    public static class Node {
        public int pass;
        public int end;
        public Node[] nexts;

        public Node() {
            pass = 0;
            end = 0;
            nexts = new Node[26]; // 26个字母路径 0-25 0表示'a' 1表示'b' ...
        }
    }


    /*
    静态内部类表示：这个内部类不依赖外部类对象而存在。
    记住一个核心心智模型：
    - static 修饰属性：数据属于类。
    - static 修饰方法：方法属于类。
    - static 修饰内部类：内部类不需要依赖外部类对象。


    Java 中的 static 不能修饰普通的顶层类 (顶层类本身就已经是独立于其他类对象存在的，不需要 static 来声明这种独立性。)
    而内部类可能依赖外部类对象，所以 Java 才提供 static 内部类，让它可以摆脱这种对象依赖。
    你可以记成：
    - 顶层类：天生独立，不能加 static。
    - 普通内部类：依赖外部类对象。
    - 静态内部类：不依赖外部类对象。
     */
    public static class Trie {
        private final Node root;

        public Trie() {
            root = new Node();
        }

        /**
         * 插入单词 = 沿路打点：从根出发，每过一个节点 pass+1，走完全程在终点 end+1。
         * pass 记"经过"（前缀账本），end 记"收尾"（整词账本）；缺哪条边补哪条，旧边一律复用。
         * 复杂度 O(L)：只走路长 L 步，与树里已存多少词无关。
         */
        public void insert(String word) {
            if (word == null) { // 防御式：null 词直接忽略，避免 toCharArray 抛空指针
                return;
            }
            char[] wordCharArray = word.toCharArray();
            Node node = root; // 从根节点开始插入
            node.pass++; // 根是所有单词的共同前缀，所以根 pass 就是已插入的总词数
            for (int i = 0; i < wordCharArray.length; i++) {
                int path = wordCharArray[i] - 'a'; // 'a'->0 … 'z'->25：字符直接翻译成数组下标
                if (node.nexts[path] == null) {
                    // 只补缺失的路；旧路若重建，挂在这条前缀下的历史单词与计数会全部丢失
                    node.nexts[path] = new Node();
                }
                node = node.nexts[path]; // 下沉到下一个节点
                node.pass++; // 走到哪记到哪：这个词经过的每一站都要 +1
            }
            node.end++; // 终点才加整词账：又多了 1 个词恰好在此收尾
        }

        /**
         * 查整词 = 沿路走到终点，读 end 账本；中途断边直接判 0。
         * 口诀：search 读 end，问的是"恰好是这个词"有几个；路断在半路，答案必然 0。
         * 复杂度 O(L)：只走词长 L 步，与树里存了多少词无关。
         */
        public int search(String word) {
            if (word == null) {
                return 0;
            }
            char[] wordCharArray = word.toCharArray();
            Node node = root;
            for (int i = 0; i < wordCharArray.length; i++) {
                int path = wordCharArray[i] - 'a';
                if (node.nexts[path] == null) {
                    // 断边 = 从未有词走过这条前缀，整词必然没插过，提前收工
                    return 0;
                }
                node = node.nexts[path];
            }
            return node.end; // 走到终点才交账：插过几次就是几个实例
        }

        /**
         * 查前缀 = 沿路走到前缀末尾，读 pass 账本：途经这里的词，就是以此开头的词数。
         * 口诀：和 search 只差最后一行——它交 end（收尾账），我交 pass（路过账）。
         * 复杂度 O(L)：同理只走前缀长度步。
         */
        public int prefixNumber(String prefix) {
            if (prefix == null) {
                return 0;
            }
            char[] prefixCharArray = prefix.toCharArray();
            Node node = root;
            for (int i = 0; i < prefixCharArray.length; i++) {
                int path = prefixCharArray[i] - 'a';
                if (node.nexts[path] == null) {
                    return 0; // 断边：没有任何词以这个前缀开头
                }
                node = node.nexts[path];
            }
            return node.pass; // 前缀账本：经过这个节点 = 以这个前缀开头
        }

        /**
         * 删词 = 先验证在不在，再沿路把 pass 减 1，终点补减 end；pass 减到 0 的子树当场剪掉。
         * 口诀：先验证再动账，没这个词直接返航；pass 减到零，整枝置空才算删干净。
         * 复杂度 O(L)：一次走路，外加至多一次剪枝。
         */
        public void delete(String word) {
            if (search(word) == 0) { // 验证在前：词不在还硬减，会把其他词共享的计数减成负数
                return;
            }
            char[] wordCharArray = word.toCharArray();
            Node node = root;
            node.pass--; // 根是全体词的共同前缀：总词数先减一
            for (int i = 0; i < wordCharArray.length; i++) {
                int path = wordCharArray[i] - 'a';
                if (--node.nexts[path].pass == 0) {
                    // 先减再判：pass 归零说明这棵子树只为当前词服务
                    // （end <= pass 恒成立——每个在此收尾的词必然经过此节点，pass 为 0 则 end 必为 0）
                    node.nexts[path] = null; // 整枝置空：顺带让后续查询在断边处提前返回 0
                    return; // 终点 end 随枝一起消失，不必再减
                }
                node = node.nexts[path];
            }
            node.end--; // 没剪枝说明终点还挂着别的词或本词的其他实例，只减一个实例
        }
    }

    // ---------- 对数器：与 HashMap 暴力表对拍 ----------
    // 暴力表把"所有词 -> 出现次数"直接摊开存，前缀查询全量扫描，语义绝对正确；
    // 随机插入/删除/查询各操作上万次，任何一次计数对不上立即报错退出。
    public static void main(String[] args) {
        Trie trie = new Trie();
        Map<String, Integer> bruteMap = new HashMap<>();
        int maxLen = 6;
        int possibilities = 4; // 字母表只留 a~d：字母越少，前缀重合越多，越能压出剪枝和计数的边角 bug
        int testTimes = 10000;

        for (int i = 0; i < testTimes; i++) {
            String word = randomWord(maxLen, possibilities);
            int op = (int) (Math.random() * 3); // 0 插入 1 删除 2 查询

            if (op == 0) {
                trie.insert(word);
                bruteMap.merge(word, 1, Integer::sum);
            } else if (op == 1) {
                trie.delete(word);
                bruteMap.computeIfPresent(word, (k, v) -> v == 1 ? null : v - 1);
            } else {
                int actual = trie.search(word);
                int expected = bruteMap.getOrDefault(word, 0);
                if (actual != expected) {
                    System.out.println("search 出错! word=\"" + word + "\" 期望=" + expected + " 实际=" + actual);
                    return;
                }
                String prefix = word.substring(0, (int) (Math.random() * (word.length() + 1)));
                int actualPrefix = trie.prefixNumber(prefix);
                int expectedPrefix = 0;
                for (String key : bruteMap.keySet()) {
                    if (key.startsWith(prefix)) {
                        expectedPrefix += bruteMap.get(key);
                    }
                }
                if (actualPrefix != expectedPrefix) {
                    System.out.println("prefixNumber 出错! prefix=\"" + prefix + "\" 期望=" + expectedPrefix + " 实际=" + actualPrefix);
                    return;
                }
            }
        }
        System.out.println("对拍通过：模拟 " + testTimes + " 次随机操作，search/prefixNumber 与暴力表完全一致");
    }

    // 随机生成长度 0~maxLen 的小写词；长度 0 即空串，顺手压一压空串边界
    public static String randomWord(int maxLen, int possibilities) {
        char[] chars = new char[(int) (Math.random() * (maxLen + 1))];
        for (int i = 0; i < chars.length; i++) {
            chars[i] = (char) ('a' + (int) (Math.random() * possibilities));
        }
        return new String(chars);
    }
}
