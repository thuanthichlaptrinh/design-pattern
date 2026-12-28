package p11_facade.exercise;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Subsystem: kho hàng của một sản phẩm. Đừng sửa. */
class Inventory {
    private int quantity;

    Inventory(int quantity) {
        this.quantity = quantity;
    }

    int quantity() {
        return quantity;
    }

    /** Giữ một sản phẩm. Trả về false nếu hết hàng. */
    boolean reserve() {
        if (quantity == 0) {
            return false;
        }
        quantity--;
        return true;
    }

    /** Trả lại một sản phẩm đã giữ. */
    void release() {
        quantity++;
    }
}

/** Subsystem: ví của khách. Đừng sửa. */
class Wallet {
    private long balance;

    Wallet(long balance) {
        this.balance = balance;
    }

    long balance() {
        return balance;
    }

    /** Trừ tiền. Không đủ thì ném IllegalStateException và không trừ gì. */
    void charge(long amount) {
        if (amount > balance) {
            throw new IllegalStateException("Không đủ tiền");
        }
        balance -= amount;
    }

    void refund(long amount) {
        balance += amount;
    }
}

/** Subsystem: giao hàng. Đừng sửa. */
class Shipping {
    private int nextId = 1;

    /** Trả về mã vận đơn. Địa chỉ trống thì ném IllegalStateException. */
    String createShipment(String address) {
        if (address.isBlank()) {
            throw new IllegalStateException("Thiếu địa chỉ");
        }
        return "VD-" + nextId++;
    }
}

/** Facade. */
class CheckoutFacade {
    private final Inventory inventory;
    private final Wallet wallet;
    private final Shipping shipping;

    CheckoutFacade(Inventory inventory, Wallet wallet, Shipping shipping) {
        this.inventory = inventory;
        this.wallet = wallet;
        this.shipping = shipping;
    }

    /**
     * Đặt một sản phẩm: giữ hàng, trừ tiền, tạo vận đơn.
     * Thành công thì trả về "Thành công: VD-1".
     * Hết hàng thì trả về "Thất bại: Hết hàng".
     * Bước sau bị lỗi thì trả về "Thất bại: " kèm nội dung lỗi, và phải hoàn lại các bước đã làm.
     */
    String placeOrder(long price, String address) {
        throw new UnsupportedOperationException("TODO 1");
    }
}
