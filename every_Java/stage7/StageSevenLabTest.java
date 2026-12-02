import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;

class StageSevenLabTest {
    @Test
    void totalBetween_sameDay_returnsThatDay() {
        List<StageSevenLab.Entry> entries = List.of(
            new StageSevenLab.Entry(LocalDate.of(2026, 12, 1), "food", 500),
            new StageSevenLab.Entry(LocalDate.of(2026, 12, 2), "food", 300)
        );

        assertEquals(500, StageSevenLab.totalBetween(entries, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1)));
    }
}
