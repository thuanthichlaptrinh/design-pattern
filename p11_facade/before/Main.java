package p11_facade.before;

public class Main {
    public static void main(String[] args) {
        Inventory inventory = new Inventory();
        Payment payment = new Payment();
        Shipping shipping = new Shipping();

        new WebPage(inventory, payment, shipping).buy("Bàn phím", 500_000);
        new MobileApp(inventory, payment, shipping).buy("Chuột", 200_000);
    }
}

class WebPage {
    private final Inventory inventory;
    private final Payment payment;
    private final Shipping shipping;

    WebPage(Inventory inventory, Payment payment, Shipping shipping) {
        this.inventory = inventory;
        this.payment = payment;
        this.shipping = shipping;
    }

    void buy(String product, long price) {
        inventory.reserve(product);
        payment.charge(price);
        String code = shipping.createShipment(product);
        System.out.println("Web: đặt thành công, vận đơn " + code);
    }
}

class MobileApp {
    private final Inventory inventory;
    private final Payment payment;
    private final Shipping shipping;

    MobileApp(Inventory inventory, Payment payment, Shipping shipping) {
        this.inventory = inventory;
        this.payment = payment;
        this.shipping = shipping;
    }

    void buy(String product, long price) {
        inventory.reserve(product);
        payment.charge(price);
        String code = shipping.createShipment(product);
        System.out.println("Mobile: đặt thành công, vận đơn " + code);
    }
}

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
