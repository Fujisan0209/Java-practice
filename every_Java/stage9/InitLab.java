import java.util.*; 

public class InitLab {
    private static final List<String> LOG = new ArrayList<>();

    // ログに1件書いて、同じ文字列を返す
    static String record(String s) {
        if(s == null) throw new IllegalArgumentException("s must not be null");

        LOG.add(s);
        return s;
    }

    // ログの写しを返す
    static List<String> snapshot() { return List.copyOf(LOG); }

    // ログを空にする
    static void clearLog() { LOG.clear(); }

    // 入れ子クラス
    static class Base {

        // クラスが初めて使われたときに1回だけ、準備したことをログに残す
        static {
            String s = record("Base static");
        }

        private final String tag = record("Base field");
        protected final String name;

        Base(String name) {
            Objects.requireNonNull(name, "name is null");

            this.name = name;
            record("Base ctor " + name);
        }
    }

    // 入れ子クラス、Baseを継承
    static class Child extends Base {

        // クラスが初めて使われたときに1回だけ、準備したことをログに残す
        static {
            record("Child static");
        }

        private final String tag2 = record("Child field");

        Child(String name) {
            super(name);
            record("Child ctor " + name);
        }
    }

    // 入れ子クラス、税率表を作る
    static class Rates {
        private static final Map<String, Integer> TAX = new HashMap<>();

        // クラスが初めて使われたときに1回だけ、準備したことをログに残す
        static {
            TAX.put("food", 8);
            TAX.put("book", 10);
            TAX.put("cafe", 10);
            record("Rates static");
        }

        // 項目の税率を返す
        static int taxOf(String category) {
            if(category == null) throw new IllegalArgumentException("category must not be null");
            if(!TAX.containsKey(category)) throw new IllegalArgumentException("category is not contain TAX");

            return TAX.get(category);
        }

        // 税込み価格を返す
        static int priceWithTax(String category, int price) {
            if(price < 0) throw new IllegalArgumentException("price must not be negative");
            
            int tax = taxOf(category);
            return price * (100 + tax) / 100;
        }
    }

    // ===== ここから下はこちらで用意した main（そのまま貼る） =====
    static int ok = 0, ng = 0;

    static void check(String label, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) { ok++; System.out.println(label + " OK"); }
        else { ng++; System.out.println(label + " NG  期待=" + expected + "  実際=" + actual); }
    }

    static void checkThrows(String label, Class<? extends Throwable> type, Runnable r) {
        try {
            r.run();
            ng++; System.out.println(label + " NG  例外が出なかった");
        } catch (Throwable e) {
            if (type.isInstance(e)) { ok++; System.out.println(label + " OK"); }
            else { ng++; System.out.println(label + " NG  " + e.getClass().getSimpleName()); }
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("wait")) {
            System.out.println("pid = " + ProcessHandle.current().pid());
            System.out.println("60秒待ちます。別のターミナルで jcmd を打ってください");
            Thread.sleep(60_000);
            return;
        }

        check("A-1", List.of(), snapshot());

        new Child("a");
        check("A-2", List.of("Base static", "Child static",
                "Base field", "Base ctor a",
                "Child field", "Child ctor a"), snapshot());

        clearLog();
        new Child("b");
        check("A-3", List.of("Base field", "Base ctor b",
                "Child field", "Child ctor b"), snapshot());

        clearLog();
        new Base("c");
        check("A-4", List.of("Base field", "Base ctor c"), snapshot());

        clearLog();
        check("A-5", List.of(), snapshot());

        check("A-6", 8, Rates.taxOf("food"));
        check("A-7", List.of("Rates static"), snapshot());

        check("A-8", 10, Rates.taxOf("book"));
        check("A-9", List.of("Rates static"), snapshot());

        check("A-10", 1080, Rates.priceWithTax("food", 1000));
        check("A-11", 330, Rates.priceWithTax("cafe", 300));
        check("A-12", 0, Rates.priceWithTax("book", 0));

        checkThrows("A-13", IllegalArgumentException.class, () -> Rates.taxOf("car"));
        checkThrows("A-14", IllegalArgumentException.class, () -> Rates.taxOf(null));
        checkThrows("A-15", IllegalArgumentException.class, () -> Rates.priceWithTax("food", -1));
        checkThrows("A-16", NullPointerException.class, () -> new Base(null));

        checkThrows("A-17", UnsupportedOperationException.class, () -> snapshot().add("x"));

        System.out.println("OK=" + ok + " NG=" + ng);
    }
}
