import java.util.*;

public class MemoryLab {

    // 1 から n までの合計を再帰で返す
    static long sumRecursive(int n) {
        if(n < 0) throw new IllegalArgumentException("n must not be negative");
        if(n == 0) return 0;

        return n + sumRecursive(n - 1);
    }

    // sumRecursive(n) を呼んだらスタックがあふれるかを調べる
    static boolean overflowsStack(int n) {
        try {
            sumRecursive(n);
            return false;
        } catch(StackOverflowError e) {
            return true;
        }
    }

    // 最近の文字列を上限 capacity 個だけ、古い順に覚えておく
    static class RecentList {
        private final int capacity;
        private final Deque<String> items = new ArrayDeque<>();

        // コンストラクタ
        public RecentList(int capacity) {
            if(capacity <= 0) throw new IllegalArgumentException("capacity must be positive");

            this.capacity = capacity;
        }

        // 新しい文字列を後ろに足します。上限を超えたら、いちばん古いものを1つ捨てる
        void add(String s) {
            if(s == null) throw new IllegalArgumentException("s must not be null");
            items.offer(s);
            if(items.size() > capacity) items.pop();
        }

        // 今覚えている個数を返す
        int size() { return items.size(); }

        // 覚えている文字列を古い順に並べた「写し」を返す
        List<String> items() {
            return List.copyOf(items);
        }
    }

    // ===== ここから下は照合用 main（変更しない） =====
    static int ok = 0, ng = 0;
    static void check(String label, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) { ok++; System.out.println("OK  " + label); }
        else { ng++; System.out.println("NG  " + label + "  期待=" + expected + "  実際=" + actual); }
    }
    static void checkThrows(String label, Class<? extends Throwable> type, Runnable r) {
        try { r.run(); ng++; System.out.println("NG  " + label + "  例外が出なかった"); }
        catch (Throwable t) {
            if (type.isInstance(t)) { ok++; System.out.println("OK  " + label); }
            else { ng++; System.out.println("NG  " + label + "  期待=" + type.getSimpleName() + "  実際=" + t.getClass().getSimpleName()); }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== 区画A ===");
        check("A-1  sumRecursive(0)", 0L, sumRecursive(0));
        check("A-2  sumRecursive(10)", 55L, sumRecursive(10));
        check("A-3  sumRecursive(1000)", 500500L, sumRecursive(1000));
        checkThrows("A-4  sumRecursive(-1) は IAE", IllegalArgumentException.class, () -> sumRecursive(-1));
        check("A-5  overflowsStack(1000)", false, overflowsStack(1000));
        check("A-6  overflowsStack(10_000_000)", true, overflowsStack(10_000_000));

        RecentList r = new RecentList(3);
        r.add("a"); r.add("b");
        check("A-7  2個足したら size=2", 2, r.size());
        r.add("c"); r.add("d"); r.add("e");
        check("A-8  5個足しても size=3", 3, r.size());
        check("A-9  残るのは新しい3つ（古い順）", List.of("c", "d", "e"), r.items());
        List<String> copy = r.items();
        r.add("f");
        check("A-10 items() は写し（あとの add で変わらない）", List.of("c", "d", "e"), copy);
        checkThrows("A-11 add(null) は IAE", IllegalArgumentException.class, () -> r.add(null));
        checkThrows("A-12 new RecentList(0) は IAE", IllegalArgumentException.class, () -> new RecentList(0));

        System.out.println("OK=" + ok + " / NG=" + ng);
    }
}