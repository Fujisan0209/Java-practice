import java.util.*;
import java.util.concurrent.*;

public class StageEightLab {
    
    record Expense(String name, String category, int amount) {}

    // 項目別の合計表
    static class Tally {
        private final Map<String, Integer> totals = new TreeMap<>();

        // mapに追加
        synchronized void add(Expense e) {
            if(e == null) throw new IllegalArgumentException("e must not be null");

            if(totals.containsKey(e.category())) {
                totals.put(e.category(), totals.get(e.category()) + e.amount());
            } else {
                totals.put(e.category(), e.amount());
            }
        }

        // 項目の合計を返す
        synchronized int totalOf(String category) { return totals.getOrDefault(category, 0); }

        // 今の合計表の写し（写真）を返す
        synchronized Map<String, Integer> snapshot() { return new TreeMap<>(totals); }
    }

    // list を threads 個のかたまりに分け、かたまりごとに Thread を1本立てて、1つの Tally に集計する
    static Tally tallyWithThreads(List<Expense> list, int threads) throws InterruptedException {
        if(list == null) throw new IllegalArgumentException("list must not be null");
        for(Expense e : list) {
            if(e == null) throw new IllegalArgumentException("e must not be null");
        }
        if(threads <= 0) throw new IllegalArgumentException("threads must be positive");

        Tally t = new Tally();
        int size = (list.size() + threads - 1) / threads;
        List<Thread> workers = new ArrayList<>();

        for(int i = 0; i < threads; i++) {
            int from = Math.min(list.size(), i * size);
            int to = Math.min(list.size(), from + size);
            Thread worker = new Thread(() -> {
                for(int k = from; k < to; k++) {
                    t.add(list.get(k));
                }
            });
            workers.add(worker);
            worker.start();
        }

        for(Thread w : workers) {
            w.join();
        }
        return t;
    }

    // 仮想スレッドに1件ずつ「金額を返す仕事」を出し、全部の合計を返す
    static int totalWithVirtual(List<Expense> list) throws InterruptedException, ExecutionException {
        if(list == null) throw new IllegalArgumentException("list must not be null");
        for(Expense e : list) {
            if(e == null) throw new IllegalArgumentException("e must not be null");
        }

        try(ExecutorService ex = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Integer>> futures = new LinkedList<>();
            for(Expense e : list) {
                Future<Integer> f = ex.submit(() -> e.amount());
                futures.add(f);
            }

            int total = 0;
            for(Future<Integer> f : futures) {
                total += f.get();
            }
            return total;
        }
    }

    // 合計の計算を別スレッドに任せ、「"total=" + 合計 + "yen"」という文字が後で届く約束（CompletableFuture）を返す
    static CompletableFuture<String> reportAsync(List<Expense> list) {
        if(list == null) throw new IllegalArgumentException("list must not be null");
        for(Expense e : list) {
            if(e == null) throw new IllegalArgumentException("e must not be null");
        }

        return CompletableFuture
            .supplyAsync(() -> {
                return list.stream()
                    .mapToInt(e -> e.amount())
                    .sum();
            })
            .thenApply(n -> "total=" + n + "yen");
    }

    // ===== ここから下は出題側が用意（本人は書かない） =====
    static int ok = 0, ng = 0;

    static void check(String label, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) { ok++; System.out.println("OK " + label); }
        else { ng++; System.out.println("NG " + label + " 期待=" + expected + " 実際=" + actual); }
    }

    interface Body { void run() throws Exception; }

    static void checkThrows(String label, Class<? extends Throwable> kind, Body body) {
        try {
            body.run();
            ng++; System.out.println("NG " + label + " 例外が出なかった");
        } catch (Throwable t) {
            if (kind.isInstance(t)) { ok++; System.out.println("OK " + label); }
            else { ng++; System.out.println("NG " + label + " 期待=" + kind.getSimpleName() + " 実際=" + t); }
        }
    }

    static List<Expense> many(int n) {
        List<Expense> out = new ArrayList<>();
        String[] cats = {"food", "book", "cafe"};
        for (int i = 0; i < n; i++) out.add(new Expense("e" + i, cats[i % 3], 1));
        return out;
    }

    public static void main(String[] args) throws Exception {
        List<Expense> list = List.of(
                new Expense("lunch", "food", 800),
                new Expense("novel", "book", 1200),
                new Expense("coffee", "cafe", 450),
                new Expense("dinner", "food", 1500),
                new Expense("manga", "book", 600));

        // --- Tally ---
        Tally t0 = new Tally();
        t0.add(list.get(0));
        t0.add(list.get(3));
        check("A-1 Tally add→totalOf(food)", 2300, t0.totalOf("food"));
        check("A-2 Tally 無い項目は0", 0, t0.totalOf("game"));
        Map<String, Integer> snap = t0.snapshot();
        t0.add(list.get(0));
        check("A-3 snapshot は写し（後の add が届かない）", 2300, snap.get("food"));

        // --- tallyWithThreads ---
        Tally t1 = tallyWithThreads(list, 2);
        check("A-4 threads=2 の合計表", "{book=1800, cafe=450, food=2300}", t1.snapshot().toString());
        Tally t2 = tallyWithThreads(list, 10);
        check("A-5 threads が件数より多い", "{book=1800, cafe=450, food=2300}", t2.snapshot().toString());
        check("A-6 空リスト", "{}", tallyWithThreads(List.of(), 3).snapshot().toString());
        Tally big = tallyWithThreads(many(300_000), 8);
        check("A-7 30万件・8本（競合しない）", 100_000, big.totalOf("food"));
        checkThrows("A-8 list が null", IllegalArgumentException.class, () -> tallyWithThreads(null, 2));
        checkThrows("A-9 threads=0", IllegalArgumentException.class, () -> tallyWithThreads(list, 0));
        List<Expense> withNull = new ArrayList<>(list);
        withNull.add(null);
        checkThrows("A-10 中に null", IllegalArgumentException.class, () -> tallyWithThreads(withNull, 2));

        // --- totalWithVirtual ---
        check("A-11 仮想スレッドで合計", 4550, totalWithVirtual(list));
        check("A-12 空リストは0", 0, totalWithVirtual(List.of()));
        check("A-13 1万件", 10_000, totalWithVirtual(many(10_000)));
        checkThrows("A-14 中に null", IllegalArgumentException.class, () -> totalWithVirtual(withNull));

        // --- reportAsync ---
        check("A-15 reportAsync", "total=4550yen", reportAsync(list).join());
        check("A-16 空リスト", "total=0yen", reportAsync(List.of()).join());
        checkThrows("A-17 null はその場で IAE（join 前）", IllegalArgumentException.class, () -> reportAsync(null));

        System.out.println("OK=" + ok + " NG=" + ng);
    }
}
