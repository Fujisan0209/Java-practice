import java.util.*;

public class BuilderLab {
    static final class Expense {
        private final String name;
        private final int amount;
        private final String category;
        private final List<String> tags;
        private final String note;

        // Builder からだけ呼ばれる
        private Expense(Builder b) {
            name = b.name;
            amount = b.amount;
            category = b.category;
            tags = List.copyOf(b.tags);
            note = b.note;
        }

        // 組み立て係を作る入口
        static Builder builder(String name, int amount) {
            return new Builder(name, amount);
        }

        // 中身を見せる
        String name() { return name; }
        int amount() { return amount; }
        String category() { return category; }
        List<String> tags() { return tags; }
        String note() { return note; }

        // 今の中身を写した組み立て係を返す
        Builder toBuilder() {
            Builder b = new Builder(name, amount);
            b.category(category).note(note);
            for(String tag : tags) {
                b.tag(tag);
            }
    
            return b;
        }

        // 表示用
        @Override 
        public String toString() {
            return name() + "/" + category() + "/" + amount() + "/" + tags() + "/" + note();
        }

        // Builder: 値を少しずつ受け取る組み立て係（可変）
        static class Builder {
            private final String name;
            private final int amount;
            private String category = "other"; // 可変
            private final List<String> tags = new ArrayList<>();
            private String note = ""; // 可変

            // name, amountを覚える
            private Builder(String name, int amount) {
                if(name == null) throw new IllegalArgumentException("name must not be null");
                if(name.isBlank()) throw new IllegalArgumentException("name must not be blank");
                if(amount < 0) throw new IllegalArgumentException("amount must not be negative: " + amount);

                this.name = name;
                this.amount = amount;
            }

            // カテゴリーを決める
            Builder category(String category) {
                if(category == null) throw new IllegalArgumentException("category must not be null");

                this.category = category;
                return this;
            }

            // タグを１つ足す
            Builder tag(String tag) {
                if(tag == null) throw new IllegalArgumentException("tag must not be null");
                if(tag.isBlank()) throw new IllegalArgumentException("tag must not be blank");
                tags.add(tag);
                return this;
            }

            // メモを決める
            Builder note(String note) {
                if(note == null) throw new IllegalArgumentException("note must not be null");

                this.note = note;
                return this;
            }

            // 検査してから、完成品を作る
            Expense build() {
                if(name == null) throw new IllegalArgumentException("name must not be null");
                if(amount < 0) throw new IllegalArgumentException("amount must not be negative: " + amount);

                return new Expense(this);
            }
        }
    }

    // ===== ここから下は出題側が用意した main（変更しない） =====
    static int ok = 0, total = 0;

    static void check(String label, Object expected, Object actual) {
        total++;
        if (Objects.equals(expected, actual)) { ok++; System.out.println("OK " + label); }
        else System.out.println("NG " + label + "  期待=" + expected + "  実際=" + actual);
    }

    static void checkThrows(String label, Class<? extends Throwable> type, Runnable r) {
        total++;
        try {
            r.run();
            System.out.println("NG " + label + "  例外が出なかった");
        } catch (Throwable t) {
            if (type.isInstance(t)) { ok++; System.out.println("OK " + label + "  (" + t.getClass().getSimpleName() + ": " + t.getMessage() + ")"); }
            else System.out.println("NG " + label + "  期待=" + type.getSimpleName() + "  実際=" + t);
        }
    }

    public static void main(String[] args) {
        Expense lunch = Expense.builder("ランチ", 800)
                .category("food").tag("lunch").tag("weekday").note("同僚と")
                .build();

        check("A-1 最小", "ランチ/other/800/[]/", Expense.builder("ランチ", 800).build().toString());
        check("A-2 全部つなぐ", "ランチ/food/800/[lunch, weekday]/同僚と", lunch.toString());
        check("A-3 category()", "food", lunch.category());
        check("A-4 tags の数", 2, lunch.tags().size());
        checkThrows("A-5 tags は外から書き換え不可", UnsupportedOperationException.class,
                () -> lunch.tags().add("x"));

        Expense.Builder b = Expense.builder("コーヒー", 300);
        Expense first = b.build();
        b.tag("cafe");
        Expense second = b.build();
        check("A-6 先に作った方は変わらない", "[]", first.tags().toString());
        check("A-7 後で作った方", "[cafe]", second.tags().toString());

        Expense moved = lunch.toBuilder().category("cafe").build();
        check("A-8 toBuilder で category だけ変更", "ランチ/cafe/800/[lunch, weekday]/同僚と", moved.toString());
        check("A-9 元は変わらない", "ランチ/food/800/[lunch, weekday]/同僚と", lunch.toString());
        Expense tagged = lunch.toBuilder().tag("extra").build();
        check("A-10 toBuilder で tag 追加", 3, tagged.tags().size());
        check("A-11 元の tags は2のまま", 2, lunch.tags().size());

        check("A-12 0円は OK", "水/other/0/[]/", Expense.builder("水", 0).build().toString());
        checkThrows("A-13 負の金額", IllegalArgumentException.class, () -> Expense.builder("ランチ", -5).build());
        checkThrows("A-14 空白だけの name", IllegalArgumentException.class, () -> Expense.builder("  ", 100).build());
        checkThrows("A-15 null の name", IllegalArgumentException.class, () -> Expense.builder(null, 100).build());
        checkThrows("A-16 category(null)", IllegalArgumentException.class, () -> Expense.builder("a", 1).category(null));
        checkThrows("A-17 tag(\"\")", IllegalArgumentException.class, () -> Expense.builder("a", 1).tag(""));
        checkThrows("A-18 note(null)", IllegalArgumentException.class, () -> Expense.builder("a", 1).note(null));

        String msg;
        try { Expense.builder("ランチ", -5).build(); msg = "例外なし"; }
        catch (IllegalArgumentException e) { msg = e.getMessage(); }
        check("A-19 メッセージに値が入っている", true, msg.contains("-5"));

        System.out.println("OK=" + ok + "/" + total);
    }
}