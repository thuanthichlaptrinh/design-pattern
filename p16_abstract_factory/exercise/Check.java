package p16_abstract_factory.exercise;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    /** Factory mà Cloud.java chưa từng biết: đưa ra đúng hai object có sẵn để tiện kiểm tra. */
    private record FixedCloud(Storage storage, MessageQueue queue) implements CloudFactory {
        public Storage createStorage() {
            return storage;
        }

        public MessageQueue createQueue() {
            return queue;
        }
    }

    public static void main(String[] args) {
        System.out.println("Mức 1: họ local");
        check("Lưu rồi đọc lại", "xin chào, []", () -> {
            Storage storage = new LocalCloud().createStorage();
            storage.save("a.txt", "xin chào");
            return storage.load("a.txt") + ", [" + storage.load("b.txt") + "]";
        });
        check("Hàng đợi vào trước ra trước", "1, 2, []", () -> {
            MessageQueue queue = new LocalCloud().createQueue();
            queue.send("1");
            queue.send("2");
            return queue.receive() + ", " + queue.receive() + ", [" + queue.receive() + "]";
        });

        System.out.println("Mức 2: Uploader chỉ biết interface");
        check("Lưu file và báo tin qua một factory chưa từng biết",
                "xin chào, Đã tải lên a.txt", () -> {
                    FixedCloud cloud = new FixedCloud(new LocalStorage(), new LocalQueue());
                    new Uploader(cloud).upload("a.txt", "xin chào");
                    return cloud.storage().load("a.txt") + ", " + cloud.queue().receive();
                });

        System.out.println("Mức 3: thêm cả một họ mới để test");
        check("Ghi lại các lời gọi, đúng thứ tự",
                List.of("save a.txt", "send Đã tải lên a.txt"), () -> {
                    List<String> log = new ArrayList<>();
                    new Uploader(new FakeCloud(log)).upload("a.txt", "xin chào");
                    return log;
                });
        check("Họ fake không giữ dữ liệu", "[] []", () -> {
            CloudFactory cloud = new FakeCloud(new ArrayList<>());
            Storage storage = cloud.createStorage();
            MessageQueue queue = cloud.createQueue();
            storage.save("a.txt", "xin chào");
            queue.send("tin");
            return "[" + storage.load("a.txt") + "] [" + queue.receive() + "]";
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
