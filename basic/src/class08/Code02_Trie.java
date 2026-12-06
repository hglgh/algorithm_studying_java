package class08;

import java.util.HashMap;

/**
 * @ClassName: Code02_Trie
 * @Package: class08
 * @Description: HashMap 版前缀树：路径表用 HashMap 代替固定 26 数组，支持任意字符集。
 * 与 Code01 数组版对照：换字符集不用改结构，代价是寻路从 O(1) 下标变成哈希查找。
 * 两本账不变：pass 记"多少词经过"（前缀账本），end 记"多少词在此收尾"（整词账本）。
 * @Author HGL
 * @Create: 2026/12/4 11:04
 */
public class Code02_Trie {
    static class Trie {

        static class Node {
            public int pass;    // 前缀账本：经过此节点的词数
            public int end;     // 整词账本：在此节点收尾的词数
            public HashMap<Integer, Node> nexts; // 路径表：key 是字符的 int 值，不限于 a~z

            public Node() {
                pass = 0;
                end = 0;
                nexts = new HashMap<>();
            }
        }

        private final Node root;

        public Trie() {
            root = new Node();
        }

        /** 插入 = 沿路 pass+1，终点 end+1；缺边补边，旧边复用。O(L)。 */
        public void insert(String word) {
            if (word == null) {
                return;
            }
            char[] charArray = word.toCharArray();
            Node node = root;
            node.pass++;
            int path;
            for (char c : charArray) {
                path = c; // 字符本身做 key：任意 char 都能当路径，这正是 HashMap 版的意义
                if (!node.nexts.containsKey(path)) {
                    node.nexts.put(path, new Node()); // 只补缺失的路
                }
                node = node.nexts.get(path);
                node.pass++;
            }
            node.end++;
        }

        /** 查整词 = 走到终点读 end，断边即 0。O(L)。 */
        public int search(String word) {
            if (word == null) {
                return 0;
            }
            char[] charArray = word.toCharArray();
            Node node = root;
            int path;
            for (char c : charArray) {
                path = c;
                if (!node.nexts.containsKey(path)) {
                    return 0;
                }
                node = node.nexts.get(path);
            }
            return node.end;
        }

        /** 查前缀 = 走到前缀末尾读 pass，断边即 0。O(L)。 */
        public int prefixNumber(String prefix) {
            if (prefix == null) {
                return 0;
            }
            char[] charArray = prefix.toCharArray();
            Node node = root;
            int path;
            for (char c : charArray) {
                path = c; // 注意：key 必须与 insert 一致（字符本身）；写成 c - 'a' 会永远查不到路径
                if (!node.nexts.containsKey(path)) {
                    return 0;
                }
                node = node.nexts.get(path);
            }
            return node.pass;
        }

        /** 删词 = 先验证在，沿路 pass 各减 1，终点补减 end；pass 归零的子树当场剪掉。O(L)。 */
        public void delete(String word) {
            if (search(word) == 0) {
                return;
            }
            char[] charArray = word.toCharArray();
            Node node = root;
            node.pass--;
            int path;
            for (char c : charArray) {
                path = c;
                if (--node.nexts.get(path).pass == 0) {
                    node.nexts.remove(path); // pass 归零 = 整枝只服务这个词，直接从路径表摘掉
                    return;
                }
                node = node.nexts.get(path);
            }
            node.end--;
        }
    }

    // ---------- 对数器：与 Code01 的 26 数组版对拍 ----------
    // 同跑同一批随机操作（a~d 小字母表，前缀重合多），search/prefixNumber 两边结果必须一致。
    public static void main(String[] args) {
        Trie mapTrie = new Trie();
        Code01_Trie.Trie arrayTrie = new Code01_Trie.Trie();
        int testTimes = 10000;

        for (int i = 0; i < testTimes; i++) {
            String word = Code01_Trie.randomWord(6, 4);
            String prefix = word.substring(0, (int) (Math.random() * (word.length() + 1)));
            int op = (int) (Math.random() * 3); // 0 插入 1 删除 2 查询

            if (op == 0) {
                mapTrie.insert(word);
                arrayTrie.insert(word);
            } else if (op == 1) {
                mapTrie.delete(word);
                arrayTrie.delete(word);
            } else if (mapTrie.search(word) != arrayTrie.search(word)
                    || mapTrie.prefixNumber(prefix) != arrayTrie.prefixNumber(prefix)) {
                System.out.println("对拍失败! word=\"" + word + "\" prefix=\"" + prefix + "\"");
                return;
            }
        }

        // 数组版覆盖不到的字符集（大写、数字），验证 HashMap 版的独立优势
        Trie wideTrie = new Trie();
        wideTrie.insert("A1");
        wideTrie.insert("A2");
        if (wideTrie.prefixNumber("A") != 2 || wideTrie.search("A1") != 1) {
            System.out.println("任意字符集验证失败!");
            return;
        }
        System.out.println("对拍通过：10000 次随机操作与数组版一致，且支持任意字符集");
    }
}
