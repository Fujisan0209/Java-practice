import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class ObserverLabTest {
    @Test
    void unsubscribeedListener_receivesNothing() {
        ObserverLab.ExpenseBook book = new ObserverLab.ExpenseBook();
        List<String> log = new ArrayList<>();
        ObserverLab.ExpenseListener logger = e -> log.add(e.name());
        book.subscribe(logger);
        book.unsubscribe(logger);
        book.add(new ObserverLab.Expense("tomita", 500));
        assertEquals(List.of(), log);
    }
}
