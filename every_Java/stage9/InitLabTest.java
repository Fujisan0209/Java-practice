import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class InitLabTest {
    @Test
    void priceWithTax_returns2200() {
        assertEquals(2200, InitLab.Rates.priceWithTax("book", 2000));
    }
}
