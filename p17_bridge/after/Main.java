package p17_bridge.after;

public class Main {
    public static void main(String[] args) {
        Channel email = new EmailChannel();
        Channel sms = new SmsChannel();

        new NormalNotification(email).notifyUser("Đơn hàng đã giao");
        new UrgentNotification(sms).notifyUser("Phát hiện đăng nhập lạ");
        new UrgentNotification(email).notifyUser("Máy chủ quá tải");
    }
}

/** Implementor: chiều thứ nhất, gửi bằng đường nào. */
interface Channel {
    void send(String text);
}

class EmailChannel implements Channel {
    public void send(String text) {
        System.out.println("[Email] " + text);
    }
}

class SmsChannel implements Channel {
    public void send(String text) {
        System.out.println("[SMS] " + text);
    }
}

/** Abstraction: chiều thứ hai, mức độ của thông báo. */
abstract class Notification {
    /** Cây cầu nối hai nhóm class. */
    protected final Channel channel;

    protected Notification(Channel channel) {
        this.channel = channel;
    }

    abstract void notifyUser(String message);
}

class NormalNotification extends Notification {
    NormalNotification(Channel channel) {
        super(channel);
    }

    void notifyUser(String message) {
        channel.send(message);
    }
}

class UrgentNotification extends Notification {
    UrgentNotification(Channel channel) {
        super(channel);
    }

    void notifyUser(String message) {
        channel.send("KHẨN: " + message);
        channel.send("Nhắc lại: " + message);
    }
}
