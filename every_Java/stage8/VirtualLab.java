import java.util.*;
import java.util.concurrent.*;

public class VirtualLab {
    
    record Job(String name, int waitMillis) {}

    static class Counter {
        private int count;
        
        synchronized void increment() { count++; }

        synchronized int get() { return count; }
    }

    // 1件の仕事をする
    static String runOne(Job job) throws InterruptedException { 
        if(job == null) throw new IllegalArgumentException("job must not be null");
        if(job.waitMillis() < 0) throw new IllegalArgumentException("waitMillis must not be negative");

        Thread.sleep(job.waitMillis());
        return job.name() + " done";
    }

    // 全部の仕事を仮想スレッドで同時に動かし、渡した順に結果を返す
    static List<String> runAllVirtual(List<Job> jobs) throws InterruptedException, ExecutionException {
        if(jobs == null) throw new IllegalArgumentException("jobs must not be null");
        for(Job j : jobs) { if(j == null) throw new IllegalArgumentException("jobs parts must not be null"); }

        try(ExecutorService ex = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> list = new LinkedList<>();
            List<String> result = new LinkedList<>();
            for(Job j : jobs) {
                Future<String> f = ex.submit(() -> runOne(j));
                list.add(f);
            }
            for(Future<String> f : list) {
                result.add(f.get());
            }
            return result;
        } 
    }

    // n 本の仮想スレッドで、1本につき1回 increment して、全員終わった後の数を返す
    static int countVirtual(int n) throws InterruptedException {
        if(n < 0) throw new IllegalArgumentException("n must be positive");

        Counter c = new Counter();
        List<Thread> threads = new ArrayList<>();

        for(int i = 0; i < n; i++) {
            Thread t = Thread.ofVirtual().start(() -> c.increment());
            threads.add(t);
        }
        for(Thread t : threads) {
            t.join();
        }
        return c.get();
    }

    // ===== ここから下は main（用意済み・書き換えなくてよい） =====
    static int ok = 0, ng = 0;
    static void check(String label, Object expected, Object actual) {
        if (Objects.equals(expected, actual)) { ok++; System.out.println("OK " + label); }
        else { ng++; System.out.println("NG " + label + "  期待=" + expected + "  実際=" + actual); }
    }
    interface Body { void run() throws Exception; }
    static void checkThrows(String label, Class<? extends Throwable> kind, Body b) {
        try { b.run(); ng++; System.out.println("NG " + label + "  例外が出なかった"); }
        catch (Throwable e) {
            if (kind.isInstance(e)) { ok++; System.out.println("OK " + label); }
            else { ng++; System.out.println("NG " + label + "  別の例外=" + e); }
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== 区画A ===");
        check("A-1 runOne", "a done", runOne(new Job("a", 10)));
        check("A-2 runOne 待ち0", "b done", runOne(new Job("b", 0)));
        checkThrows("A-3 runOne null", IllegalArgumentException.class, () -> runOne(null));
        checkThrows("A-4 runOne 負の待ち", IllegalArgumentException.class, () -> runOne(new Job("c", -1)));

        List<Job> three = List.of(new Job("slow", 300), new Job("mid", 100), new Job("fast", 10));
        check("A-5 渡した順", List.of("slow done", "mid done", "fast done"), runAllVirtual(three));
        check("A-6 空リスト", List.of(), runAllVirtual(List.of()));
        checkThrows("A-7 jobs null", IllegalArgumentException.class, () -> runAllVirtual(null));
        List<Job> withNull = new ArrayList<>(List.of(new Job("x", 10)));
        withNull.add(null);
        checkThrows("A-8 中に null", IllegalArgumentException.class, () -> runAllVirtual(withNull));

        List<Job> many = new ArrayList<>();
        for (int i = 0; i < 1000; i++) many.add(new Job("j" + i, 200));
        long t0 = System.nanoTime();
        List<String> r = runAllVirtual(many);
        long ms = (System.nanoTime() - t0) / 1_000_000;
        check("A-9 1000件の数", 1000, r.size());
        check("A-10 1000件の最後", "j999 done", r.get(999));
        check("A-11 1000件×200ms が2秒未満（同時に待てている）", true, ms < 2000);

        check("A-12 countVirtual 10000", 10000, countVirtual(10000));
        check("A-13 countVirtual 0", 0, countVirtual(0));
        checkThrows("A-14 countVirtual 負", IllegalArgumentException.class, () -> countVirtual(-1));

        System.out.println("OK=" + ok + " / NG=" + ng);

        System.out.println("=== 区画B ===");
        // B-1：固定4本のプールで 100件×100ms を流すと何ミリ秒？
        List<Job> hundred = new ArrayList<>();
        for (int i = 0; i < 100; i++) hundred.add(new Job("h" + i, 100));
        long s1 = System.nanoTime();
        try (ExecutorService four = Executors.newFixedThreadPool(4)) {
            List<Future<String>> fs = new ArrayList<>();
            for (Job j : hundred) fs.add(four.submit(() -> runOne(j)));
            for (Future<String> f : fs) f.get();
        }
        System.out.println("B-1 固定4本: " + (System.nanoTime() - s1) / 1_000_000 + " ms");
        long s2 = System.nanoTime();
        runAllVirtual(hundred);
        System.out.println("B-1 仮想スレッド: " + (System.nanoTime() - s2) / 1_000_000 + " ms");
        // 固定4本は同時に4件しか待てないので 100÷4＝25周×100ms＝約2500ms。仮想は100本が一斉に待つので1周＝約100ms

        // B-2：start を呼ばずに作るだけだと？
        Thread t = Thread.ofVirtual().unstarted(() -> System.out.println("B-2 走った"));
        System.out.println("B-2 isVirtual=" + t.isVirtual() + " / 状態=" + t.getState());
        // 作っただけなのでNEW
    }
}
