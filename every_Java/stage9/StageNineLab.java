import java.util.*;

public class StageNineLab {

    // 入れ子クラス
    static class History {
        private final int limit;
        private final Deque<String> items = new ArrayDeque<>();

        // 上限を受け取って空の履歴を作る
        History(int limit) {
            if(limit <= 0) throw new IllegalArgumentException("limit must be positive");

            this.limit = limit;
        }

        // 言葉を1つ履歴に足す
        void add(String s) {
            if(s == null) throw new IllegalArgumentException("s must not be mull");

            items.addLast(s);
            if(limit < items.size()) items.removeFirst();
        }

        // 今の履歴を古い順で渡す
        List<String> snapshot() { return List.copyOf(items); }

        // 今いくつ入っているかを返す
        int size() { return items.size(); }
    }

    // 入れ子クラス
    static class Defaults {
        static final int LIMIT;
        private static final List<String> LOG = new ArrayList<>();

        // LIMITに3,LOGにDefaults readyを追加
        static {
            LIMIT = 3;
            LOG.add("Defaults ready");
        }

        // デフォルトの上限で History を作って返す
        static History newHistory() { return new History(LIMIT); }

        // LOG の写しを返す
        static List<String> log() { return List.copyOf(LOG); }
    }

    // 1 から n までの合計を再帰で求める
    static long depthSum(int n) {
        if(n < 0) throw new IllegalArgumentException("n must not be negative");
        if(n == 0) return 0;

        return n + depthSum(n - 1);
    }

    // depthSum(n) がスタックに積みきれるかを true/false で返す
    static boolean fitsInStack(int n) {
        try {
            depthSum(n);
            return true;
        } catch (StackOverflowError e) {
            return false;
        }
    }

    static int ok = 0, ng = 0;
    static void check(String label, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) { ok++; System.out.println("OK " + label); }
        else { ng++; System.out.println("NG " + label + " 期待=" + expected + " 実際=" + actual); }
    }
    static void checkThrows(String label, Class<? extends Throwable> type, Runnable body) {
        try { body.run(); ng++; System.out.println("NG " + label + " 例外が出なかった"); }
        catch (Throwable t) {
            if (type.isInstance(t)) { ok++; System.out.println("OK " + label); }
            else { ng++; System.out.println("NG " + label + " 期待=" + type.getSimpleName() + " 実際=" + t.getClass().getSimpleName()); }
        }
    }
    public static void main(String[] args) {
        History h = new History(3);
        for (String s : List.of("a", "b", "c", "d")) h.add(s);
        check("A-1 古いものから捨てる", List.of("b", "c", "d"), h.snapshot());
        check("A-2 size は上限まで", 3, h.size());
        checkThrows("A-3 snapshot は書き換え不可", UnsupportedOperationException.class, () -> h.snapshot().add("x"));
        check("A-4 snapshot を触っても本体は無事", List.of("b", "c", "d"), h.snapshot());
        checkThrows("A-5 上限0は IAE", IllegalArgumentException.class, () -> new History(0));
        checkThrows("A-6 null は IAE", IllegalArgumentException.class, () -> h.add(null));
        check("A-7 null で失敗しても中身はそのまま", List.of("b", "c", "d"), h.snapshot());
        History h2 = new History(2);
        h2.add("x"); h2.add("y");
        check("A-8 上限ちょうどなら捨てない", List.of("x", "y"), h2.snapshot());
        History d1 = Defaults.newHistory();
        History d2 = Defaults.newHistory();
        check("A-9 LIMIT は 3", 3, Defaults.LIMIT);
        check("A-10 2つ作っても log は1つだけ", List.of("Defaults ready"), Defaults.log());
        for (String s : List.of("p", "q", "r", "s")) d1.add(s);
        check("A-11 d1 は上限3で動く", List.of("q", "r", "s"), d1.snapshot());
        check("A-12 d2 は別の履歴", 0, d2.size());
        check("A-13 depthSum(4)", 10L, depthSum(4));
        check("A-14 depthSum(0)", 0L, depthSum(0));
        check("A-15 depthSum(1000)", 500500L, depthSum(1000));
        checkThrows("A-16 負は IAE", IllegalArgumentException.class, () -> depthSum(-1));
        check("A-17 1000段は積める", true, fitsInStack(1000));
        check("A-18 1000万段はあふれる", false, fitsInStack(10_000_000));
        System.out.println("OK=" + ok + " NG=" + ng);
    }
}
