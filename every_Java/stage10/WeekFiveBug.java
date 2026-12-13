import java.util.*;

// 囚人のジレンマの小さな総当たり戦（バグ3か所入り）
public class WeekFiveBug {
    enum Move { C, D }

    sealed interface Strategy permits AllD, TitForTat, Alternate {}
    record AllD() implements Strategy {}
    record TitForTat() implements Strategy {}
    record Alternate() implements Strategy {}

    // 相手の履歴を見て、次に出す手を決める
    static Move next(Strategy s, List<Move> opp) {
        return switch (s) {
            case AllD a -> Move.D;
            case TitForTat t -> opp.isEmpty() ? Move.C : opp.getLast();
            case Alternate a -> opp.size() % 2 == 0 ? Move.C : Move.D;
        };
    }

    // 短い名前から戦略を作る（Factory）
    static Strategy create(String code) {
        return switch (code) {
            case "alld" -> new AllD();
            case "tft" -> new TitForTat(); // tit -> tft tftを渡しても、defaultになってIAEになっていた
            case "alt" -> new Alternate();
            default -> throw new IllegalArgumentException("unknown code: " + code);
        };
    }

    // 自分の手と相手の手から、自分の得点を返す
    static int pointsFor(Move me, Move other) {
        if (me == Move.C) return other == Move.C ? 3 : 0;
        return other == Move.C ? 5 : 1;
    }

    // 対戦の設定（Builder で作る）
    static final class Config {
        final int rounds;
        private Config(Builder b) { this.rounds = b.rounds; } 

        static final class Builder {
            private int rounds = 3;
            Builder rounds(int rounds) { this.rounds = rounds; return this; } // rounds = rounds -> this.rounds = rounds thisをつけていなかったので自分に自分を代入していた
            Config build() { return new Config(this); }
        }
    }

    // 1試合して「xの得点-yの得点」を返す
    static String play(Strategy x, Strategy y, Config cfg) {
        List<Move> hx = new ArrayList<>(), hy = new ArrayList<>();
        int a = 0, b = 0;
        for (int i = 0; i < cfg.rounds; i++) {
            Move mx = next(x, hy), my = next(y, hx);
            a += pointsFor(mx, my);
            b += pointsFor(my, mx); // b += pointsFor(mx, my); -> b += pointsFor(my, mx); どちらもmeの方の点数を数えていた
            hx.add(mx); hy.add(my);
        }
        return a + "-" + b;
    }

    public static void main(String[] args) {
        Config cfg = new Config.Builder().rounds(6).build();
        System.out.println("rounds=" + cfg.rounds);
        String[][] pairs = {{"tft", "alld"}, {"tft", "alt"}, {"alld", "alt"}};
        for (String[] p : pairs) {
            System.out.println(p[0] + " vs " + p[1] + ": " + play(create(p[0]), create(p[1]), cfg));
        }
    }
}