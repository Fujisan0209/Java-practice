import java.util.*;

public class ObserverLab {
    
    record Expense(String name, int amount) {}

    // 支出が1件追加されたときに呼ばれる窓口。中身は書かない。書くのは実装側。
    @FunctionalInterface 
    interface ExpenseListener {
        // 支出が1件追加されたときに呼ばれる
        void onAdded(Expense e);
    }

    // 入れ子クラス(知らせる側フィールド)
    static class ExpenseBook {
        private final List<Expense> expenses = new ArrayList<>();
        private final List<ExpenseListener> listeners = new ArrayList<>();

        // 聞き手を登録する
        void subscribe(ExpenseListener listener) {
            if(listener == null) throw new IllegalArgumentException("listener must not be null");
            listeners.add(listener);
        }

        // 聞き手を外す。外せたら true、もともと居なければ false
        boolean unsubscribe(ExpenseListener listener) {
            return listeners.remove(listener);
        }

        // 支出を記録して、登録順に全員へ知らせる
        void add(Expense e) {
            if(e == null) throw new IllegalArgumentException("e must not be null");

            expenses.add(e);
            for(ExpenseListener l : listeners) {
                l.onAdded(e);
            }
        }

        // 記録した支出の合計金額を返す
        int total() {
            int total = 0;
            for(Expense e : expenses) {
                total += e.amount();
            }
            return total;
        }

        // 今登録されている聞き手の人数を返す
        int listenerCount() {
            return listeners.size();
        }
    }

    // 入れ子クラス。聞く側
    static class BudgetAlert implements ExpenseListener {
        private final int limit;
        private int spent = 0;
        private final List<String> messages = new ArrayList<>();

        // コンストラクタ
        BudgetAlert(int limit) {
            if(limit <= 0) throw new IllegalArgumentException("limit must be positive: " + limit);

            this.limit = limit;
        }

        // 知らせを受けたら金額を足し、予算を超えていたら警告を残す
        @Override
        public void onAdded(Expense e) {
            spent += e.amount();
            if(spent > limit) {
                messages.add("over budget: " + spent + " > " + limit);
            }
        }

        // これまでの警告文を外から書き換えられない写しで返す
        List<String> messages() {
            return List.copyOf(messages);
        }
    }

    // ===== ここから下はこちらで用意した main（変更しない） =====
    static int ok = 0, all = 0;

    static void check(String label, Object expected, Object actual) {
        all++;
        if (Objects.equals(expected, actual)) { ok++; System.out.println("OK " + label); }
        else System.out.println("NG " + label + "  期待=" + expected + "  実際=" + actual);
    }

    static void checkThrows(String label, Class<? extends Throwable> type, Runnable r) {
        all++;
        try {
            r.run();
            System.out.println("NG " + label + "  例外が出なかった");
        } catch (Throwable t) {
            if (type.isInstance(t)) { ok++; System.out.println("OK " + label); }
            else System.out.println("NG " + label + "  期待=" + type.getSimpleName() + "  実際=" + t);
        }
    }

    public static void main(String[] args) {
        ExpenseBook book = new ExpenseBook();
        List<String> log = new ArrayList<>();
        ExpenseListener logger = e -> log.add(e.name());
        BudgetAlert alert = new BudgetAlert(1000);
        book.subscribe(logger);
        book.subscribe(alert);
        check("A-1 listenerCount", 2, book.listenerCount());

        book.add(new Expense("lunch", 600));
        check("A-2 log", List.of("lunch"), log);
        check("A-3 まだ予算内", List.of(), alert.messages());

        book.add(new Expense("book", 500));
        check("A-4 予算超え", List.of("over budget: 1100 > 1000"), alert.messages());
        check("A-5 total", 1100, book.total());

        check("A-6 unsubscribe 1回目", true, book.unsubscribe(logger));
        check("A-7 unsubscribe 2回目", false, book.unsubscribe(logger));
        check("A-8 listenerCount", 1, book.listenerCount());

        book.add(new Expense("coffee", 200));
        check("A-9 外した logger には届かない", List.of("lunch", "book"), log);
        check("A-10 alert には届く",
                List.of("over budget: 1100 > 1000", "over budget: 1300 > 1000"), alert.messages());
        check("A-11 total", 1300, book.total());

        checkThrows("A-12 subscribe(null)", IllegalArgumentException.class, () -> book.subscribe(null));
        checkThrows("A-13 add(null)", IllegalArgumentException.class, () -> book.add(null));
        check("A-14 add(null) のあとも total は同じ", 1300, book.total());
        checkThrows("A-15 BudgetAlert(0)", IllegalArgumentException.class, () -> new BudgetAlert(0));
        checkThrows("A-16 messages は書き換え不可", UnsupportedOperationException.class,
                () -> alert.messages().add("x"));

        ExpenseBook book2 = new ExpenseBook();
        List<String> order = new ArrayList<>();
        book2.subscribe(e -> order.add("first"));
        book2.subscribe(e -> order.add("second"));
        book2.add(new Expense("tea", 150));
        check("A-17 登録順に届く", List.of("first", "second"), order);

        System.out.println("A = " + ok + " / " + all);

        // ===== 区画B（1つずつコメントを外して実行 → 理由を1行） =====
        // B-1
        // ExpenseBook b1 = new ExpenseBook();
        // b1.subscribe(e -> {});
        // System.out.println("B-1: " + b1.unsubscribe(e -> {}));
        // 見た目は同じでも、ラムダは書いた場所ごとに別の実体。remove は同じ実体を探すので見つからず false

        // B-2
        // ExpenseBook b2 = new ExpenseBook();
        // ExpenseListener quiet = e -> {};
        // b2.subscribe(e -> b2.unsubscribe(quiet));
        // b2.subscribe(quiet);
        // b2.subscribe(e -> {});
        // b2.add(new Expense("tea", 150));
        // System.out.println("B-2: " + b2.listenerCount());
        // for で名簿を回している最中に、係1が名簿から quiet を外したので、for が書き換えに気づいて ConcurrentModificationException で止めた
    }
}
