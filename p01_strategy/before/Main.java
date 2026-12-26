package p01_strategy.before;

public class Main {
    public static void main(String[] args) {
        Checkout checkout = new Checkout();
        System.out.println("Thường: " + checkout.total(200_000, 3, "STANDARD"));
        System.out.println("Nhanh: " + checkout.total(200_000, 3, "EXPRESS"));
    }
}

class Checkout {
    long total(long itemsPrice, int weightKg, String shippingType) {
        long fee;
        if (shippingType.equals("STANDARD")) {
            fee = 15_000 + 2_000L * weightKg;
        } else if (shippingType.equals("EXPRESS")) {
            // trọn gói 2 kg đầu, sau đó tính từng kg vượt
            fee = 40_000 + 10_000L * Math.max(0, weightKg - 2);
        } else {
            throw new IllegalArgumentException("Không hỗ trợ: " + shippingType);
        }
        return itemsPrice + fee;
    }
}
