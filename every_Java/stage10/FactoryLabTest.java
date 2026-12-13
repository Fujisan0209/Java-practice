import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class FactoryLabTest {
    @Test
    void createAll_lowerCaseWithSpaces_keepsOrder() {
        assertEquals(List.of("D", "C", "T"), FactoryLab.codesOf(FactoryLab.StrategyFactory.createAll(" d , c,T")));
    }
}