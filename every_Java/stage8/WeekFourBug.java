import java.util.*;
import java.util.concurrent.*;

// 1週間の支出を、スレッドを使って集計して表示するプログラム
public class WeekFourBug {

    // 合計を入れる箱（2本のスレッドから同時に足される）
    static class Tally {
        private long total = 0;

        // amount を合計に足す（同時に呼ばれても壊れないよう synchronized）
        synchronized void add(int amount) {
            total += amount;
        }

        // 今の合計を返す
        synchronized long total() {
            return total;
        }
    }

    // 配列を前半・後半に分け、2本のスレッドで手分けして合計する
    static long totalWithTwoThreads(int[] amounts) throws InterruptedException {
        Tally tally = new Tally();
        int mid = amounts.length / 2;
        Thread first = new Thread(() -> {
            for (int i = 0; i < mid; i++) tally.add(amounts[i]);
        });
        Thread second = new Thread(() -> {
            for (int i = mid; i < amounts.length; i++) tally.add(amounts[i]);
        });
        first.start();
        second.start();
        first.join();
        second.join();
        return tally.total();
    }

    // 各日の金額に税10%を足した値を、仮想スレッドで1日1タスクとして計算し、渡した順に返す
    static List<Integer> withTaxVirtual(int[] amounts) throws Exception {
        List<Future<Integer>> futures = new ArrayList<>();
        try (ExecutorService ex = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int a : amounts) {
                futures.add(ex.submit(() -> a * 110 / 100));
            }
        }
        List<Integer> result = new ArrayList<>();
        for (int i = 0; i < futures.size(); i++) {
            result.add(futures.get(i).get());
        }
        return result;
    }

    // 合計から報告の文字列を別スレッドで作り、[ ] で囲んで返す
    static String reportAsync(long total) {
        return CompletableFuture
            .supplyAsync(() -> "total=" + total)
            .thenApply(s -> "[" + s + "]")
            .join();
    }

    public static void main(String[] args) throws Exception {
        int[] week = {1200, 800, 450, 3000, 600, 1500, 950};
        long total = totalWithTwoThreads(week);
        System.out.println("合計: " + total);  // 両方とも前半を計算していた
        System.out.println("税込: " + withTaxVirtual(week));  // forのどこまでかが <= .length になっていてリストの範囲外になっていた
        System.out.println("報告: " + reportAsync(total));  // それぞれを分けていて、戻り値を捨てていた
                                                           // thenApply は f を書き換えず、[ ] 付きの新しい Future を返す。それを捨てて元の f を join していた
    }
}