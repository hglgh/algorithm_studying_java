package class08;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName: Code02_Trie1804_Submit
 * @Package: class08
 * @Description: LeetCode 1804「实现 Trie (前缀树) II」可直接提交的外层类版本
 * <p>
 * 提交清单：只复制下面 class Trie（含其内部 Node）到 LeetCode 代码框；
 * 不要带 package 行，也不要带本文件末尾的对数器类 Code02_Trie1804_Submit。
 * <p>
 * 与 class08/Code01_Trie 的关系：账本逻辑逐行一致，只做三件事——
 * 1）Trie 从 Code01_Trie 的静态内部类提升为顶层类（LeetCode 的提交单元必须叫 Trie）；
 * 2）方法名对齐题面：search → countWordsEqualTo，prefixNumber → countWordsStartingWith，delete → erase；
 * 3）砍掉教学铺垫，每个方法只留口诀与关键行"为什么"。
 */

/*
 * LeetCode 1804 提交主体：两本账前缀树。
 * pass 记"多少词经过这里"（前缀账本），end 记"多少词在此收尾"（整词账本）。
 * 口诀：查前缀读 pass，查整词读 end；增删都是沿路打点、一站一站记账。
 */
class Trie {
    static class Node {
        int pass;
        int end;
        Node[] nexts;

        Node() {
            nexts = new Node[26]; // 'a'->0 … 'z'->25，字符算术直接换下标，寻路 O(1)
        }
    }

    private final Node root;

    public Trie() {
        root = new Node();
    }

    /**
     * 插入 = 沿路打点：每过一个节点 pass+1，走完全程终点 end+1；缺哪条边补哪条。O(L)。
     */
    public void insert(String word) {
        Node node = root;
        node.pass++; // 根是全体词的共同前缀：根 pass 即已插入总词数
        char[] wordCharArray = word.toCharArray();
        for (char c : wordCharArray) {
            int path = c - 'a';
            if (node.nexts[path] == null) {
                // 只补缺失的路；旧路若重建，挂在这条前缀下的历史词与计数会全部丢失
                node.nexts[path] = new Node();
            }
            node = node.nexts[path];
            node.pass++; // 走到哪记到哪
        }
        node.end++; // 终点才加整词账
    }

    /**
     * 查整词 = 沿路走到底读 end，中途断边直接 0。O(L)。
     * 口诀：问"恰好是这个词"有几个，读收尾账，不读路过账。
     */
    public int countWordsEqualTo(String word) {
        Node node = root;
        char[] wordCharArray = word.toCharArray();
        for (int i = 0; i < wordCharArray.length; i++) {
            int path = wordCharArray[i] - 'a';
            if (node.nexts[path] == null) {
                return 0; // 断边：从未有词走过这条前缀
            }
            node = node.nexts[path];
        }
        return node.end;
    }

    /**
     * 查前缀 = 沿路走到前缀末尾读 pass，断边直接 0。O(L)。
     * 口诀：与 countWordsEqualTo 只差最后一行——它交 end（收尾账），我交 pass（路过账）。
     */
    public int countWordsStartingWith(String prefix) {
        Node node = root;
        char[] prefixCharArray = prefix.toCharArray();
        for (int i = 0; i < prefixCharArray.length; i++) {
            int path = prefixCharArray[i] - 'a';
            if (node.nexts[path] == null) {
                return 0; // 断边：没有任何词以这个前缀开头
            }
            node = node.nexts[path];
        }
        return node.pass;
    }

    /**
     * 删词 = 沿路 pass 各减 1，终点补减 end；pass 归零的子树当场剪掉。O(L)。
     * 题面保证 erase 的词一定存在；存在性验证保留作保险，不改变合法输入下的结果。
     */
    public void erase(String word) {
        if (countWordsEqualTo(word) == 0) {
            return; // 验证在前：词不在还硬减，会把其他词共享的计数减成负数
        }
        Node node = root;
        node.pass--;
        char[] wordCharArray = word.toCharArray();
        for (int i = 0; i < wordCharArray.length; i++) {
            int path = wordCharArray[i] - 'a';
            if (--node.nexts[path].pass == 0) {
                // 先减再判：pass 归零说明这棵子树只为当前词服务
                // （end <= pass 恒成立，pass 为 0 则 end 必为 0，整枝都是废节点）
                node.nexts[path] = null;
                return; // 终点 end 随枝一起消失，不必再减
            }
            node = node.nexts[path];
        }
        node.end--; // 没剪枝说明终点还挂着别的词或本词的其他实例，只减一个实例
    }
}

// ---------- 对数器：提交版 Trie、Code01 教学版 Trie、HashMap 暴力表三方差值 ----------
// 教学版已单独验证过，这里让提交版与它同跑同一批随机操作，再共同对暴力表——
// 任何一方计数出现分歧立即退错，证明"整理成提交版"是纯改名，没有行为漂移。
class Code02_Trie1804_Submit {
    public static void main(String[] args) {
        Trie submitTrie = new Trie();
        Code01_Trie.Trie teachingTrie = new Code01_Trie.Trie();
        Map<String, Integer> bruteMap = new HashMap<>();
        int maxLen = 6;
        int possibilities = 4; // 字母表只留 a~d：前缀重合多，更容易压出剪枝与计数的边角 bug
        int testTimes = 10000;

        for (int i = 0; i < testTimes; i++) {
            String word = Code01_Trie.randomWord(maxLen, possibilities);
            int op = (int) (Math.random() * 3); // 0 插入 1 删除 2 查询

            if (op == 0) {
                submitTrie.insert(word);
                teachingTrie.insert(word);
                bruteMap.merge(word, 1, Integer::sum);
            } else if (op == 1) {
                submitTrie.erase(word);
                teachingTrie.delete(word);
                bruteMap.computeIfPresent(word, (k, v) -> v == 1 ? null : v - 1);
            } else {
                int submitCount = submitTrie.countWordsEqualTo(word);
                int teachingCount = teachingTrie.search(word);
                int expected = bruteMap.getOrDefault(word, 0);
                if (submitCount != teachingCount || submitCount != expected) {
                    System.out.println("countWordsEqualTo 不一致! word=\"" + word + "\" 提交版=" + submitCount
                            + " 教学版=" + teachingCount + " 暴力=" + expected);
                    return;
                }
                String prefix = word.substring(0, (int) (Math.random() * (word.length() + 1)));
                int submitPrefix = submitTrie.countWordsStartingWith(prefix);
                int teachingPrefix = teachingTrie.prefixNumber(prefix);
                int expectedPrefix = 0;
                for (String key : bruteMap.keySet()) {
                    if (key.startsWith(prefix)) {
                        expectedPrefix += bruteMap.get(key);
                    }
                }
                if (submitPrefix != teachingPrefix || submitPrefix != expectedPrefix) {
                    System.out.println("countWordsStartingWith 不一致! prefix=\"" + prefix + "\" 提交版=" + submitPrefix
                            + " 教学版=" + teachingPrefix + " 暴力=" + expectedPrefix);
                    return;
                }
            }
        }
        System.out.println("三方对拍通过：模拟 " + testTimes + " 次随机操作，提交版 Trie、教学版 Trie、暴力表完全一致");
    }
}
