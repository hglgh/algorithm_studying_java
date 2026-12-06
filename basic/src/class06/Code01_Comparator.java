package class06;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

/**
 * @ClassName: Code01_Comparator
 * @Package: class06
 * @Description: 自定义比较器 Comparator 的三种写法（实现类 / lambda / comparingInt 工厂）与三个使用场景（Arrays.sort、List.sort、TreeMap）
 * @Author HGL
 * @Create: 2026/11/30 13:24
 */
public class Code01_Comparator {
    /**
     * 演示用的学生实体：字段全 public，纯粹当比较器的“被试对象”
     * <p>
     * 为什么声明成 static 嵌套类：它不依赖外部类实例，只是本文件里的配角；
     * 写成非 static 内部类会白白持有外部类引用
     */
    public static class Student {
        public int id;
        public String name;
        public int age;
        public int score;

        public Student(int id, String name, int age, int score) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.score = score;
        }
    }

    /**
     * 按年龄升序的比较器：实现 Comparator 接口的“正宗”写法
     * <p>
     * 口诀：负留前，正赶后，零随意
     * <p>
     * compare 的返回值协议（所有比较器都遵守）：
     * - 负数（o1 比 o2 小）：o1 排前面
     * - 0   （两者相等）  ：谁前谁后无所谓
     * - 正数（o1 比 o2 大）：o2 排前面
     * <p>
     * 升序就写 o1.age - o2.age：小的减大得负数，负数留前面。
     * 注意直接相减有 int 溢出风险（一正一负且跨度大时符号会错），
     * 生产代码写 Integer.compare(o1.age, o2.age)
     */
    public static class AgeComparator implements Comparator<Student> {
        @Override
        public int compare(Student o1, Student o2) {
            return o1.age - o2.age;
        }
    }

    /**
     * 复合比较器：先按 id 升序，id 相同再按 age 升序（词典序）
     * <p>
     * 套路：主键比出结果立刻返回；比平了才轮到次键
     * 等价于 Comparator.comparingInt(...).thenComparingInt(...)
     * <p>
     * 注意 o1.id - o2.id 同样有溢出风险，稳妥写法是 Integer.compare(o1.id, o2.id)
     */
    public static class IdAndAgeComparator implements Comparator<Student>{

        @Override
        public int compare(Student o1, Student o2) {
            // 先比较 id，如果 id 相同再比较 age
            return o1.id != o2.id ? (o1.id - o2.id) : (o1.age - o2.age);
        }
    }

    public static void main(String[] args) {
//        test1();            // 场景一：数组 / 列表排序
        testOrderedTable(); // 场景二：有序表 TreeMap 选比较器
//        testThenComparing();  // 场景三：复合比较器 thenComparingInt
    }

    /**
     * 比较器的两个排序入口：Arrays.sort(数组, 比较器) 与 List.sort(比较器)
     * <p>
     * 注意两段用的是同一批 Student 对象：第一段排序只换了数组里的引用顺序，
     * 对象本身的字段没变，所以第二段装进 List 的仍是这三人，按同样规则再排一遍
     */
    private static void test1() {
        Student student1 = new Student(1, "A", 10, 80);
        Student student2 = new Student(2, "B", 5, 80);
        Student student3 = new Student(3, "C", 15, 80);
        Student[] students = {student1, student2, student3};
        AgeComparator ageComparator = new AgeComparator();
        Arrays.sort(students, ageComparator);
        for (Student student : students) {
            System.out.println(student.id + " " + student.name + " " + student.age + " " + student.score);
        }
        System.out.println("-".repeat(20));
        ArrayList<Student> studentArrayList = new ArrayList<>();
        studentArrayList.add(student1);
        studentArrayList.add(student2);
        studentArrayList.add(student3);
        studentArrayList.sort(ageComparator);
        for (Student student : studentArrayList) {
            System.out.println(student.id + " " + student.name + " " + student.age + " " + student.score);
        }
    }

    /**
     * 有序表 TreeMap 的比较器写法演进：实现类 → lambda → comparingInt 工厂方法
     * <p>
     * 三种写法完全等价：
     * - new AgeComparator()                 显式实现类
     * - (a, b) -> a.age - b.age             lambda 直接当裁判（两个参数）
     * - Comparator.comparingInt(a -> a.age) 只给“怎么量一个人”（一个参数），第二个参数由 JDK 内部补：
     *   compare(c1, c2) 里调两次 keyExtractor，再用 Integer.compare 比两个键
     * <p>
     * TreeMap 关键坑：比较器同时定义“什么是同一个 key”——
     * comparingInt(a -> a.age) 意味着年龄相同的两个 Student 是同一把钥匙：
     * 后 put 的 value 覆盖先 put 的 value，但 key 保留先 put 的那个对象（新 key 被丢弃）；
     * 拿新对象 get 也能查到，因为只比 age 不看 equals——本例 10 / 5 / 15 不重复，三个都能进去
     * <p>
     *
     * 总结就是 treeMap 不会加重复的key,而且也不会覆盖 key 的值
     */
    public static void testOrderedTable() {
        // 使用自定义的比较器来对树进行排序
//        TreeMap<Student, String> treeMap = new TreeMap<>(new AgeComparator());          // 写法一：实现类
//        TreeMap<Student, String> treeMap = new TreeMap<>((a, b) -> a.age - b.age);     // 写法二：lambda 两参
        // 写法三：comparingInt 只描述“从一个人身上取什么键”，等价于 (a, b) -> Integer.compare(a.age, b.age)
        TreeMap<Student, String> treeMap = new TreeMap<>(Comparator.comparingInt(a -> a.age));

        // age 两两不同，三个键各自独立；value 存姓名只为观察 key 的排序结果
        // put 的返回值是“被挤掉的旧 value”：null 表示这个 key 是新面孔，直接进树
        Student student1 = new Student(1, "A", 10, 80);
        System.out.println("put(s1(1,A,10), \"A\") 返回: " + treeMap.put(student1, "A"));
        Student student2 = new Student(2, "B", 5, 80);
        System.out.println("put(s2(2,B,5), \"B\") 返回: " + treeMap.put(student2, "B"));
        Student student3 = new Student(3, "C", 15, 80);
        System.out.println("put(s3(3,C,15), \"C\") 返回: " + treeMap.put(student3, "C"));
        for (Student student : treeMap.keySet()) {
            System.out.println(student.id + " " + student.name + " " + student.age + " " + student.score);
        }
        System.out.println("*".repeat(20));
        student1 = new Student(1, "A", 5, 80);
        student3 = new Student(3, "C", 5, 80);
        // 两个新对象 age 都是 5，比较器判为与树里的 s2 同龄 -> 命中同一节点，只换 value
        System.out.println("put(新student1(1,A,5), \"A1\") 返回: " + treeMap.put(student1, "A1"));
        System.out.println("put(新student3(3,C,5), \"C1\") 返回: " + treeMap.put(student3, "C1"));
        // 换成 entrySet：value 才是被覆盖的地方；key 永远是第一次插入的那个对象
        for (Map.Entry<Student, String> entry : treeMap.entrySet()) {
            Student student = entry.getKey();
            System.out.println("value=" + entry.getValue() + "  ->  key=" + student.id + " " + student.name + " age=" + student.age);
        }
    }

    /**
     * 复合比较器 thenComparingInt：先按 age 升序，年龄相同再按 id 升序（词典序）
     * <p>
     * 为什么要补第二键：只按 age 排序时，年龄相同的 A 和 B 谁前谁后没有定义——
     * Arrays.sort 是稳定排序，会保留输入顺序（输入里 B 在前，结果就是 B 在前）。
     * 这不算错，但结果依赖输入，不可复现期望顺序；加上第二键后，
     * “同龄比 id”成为规则的一部分，输出完全确定
     * <p>
     * 写法坑：直接链式调用时 comparingInt 的 lambda 可能推断不出类型
     * （后面还要接 thenComparingInt，目标类型不明确），给参数显式标上 (Student a) 即可
     */
    private static void testThenComparing() {
        Student[] origin = {
                new Student(2, "B", 10, 80),   // 与 A 同龄，id 更大
                new Student(1, "A", 10, 80),   // 与 B 同龄，id 更小
                new Student(3, "C", 15, 80),
                new Student(4, "D", 5, 80)
        };

        // 第一轮：只按 age。A、B 同龄，顺序交给稳定性（保留输入顺序：B 前 A 后）
        Student[] byAgeOnly = origin.clone();
        Arrays.sort(byAgeOnly, Comparator.comparingInt(a -> a.age));
        printStudents("只按 age 升序（同龄时顺序取决于输入）:", byAgeOnly);

        // 第二轮：age 相同再比 id。A(1) 必定排在 B(2) 前面
        Student[] byAgeThenId = origin.clone();
        Arrays.sort(byAgeThenId, Comparator.comparingInt((Student a) -> a.age).thenComparingInt(a -> a.id));
        printStudents("age 升序 + 同龄按 id 升序（顺序完全确定）:", byAgeThenId);

        // 等价的手写版：一个比较器里主键平了再比次键，就是 thenComparingInt 干的事
        Student[] byHand = origin.clone();
        Arrays.sort(byHand, (a, b) -> a.age != b.age
                ? Integer.compare(a.age, b.age)
                : Integer.compare(a.id, b.id));
        printStudents("等价手写版（主键平了比次键）:", byHand);
    }

    private static void printStudents(String title, Student[] students) {
        System.out.println(title);
        for (Student s : students) {
            System.out.println("  id=" + s.id + "  name=" + s.name + "  age=" + s.age);
        }
    }
}
