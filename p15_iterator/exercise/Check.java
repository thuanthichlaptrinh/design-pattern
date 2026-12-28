package p15_iterator.exercise;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("Mức 1: duyệt một dãy số");
        check("Từ 1 đến 5", "1 2 3 4 5", () -> join(new Range(1, 5)));
        check("Chỉ có một số", "3", () -> join(new Range(3, 3)));
        check("Dãy rỗng", "", () -> join(new Range(5, 1)));

        System.out.println("Mức 2: giữ đúng quy ước của Iterator");
        check("Gọi hasNext() nhiều lần không làm nhảy phần tử", 1, () -> {
            Iterator<Integer> numbers = new Range(1, 5).iterator();
            numbers.hasNext();
            numbers.hasNext();
            return numbers.next();
        });
        check("Hai vòng lặp lồng nhau không ảnh hưởng nhau", "11 12 21 22", () -> {
            Range range = new Range(1, 2);
            StringBuilder result = new StringBuilder();
            for (int a : range) {
                for (int b : range) {
                    result.append(a).append(b).append(" ");
                }
            }
            return result.toString().trim();
        });
        check("Hết phần tử thì báo đúng lỗi", "NoSuchElementException",
                () -> nextAtEnd(new Range(1, 2)));

        System.out.println("Mức 3: duyệt cây");
        check("Cha trước con sau, con theo đúng thứ tự", "gốc a a1 a2 b", () -> join(sampleTree()));
        check("Cây chỉ có gốc", "gốc", () -> join(Tree.of("gốc")));
        check("Duyệt hết cây rồi thì báo đúng lỗi", "NoSuchElementException",
                () -> nextAtEnd(sampleTree()));

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static Tree sampleTree() {
        return Tree.of("gốc", Tree.of("a", Tree.of("a1"), Tree.of("a2")), Tree.of("b"));
    }

    /** Dừng sau 20 phần tử, phòng khi iterator chạy mãi không hết. */
    private static String join(Iterable<?> items) {
        StringBuilder result = new StringBuilder();
        int count = 0;
        for (Object item : items) {
            count++;
            if (count > 20) {
                return "chạy mãi không dừng: " + result;
            }
            result.append(item).append(" ");
        }
        return result.toString().trim();
    }

    private static String nextAtEnd(Iterable<?> items) {
        Iterator<?> iterator = items.iterator();
        for (int i = 0; i < 20 && iterator.hasNext(); i++) {
            iterator.next();
        }
        try {
            return "không báo lỗi: " + iterator.next();
        } catch (NoSuchElementException e) {
            return "NoSuchElementException";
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
