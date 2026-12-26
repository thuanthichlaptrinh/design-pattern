package p02_observer.before;

public class Main {
    public static void main(String[] args) {
        OrderService service = new OrderService();
        service.placeOrder("DH01", 200_000);
        service.placeOrder("DH02", 500_000);
    }
}

class OrderService {
    private final EmailSender email = new EmailSender();
    private final LoyaltyPoints points = new LoyaltyPoints();

    void placeOrder(String orderId, long total) {
        System.out.println("Đã đặt đơn " + orderId);
        email.sendConfirmation(orderId);
        points.add(total);
    }
}

class EmailSender {
    void sendConfirmation(String orderId) {
        System.out.println("  Email xác nhận " + orderId);
    }
}

class LoyaltyPoints {
    void add(long total) {
        System.out.println("  Cộng " + total / 10_000 + " điểm");
    }
}
