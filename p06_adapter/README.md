# 6. Adapter

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/06-adapter.md) · Bài trước: [Decorator](../p05_decorator/README.md) · Bài tiếp theo: [Singleton](../p07_singleton/README.md)

> Phiên dịch một class có sẵn sang đúng interface mà ứng dụng của bạn cần.

Giống đầu chuyển ổ cắm khi đi nước ngoài: ổ điện và phích cắm đều giữ nguyên, bạn chỉ thêm một món ở giữa.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p06_adapter/before/Main.java
```

Bây giờ công ty muốn đổi sang đối tác **EasyPay**, với method `boolean charge(long amount)`. Thử viết class giả lập và đổi `CheckoutService` sang dùng nó, rồi trả lời:

1. Bạn phải sửa những dòng nào trong `CheckoutService`?
2. `CheckoutService` đang biết những chi tiết nào chỉ thuộc về FastPay?
3. Muốn test `CheckoutService` mà không gọi FastPay thật thì có được không?

<details>
<summary>Xem câu trả lời</summary>

1. Trường `sdk`, lời gọi `makeTransaction` và cả đoạn hiểu kết quả.
2. Số tiền phải là chuỗi, phải kèm "VND", và mã 0 là thành công.
3. Không, vì nó tự `new FastPaySdk()` bên trong.
</details>

## Bước 2. Hiểu ý tưởng

Ứng dụng tự đặt ra interface mình cần. Mỗi đối tác có một class đứng giữa để phiên dịch:

```mermaid
classDiagram
    class PaymentGateway {
        <<interface>>
        +pay(orderId, amountVnd)
    }
    class FastPaySdk {
        +makeTransaction(amount, currency, ref) int
    }
    CheckoutService --> PaymentGateway : dùng
    PaymentGateway <|.. FastPayAdapter
    FastPayAdapter --> FastPaySdk : gọi
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Client | `CheckoutService` | Dùng interface của ứng dụng |
| Target | `PaymentGateway` | Interface ứng dụng cần |
| Adapter | `FastPayAdapter` | Phiên dịch lời gọi, dữ liệu và lỗi |
| Adaptee | `FastPaySdk` | Class có sẵn, không khớp |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p06_adapter/after/Main.java
```

Giờ thêm EasyPay vào [after/Main.java](after/Main.java). Bạn viết `EasyPayAdapter` và đổi một dòng trong `main`, còn `CheckoutService` không đổi.

**Cái giá phải trả:** thêm một tầng trung gian cho mỗi đối tác. Nếu bạn sửa được cả hai phía thì sửa cho khớp thường gọn hơn.

## Bước 4. Tự làm

Trạm thời tiết cần độ C, nhưng cảm biến mua về mỗi hãng một kiểu. Hoàn thành các chỗ `TODO` trong [exercise/Sensors.java](exercise/Sensors.java), không sửa `FahrenheitSensor` và `KelvinProbe`:

- **Mức 1 (TODO 1):** adapter cho cảm biến độ F.
- **Mức 2 (TODO 2):** adapter cho đầu dò độ K. Nó trả về chuỗi, và báo hỏng bằng `null`.
- **Mức 3 (TODO 3):** tính trung bình trong `WeatherStation`, bỏ qua cảm biến hỏng.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p06_adapter/exercise/*.java && java -cp out p06_adapter.exercise.Check
```

<details>
<summary>Gợi ý mức 1</summary>

- Tính bằng `double`. Viết `5 / 9` riêng ra sẽ được 0, vì đó là phép chia hai số nguyên.
</details>

<details>
<summary>Gợi ý mức 2</summary>

- Phiên dịch cả cách báo lỗi: gặp `null` thì ném `SensorException`, đừng để `null` lọt ra ngoài.
- `Double.parseDouble(...)` đổi chuỗi thành số.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Đặt `try/catch` bên trong vòng lặp để một cảm biến hỏng không làm dừng cả vòng.
- Nếu bạn phải viết `instanceof KelvinAdapter` thì adapter chưa phiên dịch đủ.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p06_adapter.exercise;

import java.util.List;

interface TemperatureSensor {
    double celsius();
}

class SensorException extends RuntimeException {
    SensorException(String message) {
        super(message);
    }
}

class FahrenheitSensor {
    private final double value;

    FahrenheitSensor(double value) {
        this.value = value;
    }

    double readF() {
        return value;
    }
}

class KelvinProbe {
    private final String value;

    KelvinProbe(String value) {
        this.value = value;
    }

    String probe() {
        return value;
    }
}

class FahrenheitAdapter implements TemperatureSensor {
    private final FahrenheitSensor sensor;

    FahrenheitAdapter(FahrenheitSensor sensor) {
        this.sensor = sensor;
    }

    public double celsius() {
        return (sensor.readF() - 32) * 5 / 9;
    }
}

class KelvinAdapter implements TemperatureSensor {
    private final KelvinProbe probe;

    KelvinAdapter(KelvinProbe probe) {
        this.probe = probe;
    }

    public double celsius() {
        String value = probe.probe();
        if (value == null) {
            throw new SensorException("Đầu dò không phản hồi");
        }
        return Double.parseDouble(value) - 273.15;
    }
}

class WeatherStation {
    private final List<TemperatureSensor> sensors;

    WeatherStation(List<TemperatureSensor> sensors) {
        this.sensors = sensors;
    }

    double average() {
        double sum = 0;
        int count = 0;
        for (TemperatureSensor sensor : sensors) {
            try {
                sum += sensor.celsius();
                count++;
            } catch (SensorException e) {
                // cảm biến này hỏng, dùng các cảm biến còn lại
            }
        }
        if (count == 0) {
            throw new SensorException("Không có cảm biến nào đọc được");
        }
        return sum / count;
    }
}
```

`WeatherStation` xử lý lỗi được bằng đúng một cách, vì mọi adapter đều đã đổi lỗi riêng của từng hãng thành `SensorException`.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Adapter phiên dịch những gì?</summary>

Lời gọi, kiểu dữ liệu và cách báo lỗi. Quên phần báo lỗi là thiếu sót hay gặp.
</details>

<details>
<summary>2. Interface chung nên do ai quyết định?</summary>

Do ứng dụng của bạn, theo nhu cầu của mình. Đừng chép lại interface của đối tác.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi bạn sở hữu cả hai phía và sửa được. Và adapter không nên chứa logic nghiệp vụ.
</details>

<details>
<summary>4. Khác Decorator ở đâu?</summary>

Adapter đổi sang interface *khác* để cho khớp. Decorator giữ *nguyên* interface và thêm tính năng.
</details>
