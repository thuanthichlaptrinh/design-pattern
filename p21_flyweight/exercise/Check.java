package p21_flyweight.exercise;

import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("Mức 1: dùng lại kiểu chữ");
        check("Cùng thông số thì cùng một object", true, () -> {
            StyleFactory styles = new StyleFactory();
            return styles.get("Arial", 12, false) == styles.get("Arial", 12, false);
        });
        check("Khác một thông số là kiểu khác", 4, () -> {
            StyleFactory styles = new StyleFactory();
            styles.get("Arial", 12, false);
            styles.get("Arial", 12, true);
            styles.get("Arial", 14, false);
            styles.get("Times", 12, false);
            return styles.size();
        });
        check("Không nhầm \"Arial1\" cỡ 2 với \"Arial\" cỡ 12", 2, () -> {
            StyleFactory styles = new StyleFactory();
            styles.get("Arial1", 2, false);
            styles.get("Arial", 12, false);
            return styles.size();
        });

        System.out.println("Mức 2: văn bản dài, ít kiểu chữ");
        check("Nội dung đúng thứ tự", "Xin chào", () -> {
            Document document = new Document(new StyleFactory());
            document.append("Xin ", "Arial", 12, false);
            document.append("chào", "Arial", 12, true);
            return document.toString();
        });
        check("30.000 ký tự chỉ cần 2 kiểu chữ", "30000 ký tự, 2 kiểu", () -> {
            StyleFactory styles = new StyleFactory();
            Document document = new Document(styles);
            for (int i = 0; i < 10_000; i++) {
                document.append("a", "Arial", 12, false);
                document.append("bc", "Arial", 12, true);
            }
            return document.length() + " ký tự, " + styles.size() + " kiểu";
        });

        System.out.println("Mức 3: sửa một ký tự mà không ảnh hưởng ký tự khác");
        check("Chỉ ký tự được chọn đậm lên", "abc: false true false", () -> {
            Document document = new Document(new StyleFactory());
            document.append("abc", "Arial", 12, false);
            document.makeBold(1);
            return document + ": " + document.styleAt(0).bold() + " "
                    + document.styleAt(1).bold() + " " + document.styleAt(2).bold();
        });
        check("Kiểu mới cũng được dùng chung", "true, 2 kiểu", () -> {
            StyleFactory styles = new StyleFactory();
            Document document = new Document(styles);
            document.append("abc", "Arial", 12, false);
            document.makeBold(0);
            document.makeBold(2);
            return (document.styleAt(0) == document.styleAt(2)) + ", " + styles.size() + " kiểu";
        });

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
