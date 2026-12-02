import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ThreadLabTest {
    @Test
    void countWithThreads_returns40000() throws InterruptedException {
        assertEquals(40000, ThreadLab.countWithThreads(4, 10000));
    }

    @Test
    void countWithThreads_negativeThreads_ThrowsIAE() throws InterruptedException {
        assertThrows(IllegalArgumentException.class, () -> ThreadLab.countWithThreads(-1, 10000));
    }
}