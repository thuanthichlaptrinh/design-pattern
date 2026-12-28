package p04_builder.before;

public class Main {
    public static void main(String[] args) {
        System.out.println(new Email("an@example.com", "Chào"));
        System.out.println(new Email("binh@example.com", "Họp nhóm", "9 giờ sáng mai", null, true));
        System.out.println(new Email("chi@example.com", "Báo cáo", "Gửi chị", "dung@example.com"));
    }
}

class Email {
    private final String to;
    private final String subject;
    private final String body;
    private final String cc;
    private final boolean urgent;

    Email(String to, String subject) {
        this(to, subject, "(trống)");
    }

    Email(String to, String subject, String body) {
        this(to, subject, body, null);
    }

    Email(String to, String subject, String body, String cc) {
        this(to, subject, body, cc, false);
    }

    Email(String to, String subject, String body, String cc, boolean urgent) {
        this.to = to;
        this.subject = subject;
        this.body = body;
        this.cc = cc;
        this.urgent = urgent;
    }

    @Override
    public String toString() {
        return (urgent ? "[GẤP] " : "") + subject + " -> " + to
                + (cc == null ? "" : ", cc " + cc) + ": " + body;
    }
}
