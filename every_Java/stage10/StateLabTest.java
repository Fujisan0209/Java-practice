import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class StateLabTest {
    @Test
    void currentLabel_correct() {
        StateLab.MusicPlayer mp = new StateLab.MusicPlayer();
        mp.pressPlay();
        mp.pressPause();
        assertEquals("一時停止中", mp.currentLabel());
    }

    @Test
    void log_add_throwsUOE() {
        StateLab.MusicPlayer mp = new StateLab.MusicPlayer();
        assertThrows(UnsupportedOperationException.class, () -> mp.log().add("x"));
    }
}
