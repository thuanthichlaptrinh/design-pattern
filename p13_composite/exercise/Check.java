package p13_composite.exercise;

import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    /** Món mà Cart.java chưa từng biết: thẻ quà tặng, không tính là sản phẩm. */
    private static class GiftCard implements CartItem {
        public long price() {
            return 500;
        }

        public int count() {
            return 0;
        }
    }

    public static void main(String[] args) {
        System.out.println("Mức 1: món lẻ và combo một tầng");
        check("Giá món lẻ", 1000L, () -> new Product(1000).price());
        check("Combo giảm 10%", 2700L, () -> drinkCombo().price());
        check("Đếm số món trong combo", 2, () -> drinkCombo().count());
        check("Combo rỗng giá 0", 0L, () -> new Combo().price());

        System.out.println("Mức 2: combo lồng nhau và món chưa từng biết");
        check("Combo trong combo được giảm hai lần", 6930L,
                () -> new Combo().add(drinkCombo()).add(new Product(5000)).price());
        check("Đếm qua nhiều tầng", 4,
                () -> new Combo().add(new Combo().add(drinkCombo()).add(new Product(1)))
                        .add(new Product(1)).count());
        check("Combo có thẻ quà tặng", "1350, 1", () -> {
            Combo combo = new Combo().add(new Product(1000)).add(new GiftCard());
            return combo.price() + ", " + combo.count();
        });

        System.out.println("Mức 3: không cho tạo vòng lặp");
        check("Tìm thấy món nằm sâu bên trong", "true, false", () -> {
            Product product = new Product(1000);
            Combo outer = new Combo().add(new Combo().add(product));
            return outer.contains(product) + ", " + outer.contains(new Product(1000));
        });
        check("Combo không chứa được chính nó", "bị từ chối", () -> {
            Combo combo = new Combo();
            return tryAdd(combo, combo);
        });
        check("Combo con không chứa được combo cha", "bị từ chối", () -> {
            Combo child = new Combo();
            Combo parent = new Combo().add(new Combo().add(child));
            return tryAdd(child, parent);
        });

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static Combo drinkCombo() {
        return new Combo().add(new Product(1000)).add(new Product(2000));
    }

    private static String tryAdd(Combo combo, CartItem item) {
        combo.contains(item); // báo "chưa làm" ngay tại đây nếu thiếu TODO 4
        try {
            combo.add(item);
            return "không bị từ chối";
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
