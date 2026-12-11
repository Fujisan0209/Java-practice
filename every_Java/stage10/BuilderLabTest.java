import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class BuilderLabTest {
    @Test
    void toBuilder_changeCategory_keepsOriginal() {
        BuilderLab.Expense lunch = BuilderLab.Expense.builder("ランチ", 800)
                .category("food").tag("lunch").tag("weekday").note("同僚と")
                .build();

        BuilderLab.Expense cafe = lunch.toBuilder()
                .category("cafe").build();

        assertEquals("food", lunch.category());
    }
}
