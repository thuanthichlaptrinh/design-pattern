package p02_observer.exercise;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("Mức 1: đăng ký và báo tin");
        check("Mọi người nghe đều được báo", "A:120 B:120", () -> {
            Stock stock = new Stock("ABC", 100);
            List<String> log = new ArrayList<>();
            stock.subscribe(event -> log.add("A:" + event.newPrice()));
            stock.subscribe(event -> log.add("B:" + event.newPrice()));
            stock.setPrice(120);
            return String.join(" ", log);
        });
        check("Sự kiện có đủ mã, giá cũ, giá mới", new PriceChanged("ABC", 100, 120), () -> {
            Stock stock = new Stock("ABC", 100);
            List<PriceChanged> events = new ArrayList<>();
            stock.subscribe(events::add);
            stock.setPrice(120);
            return events.isEmpty() ? "không có sự kiện" : events.get(0);
        });
        check("Giá không đổi thì không báo", 0, () -> {
            Stock stock = new Stock("ABC", 100);
            List<PriceChanged> events = new ArrayList<>();
            stock.subscribe(events::add);
            stock.setPrice(100);
            return events.size();
        });
        check("Hủy đăng ký rồi thì không được báo nữa", 1, () -> {
            Stock stock = new Stock("ABC", 100);
            List<PriceChanged> events = new ArrayList<>();
            PriceListener listener = events::add;
            stock.subscribe(listener);
            stock.setPrice(120);
            stock.unsubscribe(listener);
            stock.setPrice(130);
            return events.size();
        });
        check("Khi được báo, price() đã là giá mới", 120L, () -> {
            Stock stock = new Stock("ABC", 100);
            List<Long> seen = new ArrayList<>();
            stock.subscribe(event -> seen.add(stock.price()));
            stock.setPrice(120);
            return seen.isEmpty() ? "không được báo" : seen.get(0);
        });

        System.out.println("Mức 2: viết người nghe");
        check("PriceHistory ghi lại các giá mới", List.of(120L, 90L), () -> {
            Stock stock = new Stock("ABC", 100);
            PriceHistory history = new PriceHistory();
            stock.subscribe(history);
            stock.setPrice(120);
            stock.setPrice(120);
            stock.setPrice(90);
            return history.prices();
        });
        check("PriceAlert chỉ đếm khi giá vượt lên qua ngưỡng", 2, () -> {
            Stock stock = new Stock("ABC", 100);
            PriceAlert alert = new PriceAlert(150);
            stock.subscribe(alert);
            stock.setPrice(150); // vượt lên: 1
            stock.setPrice(170); // vẫn ở trên ngưỡng
            stock.setPrice(140); // đi xuống
            stock.setPrice(160); // vượt lên: 2
            return alert.count();
        });

        System.out.println("Mức 3: người nghe có vấn đề không làm hỏng người khác");
        check("Một người nghe ném lỗi, người sau vẫn được báo", 1, () -> {
            Stock stock = new Stock("ABC", 100);
            List<PriceChanged> events = new ArrayList<>();
            stock.subscribe(event -> {
                throw new IllegalStateException("lỗi cố ý của bài kiểm tra");
            });
            stock.subscribe(events::add);
            stock.setPrice(120);
            return events.size();
        });
        check("Người nghe tự hủy đăng ký ngay lúc được báo", "một lần, A, B, A, B", () -> {
            Stock stock = new Stock("ABC", 100);
            List<String> log = new ArrayList<>();
            stock.subscribe(new PriceListener() {
                public void onPriceChanged(PriceChanged event) {
                    log.add("một lần");
                    stock.unsubscribe(this);
                }
            });
            stock.subscribe(event -> log.add("A"));
            stock.subscribe(event -> log.add("B"));
            stock.setPrice(120);
            stock.setPrice(130);
            return String.join(", ", log);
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
