import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.*;

class VirtualLabTest {
    @Test
    void runAllVirtual_slowFirst_keepsGivenOrder() throws Exception {
        assertEquals(List.of("late done", "early done"), VirtualLab.runAllVirtual(List.of(new VirtualLab.Job("late", 200), new VirtualLab.Job("early", 10))));
    }
}
