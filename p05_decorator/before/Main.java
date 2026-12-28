package p05_decorator.before;

public class Main {
    public static void main(String[] args) {
        new SmsSender(false, false).send("Xin chào");
        new SmsSender(true, false).send("Đơn hàng đã giao");
        new SmsSender(true, true).send("Mã OTP là 1234");
    }
}

class SmsSender {
    private final boolean signed;
    private final boolean logged;

    SmsSender(boolean signed, boolean logged) {
        this.signed = signed;
        this.logged = logged;
    }

    void send(String message) {
        if (logged) {
            System.out.println("[log] bắt đầu gửi");
        }
        if (signed) {
            message = message + " (Shop ABC)";
        }
        System.out.println("SMS: " + message);
        if (logged) {
            System.out.println("[log] gửi xong");
        }
    }
}
