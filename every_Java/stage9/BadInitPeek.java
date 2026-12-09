public class BadInitPeek {
    static class Broken {
        static int value = 10 / 0;
    }

    public static void main(String[] args) {
        for (int i = 1; i <= 2; i++) {
            try {
                System.out.println(Broken.value);
            } catch (Throwable e) {
                System.out.println(i + "回目: " + e.getClass().getSimpleName());
            }
        }
    }
}