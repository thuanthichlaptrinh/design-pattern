package p06_adapter.exercise;

import java.util.List;
import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("Mức 1: cảm biến độ F");
        check("32 độ F là 0 độ C", "0.0", () -> read(fahrenheit(32)));
        check("212 độ F là 100 độ C", "100.0", () -> read(fahrenheit(212)));
        check("Số lẻ không bị cắt, 100 độ F", "37.8", () -> read(fahrenheit(100)));

        System.out.println("Mức 2: đầu dò độ K, báo lỗi bằng null");
        check("300.15 độ K là 27 độ C", "27.0", () -> read(kelvin("300.15")));
        check("Đầu dò hỏng thành SensorException", "SensorException", () -> read(kelvin(null)));

        System.out.println("Mức 3: trạm thời tiết không biết cảm biến thuộc hãng nào");
        check("Trung bình của ba loại cảm biến", "20.0", () -> average(
                fahrenheit(50), kelvin("303.15"), () -> 20.0));
        check("Bỏ qua cảm biến hỏng", "10.0", () -> average(fahrenheit(50), kelvin(null)));
        check("Hỏng hết thì báo lỗi", "SensorException", () -> average(kelvin(null)));

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static TemperatureSensor fahrenheit(double value) {
        return new FahrenheitAdapter(new FahrenheitSensor(value));
    }

    private static TemperatureSensor kelvin(String value) {
        return new KelvinAdapter(new KelvinProbe(value));
    }

    private static String average(TemperatureSensor... sensors) {
        return read(() -> new WeatherStation(List.of(sensors)).average());
    }

    /** Làm tròn một chữ số để không vướng sai số của double. */
    private static String read(TemperatureSensor sensor) {
        try {
            return String.valueOf(Math.round(sensor.celsius() * 10) / 10.0);
        } catch (SensorException e) {
            return "SensorException";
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
