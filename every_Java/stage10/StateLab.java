import java.util.*;

public class StateLab {
    
    // 状態の共通の型
    sealed interface PlayerState permits Stopped, Playing, Paused {

        // 再生ボタンが押されたとき、記録を1つ残して、次の状態を返す
        public PlayerState play(MusicPlayer player);

        // 一時停止ボタンが押されたとき、記録を1つ残して、次の状態を返す
        public PlayerState pause(MusicPlayer player);

        // 停止ボタンが押されたとき、記録を1つ残して、次の状態を返す
        public PlayerState stop(MusicPlayer player);

        // 状態の名前を返す
        public String label();
    }

    // 状態がStoppedのとき
    record Stopped() implements PlayerState {

        // 再生ボタンが押されたとき、Playingを返す
        @Override 
        public PlayerState play(MusicPlayer player) {
            player.record("再生開始");
            return new Playing();
        }

        // 一時停止ボタンが押されたとき、thisを返す
        @Override 
        public PlayerState pause(MusicPlayer player) {
            player.record("停止中は一時停止できません");
            return this;
        }

        // 停止ボタンが押されたとき、thisを返す
        @Override 
        public PlayerState stop(MusicPlayer player) {
            player.record("すでに停止中");
            return this;
        }

        // 状態の名前を返す
        @Override 
        public String label() {
            return "停止中";
        }
    }

    // 状態がPlayingのとき
    record Playing() implements PlayerState {

        // 再生ボタンが押されたとき、
        @Override 
        public PlayerState play(MusicPlayer player) {
            player.record("すでに再生中");
            return this;
        }

        // 一時停止ボタンが押されたとき、
        @Override 
        public PlayerState pause(MusicPlayer player) {
            player.record("一時停止");
            return new Paused();
        }

        // 停止ボタンが押されたとき、
        @Override 
        public PlayerState stop(MusicPlayer player) {
            player.record("停止");
            return new Stopped();
        }

        // 状態の名前を返す
        @Override 
        public String label() {
            return "再生中";
        }
    }

    // 状態がPausedのとき
    record Paused() implements PlayerState {

        // 再生ボタンが押されたとき、
        @Override 
        public PlayerState play(MusicPlayer player) {
            player.record("再開");
            return new Playing();
        }

        // 一時停止ボタンが押されたとき、
        @Override 
        public PlayerState pause(MusicPlayer player) {
            player.record("すでに一時停止中");
            return this;
        }

        // 停止ボタンが押されたとき、
        @Override 
        public PlayerState stop(MusicPlayer player) {
            player.record("停止");
            return new Stopped();
        }

        // 状態の名前を返す
        @Override 
        public String label() {
            return "一時停止中";
        }
    }

    // プレーヤー本体：今の状態と記録を持ち、ボタンが押されたら状態に聞いて入れ替える
    static final class MusicPlayer {
        private PlayerState state = new Stopped(); // 今の状態
        private final List<String> messages = new ArrayList<>(); // 押したときの記録をためる

        // Play を押す：今の state の play に自分を渡し、返ってきた状態を state に入れる
        void pressPlay() {
            state = state.play(this);
        }

        // Pause を押す：今の state の pause に自分を渡し、返ってきた状態を state に入れる
        void pressPause() {
            state = state.pause(this);
        }

        // Stop を押す：今の state の stop に自分を渡し、返ってきた状態を state に入れる
        void pressStop() {
            state = state.stop(this);
        }

        // state の label() を返す
        String currentLabel() {
            return state.label();
        }

        // messages に1つ足す
        void record(String message) {
            messages.add(message);
        }

        // 書き換えできない写しを返す
        List<String> log() {
            return List.copyOf(messages);
        }
    }

    // ---------- 自動照合（こちらで用意） ----------
    static int ok = 0, ng = 0;
    static void check(String name, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) { ok++; System.out.println("OK  " + name); }
        else { ng++; System.out.println("NG  " + name + "  期待=" + expected + "  実際=" + actual); }
    }

    public static void main(String[] args) {
        // A：状態の移り変わり
        MusicPlayer p = new MusicPlayer();
        check("A-1 最初は停止中", "停止中", p.currentLabel());
        p.pressPause();
        check("A-2 停止中に一時停止→停止中のまま", "停止中", p.currentLabel());
        p.pressPlay();
        check("A-3 停止中に再生→再生中", "再生中", p.currentLabel());
        p.pressPlay();
        check("A-4 再生中に再生→再生中のまま", "再生中", p.currentLabel());
        p.pressPause();
        check("A-5 再生中に一時停止→一時停止中", "一時停止中", p.currentLabel());
        p.pressPause();
        check("A-6 一時停止中に一時停止→そのまま", "一時停止中", p.currentLabel());
        p.pressPlay();
        check("A-7 一時停止中に再生→再生中", "再生中", p.currentLabel());
        p.pressStop();
        check("A-8 再生中に停止→停止中", "停止中", p.currentLabel());
        p.pressStop();
        check("A-9 停止中に停止→停止中のまま", "停止中", p.currentLabel());
        p.pressPlay(); p.pressPause(); p.pressStop();
        check("A-10 一時停止中に停止→停止中", "停止中", p.currentLabel());

        // A：記録（メッセージ）
        List<String> expectedLog = List.of(
            "停止中は一時停止できません", "再生開始", "すでに再生中", "一時停止",
            "すでに一時停止中", "再開", "停止", "すでに停止中",
            "再生開始", "一時停止", "停止");
        check("A-11 記録の数", 11, p.log().size());
        check("A-12 記録の中身と順番", expectedLog, p.log());

        // A：log() は書き換えできない写し
        boolean refused = false;
        try { p.log().add("いたずら"); } catch (UnsupportedOperationException e) { refused = true; }
        check("A-13 log() に add すると UOE", true, refused);
        check("A-14 いたずらは本体に届かない", 11, p.log().size());

        // A：状態オブジェクトは record（中身なし同士は equals で等しい）
        check("A-15 new Playing() 同士は equals", new Playing(), new Playing());
        check("A-16 Stopped の label", "停止中", new Stopped().label());
        check("A-17 新しいプレーヤーは停止中から", "停止中", new MusicPlayer().currentLabel());

        System.out.println("---- A=" + ok + " / NG=" + ng);
    }
}
