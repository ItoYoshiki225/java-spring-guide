import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ガイド 第2章「Javaの基本文法」のサンプル。
 * 実行方法（JDK 11以降）：java examples/ch02_basics/Basics.java
 */
public class Basics {

    public static void main(String[] args) {
        System.out.println("Hello, Java!");

        variables();
        controlFlow();
        System.out.println("Calc.add(1, 2) = " + add(1, 2));
        collections();
        exceptions();
    }

    // ---------- 変数と型 ----------
    static void variables() {
        System.out.println("\n== 変数と型 ==");
        int age = 30;
        long id = 10_000_000_000L;
        double rate = 0.1;
        boolean ok = true;
        char c = 'A';
        String name = "山田";
        var list = new ArrayList<String>(); // 型推論

        System.out.println(age + " " + id + " " + rate + " " + ok + " " + c + " " + name + " " + list);

        // 小数の誤差：金額は BigDecimal を使う
        System.out.println("0.1 + 0.2 (double)     = " + (0.1 + 0.2));
        System.out.println("0.1 + 0.2 (BigDecimal) = " + new BigDecimal("0.1").add(new BigDecimal("0.2")));

        // 文字列の比較は equals
        String a = new String("abc");
        System.out.println("a == \"abc\"      : " + (a == "abc"));      // false（別オブジェクト）
        System.out.println("\"abc\".equals(a) : " + "abc".equals(a));   // true（中身が同じ）
    }

    // ---------- 制御構文 ----------
    static void controlFlow() {
        System.out.println("\n== 制御構文 ==");
        int score = 85;

        if (score >= 80) {
            System.out.println("合格");
        } else {
            System.out.println("不合格");
        }

        String rank = switch (score / 10) {
            case 10, 9 -> "A";
            case 8 -> "B";
            default -> "C";
        };
        System.out.println("ランク: " + rank);

        for (int i = 0; i < 3; i++) {
            System.out.print(i + " ");
        }
        System.out.println();
        for (String s : List.of("a", "b")) {
            System.out.print(s + " ");
        }
        System.out.println();
    }

    // ---------- メソッド ----------
    static int add(int a, int b) {
        return a + b;
    }

    // ---------- コレクション ----------
    static void collections() {
        System.out.println("\n== コレクション ==");
        List<String> names = new ArrayList<>();
        names.add("佐藤");
        names.add("鈴木");

        Map<String, Integer> stock = new HashMap<>();
        stock.put("apple", 10);
        int n = stock.get("apple");
        System.out.println("names=" + names + ", apple=" + n);

        List<String> result = names.stream()
                .filter(s -> s.startsWith("佐"))
                .map(s -> s + "さん")
                .toList();
        System.out.println("Stream結果: " + result); // [佐藤さん]
    }

    // ---------- 例外処理 ----------
    static void exceptions() {
        System.out.println("\n== 例外処理 ==");
        try {
            int x = Integer.parseInt("abc");
            System.out.println(x);
        } catch (NumberFormatException e) {
            System.out.println("数値変換エラー: " + e.getMessage());
        } finally {
            System.out.println("finally は必ず実行される");
        }

        // try-with-resources：自動でクローズされる
        try {
            Path tmp = Files.createTempFile("guide", ".txt");
            Files.writeString(tmp, "一行目\n二行目");
            try (var reader = Files.newBufferedReader(tmp)) {
                System.out.println("読み込み: " + reader.readLine());
            }
            Files.delete(tmp);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
