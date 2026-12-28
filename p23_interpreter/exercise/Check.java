package p23_interpreter.exercise;

import java.util.Map;
import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    /** Loại biểu thức mà Calculator.java chưa từng biết: đổi dấu. */
    private record Negate(Expression inner) implements Expression {
        public int interpret(Map<String, Integer> variables) {
            return -inner.interpret(variables);
        }
    }

    public static void main(String[] args) {
        System.out.println("Mức 1: số, cộng và nhân");
        check("Một số", 7, () -> new Num(7).interpret(Map.of()));
        check("2 + 3 * 4", 14, () -> new Add(new Num(2),
                new Multiply(new Num(3), new Num(4))).interpret(Map.of()));
        check("(2 + 3) * 4", 20, () -> new Multiply(
                new Add(new Num(2), new Num(3)), new Num(4)).interpret(Map.of()));

        System.out.println("Mức 2: biến và biểu thức chưa từng biết");
        check("Một biểu thức, tính với nhiều giá trị của x", "11, 21", () -> {
            Expression formula = new Add(new Multiply(new Num(2), new Var("x")), new Num(1));
            return formula.interpret(Map.of("x", 5)) + ", " + formula.interpret(Map.of("x", 10));
        });
        check("Biến không có giá trị thì báo lỗi", "bị từ chối",
                () -> tryRun(() -> new Var("y").interpret(Map.of("x", 5))));
        check("Ghép với phép đổi dấu", -5,
                () -> new Add(new Num(5), new Negate(new Num(10))).interpret(Map.of()));

        System.out.println("Mức 3: đọc biểu thức từ chuỗi");
        check("\"2 3 4 * +\"", 14, () -> PostfixParser.parse("2 3 4 * +").interpret(Map.of()));
        check("\"2 3 + 4 *\"", 20, () -> PostfixParser.parse("2 3 + 4 *").interpret(Map.of()));
        check("Đúng thứ tự trái phải", new Add(new Var("x"), new Num(1)),
                () -> PostfixParser.parse("x 1 +"));
        check("Viết thiếu số", "bị từ chối", () -> tryRun(() -> PostfixParser.parse("2 +")));
        check("Viết thiếu phép tính", "bị từ chối", () -> tryRun(() -> PostfixParser.parse("2 3")));

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static String tryRun(Supplier<Object> action) {
        try {
            return "không bị từ chối: " + action.get();
        } catch (IllegalArgumentException e) {
            return "bị từ chối";
        }
    }

    private static void check(String name, Object expected, Supplier<Object> actual) {
        total++;
        try {
            Object value = actual.get();
            if (expected.equals(value)) {
                passed++;
                System.out.println("  ✓ " + name);
            } else {
                System.out.println("  ✗ " + name + ": cần " + expected + ", nhận được " + value);
            }
        } catch (UnsupportedOperationException e) {
            System.out.println("  ✗ " + name + ": chưa làm " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("  ✗ " + name + ": lỗi " + e);
        }
    }
}
