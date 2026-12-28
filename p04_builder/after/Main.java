package p04_builder.after;

public class Main {
    public static void main(String[] args) {
        System.out.println(Email.builder("an@example.com", "Chào").build());
        System.out.println(Email.builder("binh@example.com", "Họp nhóm")
                .body("9 giờ sáng mai")
                .urgent()
                .build());
        System.out.println(Email.builder("chi@example.com", "Báo cáo")
                .body("Gửi chị")
                .cc("dung@example.com")
                .build());
    }
}

/** Product: bất biến, chỉ tạo được qua Builder. */
class Email {
    private final String to;
    private final String subject;
    private final String body;
    private final String cc;
    private final boolean urgent;

    private Email(Builder builder) {
        this.to = builder.to;
        this.subject = builder.subject;
        this.body = builder.body;
        this.cc = builder.cc;
        this.urgent = builder.urgent;
    }

    /** Thông tin bắt buộc nằm ngay ở đây nên không thể quên. */
    static Builder builder(String to, String subject) {
        return new Builder(to, subject);
    }

    @Override
    public String toString() {
        return (urgent ? "[GẤP] " : "") + subject + " -> " + to
                + (cc == null ? "" : ", cc " + cc) + ": " + body;
    }

    /** Builder: thu thập giá trị, mỗi method trả về chính nó để gọi nối tiếp. */
    static class Builder {
        private final String to;
        private final String subject;
        private String body = "(trống)";
        private String cc;
        private boolean urgent;

        private Builder(String to, String subject) {
            this.to = to;
            this.subject = subject;
        }

        Builder body(String body) {
            this.body = body;
            return this;
        }

        Builder cc(String cc) {
            this.cc = cc;
            return this;
        }

        Builder urgent() {
            this.urgent = true;
            return this;
        }

        /** Nơi duy nhất kiểm tra dữ liệu trước khi tạo object. */
        Email build() {
            if (!to.contains("@")) {
                throw new IllegalStateException("Địa chỉ nhận không hợp lệ: " + to);
            }
            return new Email(this);
        }
    }
}
