import java.util.*;

public class StrategyLab {
     
    // 協力か裏切りかの、1回分の手
    enum Move { COOPERATE, DEFECT }
    
    // 選手全員の共通ルール
    sealed interface Strategy permits AlwaysCooperate, AlwaysDefect, TitForTat {
        Move next(List<Move> opponentHistory);
    }

    // リストは見ずに、COOPERATE を返す
    record AlwaysCooperate() implements Strategy {
        @Override
        public Move next(List<Move> opponentHistory) {
            return Move.COOPERATE;
        }
    }

    // リストは見ずに、DEFECT を返す
    record AlwaysDefect() implements Strategy {
        @Override
        public Move next(List<Move> opponentHistory) {
            return Move.DEFECT;
        }
    }

    // 1回目は協力し、2回目からは相手が前回出した手をまねる
    record TitForTat() implements Strategy {
        @Override 
        public Move next(List<Move> opponentHistory) {
            if(opponentHistory.isEmpty()) return Move.COOPERATE;
            else return opponentHistory.getLast(); 
        }
    }

    // 自分の手と相手の手を得点表に当てはめ、自分がもらう点を返す
    static int pointsFor(Move mine, Move theirs) {
        if(mine == null) throw new IllegalArgumentException("mine must not be null");
        if(theirs == null) throw new IllegalArgumentException("theirs must not be null");

        if(mine == Move.COOPERATE) {
            if(theirs == Move.COOPERATE) return 3;
            else return 0;
        } else {
            if(theirs == Move.COOPERATE) return 5;
            else return 1;
        }
    }

    // a と b を rounds 回戦わせ、{a の合計, b の合計} を返す
    static int[] play(Strategy a, Strategy b, int rounds) {
        if(a == null) throw new IllegalArgumentException("Strategy a must not be null");
        if(b == null) throw new IllegalArgumentException("Strategy b must not be null");
        if(rounds <= 0) throw new IllegalArgumentException("rounds must be positive: " + rounds);

        List<Move> historyA = new ArrayList<>();
        List<Move> historyB = new ArrayList<>();
        int totalA = 0;
        int totalB = 0;
        for(int i = 0; i < rounds; i++) {
            Move moveA = a.next(historyB);
            Move moveB = b.next(historyA);

            totalA += pointsFor(moveA, moveB);
            totalB += pointsFor(moveB, moveA);

            historyA.add(moveA);
            historyB.add(moveB);
        }
        // それぞれの合計を配列に入れて返す
        return new int[]{totalA, totalB};
    }

    // 選手の種類を見て、表示用の名前を返す
    static String nameOf(Strategy s) {
        return switch(s) {
            case AlwaysCooperate c -> "いつも協力";
            case AlwaysDefect d -> "いつも裏切り";
            case TitForTat t -> "しっぺ返し";
        };
    }

    // ===== ここから下は用意済み（書き換えない） =====
    static int ok = 0, ng = 0;
    static void check(String label, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) { ok++; System.out.println("OK " + label); }
        else { ng++; System.out.println("NG " + label + " 期待=" + expected + " 実際=" + actual); }
    }
    static void checkThrows(String label, Class<? extends Throwable> kind, Runnable body) {
        try { body.run(); ng++; System.out.println("NG " + label + " 例外が出なかった"); }
        catch (Throwable e) {
            if (kind.isInstance(e)) { ok++; System.out.println("OK " + label); }
            else { ng++; System.out.println("NG " + label + " 期待=" + kind.getSimpleName() + " 実際=" + e.getClass().getSimpleName()); }
        }
    }

    public static void main(String[] args) {
        Strategy coop = new AlwaysCooperate();
        Strategy defect = new AlwaysDefect();
        Strategy tft = new TitForTat();

        // 1手だけの確認
        check("A-1 協力の next", Move.COOPERATE, coop.next(List.of(Move.DEFECT)));
        check("A-2 裏切りの next", Move.DEFECT, defect.next(List.of()));
        check("A-3 しっぺ返し 1回目は協力", Move.COOPERATE, tft.next(List.of()));
        check("A-4 しっぺ返し 直前をまねる", Move.DEFECT, tft.next(List.of(Move.COOPERATE, Move.DEFECT)));

        // 得点表
        check("A-5 協力×協力", 3, pointsFor(Move.COOPERATE, Move.COOPERATE));
        check("A-6 協力×裏切り", 0, pointsFor(Move.COOPERATE, Move.DEFECT));
        check("A-7 裏切り×協力", 5, pointsFor(Move.DEFECT, Move.COOPERATE));
        check("A-8 裏切り×裏切り", 1, pointsFor(Move.DEFECT, Move.DEFECT));

        // 対戦（戦略を差し替えるだけで結果が変わる）
        check("A-9 協力 vs 裏切り 5回", "[0, 25]", Arrays.toString(play(coop, defect, 5)));
        check("A-10 しっぺ返し vs 裏切り 5回", "[4, 9]", Arrays.toString(play(tft, defect, 5)));
        check("A-11 しっぺ返し vs 協力 5回", "[15, 15]", Arrays.toString(play(tft, coop, 5)));
        check("A-12 しっぺ返し同士 3回", "[9, 9]", Arrays.toString(play(tft, new TitForTat(), 3)));

        // 表示名
        check("A-13 nameOf 協力", "いつも協力", nameOf(coop));
        check("A-14 nameOf しっぺ返し", "しっぺ返し", nameOf(tft));

        // 入口の検査
        checkThrows("A-15 rounds=0 は IAE", IllegalArgumentException.class, () -> play(tft, defect, 0));
        checkThrows("A-16 戦略 null は IAE", IllegalArgumentException.class, () -> play(null, defect, 3));
        checkThrows("A-17 手 null は IAE", IllegalArgumentException.class, () -> pointsFor(null, Move.DEFECT));

        System.out.println("OK=" + ok + " / NG=" + ng);
    }

    // B-1: すべての可能性をカバーできていないのでjavacでエラーになる。sealedのおかげ
        // B-2: a に自分の履歴を渡したので、しっぺ返しは自分の前回（協力）をまねし続け、相手の裏切りにやり返せず [0, 25] になる
}
