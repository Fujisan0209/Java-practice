import java.util.*;
import java.util.concurrent.*;

public class ExecutorLab {
    
    record Expense(String name, String category, int amount) {}

    // かたまり（週）ごとの合計を、threads 本のスレッドプールで同時に計算し、渡した順に並べて返す
    static List<Integer> sumsInOrder(List<List<Expense>> chunks, int threads) throws InterruptedException, ExecutionException {
        if(chunks == null) throw new IllegalArgumentException("chunks must not be null");
        if(threads <= 0) throw new IllegalArgumentException("threads must be positive");
        for(List<Expense> chunk : chunks) {
            if(chunk == null) throw new IllegalArgumentException("chunk must not be null");
        }

        List<Future<Integer>> list = new LinkedList<>();
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            for(List<Expense> chunk : chunks) {
                Future<Integer> f = pool.submit(() -> {
                    int sum = 0;
                    for(Expense e : chunk) {
                        sum += e.amount();
                    }
                    return sum;
                });
                list.add(f);
            }
            List<Integer> result = new LinkedList<>();
            for(Future<Integer> n : list) {
                result.add(n.get());
            }
            return result;
        } finally {
            pool.shutdown();
        }
    }

    // 全かたまりの合計を返す
    static int totalWithPool(List<List<Expense>> chunks, int threads) throws InterruptedException, ExecutionException {
        List<Integer> sums = sumsInOrder(chunks, threads);
        int total = 0;
        for(int n : sums) {
            total += n;
        }
        return total;
    }

    // 別スレッドで合計を出し、"合計 N円" という文字にして返す
    static String reportAsync(List<Expense> list) {
        if(list == null) throw new IllegalArgumentException("list must not be null");

        return CompletableFuture
            .supplyAsync(() -> {
                int total = 0;
                for(Expense e : list) {
                    total += e.amount();
                }
                return total;
            })
            .thenApply(n -> "合計 " + n + "円")
            .join();
    }

    // ========== ここから下は main（出題側で用意済み・触らなくてよい） ==========
    static int ok = 0, ng = 0;

    static void check(String label, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) { ok++; System.out.println("OK " + label + " : " + actual); }
        else { ng++; System.out.println("NG " + label + " : 期待=" + expected + " 実際=" + actual); }
    }

    interface Body { void run() throws Exception; }

    static void checkThrows(String label, Class<? extends Throwable> kind, Body body) {
        try {
            body.run();
            ng++; System.out.println("NG " + label + " : 例外が出なかった（期待=" + kind.getSimpleName() + "）");
        } catch (Throwable t) {
            if (kind.isInstance(t)) { ok++; System.out.println("OK " + label + " : " + t.getClass().getSimpleName()); }
            else { ng++; System.out.println("NG " + label + " : 期待=" + kind.getSimpleName() + " 実際=" + t.getClass().getSimpleName()); }
        }
    }

    public static void main(String[] args) throws Exception {
        List<Expense> week1 = List.of(
                new Expense("lunch", "food", 800),
                new Expense("train", "daily", 400));
        List<Expense> week2 = List.of(
                new Expense("book", "hobby", 1500));
        List<Expense> week3 = List.of(
                new Expense("cafe", "food", 500),
                new Expense("soap", "daily", 300),
                new Expense("snack", "food", 200));
        List<List<Expense>> month = List.of(week1, week2, week3);

        System.out.println("=== 区画A：自動照合 ===");
        check("A-1 sumsInOrder 3つ・2スレッド", List.of(1200, 1500, 1000), sumsInOrder(month, 2));
        check("A-2 sumsInOrder 1スレッドでも同じ順", List.of(1200, 1500, 1000), sumsInOrder(month, 1));
        check("A-3 sumsInOrder スレッドがかたまりより多い", List.of(1200, 1500, 1000), sumsInOrder(month, 8));
        check("A-4 sumsInOrder 空のかたまり→0", List.of(0, 1500), sumsInOrder(List.of(List.of(), week2), 2));
        check("A-5 sumsInOrder かたまり0個→空", List.of(), sumsInOrder(List.of(), 2));
        checkThrows("A-6 sumsInOrder null", IllegalArgumentException.class, () -> sumsInOrder(null, 2));
        checkThrows("A-7 sumsInOrder threads=0", IllegalArgumentException.class, () -> sumsInOrder(month, 0));
        List<List<Expense>> withNull = new ArrayList<>();
        withNull.add(week1);
        withNull.add(null);
        checkThrows("A-8 sumsInOrder 中に null", IllegalArgumentException.class, () -> sumsInOrder(withNull, 2));
        check("A-9 totalWithPool", 3700, totalWithPool(month, 3));
        check("A-10 totalWithPool 空", 0, totalWithPool(List.of(), 1));
        check("A-11 reportAsync", "合計 1200円", reportAsync(week1));
        check("A-12 reportAsync 空", "合計 0円", reportAsync(List.of()));
        checkThrows("A-13 reportAsync null", IllegalArgumentException.class, () -> reportAsync(null));
        System.out.println("区画A: OK=" + ok + " / NG=" + ng);

        System.out.println();
        System.out.println("=== 区画B：実行して、理由を1行で ===");
        // B-1：thenApply の戻り値を受け取らないと？
        CompletableFuture<Integer> cf = CompletableFuture.supplyAsync(() -> 1200);
        cf.thenApply(t -> "合計 " + t + "円");
        System.out.println("B-1: " + cf.join());
        // thenApplyは元のやつはかえないから変数で受け取らないと1200とだけでる

        // B-2：別スレッドの中で例外が起きたら、get() では何が飛んでくる？
        ExecutorService pool = Executors.newFixedThreadPool(1);
        try {
            Future<Integer> f = pool.submit(() -> {
                if (true) throw new IllegalArgumentException("bad amount");
                return 0;
            });
            f.get();
        } catch (ExecutionException e) {
            System.out.println("B-2: " + e.getClass().getSimpleName() + " / 原因=" + e.getCause());
        } finally {
            pool.shutdown();
        }
        // 別スレッドの中で起きた例外は、get() のときに ExecutionException に包まれて届く。元の IAE はその中に入っていて getCause() で取り出せる
    }
}
