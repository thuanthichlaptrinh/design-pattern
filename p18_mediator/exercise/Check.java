package p18_mediator.exercise;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    /** Phòng chat mà User chưa từng biết: chỉ ghi lại lời gọi. */
    private static class SpyRoom implements ChatMediator {
        final List<String> calls = new ArrayList<>();

        public void broadcast(User sender, String text) {
            calls.add(sender.name() + " -> tất cả: " + text);
        }

        public void sendPrivate(User sender, String receiverName, String text) {
            calls.add(sender.name() + " -> " + receiverName + ": " + text);
        }
    }

    private final ChatRoom room = new ChatRoom();
    private final User an = new User("An", room);
    private final User binh = new User("Bình", room);
    private final User chi = new User("Chi", room);

    /** Phòng có sẵn An và Bình. Chi chưa vào phòng. */
    private Check() {
        room.join(an);
        room.join(binh);
    }

    public static void main(String[] args) {
        System.out.println("Mức 1: nhắn cho cả phòng");
        check("Người khác nhận được, người gửi thì không", "An [], Bình [An: Chào]", () -> {
            Check chat = new Check();
            chat.an.send("Chào");
            return "An " + chat.an.inbox() + ", Bình " + chat.binh.inbox();
        });
        check("Người vào sau chỉ nhận tin mới", List.of("Bình: Hai"), () -> {
            Check chat = new Check();
            chat.an.send("Một");
            chat.room.join(chat.chi);
            chat.binh.send("Hai");
            return chat.chi.inbox();
        });

        System.out.println("Mức 2: nhắn riêng");
        check("Chỉ người nhận thấy tin", "Bình [An (riêng): Suỵt], Chi []", () -> {
            Check chat = new Check();
            chat.room.join(chat.chi);
            chat.an.sendTo("Bình", "Suỵt");
            return "Bình " + chat.binh.inbox() + ", Chi " + chat.chi.inbox();
        });
        check("Nhắn cho người không có trong phòng", "bị từ chối", () -> {
            Check chat = new Check();
            try {
                chat.an.sendTo("Chi", "Chào");
                return "không bị từ chối";
            } catch (IllegalArgumentException e) {
                return "bị từ chối";
            }
        });
        check("User dùng được với phòng chat bất kỳ",
                List.of("An -> tất cả: Một", "An -> Bình: Hai"), () -> {
                    SpyRoom spy = new SpyRoom();
                    User user = new User("An", spy);
                    user.send("Một");
                    user.sendTo("Bình", "Hai");
                    return spy.calls;
                });

        System.out.println("Mức 3: thêm quy tắc mới, chỉ sửa phòng chat");
        check("Người bị cấm không nhắn được cho cả phòng", List.of(), () -> {
            Check chat = new Check();
            chat.room.mute("An");
            chat.an.send("Quảng cáo");
            return chat.binh.inbox();
        });
        check("Người bị cấm vẫn nhận tin và nhắn riêng được",
                "An [Bình: Chào], Bình [An (riêng): Xin lỗi]", () -> {
                    Check chat = new Check();
                    chat.room.mute("An");
                    chat.binh.send("Chào");
                    chat.an.sendTo("Bình", "Xin lỗi");
                    return "An " + chat.an.inbox() + ", Bình " + chat.binh.inbox();
                });

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static void check(String name, Object expected, Supplier<Object> actual) {
        total++;
        try {
            Object value = actual.get();
            if (expected.equals(value)) {
                passed++;
                System.out.println("  ✓ " + name);
            } else {
                System.out.println("  ✗ " + name + ": cần " + expected + ", nhận được " + value);
            }
        } catch (UnsupportedOperationException e) {
            System.out.println("  ✗ " + name + ": chưa làm " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("  ✗ " + name + ": lỗi " + e);
        }
    }
}
