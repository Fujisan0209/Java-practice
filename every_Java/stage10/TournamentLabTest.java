import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class TournamentLabTest {
    @Test
    void ranking_tie_sortedByName() {
        TournamentLab.Strategy a = new TournamentLab.AlwaysCooperate();
        TournamentLab.Strategy b = new TournamentLab.TitForTat();

        TournamentLab.Tournament t = TournamentLab.Tournament.builder()
                                    .rounds(5)
                                    .add(a).add(b)
                                    .build();

        assertEquals(List.of("ALL_C", "TFT"), TournamentLab.ranking(t.run()));
    }
}