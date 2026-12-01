import java.time.*;
import java.util.*;

public class DurationLab {
    
    // 始めた日から今日までの経過を「x年yか月z日」の文字列で返す
    static String elapsed(LocalDate start, LocalDate today) {
        if(start == null) throw new IllegalArgumentException("start must not be null");
        if(today == null) throw new IllegalArgumentException("today must not be null");
        if(today.isBefore(start)) throw new IllegalArgumentException("start > today");

        Period p = Period.between(start, today);
        return p.getYears() + "年" + p.getMonths() + "か月" + p.getDays() + "日";
    }

    // 開始から終了までが何分かを返す。日をまたいでもよい。
    static long shiftMinutes(LocalDateTime start, LocalDateTime end) {
        if(start == null) throw new IllegalArgumentException("start must not be null");
        if(end == null) throw new IllegalArgumentException("end must not be null");
        if(end.isBefore(start)) throw new IllegalArgumentException("end before start");

        Duration d = Duration.between(start, end);
        return d.toMinutes();
    }

    // 東京の日時が、zone の地域では何時かを返す
    static LocalDateTime localTime(LocalDateTime tokyo, String zone) {
        if(tokyo == null) throw new IllegalArgumentException("tokyo must not be null");
        if(zone == null) throw new IllegalArgumentException("zone must not be null");

        ZonedDateTime z = tokyo.atZone(ZoneId.of("Asia/Tokyo"));
        ZonedDateTime result = z.withZoneSameInstant(ZoneId.of(zone));
        return result.toLocalDateTime();
    }

    // ===== ここから下は main（出題側が用意） =====
    static int ok = 0, ng = 0;
    static void check(String label, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) { ok++; System.out.println("OK " + label); }
        else { ng++; System.out.println("NG " + label + " 期待=" + expected + " 実際=" + actual); }
    }
    static void checkThrows(String label, Class<? extends Throwable> type, Runnable r) {
        try { r.run(); ng++; System.out.println("NG " + label + " 例外が出なかった"); }
        catch (Throwable t) {
            if (type.isInstance(t)) { ok++; System.out.println("OK " + label + " (" + t.getClass().getSimpleName() + ")"); }
            else { ng++; System.out.println("NG " + label + " 期待=" + type.getSimpleName() + " 実際=" + t.getClass().getSimpleName()); }
        }
    }
    public static void main(String[] args) {
        System.out.println("=== 区画A ===");
        check("A-1", "1年3か月4日", elapsed(LocalDate.of(2025, 8, 26), LocalDate.of(2026, 11, 30)));
        check("A-2", "0年0か月0日", elapsed(LocalDate.of(2026, 11, 30), LocalDate.of(2026, 11, 30)));
        check("A-3", "0年1か月2日", elapsed(LocalDate.of(2026, 10, 28), LocalDate.of(2026, 11, 30)));
        checkThrows("A-4", IllegalArgumentException.class, () -> elapsed(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 30)));
        checkThrows("A-5", IllegalArgumentException.class, () -> elapsed(null, LocalDate.of(2026, 11, 30)));
        check("A-6", 300L, shiftMinutes(LocalDateTime.of(2026, 11, 30, 13, 0), LocalDateTime.of(2026, 11, 30, 18, 0)));
        check("A-7", 450L, shiftMinutes(LocalDateTime.of(2026, 11, 30, 22, 0), LocalDateTime.of(2026, 12, 1, 5, 30)));
        check("A-8", 0L, shiftMinutes(LocalDateTime.of(2026, 11, 30, 13, 0), LocalDateTime.of(2026, 11, 30, 13, 0)));
        checkThrows("A-9", IllegalArgumentException.class, () -> shiftMinutes(LocalDateTime.of(2026, 11, 30, 18, 0), LocalDateTime.of(2026, 11, 30, 13, 0)));
        checkThrows("A-10", IllegalArgumentException.class, () -> shiftMinutes(null, LocalDateTime.of(2026, 11, 30, 13, 0)));
        check("A-11", LocalDateTime.of(2026, 11, 29, 22, 0), localTime(LocalDateTime.of(2026, 11, 30, 12, 0), "America/New_York"));
        check("A-12", LocalDateTime.of(2026, 6, 30, 23, 0), localTime(LocalDateTime.of(2026, 7, 1, 12, 0), "America/New_York"));
        check("A-13", LocalDateTime.of(2026, 11, 30, 3, 0), localTime(LocalDateTime.of(2026, 11, 30, 12, 0), "Europe/London"));
        checkThrows("A-14", DateTimeException.class, () -> localTime(LocalDateTime.of(2026, 11, 30, 12, 0), "Mars/Base"));
        checkThrows("A-15", IllegalArgumentException.class, () -> localTime(null, "Asia/Tokyo"));
        System.out.println("OK=" + ok + " NG=" + ng);

        System.out.println("=== 区画B ===");
        Period p = Period.between(LocalDate.of(2026, 10, 28), LocalDate.of(2026, 11, 30));
        System.out.println("B-1 getDays() = " + p.getDays());
        // ちゃんとそれぞれの月で数えるから1月と2日になる
        System.out.println("B-2 " + LocalDate.of(2026, 1, 31).plusMonths(1));
        // 2/31 は存在しないので、2月の最後の日（2/28）に合わせられる
    }    
}
