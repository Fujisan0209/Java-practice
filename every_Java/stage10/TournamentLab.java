import java.util.*;

public class TournamentLab {

    // 1回の勝負で出す手。協力(COOPERATE) と 裏切り(DEFECT)
    enum Move { COOPERATE, DEFECT }

    // 戦略の共通の形。名前と「次の手の決め方」を持つ。種類は3つだけに限定（sealed）
    sealed interface Strategy permits AlwaysCooperate, AlwaysDefect, TitForTat {

        // 戦略の名前を返す
        String name();

        // 相手の履歴を見て次の手を決める。引数は相手がこれまで出した手（古い順）
        Move next(List<Move> opponentHistory);
    }

    // 履歴に関係なくいつも COOPERATE を返す
    record AlwaysCooperate() implements Strategy {

        // "ALL_C"を返す
        @Override 
        public String name() { return "ALL_C"; }

        // 常に COOPERATE を返す
        @Override 
        public Move next(List<Move> opponentHistory) {
            return Move.COOPERATE;
        }
    }

    // 履歴に関係なくいつも DEFECT を返す
    record AlwaysDefect() implements Strategy {

        // "ALL_D"を返す
        @Override 
        public String name() { return "ALL_D"; }

        // 常に DEFECT を返す
        @Override 
        public Move next(List<Move> opponentHistory) {
            return Move.DEFECT;
        }
    }

    // 履歴が空なら COOPERATE。空でなければ相手の直前の手（履歴の最後）を返す
    record TitForTat() implements Strategy {

        // "TFT"を返す
        @Override 
        public String name() { return "TFT"; }

        // 履歴が空なら COOPERATE。空でなければ相手の直前の手（履歴の最後）を返す
        @Override 
        public Move next(List<Move> opponentHistory) {
            if(opponentHistory.isEmpty()) {
                return Move.COOPERATE;
            } else {
                return opponentHistory.getLast();
            }
        }
    }

    // 名前の文字列から戦略を作る
    static Strategy strategyOf(String name) {
        Objects.requireNonNull(name, "name must not be null");

        return switch(name) {
            case "ALL_C" -> new AlwaysCooperate();
            case "ALL_D" -> new AlwaysDefect();
            case "TFT" -> new TitForTat();
            default -> throw new IllegalArgumentException("unknown strategy: " + name);
        };
    }

    // 自分の手と相手の手から、自分の得点を返す
    static int points(Move mine, Move other) {
        Objects.requireNonNull(mine, "mine must not be null");
        Objects.requireNonNull(other, "other must not be null");

        if(mine == Move.COOPERATE) {
            if(other == Move.COOPERATE) return 3;
            else return 0;
        } else {
            if(other == Move.COOPERATE) return 5;
            else return 1;
        }
    }

    // 総当たり大会。出場する戦略と回数を持ち、全員を戦わせて合計点を出す
    static class Tournament {
        private final int rounds; // 1試合で何回勝負するか
        private final List<Strategy> players; // 出場する戦略。List.copyOfで受け取る

        // コンストラクタ Builderからのみ呼ばれる
        private Tournament(Builder b) {
            this.rounds = b.rounds;
            this.players = List.copyOf(b.players);
        }

        // 新しい Builder を返す
        static Builder builder() {
            return new Builder();
        }

        // Builder: 値を少しずつ受け取る組み立て係（可変）
        static class Builder {
            private int rounds = 5;
            private final List<Strategy> players = new ArrayList<>();

            // roundsを決める
            Builder rounds(int rounds) {
                if(rounds < 1) throw new IllegalArgumentException("rounds must be >= 1: " + rounds);

                this.rounds = rounds;
                return this;
            }

            // ストラテジーを１つ足す
            Builder add(Strategy s) {
                Objects.requireNonNull(s, "s must not be null");

                players.add(s);
                return this;
            }

            // 検査してから、完成品を作る
            Tournament build() {
                if(players.size() < 2) throw new IllegalStateException("need at least 2 strategies: " + players.size());

                return new Tournament(this);
            }
        }

        // a と b の1試合を行い、{aの得点, bの得点} を返す
        private int[] playMatch(Strategy a, Strategy b) {
            Objects.requireNonNull(a, "a must not be null");
            Objects.requireNonNull(b, "b must not be null");

            List<Move> histA = new ArrayList<>();
            List<Move> histB = new ArrayList<>();
            int pointA = 0;
            int pointB = 0;

            for(int i = 0; i < rounds; i++) {
                Move moveA = a.next(List.copyOf(histB));
                Move moveB = b.next(List.copyOf(histA));

                pointA += points(moveA, moveB);
                pointB += points(moveB, moveA);

                histA.add(moveA);
                histB.add(moveB);
            }
            return new int[]{pointA, pointB};
        }

