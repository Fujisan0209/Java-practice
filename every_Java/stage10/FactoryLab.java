
import java.util.*;

public class FactoryLab {

    // 「協力」か「裏切り」
    enum Move {
        COOPERATE, DEFECT
    }

    // 選手全員の共通ルール
    sealed interface Strategy permits AlwaysCooperate, AlwaysDefect, TitForTat {

        Move next(List<Move> opponentHistory);
    }

    // 常にCOOPERATEを返す
    record AlwaysCooperate() implements Strategy {

        @Override
        public Move next(List<Move> opponentHistory) {
            return Move.COOPERATE;
        }
    }

    // 常にDEFECTを返す
    record AlwaysDefect() implements Strategy {

        @Override
        public Move next(List<Move> opponentHistory) {
            return Move.DEFECT;
        }
    }

    // 相手の履歴が空なら COOPERATE、そうでなければ相手の最後の手
    record TitForTat() implements Strategy {

        @Override
        public Move next(List<Move> opponentHistory) {
            if (opponentHistory.isEmpty()) {
                return Move.COOPERATE;
            } else {
                return opponentHistory.getLast();
            }
        }
    }

    // 入れ子クラス
    static final class StrategyFactory {

        private static final Strategy COOPERATE = new AlwaysCooperate();
        private static final Strategy DEFECT = new AlwaysDefect();
        private static final Strategy TIT_FOR_TAT = new TitForTat();

        // 外から new させない
        private StrategyFactory() {
        }

        // コード1つから戦略を返す
        static Strategy create(String code) {
            if (code == null) {
                throw new IllegalArgumentException("code must not be null");
            }

            String upper_code = code.strip().toUpperCase();
            return switch (upper_code) {
                case "C" ->
                    COOPERATE;
                case "D" ->
                    DEFECT;
                case "T" ->
                    TIT_FOR_TAT;
                default ->
                    throw new IllegalArgumentException("unknown code: \"" + code + "\"");
            };
        }

        // "C,D,T" のようにカンマで並べたコードをまとめて作る
        static List<Strategy> createAll(String codes) {
            if (codes == null) {
                throw new IllegalArgumentException("code must not be null");
            }
            if (codes.isBlank()) {
                throw new IllegalArgumentException("code must not be blank");
            }

            String[] code = codes.split(",");
            List<Strategy> result = new ArrayList<>();
            for (String c : code) {
                result.add(create(c));
            }
            return List.copyOf(result);
        }
    }

    // 戦略をコードに戻す
    static String codeOf(Strategy s) {
        if (s == null) {
            throw new IllegalArgumentException("s must not be null");
        }
        return switch (s) {
            case AlwaysCooperate c ->
                "C";
            case AlwaysDefect d ->
                "D";
            case TitForTat t ->
                "T";
        };
    }

    enum Referee {
        INSTANCE;
        private int matches = 0;

        // 分の手と相手の手を得点表に当てはめ、自分がもらう点を返す
        int pointsFor(Move me, Move other) {
            if (me == null) {
                throw new IllegalArgumentException("me must not be null");
            }
            if (other == null) {
                throw new IllegalArgumentException("other must not be null");
            }

            if (me == Move.COOPERATE) {
                if (other == Move.COOPERATE) {
                    return 3;
                } else {
                    return 0;
                }
            } else {
                if (other == Move.COOPERATE) {
                    return 5;
                } else {
                    return 1;
                }
            }
        }

