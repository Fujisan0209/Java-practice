import java.util.*;

public class ThreadLab {
    static class Counter {
        private int count;

        // カウンタをⅠ増やす
        synchronized void increment() { count++; }

        // countを返す
        int get() { return count; }
    }

    // スレッドを threads 本作り、それぞれに increment を times 回呼ばせて、最後の回数を返す
    static int countWithThreads(int threads, int times) throws InterruptedException {
        if(threads <= 0) throw new IllegalArgumentException("threads must be positive");
        if(times < 0) throw new IllegalArgumentException("times must not be negative");

        Counter c = new Counter();
        List<Thread> list = new LinkedList<>();

        Runnable job = () -> {
            for(int i = 0; i < times; i++) {
                c.increment();
            }
        };
        for(int i = 0; i < threads; i++) {
            Thread t = new Thread(job);
            t.start();
            list.add(t);
        }

        for(Thread t : list) { t.join(); }

        return c.get();
    }

    // int 配列の合計を、前半と後半の2スレッドで分けて計算する
    static long sumInParallel(int[] array) throws InterruptedException {
        if(array == null) throw new IllegalArgumentException("array must not be null");

        long[] result = new long[2];
        int mid = array.length / 2;

        Runnable job1 = () -> {
            long total = 0;
            for(int i = 0; i < mid; i++) {
                total += array[i];
            }
            result[0] = total;
        };
        Runnable job2 = () -> {
            long total = 0;
            for(int i = mid; i < array.length; i++) {
                total += array[i];
            }
            result[1] = total;
        };

        Thread t1 = new Thread(job1);
        Thread t2 = new Thread(job2);
        t1.start(); t2.start();
        t1.join(); t2.join();

        return result[0] + result[1];
    }
    // ===== ここから main =====

    // 例外を投げるかもしれない「試したい1行」を入れる箱
    interface Body {
        void run() throws Exception;
    }

    // 期待値と実際の値を比べて OK / NG を表示する
    static void check(String label, long expected, long actual) {
        String mark = (expected == actual) ? "OK" : "NG";
        System.out.println(mark + " " + label + " 期待=" + expected + " 実際=" + actual);
    }

    // body を実行して、実行時例外が出れば OK、出なければ NG を表示する
    static void checkThrows(String label, Body body) {
        try {
            body.run();
            System.out.println("NG " + label + " 例外が出なかった");
        } catch (RuntimeException e) {
            System.out.println("OK " + label + " " + e.getClass().getSimpleName());
        } catch (Exception e) {
            System.out.println("NG " + label + " 想定外の例外 " + e);
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("--- 区画A countWithThreads ---");
        check("A-1 (4, 10000)", 40000, countWithThreads(4, 10000));
        check("A-2 (1, 5)", 5, countWithThreads(1, 5));
        check("A-3 (3, 0)", 0, countWithThreads(3, 0));
        checkThrows("A-4 (0, 10)", () -> countWithThreads(0, 10));
        checkThrows("A-5 (2, -1)", () -> countWithThreads(2, -1));

        System.out.println("--- 区画A sumInParallel ---");
        check("A-6 {1,2,3,4,5}", 15, sumInParallel(new int[]{1, 2, 3, 4, 5}));
        check("A-7 {}", 0, sumInParallel(new int[]{}));
        check("A-8 {7}", 7, sumInParallel(new int[]{7}));
        int[] big = new int[100000];
        for (int i = 0; i < big.length; i++) {
            big[i] = i + 1;
        }
        check("A-9 1〜100000", 5000050000L, sumInParallel(big));
        checkThrows("A-10 null", () -> sumInParallel(null));
    }
}
