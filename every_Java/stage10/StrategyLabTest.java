import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class StrategyLabTest {
    @Test
    void play_TVsAlwaysD_returns49() {
        StrategyLab.Strategy moveA = new StrategyLab.TitForTat();
        StrategyLab.Strategy moveB = new StrategyLab.AlwaysDefect();

        int[] result = StrategyLab.play(moveA, moveB, 5);
        assertEquals(4, result[0]);
        assertEquals(9, result[1]);
        
    }
}
