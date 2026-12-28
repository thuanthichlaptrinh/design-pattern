package p07_singleton.after;

public class Main {
    public static void main(String[] args) {
        AppConfig fromLogin = AppConfig.getInstance();
        AppConfig fromCheckout = AppConfig.getInstance();

        fromLogin.setLanguage("en");
        System.out.println("Trang đăng nhập: " + fromLogin.language());
        System.out.println("Trang thanh toán: " + fromCheckout.language());
    }
}

/** Singleton: tự giữ instance duy nhất của mình. */
class AppConfig {
    private String language = "vi";

    /** private: bên ngoài không thể new. */
    private AppConfig() {
        System.out.println("Nạp cấu hình");
    }

    static AppConfig getInstance() {
        return Holder.INSTANCE;
    }

    synchronized String language() {
        return language;
    }

    synchronized void setLanguage(String language) {
        this.language = language;
    }

    /** JVM chỉ nạp class này khi có người gọi getInstance(), và chỉ nạp một lần. */
    private static class Holder {
        private static final AppConfig INSTANCE = new AppConfig();
    }
}
