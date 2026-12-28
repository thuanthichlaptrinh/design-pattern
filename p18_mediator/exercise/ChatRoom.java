package p18_mediator.exercise;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Mediator: những gì một người dùng có thể nhờ phòng chat làm. */
interface ChatMediator {
    /** Gửi cho mọi người trong phòng, trừ người gửi. */
    void broadcast(User sender, String text);

    /** Gửi riêng cho một người. */
    void sendPrivate(User sender, String receiverName, String text);
}

/** Colleague: chỉ biết phòng chat, không giữ tham chiếu tới người dùng khác. */
class User {
    private final String name;
    private final ChatMediator room;
    private final List<String> inbox = new ArrayList<>();

    User(String name, ChatMediator room) {
        this.name = name;
        this.room = room;
    }

    String name() {
        return name;
    }

    /** Các tin đã nhận, theo thứ tự. */
    List<String> inbox() {
        return inbox;
    }

    void send(String text) {
        throw new UnsupportedOperationException("TODO 1");
    }

    void sendTo(String receiverName, String text) {
        throw new UnsupportedOperationException("TODO 4");
    }

    /** Phòng chat gọi method này để đưa tin tới. */
    void receive(String message) {
        inbox.add(message);
    }
}

/** Concrete Mediator. */
class ChatRoom implements ChatMediator {
    private final Map<String, User> users = new LinkedHashMap<>();
    private final Set<String> muted = new HashSet<>();

    /** Cho một người vào phòng. */
    void join(User user) {
        throw new UnsupportedOperationException("TODO 2");
    }

    /** Người nhận thấy tin dạng "An: Chào mọi người". */
    public void broadcast(User sender, String text) {
        throw new UnsupportedOperationException("TODO 3");
    }

    /** Người nhận thấy tin dạng "An (riêng): Chào". Không có người nhận thì ném IllegalArgumentException. */
    public void sendPrivate(User sender, String receiverName, String text) {
        throw new UnsupportedOperationException("TODO 5");
    }

    /** Cấm một người gửi tin cho cả phòng. Họ vẫn nhận tin và vẫn nhắn riêng được. */
    void mute(String name) {
        throw new UnsupportedOperationException("TODO 6");
    }
}
