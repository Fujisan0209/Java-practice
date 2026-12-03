import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class ExecutorLabTest {
    @Test
    void sumsInOrder_threeChunks_keepsOrder() throws Exception {
        List<ExecutorLab.Expense> week1 = List.of(new ExecutorLab.Expense("lunch", "food", 800), new ExecutorLab.Expense("train", "daily", 400));
        List<ExecutorLab.Expense> week2 = List.of(new ExecutorLab.Expense("book", "hobby", 1500));
        List<ExecutorLab.Expense> week3 = List.of(new ExecutorLab.Expense("cafe", "food", 500), new ExecutorLab.Expense("soap", "daily", 300), new ExecutorLab.Expense("snack", "food", 200));

        List<List<ExecutorLab.Expense>> month = List.of(week1, week2, week3);

        List<Integer> list = ExecutorLab.sumsInOrder(month, 2);
        assertEquals(List.of(1200, 1500, 1000), list);
    }
}