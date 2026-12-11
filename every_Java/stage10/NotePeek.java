public class NotePeek {
    public static void main(String[] args) {
        BuilderLab.Expense water = BuilderLab.Expense.builder("水", 0).build();
        System.out.println(water);
        System.out.println(water.toBuilder().category("drink").build());
    }
}