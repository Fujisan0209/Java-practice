import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class MemoryLabTest {
    @Test
    void add_overCapacity_dropsOldest() {
        MemoryLab.RecentList list = new MemoryLab.RecentList(2);
        list.add("a"); list.add("b"); list.add("c");
        assertEquals(List.of("b", "c"), list.items());
    }

}
