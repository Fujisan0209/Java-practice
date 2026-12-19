import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class OrderLabTest {
    @Test
    void currentLabel_correct_expected() {
        OrderLab.Order o = new OrderLab.Order("T001");
        o.pay();
        o.ship();
        assertEquals("発送済み", o.currentLabel());
    }

    @Test
    void ship_before_pay_throwsISE() {
        OrderLab.Order o = new OrderLab.Order("1");
        assertThrows(IllegalStateException.class, () -> o.ship());
    }
}
