package p05_decorator.exercise;

import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    /** Nguồn mà TextSource.java chưa từng biết, có đếm số lần bị đọc. */
    private static class CountingSource implements TextSource {
        int reads = 0;

        public String read() {
            reads++;
            return " lần " + reads + " ";
        }
    }

    public static void main(String[] args) {
        System.out.println("Mức 1: từng lớp vỏ");
        check("Bỏ khoảng trắng", "xin chào", () -> new TrimSource(new PlainText("  xin chào  ")).read());
        check("Thêm ngoặc", "[xin chào]", () -> new BracketSource(new PlainText("xin chào")).read());

        System.out.println("Mức 2: vỏ bọc vỏ");
        check("Ngoặc nằm ngoài", "[xin chào]",
                () -> new BracketSource(new TrimSource(new PlainText("  xin chào  "))).read());
        check("Ngoặc nằm trong thì khoảng trắng còn nguyên", "[  xin chào  ]",
                () -> new TrimSource(new BracketSource(new PlainText("  xin chào  "))).read());
        check("Bọc hai lần cùng một loại vỏ", "[[a]]",
                () -> new BracketSource(new BracketSource(new PlainText("a"))).read());
        check("Bọc nguồn chưa từng biết", "[lần 1]",
                () -> new BracketSource(new TrimSource(new CountingSource())).read());

        System.out.println("Mức 3: vỏ nhớ kết quả");
        check("Đọc ba lần, nguồn gốc chỉ bị đọc một lần", 1, () -> {
            CountingSource source = new CountingSource();
            TextSource cached = new CachedSource(source);
            cached.read();
            cached.read();
            cached.read();
            return source.reads;
        });
        check("Lần đọc sau vẫn đúng nội dung", "[ lần 1 ]", () -> {
            TextSource cached = new CachedSource(new BracketSource(new CountingSource()));
            cached.read();
            return cached.read();
        });
        check("Chưa ai đọc thì chưa chạm tới nguồn gốc", 0, () -> {
            CountingSource source = new CountingSource();
            TextSource cached = new CachedSource(source);
            int before = source.reads;
            cached.read(); // để bài này không đạt khi chưa làm TODO 3
            return before;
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
