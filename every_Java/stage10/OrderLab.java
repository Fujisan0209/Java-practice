import java.util.*;

public class OrderLab {
    
    // 注文の「今の状態」を表す型 (Received, Paid, Shipped, Cancelledの四つ)
    sealed interface OrderState permits Received, Paid, Shipped, Cancelled {

        // 今の状態を返す
        String label();

        // 以下は、defaultをつけるので、それぞれでできる操作のみ上書きする
        // 支払いに進む
        default OrderState pay() {
            throw new IllegalStateException("cannot pay: " + label());
        }

        // 発送に進む
        default OrderState ship() {
            throw new IllegalStateException("cannot ship: " + label());
        }

        // キャンセルされたら呼ばれる
        default OrderState cancel() {
            throw new IllegalStateException("cannot cancel: " + label());
        }
    }

    // 受付されたら
    record Received() implements OrderState {

        // "受付"を返す
        @Override 
        public String label() {
            return "受付";
        }

        // 支払いに進む
        @Override 
        public OrderState pay() {
            return new Paid();
        }

        // キャンセルされたら呼ばれる
        @Override 
        public OrderState cancel() {
            return new Cancelled();
        }
    }

    // 支払いがされたら
    record Paid() implements OrderState {

        // "支払い済み"を返す
        @Override 
        public String label() {
            return "支払い済み";
        }

        // 発送に進む
        @Override
        public OrderState ship() {
            return new Shipped();
        }

        // キャンセルされたら呼ばれる
        @Override 
        public OrderState cancel() {
            return new Cancelled();
        }
    }

    // 発送されたら
    record Shipped() implements OrderState {

        // "発送済み"を返す
        @Override 
        public String label() {
            return "発送済み";
        }
    }

    // キャンセルされたら
    record Cancelled() implements OrderState {

        // "キャンセル"を返す
        @Override 
        public String label() {
            return "キャンセル";
        }
    }

    // 「状態が変わったら呼んでもらう」聞き手の型
    @FunctionalInterface
    interface StatusListener {

        // 注文番号、変わる前の状態名、変わったあとの状態名を受け取る
        void onChanged(String orderId, String from, String to);
    }

    // 知らせを受けて、1行ずつ履歴に残す係
    static class History implements StatusListener {
        private final List<String> lines = new ArrayList<>(); // 受け取った知らせを "A001: 受付→支払い済み" の形で入れていく

        // 引数をつなげてListに追加
        @Override 
        public void onChanged(String orderId, String from, String to) {
            Objects.requireNonNull(orderId, "orderId must not be null");
            Objects.requireNonNull(from, "from must not be null");
            Objects.requireNonNull(to, "to must not be null");

            lines.add(orderId + ": " + from + "→" + to);
        }

        // linesを不変の形で返す
        List<String> lines() { return List.copyOf(lines); }
    }

    // 注文1件です。今の状態を持ち、操作を状態に任せ、変わったら聞き手に知らせる
    static class Order {
        private final String id; // 注文番号
        private OrderState state; // 今の状態
        private final List<StatusListener> listeners = new ArrayList<>(); // 知らせる相手の名簿

        // コンストラクタ
        Order(String id) {
            Objects.requireNonNull(id, "id must not be null");
            if(id.isBlank()) throw new IllegalArgumentException("id must not be blank: '" + id + "'");

            this.id = id;
            state = new Received();
        }

        // リスナーの追加
        void subscribe(StatusListener listener) {
            Objects.requireNonNull(listener, "listener must not be null");

            listeners.add(listener);
        }

        // 状態を切り替えて知らせる処理を1か所にまとめたもの
        private void moveTo(OrderState next) {
            Objects.requireNonNull(next, "next must not be null");

            String before = state.label();
            state = next;
            for(StatusListener l : listeners) {
                l.onChanged(id, before, next.label());
            }
        }

        // state.pay() の戻り値（次の状態）を moveTo に渡します
        void pay() {
            moveTo(state.pay());
        }

        // state.ship() の戻り値（次の状態）を moveTo に渡します
        void ship() {
            moveTo(state.ship());
        }

        // state.cancel() の戻り値（次の状態）を moveTo に渡します
        void cancel() {
            moveTo(state.cancel());
        }

        // 今の状態の label を返す
        String currentLabel() { return state.label(); }
    }

    // ===== ここから下は main（こちらで用意したもの・書き換えない）=====
    static int ok = 0, ng = 0;
    static void check(String name, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) { ok++; System.out.println(name + " OK"); }
        else { ng++; System.out.println(name + " NG 期待=" + expected + " 実際=" + actual); }
    }
    static void checkThrows(String name, Class<? extends Throwable> type, Runnable body) {
        try { body.run(); ng++; System.out.println(name + " NG 例外が出なかった"); }
        catch (Throwable e) {
            if (type.isInstance(e)) { ok++; System.out.println(name + " OK (" + e.getClass().getSimpleName() + ": " + e.getMessage() + ")"); }
            else { ng++; System.out.println(name + " NG 期待=" + type.getSimpleName() + " 実際=" + e); }
        }
    }
    public static void main(String[] args) {
        // --- 正常な流れ：受付 → 支払い済み → 発送済み ---
        Order a = new Order("A001");
        History hist = new History();
        a.subscribe(hist);
        check("A-1", "受付", a.currentLabel());
        a.pay();
        check("A-2", "支払い済み", a.currentLabel());
        a.ship();
        check("A-3", "発送済み", a.currentLabel());
        check("A-4", List.of("A001: 受付→支払い済み", "A001: 支払い済み→発送済み"), hist.lines());

        // --- できない操作：例外が出て、状態も履歴も変わらない ---
        checkThrows("A-5", IllegalStateException.class, () -> a.cancel());
        check("A-6", "発送済み", a.currentLabel());
        check("A-7", 2, hist.lines().size());
        checkThrows("A-8", IllegalStateException.class, () -> a.pay());

        // --- 支払い前に発送はできない・キャンセル後は何もできない ---
        Order b = new Order("B002");
        History histB = new History();
        b.subscribe(histB);
        checkThrows("A-9", IllegalStateException.class, () -> b.ship());
        check("A-10", "受付", b.currentLabel());
        b.cancel();
        check("A-11", "キャンセル", b.currentLabel());
        checkThrows("A-12", IllegalStateException.class, () -> b.pay());
        check("A-13", List.of("B002: 受付→キャンセル"), histB.lines());

        // --- 二重払いはできない・支払い後のキャンセルはできる ---
        Order c = new Order("C003");
        c.pay();
        checkThrows("A-14", IllegalStateException.class, () -> c.pay());
        c.cancel();
        check("A-15", "キャンセル", c.currentLabel());

        // --- 名簿に2人いれば2人とも知らされる ---
        Order d = new Order("D004");
        History h1 = new History();
        List<String> h2 = new ArrayList<>();
        d.subscribe(h1);
        d.subscribe((id, from, to) -> h2.add(to));
        d.pay();
        check("A-16", List.of("D004: 受付→支払い済み"), h1.lines());
        check("A-17", List.of("支払い済み"), h2);

        // --- 入口のチェックと、書き換えできない写し ---
        checkThrows("A-18", NullPointerException.class, () -> new Order(null));
        checkThrows("A-19", IllegalArgumentException.class, () -> new Order("  "));
        checkThrows("A-20", NullPointerException.class, () -> d.subscribe(null));
        checkThrows("A-21", UnsupportedOperationException.class, () -> h1.lines().add("x"));

        System.out.println("合計: OK=" + ok + " / NG=" + ng);
    }
}
