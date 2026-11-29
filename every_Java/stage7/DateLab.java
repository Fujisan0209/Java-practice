import java.time.*;
import java.time.format.*;
import java.time.temporal.*;
import java.util.*;

public class DateLab {

    record Expense(LocalDate date, String name, int amount) {}

    // "yyyy/MM/dd"の文字列を日付に変える
    static LocalDate parseDate(String s) {
        if(s == null) throw new IllegalArgumentException("s must not be null");

        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        return LocalDate.parse(s, f);
    }

    // 日付を画面用の"M月d日"に変える
    static String label(LocalDate date) {
        if(date == null) throw new IllegalArgumentException("date must not be null");

        return date.format(DateTimeFormatter.ofPattern("M月d日"));
    }

    // fromからtoまで何日あるか
    static long daysBetween(LocalDate from, LocalDate to) {
        if(from == null) throw new IllegalArgumentException("from must not be null");
        if(to == null) throw new IllegalArgumentException("to must not be null");

        return ChronoUnit.DAYS.between(from, to);
    }

    // 複数行のメモを読んで Expense のリストにする
    static List<Expense> readExpenses(String text) {
        if(text == null) throw new IllegalArgumentException("text must not be null");

        List<Expense> result = new ArrayList<>();
        Scanner sc = new Scanner(text);
        while(sc.hasNextLine()) {
            String s = sc.nextLine().strip();
            if(s.isBlank()) { continue; }
            String[] parts = s.split(" ");
            if(parts.length != 3) throw new IllegalArgumentException("length is not 3");
            LocalDate date = parseDate(parts[0]);
            String name = parts[1];
            int amount = Integer.parseInt(parts[2]);
            result.add(new Expense(date, name, amount));
        }
        return result;
    }

    // from〜to の期間（両端を含む）に使った金額の合計
    static int totalBetween(List<Expense> list, LocalDate from, LocalDate to) {
        if(list == null) throw new IllegalArgumentException("list must not be null");
        if(from == null) throw new IllegalArgumentException("from must not be null");
        if(to == null) throw new IllegalArgumentException("to must not be null");
        if(daysBetween(from, to) < 0) throw new IllegalArgumentException("to is prior to from");

        int total = 0;
        for(Expense e : list) {
            if(daysBetween(from, e.date()) >= 0 && daysBetween(e.date(), to) >= 0) {
                total += e.amount();
            }
        }
        return total;
    }

    // ===== ここから下は出題側が用意した main（変更しない） =====
    static int ok = 0, ng = 0;

    static void check(String label, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) { ok++; System.out.println("OK " + label); }
        else { ng++; System.out.println("NG " + label + " 期待=" + expected + " 実際=" + actual); }
    }

    static void checkThrows(String label, Class<? extends Throwable> kind, Runnable body) {
        try {
            body.run();
            ng++; System.out.println("NG " + label + " 例外が出なかった（期待=" + kind.getSimpleName() + "）");
        } catch (Throwable t) {
            if (kind.isInstance(t)) { ok++; System.out.println("OK " + label + " (" + t.getClass().getSimpleName() + ")"); }
            else { ng++; System.out.println("NG " + label + " 期待=" + kind.getSimpleName() + " 実際=" + t.getClass().getSimpleName()); }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== 区画A：自動照合 ===");
        check("A-1 parseDate", LocalDate.of(2026, 11, 28), parseDate("2026/11/28"));
        check("A-2 parseDate 1桁の月日", LocalDate.of(2027, 1, 5), parseDate("2027/01/05"));
        checkThrows("A-3 parseDate 形が違う", DateTimeParseException.class, () -> parseDate("2026-11-28"));
        checkThrows("A-4 parseDate null", IllegalArgumentException.class, () -> parseDate(null));
        check("A-5 label", "11月28日", label(LocalDate.of(2026, 11, 28)));
        check("A-6 label 0を付けない", "1月5日", label(LocalDate.of(2027, 1, 5)));
        check("A-7 daysBetween 月またぎ", 4L, daysBetween(LocalDate.of(2026, 11, 28), LocalDate.of(2026, 12, 2)));
        check("A-8 daysBetween 逆向きは負", -4L, daysBetween(LocalDate.of(2026, 12, 2), LocalDate.of(2026, 11, 28)));
        check("A-9 daysBetween うるう年", 29L, daysBetween(LocalDate.of(2028, 2, 1), LocalDate.of(2028, 3, 1)));

        String text = """
                2026/11/27 lunch 800

                  2026/11/28 book 1500
                2026/12/01 cafe 450
                """;
        List<Expense> list = readExpenses(text);
        check("A-10 readExpenses 件数（空行は飛ばす）", 3, list.size());
        check("A-11 readExpenses 前後の空白を除く", new Expense(LocalDate.of(2026, 11, 28), "book", 1500), list.get(1));
        checkThrows("A-12 readExpenses 列が足りない", IllegalArgumentException.class, () -> readExpenses("2026/11/28 lunch"));
        checkThrows("A-13 readExpenses null", IllegalArgumentException.class, () -> readExpenses(null));
        check("A-14 readExpenses 空文字は空リスト", 0, readExpenses("").size());

        check("A-15 totalBetween 両端を含む", 2300, totalBetween(list, LocalDate.of(2026, 11, 27), LocalDate.of(2026, 11, 28)));
        check("A-16 totalBetween 11月分", 2300, totalBetween(list, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)));
        check("A-17 totalBetween 1日だけ", 450, totalBetween(list, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1)));
        checkThrows("A-18 totalBetween from と to が逆", IllegalArgumentException.class,
                () -> totalBetween(list, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 1)));
        System.out.println("OK=" + ok + " NG=" + ng);

        System.out.println();
        System.out.println("=== 区画B：実行して、理由を1行で ===");
        // B-1
        LocalDate d = LocalDate.of(2026, 11, 28);
        d.plusDays(3);
        System.out.println("B-1: " + d);
        // dに保存されるわけではないから、新しい変数で受け取らないと捨てている

        // B-2
        Scanner sc = new Scanner("3\nlunch\n");
        int n = sc.nextInt();
        String word = sc.nextLine();
        System.out.println("B-2: n=" + n + " word=[" + word + "]");
        // nextInt は 3 だけ読んで改行を残すので、nextLine はその残りの改行までを読み、空文字 "" を返す
    }
}
