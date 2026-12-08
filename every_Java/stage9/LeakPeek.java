import java.util.*;

public class LeakPeek {
    static List<int[]> history = new ArrayList<>();

    public static void main(String[] args) {
        int count = 0;
        while (true) {
            history.add(new int[1_000_000]); // 約4MBを足し続け、捨てない
            count++;
            if (count % 10 == 0) System.out.println(count + " 個");
        }
    }
}
// B-1: OutOfMemoryError。static の history がすべての配列をまだ指していたので、GC は1つも捨てられなかった