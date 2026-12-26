package p01_strategy.exercise;

import java.util.function.LongSupplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("Mức 1: các cách giảm giá");
        check("Không giảm", 200_000, () -> new Cart(200_000, new NoDiscount()).total());
        check("Giảm 10%", 180_000, () -> new Cart(200_000, new PercentDiscount(10)).total());
        check("Giảm 50.000", 150_000, () -> new Cart(200_000, new FixedDiscount(50_000)).total());
        check("Giảm nhiều hơn giá gốc thì trả 0", 0,
                () -> new Cart(30_000, new FixedDiscount(50_000)).total());
        check("Đổi cách giảm giá lúc chạy", 180_000, () -> {
            Cart cart = new Cart(200_000, new NoDiscount());
            cart.setDiscount(new PercentDiscount(10));
            return cart.total();
        });

        System.out.println("Mức 2: Cart chạy được với cách giảm giá nó chưa từng biết");
        check("Đồng giá 99.000", 99_000, () -> new Cart(200_000, price -> 99_000).total());
        check("Cách giảm giá mới trả về số âm thì vẫn là 0", 0,
                () -> new Cart(200_000, price -> -1).total());

        System.out.println("Mức 3: chọn theo mã");
        check("Mã SALE10", 180_000, () -> new Cart(200_000, DiscountCodes.find("SALE10")).total());
        check("Mã GIAM50K", 150_000, () -> new Cart(200_000, DiscountCodes.find("GIAM50K")).total());
        check("Mã không tồn tại thì không giảm", 200_000,
                () -> new Cart(200_000, DiscountCodes.find("KHONG_CO")).total());

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static void check(String name, long expected, LongSupplier actual) {
        total++;
        try {
            long value = actual.getAsLong();
            if (value == expected) {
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
