package p04_builder.exercise;

import java.util.List;
import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("Mức 1: dựng bánh từng bước");
        check("Chỉ có thông tin bắt buộc", "SMALL [] ()",
                () -> describe(Pizza.builder(Size.SMALL).build()));
        check("Gọi nối tiếp nhiều bước", "LARGE [Nấm, Phô mai] (ít cay)",
                () -> describe(Pizza.builder(Size.LARGE)
                        .topping("Nấm").topping("Phô mai").note("ít cay").build()));
        check("Đúng 5 topping vẫn được", 5, () -> withToppings(5).build().toppings().size());
        check("6 topping bị từ chối", "bị từ chối", () -> {
            Pizza.Builder builder = withToppings(6);
            try {
                builder.build();
                return "không bị từ chối";
            } catch (IllegalStateException e) {
                return "bị từ chối";
            }
        });

        System.out.println("Mức 2: bánh đã tạo thì không đổi nữa");
        check("Dùng tiếp builder không làm đổi bánh cũ", List.of("Nấm"), () -> {
            Pizza.Builder builder = Pizza.builder(Size.SMALL).topping("Nấm");
            Pizza first = builder.build();
            builder.topping("Hành").build();
            return first.toppings();
        });
        check("Không sửa được bánh qua toppings()", List.of("Nấm"), () -> {
            Pizza pizza = Pizza.builder(Size.SMALL).topping("Nấm").build();
            try {
                pizza.toppings().add("Hành");
            } catch (UnsupportedOperationException e) {
                // danh sách chỉ đọc: đúng ý
            }
            return pizza.toppings();
        });

        System.out.println("Mức 3: tạo bản gần giống");
        check("toBuilder() giữ đủ giá trị cũ", "LARGE [Nấm] (ít cay)",
                () -> describe(sample().toBuilder().build()));
        check("Sửa bản mới, bản gốc giữ nguyên", "LARGE [Nấm] (ít cay)", () -> {
            Pizza original = sample();
            original.toBuilder().topping("Hành").note("").build();
            return describe(original);
        });

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static Pizza sample() {
        return Pizza.builder(Size.LARGE).topping("Nấm").note("ít cay").build();
    }

    private static Pizza.Builder withToppings(int count) {
        Pizza.Builder builder = Pizza.builder(Size.MEDIUM);
        for (int i = 1; i <= count; i++) {
            builder.topping("Topping " + i);
        }
        return builder;
    }

    private static String describe(Pizza pizza) {
        return pizza.size() + " " + pizza.toppings() + " (" + pizza.note() + ")";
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