        // a と b を rounds 回戦わせ、{aの合計, bの合計} を返す
        int[] play(Strategy a, Strategy b, int rounds) {
            if (a == null) {
                throw new IllegalArgumentException("a must not be null");
            }
            if (b == null) {
                throw new IllegalArgumentException("b must not be null");
            }
            if (rounds <= 0) {
                throw new IllegalArgumentException("rounds must be positive: " + rounds);
            }

            List<Move> historyA = new ArrayList<>();
            List<Move> historyB = new ArrayList<>();
            int totalA = 0;
            int totalB = 0;

            for (int i = 0; i < rounds; i++) {
                Move moveA = a.next(historyB);
                Move moveB = b.next(historyA);

                totalA += pointsFor(moveA, moveB);
                totalB += pointsFor(moveB, moveA);

                historyA.add(moveA);
                historyB.add(moveB);
            }
            matches++;
            return new int[]{totalA, totalB};
        }

        // 試合数を返す
        int matchesPlayed() {
            return matches;
        }

        // matchesを0にする
        void reset() {
            matches = 0;
        }
    }

    public static void main(String[] args) {
        // ---- Factory ----
        check("A-1", codeOf(StrategyFactory.create("C")), "C");
        check("A-2", codeOf(StrategyFactory.create(" t ")), "T");
        check("A-3", codeOf(StrategyFactory.create("d")), "D");
        checkThrows("A-4", () -> StrategyFactory.create("X"), IllegalArgumentException.class);
        checkThrows("A-5", () -> StrategyFactory.create(null), IllegalArgumentException.class);
        check("A-6", codesOf(StrategyFactory.createAll("C,D,T")), List.of("C", "D", "T"));
        check("A-7", codesOf(StrategyFactory.createAll("t, c")), List.of("T", "C"));
        checkThrows("A-8", () -> StrategyFactory.createAll("   "), IllegalArgumentException.class);
        checkThrows("A-9", () -> StrategyFactory.createAll("C,,D"), IllegalArgumentException.class);
        checkThrows("A-10", () -> StrategyFactory.createAll("C").add(StrategyFactory.create("D")),
                UnsupportedOperationException.class);
        check("A-11", StrategyFactory.create("C") == StrategyFactory.create(" c "), true);

        // ---- Singleton ----
        Referee.INSTANCE.reset();
        Strategy c = StrategyFactory.create("C");
        Strategy d = StrategyFactory.create("D");
        Strategy t = StrategyFactory.create("T");
        check("A-12", Arrays.toString(Referee.INSTANCE.play(c, d, 3)), "[0, 15]");
        check("A-13", Arrays.toString(Referee.INSTANCE.play(t, d, 3)), "[2, 7]");
        Referee same = Referee.INSTANCE;
        check("A-14", Arrays.toString(same.play(t, t, 5)), "[15, 15]");
        check("A-15", Referee.INSTANCE.matchesPlayed(), 3);
        checkThrows("A-16", () -> Referee.INSTANCE.play(c, d, 0), IllegalArgumentException.class);
        checkThrows("A-17", () -> Referee.INSTANCE.play(null, d, 1), IllegalArgumentException.class);
        check("A-18", Referee.INSTANCE.matchesPlayed(), 3);
        Referee.INSTANCE.reset();
        check("A-19", same.matchesPlayed(), 0);

        // B-1
        // Referee r2 = new Referee();

        // B-2
        // System.out.println(Integer.valueOf(127) == Integer.valueOf(127));
        // System.out.println(Integer.valueOf(128) == Integer.valueOf(128));
    }

    static List<String> codesOf(List<Strategy> strategies) {
        List<String> codes = new ArrayList<>();
        for (Strategy s : strategies) {
            codes.add(codeOf(s));
        }
        return codes;
    }

    static void check(String label, Object actual, Object expected) {
        System.out.println(label + " " + (Objects.equals(actual, expected) ? "OK" : "NG")
                + "  expected=" + expected + " actual=" + actual);
    }

    static void checkThrows(String label, Runnable body, Class<? extends Throwable> expected) {
        try {
            body.run();
            System.out.println(label + " NG  例外が出なかった (expected " + expected.getSimpleName() + ")");
        } catch (Throwable e) {
            System.out.println(label + " " + (expected.isInstance(e) ? "OK" : "NG")
                    + "  " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
