package p02_observer.after;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        OrderPublisher publisher = new OrderPublisher();
        publisher.subscribe(new EmailListener());
        publisher.subscribe(new LoyaltyListener());

        publisher.placeOrder("DH01", 200_000);
        publisher.placeOrder("DH02", 500_000);
    }
}

/** Event: dữ liệu gửi cho người nghe. */
record OrderPlaced(String orderId, long total) {}

/** Observer: điểm chung của mọi người nghe. */
interface OrderListener {
    void onOrderPlaced(OrderPlaced event);
}

/** Subject: phát sự kiện mà không biết ai đang nghe. */
class OrderPublisher {
    private final List<OrderListener> listeners = new ArrayList<>();

    void subscribe(OrderListener listener) {
        listeners.add(listener);
    }

    void unsubscribe(OrderListener listener) {
        listeners.remove(listener);
    }

    void placeOrder(String orderId, long total) {
        System.out.println("Đã đặt đơn " + orderId);
        OrderPlaced event = new OrderPlaced(orderId, total);
        for (OrderListener listener : listeners) {
            listener.onOrderPlaced(event);
        }
    }
}

/** Concrete Observer: mỗi phản ứng là một class. */
class EmailListener implements OrderListener {
    public void onOrderPlaced(OrderPlaced event) {
        System.out.println("  Email xác nhận " + event.orderId());
    }
}

class LoyaltyListener implements OrderListener {
    public void onOrderPlaced(OrderPlaced event) {
        System.out.println("  Cộng " + event.total() / 10_000 + " điểm");
    }
}
