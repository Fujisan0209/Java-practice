import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;

class DurationLabTest {
    @Test
    void shiftMinutes_returns450() {
        assertEquals(450, DurationLab.shiftMinutes(LocalDateTime.of(2026, 12, 1, 22, 0), LocalDateTime.of(2026, 12, 2, 5, 30)));
    }
}
