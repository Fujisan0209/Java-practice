import java.util.*;

public class ReportLab {
    
    // 支出の項目と金額
    record Expense(String category, int amount) {}

    // 手順を決める親
    static abstract class Report {

        // レポート全体を作る「手順」のメソッド
        final String render(List<Expense> items) {
            Objects.requireNonNull(items, "items must not be null");

            StringBuilder sb = new StringBuilder(header() + "\n");
            int total = 0;
            for(Expense e : items) {
                sb.append(line(e) + "\n");
                total += e.amount();
            }
            sb.append(footer(total));
            return sb.toString();
        }

        // 見出しの1行を返す
        abstract String header();

        // 1件分の行を返す
        abstract String line(Expense e);

        // 合計の行を返す
        String footer(int total) {
            return "合計 " + total + "円";
        }
    }

    static class PlainReport extends Report {

        // "支出一覧" を返す
        @Override 
        public String header() {
            return "支出一覧";
        }

        // （項目・半角スペース・金額・円）の形を返す
        @Override 
        public String line(Expense e) {
            return e.category() + " " + e.amount() + "円";
        }

        // footerは書かない
    }

    static class CsvReport extends Report {

        // "category,amount"を返す
        @Override 
        public String header() {
            return "category,amount";
        }

        // "e.category,e.amount"の形で返す
        @Override 
        public String line(Expense e) {
            return e.category() + "," + e.amount();
        }

        // "total,〇〇"の形で返す
        @Override 
        public String footer(int total) {
            return "total," + total;
        }
    }

    // 1行の見た目の共通の窓口
    interface LineStyle {

        // 1件を1行の文字列にする
        String apply(Expense e);
    }

    // 飾りなしの中身
    static class BasicStyle implements LineStyle {

        // "e.category e.amount円"の形を返す
        @Override 
        public String apply(Expense e) {
            return e.category() + " " + e.amount() + "円";
        }
    }

    // 包み紙➀
    static class MarkOver implements LineStyle {
        private final LineStyle inner;
        private final int limit;

        // コンストラクタ
        public MarkOver(LineStyle inner, int limit) {
            Objects.requireNonNull(inner, "inner must not be null");
            if(limit < 0) throw new IllegalArgumentException("limit must be >= 0: " + limit);

            this.inner = inner;
            this.limit = limit;
        }

        // 中身の apply(e) の結果を受け取り、金額が limit より大きいときだけ先頭に "★" を付けて返す
        // ちょうど limit は付けない
        @Override 
        public String apply(Expense e) {
            String s = inner.apply(e);
            if(e.amount() > limit) {
                return "★" + s;
            } else {
                return s;
            }
        }
    }

    // 包み紙➁
    static class Bracket implements LineStyle {
        private final LineStyle inner;

        // コンストラクタ
        Bracket(LineStyle inner) {
            Objects.requireNonNull(inner, "inner must not be null");

            this.inner = inner;
        }

        // 中身の結果を "[" + … + "]" で囲んで返す
        @Override 
        public String apply(Expense e) {
            String s = inner.apply(e);
            return "[" + s + "]";
        }
    }

    // 2つのパターンをつなぐ
    static class StyledReport extends Report {
        private final LineStyle style;

        // コンストラクタ
        StyledReport(LineStyle style) {
            Objects.requireNonNull(style, "style must not be null");

            this.style = style;
        } 

        // "支出一覧（装飾つき）"を返す
        @Override 
        public String header() {
            return "支出一覧（装飾つき）";
        }

        // style.apply(e) に任せる
        @Override 
        public String line(Expense e) {
            return style.apply(e);
        }

        // footerは書かない
    }

    // ===== ここから下はこちらで用意した main（そのまま貼る） =====
    static int ok = 0, ng = 0;
    static void check(String label, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) { ok++; System.out.println("OK  " + label); }
        else { ng++; System.out.println("NG  " + label + "\n    期待: " + expected + "\n    実際: " + actual); }
    }
    static void checkThrows(String label, Class<? extends Throwable> type, String message, Runnable body) {
        try { body.run(); ng++; System.out.println("NG  " + label + "（例外が出なかった）"); }
        catch (Throwable t) {
            if (type.isInstance(t) && Objects.equals(message, t.getMessage())) { ok++; System.out.println("OK  " + label); }
            else { ng++; System.out.println("NG  " + label + "\n    期待: " + type.getSimpleName() + " / " + message + "\n    実際: " + t.getClass().getSimpleName() + " / " + t.getMessage()); }
        }
    }

    public static void main(String[] args) {
        List<Expense> items = List.of(
                new Expense("食費", 800),
                new Expense("本", 1500),
                new Expense("交通", 300));

        System.out.println("== A: Template Method ==");
        Report plain = new PlainReport();
        Report csv = new CsvReport();
        check("A-1 plain header", "支出一覧", plain.header());
        check("A-2 plain line", "食費 800円", plain.line(items.get(0)));
        check("A-3 plain footer（親の標準）", "合計 2600円", plain.footer(2600));
        check("A-4 plain render", "支出一覧\n食費 800円\n本 1500円\n交通 300円\n合計 2600円", plain.render(items));
        check("A-5 csv line", "本,1500", csv.line(items.get(1)));
        check("A-6 csv footer（上書き）", "total,2600", csv.footer(2600));
        check("A-7 csv render", "category,amount\n食費,800\n本,1500\n交通,300\ntotal,2600", csv.render(items));
        check("A-8 空リスト", "支出一覧\n合計 0円", plain.render(List.of()));

        System.out.println("== A: Decorator ==");
        Expense big = items.get(1);
        Expense small = items.get(0);
        LineStyle basic = new BasicStyle();
        LineStyle mark = new MarkOver(basic, 1000);
        LineStyle both = new Bracket(new MarkOver(new BasicStyle(), 1000));
        check("A-9  basic", "本 1500円", basic.apply(big));
        check("A-10 mark 超えた", "★本 1500円", mark.apply(big));
        check("A-11 mark 超えない", "食費 800円", mark.apply(small));
        check("A-12 mark ちょうど1000は付かない", "x 1000円", mark.apply(new Expense("x", 1000)));
        check("A-13 bracket+mark", "[★本 1500円]", both.apply(big));
        check("A-14 bracket+mark 小", "[食費 800円]", both.apply(small));
        check("A-15 styled render",
                "支出一覧（装飾つき）\n[食費 800円]\n[★本 1500円]\n[交通 300円]\n合計 2600円",
                new StyledReport(both).render(items));
        checkThrows("A-16 limit が負", IllegalArgumentException.class,
                "limit must be >= 0: -1", () -> new MarkOver(basic, -1));
        checkThrows("A-17 inner が null", NullPointerException.class,
                "inner must not be null", () -> new Bracket(null));

        System.out.println();
        System.out.println("A: OK=" + ok + " NG=" + ng);

        // ===== 区画B（1行ずつコメントを外して実行 → 理由を1行） =====
        // B-1
        // System.out.println(new MarkOver(new Bracket(new BasicStyle()), 1000).apply(big));
        // MarkOverとBracketが逆になっているから、[]で包んでから★という順番になる
        // B-2 は下の FakeReport のコメントを外して javac する
    }

    // B-2
    // static class FakeReport extends PlainReport {
    //     @Override
    //     String render(List<Expense> items) { return "ぜんぶ0円"; }
    // }
    // このメソッドはfinalがついているのでoverrideできないのでエラーになる
}