package p16_abstract_factory.exercise;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Abstract Product: nơi lưu file. */
interface Storage {
    void save(String name, String content);

    /** Trả về nội dung, hoặc chuỗi rỗng nếu không có file này. */
    String load(String name);
}

/** Abstract Product: hàng đợi tin nhắn, vào trước ra trước. */
interface MessageQueue {
    void send(String message);

    /** Lấy tin cũ nhất ra khỏi hàng đợi, hoặc chuỗi rỗng nếu hết tin. */
    String receive();
}

/** Abstract Factory. */
interface CloudFactory {
    Storage createStorage();

    MessageQueue createQueue();
}

/** Họ "local": giữ dữ liệu thật trong bộ nhớ. */
class LocalStorage implements Storage {
    private final Map<String, String> files = new HashMap<>();

    public void save(String name, String content) {
        throw new UnsupportedOperationException("TODO 1");
    }

    public String load(String name) {
        throw new UnsupportedOperationException("TODO 1");
    }
}

class LocalQueue implements MessageQueue {
    private final Queue<String> messages = new ArrayDeque<>();

    public void send(String message) {
        throw new UnsupportedOperationException("TODO 2");
    }

    public String receive() {
        throw new UnsupportedOperationException("TODO 2");
    }
}

class LocalCloud implements CloudFactory {
    public Storage createStorage() {
        throw new UnsupportedOperationException("TODO 3");
    }

    public MessageQueue createQueue() {
        throw new UnsupportedOperationException("TODO 3");
    }
}

/** Client: lưu file rồi báo cho nơi khác biết. */
class Uploader {
    private final Storage storage;
    private final MessageQueue queue;

    Uploader(CloudFactory cloud) {
        this.storage = cloud.createStorage();
        this.queue = cloud.createQueue();
    }

    /** Lưu file, rồi gửi tin "Đã tải lên " kèm tên file. */
    void upload(String name, String content) {
        throw new UnsupportedOperationException("TODO 4");
    }
}

/**
 * Họ "fake": không giữ dữ liệu, chỉ ghi lại các lời gọi vào log, dùng khi test.
 * save() ghi "save a.txt", send() ghi "send" kèm nội dung tin.
 * load() và receive() luôn trả về chuỗi rỗng, không ghi gì.
 */
class FakeCloud implements CloudFactory {
    private final List<String> log;

    FakeCloud(List<String> log) {
        this.log = log;
    }

    public Storage createStorage() {
        throw new UnsupportedOperationException("TODO 5");
    }

    public MessageQueue createQueue() {
        throw new UnsupportedOperationException("TODO 5");
    }
}
