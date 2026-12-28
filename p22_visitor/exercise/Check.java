package p22_visitor.exercise;

import java.util.List;
import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    /** Thao tác mà Shop.java chưa từng biết: in nhãn. */
    private static class LabelPrinter implements ItemVisitor<String> {
        public String visitBook(Book book) {
            return "Sách: " + book.title();
        }

        public String visitFood(Food food) {
            return "Đồ ăn: " + food.name();
        }

        public String visitGadget(Gadget gadget) {
            return "Điện tử: " + gadget.name();
        }
    }

    private static final Item BOOK = new Book("Java", 200_000);
    private static final Item FOOD = new Food("Gạo", 100_000, 2_000);
    private static final Item GADGET = new Gadget("Chuột", 300_000);

    public static void main(String[] args) {
        System.out.println("Mức 1: tính thuế");
        check("Sách miễn thuế", 0L, () -> BOOK.accept(new TaxCalculator()));
        check("Thực phẩm 5%", 5_000L, () -> FOOD.accept(new TaxCalculator()));
        check("Đồ điện tử 10%", 30_000L, () -> GADGET.accept(new TaxCalculator()));

        System.out.println("Mức 2: giỏ hàng chạy được với thao tác chưa từng biết");
        check("Tổng thuế cả giỏ", 35_000L, () -> cart().sum(new TaxCalculator()));
        check("In nhãn từng món, đúng thứ tự",
                List.of("Sách: Java", "Đồ ăn: Gạo", "Điện tử: Chuột"),
                () -> cart().visitAll(new LabelPrinter()));
        check("Giỏ rỗng", 0L, () -> new Cart(List.of()).sum(new TaxCalculator()));

        System.out.println("Mức 3: thêm thao tác mới, không sửa loại hàng nào");
        check("Phí giao từng món", List.of(10_000L, 40_000L, 30_000L),
                () -> cart().visitAll(new ShippingCalculator()));
        check("Tổng phí giao", 80_000L, () -> cart().sum(new ShippingCalculator()));

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static Cart cart() {
        return new Cart(List.of(BOOK, FOOD, GADGET));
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
