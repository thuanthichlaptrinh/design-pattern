package p17_bridge.before;

public class Main {
    public static void main(String[] args) {
        new NormalEmailNotification().notifyUser("Đơn hàng đã giao");
        new UrgentSmsNotification().notifyUser("Phát hiện đăng nhập lạ");
        new UrgentEmailNotification().notifyUser("Máy chủ quá tải");
    }
}

class NormalEmailNotification {
    void notifyUser(String message) {
        System.out.println("[Email] " + message);
    }
}

class NormalSmsNotification {
    void notifyUser(String message) {
        System.out.println("[SMS] " + message);
    }
}

class UrgentEmailNotification {
    void notifyUser(String message) {
        System.out.println("[Email] KHẨN: " + message);
        System.out.println("[Email] Nhắc lại: " + message);
    }
}

class UrgentSmsNotification {
    void notifyUser(String message) {
        System.out.println("[SMS] KHẨN: " + message);
        System.out.println("[SMS] Nhắc lại: " + message);
    }
}
