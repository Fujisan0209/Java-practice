public class DeepPeek {
    static int depth = 0;
    static void dive() { depth++; dive(); }   // 終わりのない再帰
    public static void main(String[] args) {
        try { dive(); }
        catch (StackOverflowError e) { System.out.println("深さ " + depth + " で止まった"); }
    }
}
// B-2: StackOverflowError。dive() が自分を呼ぶたびにスタックへ作業机が1つ積まれ、28373段で積める高さの上限に達した