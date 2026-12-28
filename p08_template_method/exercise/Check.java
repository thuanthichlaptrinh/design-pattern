package p08_template_method.exercise;

import java.util.List;
import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    /** Đồ uống mà Beverages.java chưa từng biết. */
    private static class MilkTea extends BeverageMaker {
        protected String brew() {
            return "Nấu trà sữa";
        }

        @Override
        protected List<String> toppings() {
            return List.of("trân châu", "thạch");
        }
    }

    /** Không ghi đè hook. */
    private static class Matcha extends BeverageMaker {
        protected String brew() {
            return "Đánh bột trà";
        }
    }

    public static void main(String[] args) {
        System.out.println("Mức 1: hai loại đồ uống");
        check("Trà có thêm chanh", List.of("Đun nước", "Ngâm trà", "Rót ra cốc", "Thêm chanh"),
                () -> new Tea().make());
        check("Cà phê đen không có topping", List.of("Đun nước", "Lọc cà phê", "Rót ra cốc"),
                () -> new BlackCoffee().make());

        System.out.println("Mức 2: quy trình chạy được với đồ uống nó chưa từng biết");
        check("Trà sữa có hai topping, đúng thứ tự",
                List.of("Đun nước", "Nấu trà sữa", "Rót ra cốc", "Thêm trân châu", "Thêm thạch"),
                () -> new MilkTea().make());
        check("Không ghi đè hook thì không có topping",
                List.of("Đun nước", "Đánh bột trà", "Rót ra cốc"), () -> new Matcha().make());

        System.out.println("Mức 3: cùng quy trình, viết theo kiểu Strategy");
        check("Trà gừng bằng lambda", List.of("Đun nước", "Hãm gừng", "Rót ra cốc", "Thêm mật ong"),
                () -> new RecipeMaker(() -> "Hãm gừng", List.of("mật ong")).make());
        check("Không có topping", List.of("Đun nước", "Hãm gừng", "Rót ra cốc"),
                () -> new RecipeMaker(() -> "Hãm gừng", List.of()).make());

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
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
