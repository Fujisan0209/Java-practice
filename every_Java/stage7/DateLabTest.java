import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;

class DateLabTest {
    @Test
    void totalBetween_bothEnds_included() {
        List<DateLab.Expense> list = List.of(
            new DateLab.Expense(LocalDate.of(2026, 11, 27), "lunch", 800),
            new DateLab.Expense(LocalDate.of(2026, 11, 28), "book", 1500),
            new DateLab.Expense(LocalDate.of(2026, 12, 1), "cafe", 450)
        );

        assertEquals(2300, DateLab.totalBetween(list, DateLab.parseDate("2026/11/27"), DateLab.parseDate("2026/11/28")));
    }
}
