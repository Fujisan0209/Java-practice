public class ChainPeek {
    public static void main(String[] args) {
        String s = "lunch";
        s.toUpperCase();
        System.out.println(s);

        BuilderLab.Expense.Builder b = BuilderLab.Expense.builder("ランチ", 800);
        b.category("food");
        System.out.println(b.build());
    }
}
// B-1: String の toUpperCase は自分を変えずに新しい String を返すので、捨てると s は "lunch" のまま。Builder の category は自分自身を書き換えてから this を返すので、捨てても b の中は "food" になっている