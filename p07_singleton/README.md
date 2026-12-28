# 7. Singleton

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/07-singleton.md) · Bài trước: [Adapter](../p06_adapter/README.md) · Bài tiếp theo: [Template Method](../p08_template_method/README.md)

> Bảo đảm một class chỉ có đúng một instance, và cho mọi nơi cùng lấy được nó.

Giống máy phát số thứ tự ở ngân hàng: cả chi nhánh chung một máy. Có hai máy là có hai người cầm cùng một số.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p07_singleton/before/Main.java
```

Trang đăng nhập đã đổi ngôn ngữ sang `en`, nhưng trang thanh toán vẫn là `vi`. Hãy trả lời:

1. Vì sao hai trang thấy hai ngôn ngữ khác nhau?
2. Bạn có thể ngăn người khác viết `new AppConfig()` bằng cách nào?
3. Nếu viết `if (instance == null) instance = new AppConfig();` thì hai luồng chạy cùng lúc có thể gây ra chuyện gì?

<details>
<summary>Xem câu trả lời</summary>

1. Mỗi trang tự `new` một bản riêng, sửa bản này không ảnh hưởng bản kia.
2. Đặt constructor là `private`.
3. Cả hai cùng thấy `null` và tạo ra hai object.
</details>

## Bước 2. Hiểu ý tưởng

Giấu constructor, để class tự giữ instance duy nhất. Phần "chỉ tạo một lần" giao cho JVM lo, vì mỗi class chỉ được khởi tạo một lần kể cả khi có nhiều luồng:

```mermaid
classDiagram
    class AppConfig {
        -AppConfig()
        +getInstance()$ AppConfig
    }
    class Holder {
        -INSTANCE$ AppConfig
    }
    AppConfig ..> Holder : lấy từ
    Holder --> AppConfig : giữ một bản
```

| Cách viết | Khi nào chọn |
|---|---|
| `enum` có một phần tử `INSTANCE` | Ngắn nhất, an toàn nhất |
| Class `Holder` lồng bên trong | Muốn chỉ tạo khi có người cần |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy dòng "Nạp cấu hình" chỉ còn in một lần:

```bash
java p07_singleton/after/Main.java
```

Lần này kết quả **khác** bản gốc, và đó là điều ta muốn: cấu hình chỉ nạp một lần, và cả hai trang cùng thấy `en`.

**Cái giá phải trả:** Singleton thực chất là biến toàn cục. Nhìn constructor của một class không biết nó dùng `AppConfig`, và khi test rất khó thay bằng bản giả. Thường nên tạo **một** object lúc khởi động rồi truyền vào constructor của những class cần nó. Mức 3 bên dưới làm đúng như vậy.

## Bước 4. Tự làm

Ứng dụng bán hàng cần một máy phát mã đơn dùng chung. Hoàn thành các chỗ `TODO` trong [exercise/IdGenerator.java](exercise/IdGenerator.java):

- **Mức 1 (TODO 1 và 2):** phát số tăng dần từ `IdGenerator`, và viết `Settings.getInstance()` chỉ tạo object khi có người cần.
- **Mức 2:** không có TODO mới. Mức này cho 10 luồng cùng gọi. Lỗi đa luồng có lúc xảy ra có lúc không, nên hãy chạy vài lần.
- **Mức 3 (TODO 3):** `OrderService` nhận nguồn cấp số qua constructor.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p07_singleton/exercise/*.java && java -cp out p07_singleton.exercise.Check
```

<details>
<summary>Gợi ý mức 1</summary>

- Với `Settings`, viết một class lồng `private static class Holder` như trong `after`.
</details>

<details>
<summary>Gợi ý mức 2</summary>

- `last++` thật ra là ba bước: đọc, cộng, ghi. Hai luồng xen vào nhau thì sẽ ra cùng một số.
- Thêm `synchronized` vào method `next()`, hoặc dùng `AtomicLong`.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Chỉ dùng `ids.next()`. Nếu bạn viết `IdGenerator.INSTANCE` trong `OrderService` thì bài kiểm tra với nguồn giả sẽ không đạt.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p07_singleton.exercise;

interface IdSource {
    long next();
}

enum IdGenerator implements IdSource {
    INSTANCE;

    private long last = 0;

    public synchronized long next() {
        last++;
        return last;
    }
}

class Settings {
    static int created = 0;

    private Settings() {
        created++;
    }

    static Settings getInstance() {
        return Holder.INSTANCE;
    }

    private static class Holder {
        private static final Settings INSTANCE = new Settings();
    }
}

class OrderService {
    private final IdSource ids;

    OrderService(IdSource ids) {
        this.ids = ids;
    }

    String createOrder() {
        return "DH-" + ids.next();
    }
}
```

`enum` bảo đảm chỉ có một `INSTANCE`, nhưng không tự làm cho dữ liệu bên trong an toàn giữa các luồng. Bạn vẫn cần `synchronized`.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Hai cách viết Singleton nên dùng trong Java là gì?</summary>

`enum` một phần tử, hoặc class `Holder` lồng bên trong khi muốn trì hoãn việc tạo.
</details>

<details>
<summary>2. Singleton đã an toàn khi tạo thì có cần lo đa luồng nữa không?</summary>

Có, nếu nó có dữ liệu thay đổi được. An toàn lúc tạo không có nghĩa là an toàn lúc dùng.
</details>

<details>
<summary>3. Vì sao Singleton hay bị chê?</summary>

Nó giấu phụ thuộc, khó thay bằng bản giả khi test, và dữ liệu có thể dính từ test này sang test khác.
</details>

<details>
<summary>4. Thay thế bằng cách nào?</summary>

Tạo một object ở nơi khởi động ứng dụng rồi truyền vào constructor. Bean mặc định của Spring làm theo hướng này.
</details>
