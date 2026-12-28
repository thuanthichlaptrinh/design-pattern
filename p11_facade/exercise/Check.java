package p11_facade.exercise;

import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("Mức 1: đặt hàng thành công");
        check("Trả về mã vận đơn, trừ hàng và trừ tiền", "Thành công: VD-1, còn 1 món, 700 đồng",
                () -> placeOrder(2, 1000, 300, "Hà Nội"));
        check("Mua hết sạch tiền vẫn được", "Thành công: VD-1, còn 0 món, 0 đồng",
                () -> placeOrder(1, 300, 300, "Hà Nội"));

        System.out.println("Mức 2: thất bại giữa chừng");
        check("Hết hàng thì không trừ tiền", "Thất bại: Hết hàng, còn 0 món, 1000 đồng",
                () -> placeOrder(0, 1000, 300, "Hà Nội"));
        check("Không đủ tiền thì trả hàng lại kho", "Thất bại: Không đủ tiền, còn 2 món, 100 đồng",
                () -> placeOrder(2, 100, 300, "Hà Nội"));

        System.out.println("Mức 3: lỗi ở bước cuối");
        check("Không giao được thì hoàn tiền và trả hàng",
                "Thất bại: Thiếu địa chỉ, còn 2 món, 1000 đồng",
                () -> placeOrder(2, 1000, 300, ""));
        check("Sau một lần lỗi vẫn đặt lại được", "Thành công: VD-1", () -> {
            CheckoutFacade checkout = new CheckoutFacade(
                    new Inventory(1), new Wallet(300), new Shipping());
            checkout.placeOrder(300, "");
            return checkout.placeOrder(300, "Hà Nội");
        });

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static String placeOrder(int quantity, long balance, long price, String address) {
        Inventory inventory = new Inventory(quantity);
        Wallet wallet = new Wallet(balance);
        String result = new CheckoutFacade(inventory, wallet, new Shipping())
                .placeOrder(price, address);
        return result + ", còn " + inventory.quantity() + " món, " + wallet.balance() + " đồng";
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
