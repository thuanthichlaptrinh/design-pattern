package p07_singleton.before;

public class Main {
    public static void main(String[] args) {
        AppConfig fromLogin = new AppConfig();
        AppConfig fromCheckout = new AppConfig();

        fromLogin.setLanguage("en");
        System.out.println("Trang đăng nhập: " + fromLogin.language());
        System.out.println("Trang thanh toán: " + fromCheckout.language());
    }
}

class AppConfig {
    private String language = "vi";

    AppConfig() {
        System.out.println("Nạp cấu hình");
    }

    String language() {
        return language;
    }

    void setLanguage(String language) {
        this.language = language;
    }
}
