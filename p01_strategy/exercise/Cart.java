package p01_strategy.exercise;

import java.util.Map;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.
// Làm xong phần nào thì chạy Check.java phần đó.

/** Context: giỏ hàng, tính số tiền phải trả. */
class Cart {
    private final long price;
    private DiscountStrategy discount;

    Cart(long price, DiscountStrategy discount) {
        this.price = price;
        this.discount = discount;
    }

    void setDiscount(DiscountStrategy discount) {
        this.discount = discount;
    }

    /** Số tiền phải trả sau khi giảm giá, không bao giờ âm. */
    long total() {
        // Chặn số âm ở đây để đúng với mọi cách giảm giá, kể cả cách viết sau này
        return Math.max(0, discount.apply(price));
    }
}

/** Strategy: nhận giá gốc, trả về giá sau khi giảm. */
interface DiscountStrategy {
    long apply(long price);
}

/** Không giảm giá. */
class NoDiscount implements DiscountStrategy {
    public long apply(long price) {
        return price;
    }
}

/** Giảm theo phần trăm, ví dụ percent = 10 là giảm 10%. */
class PercentDiscount implements DiscountStrategy {
    private final int percent;

    PercentDiscount(int percent) {
        this.percent = percent;
    }

    public long apply(long price) {
        return price - price * percent / 100;
    }
}

/** Giảm một số tiền cố định. */
class FixedDiscount implements DiscountStrategy {
    private final long amount;

    FixedDiscount(long amount) {
        this.amount = amount;
    }

    public long apply(long price) {
        return price - amount;
    }
}

/** Chọn cách giảm giá theo mã người dùng nhập. */
class DiscountCodes {
    private static final Map<String, DiscountStrategy> CODES = Map.of(
            "SALE10", new PercentDiscount(10),
            "GIAM50K", new FixedDiscount(50_000));

    static DiscountStrategy find(String code) {
        return CODES.getOrDefault(code, new NoDiscount());
    }
}
