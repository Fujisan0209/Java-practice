import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PriceLabTest {
    @Test
    void checkout_correct770() {
        assertEquals(770, PriceLab.checkout(1000, new PriceLab.YenOff(300)));
    }
}