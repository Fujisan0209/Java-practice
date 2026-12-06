import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class StageEightLabTest {
    @Test
    void tallyWithThreads_threeThreads_sumsFood() throws InterruptedException{
        List<StageEightLab.Expense> list = List.of(
                new StageEightLab.Expense("lunch", "food", 800),
                new StageEightLab.Expense("novel", "book", 1200),
                new StageEightLab.Expense("coffee", "cafe", 450),
                new StageEightLab.Expense("dinner", "food", 1500),
                new StageEightLab.Expense("manga", "book", 600));

        StageEightLab.Tally t = StageEightLab.tallyWithThreads(list, 3);
        assertEquals(2300, t.totalOf("food"));
    }    
}
