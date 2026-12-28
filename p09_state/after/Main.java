package p09_state.after;

public class Main {
    public static void main(String[] args) {
        Order order = new Order();
        tryRun(order::ship);
        tryRun(order::pay);
        tryRun(order::ship);
        tryRun(order::pay);
    }

    static void tryRun(Runnable action) {
        try {
            action.run();
        } catch (IllegalStateException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }
}

/** Context: chỉ giữ trạng thái hiện tại và chuyển lời gọi cho nó. */
class Order {
    private OrderState state = new NewState();

    void pay() {
        state.pay(this);
    }

    void ship() {
        state.ship(this);
    }

    void changeState(OrderState next) {
        System.out.println(state.name() + " -> " + next.name());
        state = next;
    }
}

/** State: mặc định từ chối mọi thao tác. */
interface OrderState {
    String name();

    default void pay(Order order) {
        throw new IllegalStateException("Không thể thanh toán khi đơn " + name());
    }

    default void ship(Order order) {
        throw new IllegalStateException("Không thể giao khi đơn " + name());
    }
}

/** Concrete State: chỉ viết những thao tác được phép. */
class NewState implements OrderState {
    public String name() {
        return "MỚI";
    }

    @Override
    public void pay(Order order) {
        order.changeState(new PaidState());
    }
}

class PaidState implements OrderState {
    public String name() {
        return "ĐÃ THANH TOÁN";
    }

    @Override
    public void ship(Order order) {
        order.changeState(new ShippedState());
    }
}

class ShippedState implements OrderState {
    public String name() {
        return "ĐÃ GIAO";
    }
}
