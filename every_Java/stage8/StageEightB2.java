import java.util.concurrent.*;

public class StageEightB2 {
    public static void main(String[] args) throws Exception {
        try (ExecutorService ex = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<Integer> f = ex.submit(() -> {
                if (true) throw new IllegalStateException("budget over");
                return 1;
            });
            try {
                System.out.println(f.get());
            } catch (ExecutionException e) {
                System.out.println("catch: " + e.getClass().getSimpleName());
                System.out.println("cause: " + e.getCause());
            }
        }
    }
}