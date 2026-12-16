import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class ReportLabTest {
    @Test
    void CsvReport_passEmptyList() {
        ReportLab.Report csv = new ReportLab.CsvReport();
        assertEquals("category,amount\ntotal,0", csv.render(List.of()));
    }

    @Test
    void StyledReport_throwsNPE() {
        assertThrows(NullPointerException.class, () -> new ReportLab.StyledReport(null));
    }
}