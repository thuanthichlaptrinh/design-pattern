package p06_adapter.exercise;

import java.util.List;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Target: cảm biến theo cách ứng dụng cần, tính bằng độ C. */
interface TemperatureSensor {
    /** Không đọc được thì ném SensorException. */
    double celsius();
}

class SensorException extends RuntimeException {
    SensorException(String message) {
        super(message);
    }
}

/** Adaptee: cảm biến Mỹ, trả về độ F. Coi như thư viện ngoài, đừng sửa. */
class FahrenheitSensor {
    private final double value;

    FahrenheitSensor(double value) {
        this.value = value;
    }

    double readF() {
        return value;
    }
}

/** Adaptee: đầu dò phòng thí nghiệm, trả về độ K dạng chuỗi, hỏng thì trả về null. Đừng sửa. */
class KelvinProbe {
    private final String value;

    KelvinProbe(String value) {
        this.value = value;
    }

    String probe() {
        return value;
    }
}

/** Adapter: C = (F - 32) * 5 / 9. */
class FahrenheitAdapter implements TemperatureSensor {
    private final FahrenheitSensor sensor;

    FahrenheitAdapter(FahrenheitSensor sensor) {
        this.sensor = sensor;
    }

    public double celsius() {
        throw new UnsupportedOperationException("TODO 1");
    }
}

/** Adapter: C = K - 273.15. Đầu dò hỏng thì ném SensorException. */
class KelvinAdapter implements TemperatureSensor {
    private final KelvinProbe probe;

    KelvinAdapter(KelvinProbe probe) {
        this.probe = probe;
    }

    public double celsius() {
        throw new UnsupportedOperationException("TODO 2");
    }
}

/** Client: chỉ biết TemperatureSensor. */
class WeatherStation {
    private final List<TemperatureSensor> sensors;

    WeatherStation(List<TemperatureSensor> sensors) {
        this.sensors = sensors;
    }

    /** Trung bình các cảm biến đọc được, bỏ qua cảm biến hỏng. Hỏng hết thì ném SensorException. */
    double average() {
        throw new UnsupportedOperationException("TODO 3");
    }
}
