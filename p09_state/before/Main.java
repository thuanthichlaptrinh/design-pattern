package p09_state.before;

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

class Order {
    private String status = "MỚI";

    void pay() {
        if (status.equals("MỚI")) {
            changeStatus("ĐÃ THANH TOÁN");
        } else {
            throw new IllegalStateException("Không thể thanh toán khi đơn " + status);
        }
    }

    void ship() {
        if (status.equals("ĐÃ THANH TOÁN")) {
            changeStatus("ĐÃ GIAO");
        } else {
            throw new IllegalStateException("Không thể giao khi đơn " + status);
        }
    }

    private void changeStatus(String next) {
        System.out.println(status + " -> " + next);
        status = next;
    }
}
