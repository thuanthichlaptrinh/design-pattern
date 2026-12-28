package p11_facade.after;

public class Main {
    public static void main(String[] args) {
        CheckoutFacade checkout = new CheckoutFacade(new Inventory(), new Payment(), new Shipping());

        new WebPage(checkout).buy("Bàn phím", 500_000);
        new MobileApp(checkout).buy("Chuột", 200_000);
    }
}

/** Facade: nơi duy nhất biết các bước đặt hàng và thứ tự của chúng. */
class CheckoutFacade {
    private final Inventory inventory;
    private final Payment payment;
    private final Shipping shipping;

    CheckoutFacade(Inventory inventory, Payment payment, Shipping shipping) {
        this.inventory = inventory;
        this.payment = payment;
        this.shipping = shipping;
    }

    String placeOrder(String product, long price) {
        inventory.reserve(product);
        payment.charge(price);
        return shipping.createShipment(product);
    }
}

/** Client: chỉ biết facade. */
class WebPage {
    private final CheckoutFacade checkout;

    WebPage(CheckoutFacade checkout) {
        this.checkout = checkout;
    }

    void buy(String product, long price) {
        String code = checkout.placeOrder(product, price);
        System.out.println("Web: đặt thành công, vận đơn " + code);
    }
}

class MobileApp {
    private final CheckoutFacade checkout;

    MobileApp(CheckoutFacade checkout) {
        this.checkout = checkout;
    }

    void buy(String product, long price) {
        String code = checkout.placeOrder(product, price);
        System.out.println("Mobile: đặt thành công, vận đơn " + code);
    }
}

/** Subsystem: các class bên trong, không biết facade tồn tại. */
class Inventory {
    void reserve(String product) {
        System.out.println("  Giữ hàng: " + product);
    }
}

class Payment {
    void charge(long amount) {
        System.out.println("  Thu " + amount + " đồng");
    }
}

class Shipping {
    private int nextId = 1;

    String createShipment(String product) {
        System.out.println("  Tạo vận đơn cho " + product);
        return "VD-" + nextId++;
    }
}
