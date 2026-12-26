package p03_factory_method.exercise;

import java.util.function.Supplier;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Product: phương tiện giao hàng. */
interface Vehicle {
    String name();

    int capacityKg();
}

/** Concrete Product: tên "Xe máy", chở tối đa 30 kg mỗi chuyến. */
class Motorbike implements Vehicle {
    public String name() {
        throw new UnsupportedOperationException("TODO 1");
    }

    public int capacityKg() {
        throw new UnsupportedOperationException("TODO 1");
    }
}

/** Concrete Product: tên "Xe tải", chở tối đa 1000 kg mỗi chuyến. */
class Truck implements Vehicle {
    public String name() {
        throw new UnsupportedOperationException("TODO 2");
    }

    public int capacityKg() {
        throw new UnsupportedOperationException("TODO 2");
    }
}

/** Creator: quy trình giao hàng chung. */
abstract class DeliveryService {
    /**
     * Trả về câu mô tả, ví dụ: "Xe máy chở Sách, 3 chuyến".
     * Khối lượng từ 0 trở xuống thì ném IllegalArgumentException.
     */
    final String ship(String goods, int weightKg) {
        throw new UnsupportedOperationException("TODO 3");
    }

    /** Factory method. */
    protected abstract Vehicle createVehicle();

    /** Tạo DeliveryService từ một Supplier, không cần viết class con có tên. */
    static DeliveryService using(Supplier<Vehicle> vehicles) {
        throw new UnsupportedOperationException("TODO 6");
    }
}

/** Concrete Creator: giao trong thành phố bằng xe máy. */
class CityDelivery extends DeliveryService {
    protected Vehicle createVehicle() {
        throw new UnsupportedOperationException("TODO 4");
    }
}

/** Concrete Creator: giao liên tỉnh bằng xe tải. */
class ProvinceDelivery extends DeliveryService {
    protected Vehicle createVehicle() {
        throw new UnsupportedOperationException("TODO 5");
    }
}
