import java.util.*;

public class SharePeek {
    static final class Box {
        private final List<String> items;
        Box(List<String> items) { this.items = items; }
        List<String> items() { return items; }
    }

    public static void main(String[] args) {
        List<String> src = new ArrayList<>();
        Box box = new Box(src);
        src.add("cafe");
        System.out.println(box.items());
    }
}
// B-2: 入っている。boxのlistとsrcが同じものをさしているから