public class InitPeek {
    static class Holder {
        static { System.out.println("static"); }
        Holder() { System.out.println("ctor"); }
    }
    public static void main(String[] args) {
        System.out.println("main start");
        new Holder();
        new Holder();
    }
}