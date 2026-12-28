package p07_singleton.exercise;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("Mức 1: một instance, một dãy số");
        check("Hai lần gọi liền nhau hơn kém 1", 1L, () -> {
            long first = IdGenerator.INSTANCE.next();
            return IdGenerator.INSTANCE.next() - first;
        });
        check("Settings chưa được tạo khi chưa ai cần", 0, () -> {
            int before = Settings.created;
            Settings.getInstance();
            return before;
        });
        check("getInstance() luôn trả về cùng một object", true,
                () -> Settings.getInstance() == Settings.getInstance());

        System.out.println("Mức 2: nhiều luồng cùng gọi");
        check("10 luồng, mỗi luồng 10.000 số, không trùng số nào", 100_000, () -> {
            IdGenerator.INSTANCE.next(); // báo "chưa làm" ngay tại đây nếu thiếu TODO 1
            Set<Long> ids = ConcurrentHashMap.newKeySet();
            runInThreads(10, () -> {
                for (int i = 0; i < 10_000; i++) {
                    ids.add(IdGenerator.INSTANCE.next());
                }
            });
            return ids.size();
        });
        check("Settings vẫn chỉ được tạo một lần", 1, () -> {
            Settings.getInstance();
            runInThreads(10, Settings::getInstance);
            return Settings.created;
        });

        System.out.println("Mức 3: nhận phụ thuộc từ ngoài để dễ test");
        check("Chạy với nguồn cấp số giả", "DH-7", () -> new OrderService(() -> 7).createOrder());
        check("Chạy với IdGenerator thật", true,
                () -> new OrderService(IdGenerator.INSTANCE).createOrder().matches("DH-\\d+"));

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static void runInThreads(int count, Runnable work) {
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Thread thread = new Thread(work);
            threads.add(thread);
            thread.start();
        }
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                throw new IllegalStateException(e);
            }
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
