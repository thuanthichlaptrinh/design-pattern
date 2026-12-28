# 17. Bridge

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/17-bridge.md) · Bài trước: [Abstract Factory](../p16_abstract_factory/README.md) · Bài tiếp theo: [Mediator](../p18_mediator/README.md)

> Khi một thứ thay đổi theo hai chiều, tách thành hai nhóm class riêng rồi nối lại bằng một tham chiếu.

Giống bút lông và màu vẽ: 3 cỡ bút với 5 màu thì mua 3 cây bút và 5 lọ màu, không phải mua 15 cây bút có sẵn màu.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p17_bridge/before/Main.java
```

Bây giờ cần gửi được qua **Slack**, cho cả thông báo thường và khẩn. Hãy tự thêm vào, rồi trả lời:

1. Bạn phải viết thêm mấy class?
2. Với 4 mức độ và 5 kênh gửi thì cần bao nhiêu class?
3. Muốn đổi chữ "KHẨN" thành "GẤP" thì phải sửa mấy chỗ?

<details>
<summary>Xem câu trả lời</summary>

1. Hai class: `NormalSlackNotification` và `UrgentSlackNotification`.
2. 4 × 5 = 20 class.
3. Mỗi kênh một chỗ, tính cả Slack là ba.
</details>

## Bước 2. Hiểu ý tưởng

Hai chiều thay đổi thành hai nhóm class. `Notification` giữ một tham chiếu tới `Channel`, và đó là cây cầu:

```mermaid
classDiagram
    class Notification {
        <<abstract>>
        #channel Channel
        +notifyUser(message)*
    }
    class Channel {
        <<interface>>
        +send(text)
    }
    Notification o--> Channel : cây cầu
    Notification <|-- NormalNotification
    Notification <|-- UrgentNotification
    Channel <|.. EmailChannel
    Channel <|.. SmsChannel
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Abstraction | `Notification` | Tầng mà bên ngoài sử dụng |
| Refined Abstraction | `NormalNotification`, `UrgentNotification` | Từng mức độ |
| Implementor | `Channel` | Thao tác cơ bản |
| Concrete Implementor | `EmailChannel`, `SmsChannel` | Từng kênh gửi |

Số class giờ là phép cộng: 4 mức độ và 5 kênh chỉ cần 9 class con.

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p17_bridge/after/Main.java
```

Giờ thêm Slack vào [after/Main.java](after/Main.java). Bạn chỉ viết `SlackChannel`, và cả hai mức độ đều dùng được ngay.

**Cái giá phải trả:** phải nhìn ra hai chiều thay đổi từ sớm, và thêm một tầng gọi. Nếu chỉ có một chiều thay đổi thì một interface là đủ.

## Bước 4. Tự làm

Điều khiển từ xa có nhiều loại, thiết bị cũng có nhiều loại. Hoàn thành các chỗ `TODO` trong [exercise/Remote.java](exercise/Remote.java):

- **Mức 1 (TODO 1 đến 3):** giới hạn âm lượng của thiết bị, và các nút của điều khiển cơ bản.
- **Mức 2:** không có TODO mới. Mức này đưa cho điều khiển một thiết bị nó chưa từng biết.
- **Mức 3 (TODO 4):** nút tắt tiếng của `AdvancedRemote`. Bạn cần tự thêm trường để nhớ.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p17_bridge/exercise/*.java && java -cp out p17_bridge.exercise.Check
```

<details>
<summary>Gợi ý mức 1 và 2</summary>

- Kết hợp `Math.max` và `Math.min` để giữ một số trong khoảng cho phép.
- Giới hạn âm lượng là việc của *thiết bị*. Điều khiển cứ cộng trừ 10, không cần biết tối đa là bao nhiêu.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Cần nhớ hai điều: đang tắt tiếng hay không, và âm lượng trước đó.
- Chỉ dùng các method của `Device`. Nếu bạn phải viết `instanceof Tv` thì cây cầu đang bị phá.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p17_bridge.exercise;

interface Device {
    boolean isOn();

    void setOn(boolean on);

    int volume();

    void setVolume(int volume);
}

abstract class BaseDevice implements Device {
    private final int maxVolume;
    private boolean on = false;
    private int volume = 20;

    BaseDevice(int maxVolume) {
        this.maxVolume = maxVolume;
    }

    public boolean isOn() {
        return on;
    }

    public void setOn(boolean on) {
        this.on = on;
    }

    public int volume() {
        return volume;
    }

    public void setVolume(int volume) {
        this.volume = Math.max(0, Math.min(maxVolume, volume));
    }
}

class Tv extends BaseDevice {
    Tv() {
        super(100);
    }
}

class Radio extends BaseDevice {
    Radio() {
        super(50);
    }
}

class Remote {
    protected final Device device;

    Remote(Device device) {
        this.device = device;
    }

    void togglePower() {
        device.setOn(!device.isOn());
    }

    void volumeUp() {
        device.setVolume(device.volume() + 10);
    }

    void volumeDown() {
        device.setVolume(device.volume() - 10);
    }
}

class AdvancedRemote extends Remote {
    private boolean muted = false;
    private int volumeBeforeMute;

    AdvancedRemote(Device device) {
        super(device);
    }

    void mute() {
        if (muted) {
            device.setVolume(volumeBeforeMute);
        } else {
            volumeBeforeMute = device.volume();
            device.setVolume(0);
        }
        muted = !muted;
    }
}
```

Có 2 loại điều khiển và 3 loại thiết bị (tính cả loa trong bài kiểm tra), tổ hợp nào cũng chạy được mà không cần class riêng cho từng cặp.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Dấu hiệu nào cho thấy nên dùng Bridge?</summary>

Tên class ghép hai khái niệm, như `UrgentEmail...`, `NormalSms...`, và số class tăng theo phép nhân.
</details>

<details>
<summary>2. "Cây cầu" là gì trong code?</summary>

Là trường trong Abstraction giữ tham chiếu tới Implementor.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi chỉ có một chiều thay đổi, hoặc hai chiều phụ thuộc chặt vào nhau.
</details>

<details>
<summary>4. Khác Adapter ở đâu?</summary>

Adapter được thêm *về sau* để nối hai thứ không khớp. Bridge được thiết kế *từ đầu* để hai bên thay đổi độc lập.
</details>
