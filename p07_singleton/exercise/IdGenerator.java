package p07_singleton.exercise;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Nguồn cấp số. Dùng ở mức 3. */
interface IdSource {
    long next();
}

/** Singleton viết bằng enum: máy phát số 1, 2, 3... dùng chung cho cả ứng dụng. */
enum IdGenerator implements IdSource {
    INSTANCE;

    private long last = 0;

    /** Trả về số kế tiếp. Nhiều luồng cùng gọi cũng không được trùng số. */
    public long next() {
        throw new UnsupportedOperationException("TODO 1");
    }
}

/** Singleton chỉ được tạo khi có người cần lần đầu. */
class Settings {
    /** Số lần constructor đã chạy, để bài kiểm tra đếm. */
    static int created = 0;

    private Settings() {
        created++;
    }

    static Settings getInstance() {
        throw new UnsupportedOperationException("TODO 2");
    }
}

/** Nhận nguồn cấp số từ ngoài vào, không gọi thẳng IdGenerator.INSTANCE. */
class OrderService {
    private final IdSource ids;

    OrderService(IdSource ids) {
        this.ids = ids;
    }

    /** Trả về mã đơn, ví dụ "DH-7" khi nguồn cấp số đưa ra 7. */
    String createOrder() {
        throw new UnsupportedOperationException("TODO 3");
    }
}
