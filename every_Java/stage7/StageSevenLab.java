import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;

public class StageSevenLab {

    record Entry(LocalDate date, String category, int amount) {}

    static Pattern LINE= Pattern.compile("(\\d{4}-\\d{2}-\\d{2}) ([a-z]+) (\\d+)");
    static DateTimeFormatter MD = DateTimeFormatter.ofPattern("MM/dd");

    // 1行の文字列を Entry に変換する
    static Entry parseLine(String line) {
        if(line == null) throw new IllegalArgumentException("line must not be null");

        String result = line.strip();
        Matcher m = LINE.matcher(result);
        if(m.matches()) {
            LocalDate date = LocalDate.parse(m.group(1));
            String category = m.group(2);
            int amount = Integer.parseInt(m.group(3));
            return new Entry(date, category, amount);
        } else {
            throw new IllegalArgumentException("line is not matches LINE");
        }
    }

    // ファイルの全行を読み、Entry のリストにする
    static List<Entry> loadEntries(Path file) throws IOException {
        if(file == null) throw new IllegalArgumentException("file must not be null");

        List<String> list = Files.readAllLines(file, StandardCharsets.UTF_8);
        
        return list.stream()
            .filter(s -> !s.isBlank())
            .map(s -> parseLine(s))
            .toList();
    }

    // from〜to の期間の金額の合計を返す（期間は両端の日を含む）
    static int totalBetween(List<Entry> entries, LocalDate from, LocalDate to) {
        if(entries == null) throw new IllegalArgumentException("entries must not be null");
        if(from == null) throw new IllegalArgumentException("from must not be null");
        if(to == null) throw new IllegalArgumentException("to must not be null");
        if(from.isAfter(to)) throw new IllegalArgumentException("from after to");

        return entries.stream()
            .filter(e -> ChronoUnit.DAYS.between(from, e.date()) >= 0 && ChronoUnit.DAYS.between(e.date(), to) >= -0)
            .mapToInt(e -> e.amount())
            .sum();
    }

    // 期間の集計表を1つの文字列にして返す
    static String report(List<Entry> entries, LocalDate from, LocalDate to) {
        int total = totalBetween(entries, from, to);
        int days = (int)ChronoUnit.DAYS.between(from, to) + 1;

        Map<String, Integer> map = entries.stream()
            .filter(e -> ChronoUnit.DAYS.between(from, e.date()) >= 0 && ChronoUnit.DAYS.between(e.date(), to) >= -0)
            .collect(Collectors.toMap(e -> e.category(), e -> e.amount(), Integer::sum, LinkedHashMap::new));

        List<String> result = new LinkedList<>();
        result.add("period: " + from.format(MD) + "-" + to.format(MD) +" (" + days + " days)");
        for(String key : map.keySet()) {
            result.add(String.format("%-6s%6d", key, map.get(key)));
        }
        result.add(String.format("%-6s%6d", "total", total));
        return String.join("\n", result);
    }

    // ===== ここから下は出題側が用意した main（触らない） =====
    static int ok = 0, ng = 0;
    static void check(String label, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) { ok++; System.out.println("OK " + label); }
        else { ng++; System.out.println("NG " + label + "\n   期待: " + expected + "\n   実際: " + actual); }
    }
    static void checkThrows(String label, Class<? extends Throwable> kind, Runnable body) {
        try { body.run(); ng++; System.out.println("NG " + label + "（例外が出なかった）"); }
        catch (Throwable t) {
            if (kind.isInstance(t)) { ok++; System.out.println("OK " + label); }
            else { ng++; System.out.println("NG " + label + "（" + t.getClass().getSimpleName() + " が出た）"); }
        }
    }

    public static void main(String[] args) throws IOException {
        System.out.println("--- 区画A ---");
        check("A-1 parseLine 日付", LocalDate.of(2026, 11, 1), parseLine("2026-11-01 food 1200").date());
        check("A-2 parseLine 項目と金額", "food 1200", parseLine("2026-11-01 food 1200").category() + " " + parseLine("2026-11-01 food 1200").amount());
        check("A-3 parseLine 前後の空白は無視", 350, parseLine("  2026-11-03 daily 350  ").amount());
        checkThrows("A-4 parseLine 金額なし→IAE", IllegalArgumentException.class, () -> parseLine("2026-11-01 food"));
        checkThrows("A-5 parseLine 前にゴミ→IAE", IllegalArgumentException.class, () -> parseLine("x2026-11-01 food 1200"));
        checkThrows("A-6 parseLine null→IAE", IllegalArgumentException.class, () -> parseLine(null));

        String text = """
                2026-11-01 food 1200
                2026-11-03 daily 350

                2026-11-15 food 800
                2026-12-02 hobby 3000
                """;
        Path file = Files.createTempFile("stage7", ".txt");
        Files.writeString(file, text, StandardCharsets.UTF_8);
        List<Entry> list = loadEntries(file);
        check("A-7 loadEntries 空行を飛ばして4件", 4, list.size());
        check("A-8 loadEntries 4件目の項目", "hobby", list.get(3).category());
        checkThrows("A-9 loadEntries null→IAE", IllegalArgumentException.class, () -> { try { loadEntries(null); } catch (IOException e) { throw new RuntimeException(e); } });

        LocalDate nov1 = LocalDate.of(2026, 11, 1), nov30 = LocalDate.of(2026, 11, 30);
        check("A-10 totalBetween 11月", 2350, totalBetween(list, nov1, nov30));
        check("A-11 totalBetween 両端を含む", 1150, totalBetween(list, LocalDate.of(2026, 11, 3), LocalDate.of(2026, 11, 15)));
        check("A-12 totalBetween 該当なし→0", 0, totalBetween(list, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31)));
        checkThrows("A-13 totalBetween 逆順→IAE", IllegalArgumentException.class, () -> totalBetween(list, nov30, nov1));

        String expected = "period: 11/01-11/30 (30 days)\n"
                + "food    2000\n"
                + "daily    350\n"
                + "total   2350";
        check("A-14 report 11月", expected, report(list, nov1, nov30));
        check("A-15 report 1日だけ", "period: 12/02-12/02 (1 days)\nhobby   3000\ntotal   3000",
                report(list, LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 2)));
        check("A-16 report 該当なし", "period: 01/01-01/31 (31 days)\ntotal      0",
                report(list, LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31)));
        checkThrows("A-17 report 逆順→IAE", IllegalArgumentException.class, () -> report(list, nov30, nov1));
        Files.delete(file);
        System.out.println("=== OK=" + ok + " / NG=" + ng + " ===");

        System.out.println("--- 区画B（1行ずつコメントを外して実行→理由を1行） ---");
        // B-1: System.out.println(Pattern.compile("(\\d{4}-\\d{2}-\\d{2}) ([a-z]+) (\\d+)").matcher("x2026-11-01 food 1200").find());
        // findはその形があればtrue matchesは一致でtrue
        // B-2:  System.out.println(LocalDate.of(2026, 11, 1).format(DateTimeFormatter.ofPattern("mm/dd")));
        // mm は「月」ではなく「分」の記号。LocalDate は日付だけで時刻（分）を持たないので、表示できず UnsupportedTemporalTypeException になる。
    }    
}