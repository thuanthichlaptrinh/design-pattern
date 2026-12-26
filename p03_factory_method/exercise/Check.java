package p03_factory_method.exercise;

import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    /** Phương tiện mà Delivery.java chưa từng biết. */
    private record Drone() implements Vehicle {
        public String name() {
            return "Drone";
        }

        public int capacityKg() {
            return 5;
        }
    }

    private static class DroneDelivery extends DeliveryService {
        int created = 0;

        protected Vehicle createVehicle() {
            created++;
            return new Drone();
        }
    }

    public static void main(String[] args) {
        System.out.println("Mức 1: hai cách giao hàng");
        check("Trong thành phố, 20 kg", "Xe máy chở Sách, 1 chuyến",
                () -> new CityDelivery().ship("Sách", 20));
        check("Vừa đủ một chuyến, 30 kg", "Xe máy chở Sách, 1 chuyến",
                () -> new CityDelivery().ship("Sách", 30));
        check("Chuyến lẻ vẫn tính là một chuyến, 70 kg", "Xe máy chở Sách, 3 chuyến",
                () -> new CityDelivery().ship("Sách", 70));
        check("Liên tỉnh, 2500 kg", "Xe tải chở Gạo, 3 chuyến",
                () -> new ProvinceDelivery().ship("Gạo", 2500));
        check("Từ chối khối lượng 0 kg", "bị từ chối",
                () -> shipInvalid(new CityDelivery()));

        System.out.println("Mức 2: quy trình chạy được với phương tiện nó chưa từng biết");
        check("Giao bằng drone, 12 kg", "Drone chở Thuốc, 3 chuyến",
                () -> new DroneDelivery().ship("Thuốc", 12));
        check("Drone cũng từ chối khối lượng 0 kg", "bị từ chối",
                () -> shipInvalid(new DroneDelivery()));
        check("Mỗi lần giao gọi createVehicle() đúng một lần", 2, () -> {
            DroneDelivery delivery = new DroneDelivery();
            delivery.ship("Thuốc", 12);
            delivery.ship("Thuốc", 3);
            return delivery.created;
        });

        System.out.println("Mức 3: thay class con bằng Supplier");
        check("using(Drone::new)", "Drone chở Thuốc, 1 chuyến",
                () -> DeliveryService.using(Drone::new).ship("Thuốc", 5));

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static String shipInvalid(DeliveryService delivery) {
        try {
            return "không bị từ chối: " + delivery.ship("Sách", 0);
        } catch (IllegalArgumentException e) {
            return "bị từ chối";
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
