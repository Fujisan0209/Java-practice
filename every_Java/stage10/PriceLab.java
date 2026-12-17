import java.util.Objects;

public class PriceLab {

    // 「値段を受け取って、計算後の値段を返すもの」の共通の型
    interface PriceRule {
        
        // 宣言のみ
        int apply(int price);
    }

    // いちばん内側の土台。何も計算しない。
    static final class Base implements PriceRule {
        
        // priceが負ならIAE,そうでなければpriceをそのまま返す
        @Override 
        public int apply(int price) {
            if(price < 0) throw new IllegalArgumentException("price must be >= 0: " + price);

            return price;
        }
    }

    // クーポンの種類。決まった3種類だけ
    sealed interface Coupon permits NoCoupon, PercentOff, YenOff {}

    // クーポンなし
    record NoCoupon() implements Coupon {}

    // %引きクーポン
    record PercentOff(int percent) implements Coupon {

        // コンパクトコンストラクタ
        PercentOff {
            if(percent < 1 || 100 < percent ) throw new IllegalArgumentException("percent must be 1 ~ 100: " + percent);
        }
    }

    // 円引きクーポン
    record YenOff(int yen) implements Coupon {

        // コンパクトコンストラクタ
        YenOff {
            if(yen < 0) throw new IllegalArgumentException("yen must be >= 0: " + yen);
        }
    }

    // 包み紙1
    static final class WithTax implements PriceRule {
        private final PriceRule inner;

        // コンストラクタ
        WithTax(PriceRule inner) {
            Objects.requireNonNull(inner, "inner must not be null");

            this.inner = inner;
        }

        // innerのapplyを読んだ結果に、税込みにして返す
        @Override 
        public int apply(int price) {
            int in = inner.apply(price);
            return in * 110 / 100;
        }
    }

    // 包み紙2
    static final class WithCoupon implements PriceRule {
        private final PriceRule inner;
        private final Coupon coupon;

        // 
        WithCoupon(PriceRule inner, Coupon coupon) {
            Objects.requireNonNull(inner, "inner must not be null");
            Objects.requireNonNull(coupon, "coupon must not be null");

            this.inner = inner;
            this.coupon = coupon;
        }
    
        // 
        @Override 
        public int apply(int price) {
            int in = inner.apply(price);
            int discounted = switch(coupon) {
                case NoCoupon nc -> in;
                case PercentOff po -> in * (100 - po.percent()) / 100;
                case YenOff yo -> in - yo.yen();
            };
            return Math.max(0, discounted);
        }
    }

    // 使う側が1行でお会計できる入口
    static int checkout(int price, Coupon coupon) {
        return new WithTax(new WithCoupon(new Base(), coupon)).apply(price);
    }

    // ===== ここから下は用意済み（自動照合）。書き換えない =====
    static int ok = 0, ng = 0;

    static void check(String label, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) { ok++; System.out.println("OK " + label); }
        else { ng++; System.out.println("NG " + label + "  期待=" + expected + "  実際=" + actual); }
    }

    static void checkThrows(String label, Class<? extends Throwable> kind, Runnable body) {
        try {
            body.run();
            ng++; System.out.println("NG " + label + "  例外が出なかった");
        } catch (Throwable t) {
            if (kind.isInstance(t)) { ok++; System.out.println("OK " + label + "  (" + t.getClass().getSimpleName() + ": " + t.getMessage() + ")"); }
            else { ng++; System.out.println("NG " + label + "  期待=" + kind.getSimpleName() + "  実際=" + t); }
        }
    }

    public static void main(String[] args) {
        PriceRule base = new Base();

        // ---- 区画A：自動照合 ----
        check("A-1  土台はそのまま", 1000, base.apply(1000));
        check("A-2  税込み", 1100, new WithTax(base).apply(1000));
        check("A-3  クーポンなし", 1000, new WithCoupon(base, new NoCoupon()).apply(1000));
        check("A-4  20%引き", 800, new WithCoupon(base, new PercentOff(20)).apply(1000));
        check("A-5  300円引き", 700, new WithCoupon(base, new YenOff(300)).apply(1000));
        check("A-6  値引きしすぎても0円", 0, new WithCoupon(base, new YenOff(1500)).apply(1000));
        check("A-7  税→クーポン（300円引き）", 800, new WithCoupon(new WithTax(base), new YenOff(300)).apply(1000));
        check("A-8  checkout 20%引き", 880, checkout(1000, new PercentOff(20)));
        check("A-9  checkout 300円引き", 770, checkout(1000, new YenOff(300)));
        check("A-10 checkout 端数は切り捨て", 878, checkout(999, new PercentOff(20)));
        check("A-11 checkout 0円の品", 0, checkout(0, new NoCoupon()));
        checkThrows("A-12 マイナスの値段", IllegalArgumentException.class, () -> checkout(-1, new NoCoupon()));
        checkThrows("A-13 0%引き", IllegalArgumentException.class, () -> new PercentOff(0));
        checkThrows("A-14 101%引き", IllegalArgumentException.class, () -> new PercentOff(101));
        checkThrows("A-15 マイナス円引き", IllegalArgumentException.class, () -> new YenOff(-1));
        checkThrows("A-16 中身が null", NullPointerException.class, () -> new WithTax(null));
        checkThrows("A-17 クーポンが null", NullPointerException.class, () -> new WithCoupon(base, null));

        System.out.println("A=" + ok + " / NG=" + ng);
    }
}
