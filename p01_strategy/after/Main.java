package p01_strategy.after;

public class Main {
    public static void main(String[] args) {
        Checkout checkout = new Checkout(new StandardShipping());
        System.out.println("Thường: " + checkout.total(200_000, 3));

        checkout.setShipping(new ExpressShipping());
        System.out.println("Nhanh: " + checkout.total(200_000, 3));
    }
}

/** Strategy: điểm chung của mọi cách tính phí. */
interface ShippingStrategy {
    long fee(int weightKg);
}

/** Concrete Strategy: mỗi nhánh if cũ thành một class. */
class StandardShipping implements ShippingStrategy {
    public long fee(int weightKg) {
        return 15_000 + 2_000L * weightKg;
    }
}

class ExpressShipping implements ShippingStrategy {
    public long fee(int weightKg) {
        // trọn gói 2 kg đầu, sau đó tính từng kg vượt
        return 40_000 + 10_000L * Math.max(0, weightKg - 2);
    }
}

/** Context: dùng strategy mà không biết đó là loại nào. */
class Checkout {
    private ShippingStrategy shipping;

    Checkout(ShippingStrategy shipping) {
        this.shipping = shipping;
    }

    void setShipping(ShippingStrategy shipping) {
        this.shipping = shipping;
    }

    long total(long itemsPrice, int weightKg) {
        return itemsPrice + shipping.fee(weightKg);
    }
}