        // 総当たり戦を行い、名前→合計点を返す
        Map<String, Integer> run() {
            Map<String, Integer> result = new LinkedHashMap<>();
            for(Strategy s : players) {
                result.put(s.name(), 0);
            }

            for(int i = 0; i < players.size(); i++) {
                for(int j = i + 1; j < players.size(); j++) {
                    Strategy a = players.get(i);
                    Strategy b = players.get(j);
                    int[] p = playMatch(a, b);
                    result.put(a.name(), result.get(a.name()) + p[0]);
                    result.put(b.name(), result.get(b.name()) + p[1]);
                }
            }
            return Collections.unmodifiableMap(result);
        }
    }

    // 合計点の表から、順位順の名前リストを返す
    static List<String> ranking(Map<String, Integer> totals) {
        return totals.keySet().stream()
                .sorted(Comparator.comparing(
                    (String n) -> totals.get(n))
                    .reversed()
                    .thenComparing(Comparator.naturalOrder()))
                .toList();
    }

    // ===== ここから下はこちらで用意した main（書き換えない） =====
    static int ok = 0, ng = 0;

    static void check(String label, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) { ok++; System.out.println("OK " + label); }
        else { ng++; System.out.println("NG " + label + "  期待=" + expected + "  実際=" + actual); }
    }

    static void checkThrows(String label, Class<? extends Throwable> type, Runnable body) {
        try {
            body.run();
            ng++; System.out.println("NG " + label + "  期待=" + type.getSimpleName() + "  実際=例外なし");
        } catch (Throwable e) {
            if (type.isInstance(e)) { ok++; System.out.println("OK " + label + "  (" + e.getMessage() + ")"); }
            else { ng++; System.out.println("NG " + label + "  期待=" + type.getSimpleName() + "  実際=" + e); }
        }
    }

    public static void main(String[] args) {
        Move C = Move.COOPERATE, D = Move.DEFECT;

        // --- 部品1：戦略と工場 ---
        check("A-1 strategyOf ALL_C の名前", "ALL_C", strategyOf("ALL_C").name());
        check("A-2 strategyOf TFT の型", true, strategyOf("TFT") instanceof TitForTat);
        checkThrows("A-3 知らない名前", IllegalArgumentException.class, () -> strategyOf("XYZ"));
        checkThrows("A-4 null の名前", NullPointerException.class, () -> strategyOf(null));
        check("A-5 TFT 初手", C, new TitForTat().next(List.of()));
        check("A-6 TFT は相手の直前をまねる", D, new TitForTat().next(List.of(C, D)));
        check("A-7 ALL_D はいつも裏切る", D, new AlwaysDefect().next(List.of(C, C)));

        // --- 部品2：得点表 ---
        check("A-8 協調×協調", 3, points(C, C));
        check("A-9 協調×裏切り", 0, points(C, D));
        check("A-10 裏切り×協調", 5, points(D, C));
        check("A-11 裏切り×裏切り", 1, points(D, D));

        // --- 部品3：Builder の入口チェック ---
        checkThrows("A-12 rounds(0)", IllegalArgumentException.class, () -> Tournament.builder().rounds(0));
        checkThrows("A-13 1人だけで build", IllegalStateException.class,
                () -> Tournament.builder().add(new TitForTat()).build());
        checkThrows("A-14 add(null)", NullPointerException.class, () -> Tournament.builder().add(null));

        // --- 部品4：大会を回す ---
        Tournament t5 = Tournament.builder()
                .rounds(5)
                .add(strategyOf("ALL_C"))
                .add(strategyOf("ALL_D"))
                .add(strategyOf("TFT"))
                .build();
        Map<String, Integer> totals5 = t5.run();
        check("A-15 5回戦の合計（登録順）", "{ALL_C=15, ALL_D=34, TFT=19}", totals5.toString());
        checkThrows("A-16 結果は書き換え不可", UnsupportedOperationException.class, () -> totals5.put("X", 1));
        check("A-17 5回戦の順位", List.of("ALL_D", "TFT", "ALL_C"), ranking(totals5));

        // --- 部品5：順位の同点処理 ---
        Map<String, Integer> tie = new LinkedHashMap<>();
        tie.put("B", 10); tie.put("A", 10); tie.put("C", 3);
        check("A-18 同点は名前の辞書順", List.of("A", "B", "C"), ranking(tie));

        Tournament t1 = Tournament.builder()
                .rounds(1)
                .add(strategyOf("ALL_C"))
                .add(strategyOf("ALL_D"))
                .add(strategyOf("TFT"))
                .build();
        Map<String, Integer> totals1 = t1.run();
        check("A-19 1回戦の合計と順位", "{ALL_C=3, ALL_D=10, TFT=3} [ALL_D, ALL_C, TFT]",
                totals1 + " " + ranking(totals1));

        System.out.println("A=" + ok + " / NG=" + ng);
    }
}
