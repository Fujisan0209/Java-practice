import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class WeekThreeBug {
    // 1行から [タグ] を全部取り出す（"[food][cafe]" → [food, cafe]）
    // (.*?)にして短くした
    static List<String> tags(String line) {
        Matcher m = Pattern.compile("\\[(.*?)\\]").matcher(line);
        List<String> result = new ArrayList<>();
        while (m.find()) {
            result.add(m.group(1));
        }
        return result;
    }

    // 1行から最初の「数字＋円」の数字を取り出す（無ければ IAE）
    // findとgroupはセットで使う
    static int amount(String line) {
        Matcher m = Pattern.compile("(\\d+)円").matcher(line);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        throw new IllegalArgumentException("no amount: " + line);
    }

    // タグ名と金額を「名前を6文字左寄せ|金額を6桁右寄せ」の1行にする
    // 変なところない
    static String row(String name, int value) {
        return String.format("%-6s|%6d", name, value);
    }

    public static void main(String[] args) throws IOException {
        String memo = """
            lunch 850円 [food]
              coffee 300円 [food][cafe]
            book 1500円 [hobby]
            """;
        Path file = Files.createTempDirectory("week3").resolve("memo.txt");
        Files.write(file, memo.lines().toList(), StandardCharsets.UTF_8);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        List<String> items = new ArrayList<>();
        Map<String, Integer> byTag = new LinkedHashMap<>();
        int total = 0;
        for (String line : lines) {
            items.add(line.strip().split(" ")[0]);
            int a = amount(line);
            for (String t : tags(line)) {
                byTag.merge(t, a, Integer::sum);
            }
            total += a;
        }
        System.out.println("items: " + items);
        for (Map.Entry<String, Integer> e : byTag.entrySet()) {
            System.out.println(row(e.getKey(), e.getValue()));
        }
        System.out.println("total: " + total);
    }
}