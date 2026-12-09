public class CatchPeek {
    static int deep(int n) { return deep(n + 1) + 1; }
    public static void main(String[] args) {
        try {
            deep(0);
        } catch (Exception e) {
            System.out.println("caught: " + e);
        }
        System.out.println("end");
    }
}