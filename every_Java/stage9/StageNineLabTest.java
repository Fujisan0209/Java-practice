import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class StageNineLabTest {
    @Test
    void add_History_overLimit() {
        StageNineLab.History h = new StageNineLab.History(1);
        h.add("old");
        h.add("new");
        assertEquals(List.of("new"), h.snapshot());
    }
}
