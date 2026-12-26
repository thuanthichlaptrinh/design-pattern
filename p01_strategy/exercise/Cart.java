package p01_strategy.exercise;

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
        throw new UnsupportedOperationException("TODO 4");
    }
}

/** Strategy: nhận giá gốc, trả về giá sau khi giảm. */
interface DiscountStrategy {
    long apply(long price);
}

/** Không giảm giá. */
class NoDiscount implements DiscountStrategy {
    public long apply(long price) {
        throw new UnsupportedOperationException("TODO 1");
    }
}

/** Giảm theo phần trăm, ví dụ percent = 10 là giảm 10%. */
class PercentDiscount implements DiscountStrategy {
    private final int percent;

    PercentDiscount(int percent) {
        this.percent = percent;
    }

    public long apply(long price) {
        throw new UnsupportedOperationException("TODO 2");
    }
}

/** Giảm một số tiền cố định. */
class FixedDiscount implements DiscountStrategy {
    private final long amount;

    FixedDiscount(long amount) {
        this.amount = amount;
    }

    public long apply(long price) {
        throw new UnsupportedOperationException("TODO 3");
    }
}

/** Chọn cách giảm giá theo mã người dùng nhập. */
class DiscountCodes {
    static DiscountStrategy find(String code) {
        throw new UnsupportedOperationException("TODO 5");
    }
}
