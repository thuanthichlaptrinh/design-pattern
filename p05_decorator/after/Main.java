package p05_decorator.after;

public class Main {
    public static void main(String[] args) {
        MessageSender plain = new SmsSender();
        plain.send("Xin chào");

        MessageSender signed = new SignedSender(new SmsSender());
        signed.send("Đơn hàng đã giao");

        MessageSender both = new LoggingSender(new SignedSender(new SmsSender()));
        both.send("Mã OTP là 1234");
    }
}

/** Component: interface chung của object gốc và mọi lớp vỏ. */
interface MessageSender {
    void send(String message);
}

/** Concrete Component: chỉ lo việc gửi. */
class SmsSender implements MessageSender {
    public void send(String message) {
        System.out.println("SMS: " + message);
    }
}

/** Decorator: giữ object bên trong. */
abstract class SenderDecorator implements MessageSender {
    protected final MessageSender inner;

    protected SenderDecorator(MessageSender inner) {
        this.inner = inner;
    }
}

/** Concrete Decorator: thêm chữ ký rồi chuyển vào trong. */
class SignedSender extends SenderDecorator {
    SignedSender(MessageSender inner) {
        super(inner);
    }

    public void send(String message) {
        inner.send(message + " (Shop ABC)");
    }
}

/** Concrete Decorator: ghi log trước và sau. */
class LoggingSender extends SenderDecorator {
    LoggingSender(MessageSender inner) {
        super(inner);
    }

    public void send(String message) {
        System.out.println("[log] bắt đầu gửi");
        inner.send(message);
        System.out.println("[log] gửi xong");
    }
}
