# 16. Abstract Factory

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/16-abstract-factory.md) · Bài trước: [Iterator](../p15_iterator/README.md) · Bài tiếp theo: [Bridge](../p17_bridge/README.md)

> Tạo cả một họ object đi cùng nhau, bảo đảm không trộn lẫn hai họ.

Giống mua nội thất theo bộ: chọn bộ "hiện đại" thì cả bàn lẫn ghế đều hiện đại, không sợ lạc tông.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p16_abstract_factory/before/Main.java
```

Bây giờ cần thêm giao diện **tương phản cao** cho người khó nhìn. Hãy tự thêm vào, rồi trả lời:

1. Ngoài hai class nút và ô nhập mới, bạn phải sửa bao nhiêu chỗ trong `render()`?
2. Nếu quên sửa một trong các chỗ đó thì màn hình trông ra sao? Trình biên dịch có báo không?
3. Ứng dụng có 20 màn hình viết theo kiểu này thì sao?

<details>
<summary>Xem câu trả lời</summary>

1. Hai chỗ, mỗi loại sản phẩm một chỗ.
2. Nhánh `else` sẽ đưa ra bản tối, nên màn hình lẫn lộn hai giao diện. Trình biên dịch không báo.
3. Phải sửa 20 màn hình, mỗi màn hình hai chỗ.
</details>

## Bước 2. Hiểu ý tưởng

Gom mọi lệnh `new` của một họ vào một factory. Ứng dụng chọn factory **một lần**, sau đó mọi thứ tự động cùng họ:

```mermaid
classDiagram
    class UiFactory {
        <<interface>>
        +createButton() Button
        +createInput() Input
    }
    class Button {
        <<interface>>
    }
    class Input {
        <<interface>>
    }
    UiFactory <|.. LightFactory
    UiFactory <|.. DarkFactory
    LoginScreen --> UiFactory : nhận một factory
    LoginScreen --> Button
    LoginScreen --> Input
    LightFactory ..> LightButton : tạo
    LightFactory ..> LightInput : tạo
    Button <|.. LightButton
    Input <|.. LightInput
```

Sơ đồ bỏ bớt `DarkButton` và `DarkInput` cho gọn.

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Abstract Factory | `UiFactory` | Khai báo cách tạo từng loại sản phẩm |
| Concrete Factory | `LightFactory`, `DarkFactory` | Tạo sản phẩm của một họ |
| Abstract Product | `Button`, `Input` | Interface của từng loại sản phẩm |
| Concrete Product | `LightButton`, `DarkInput`... | Sản phẩm thật |
| Client | `LoginScreen` | Chỉ dùng interface |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p16_abstract_factory/after/Main.java
```

Giờ thêm giao diện tương phản cao vào [after/Main.java](after/Main.java). Bạn viết ba class mới, còn `LoginScreen` không đổi.

**Cái giá phải trả:** thử thêm loại sản phẩm mới là `Checkbox`, bạn sẽ phải sửa `UiFactory` và *mọi* factory. Pattern này dễ thêm **họ**, khó thêm **loại**.

## Bước 4. Tự làm

Ứng dụng cần chỗ lưu file và hàng đợi tin nhắn. Hai thứ này phải cùng một nhà cung cấp. Hoàn thành các chỗ `TODO` trong [exercise/Cloud.java](exercise/Cloud.java):

- **Mức 1 (TODO 1 đến 3):** họ `Local`, giữ dữ liệu trong bộ nhớ.
- **Mức 2 (TODO 4):** `Uploader`, chỉ dùng interface nên chạy được với mọi họ.
- **Mức 3 (TODO 5):** họ `Fake` chỉ ghi lại các lời gọi, dùng khi test. Bạn không được sửa `Uploader`.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p16_abstract_factory/exercise/*.java && java -cp out p16_abstract_factory.exercise.Check
```

<details>
<summary>Gợi ý mức 1</summary>

- `Map.getOrDefault(name, "")` trả về chuỗi rỗng khi không có file.
- `Queue.add(...)` thêm vào cuối, `remove()` lấy ở đầu và ném lỗi nếu hàng đợi rỗng.
</details>

<details>
<summary>Gợi ý mức 2</summary>

- `Uploader` đã có sẵn `storage` và `queue`. Nếu bạn viết `new LocalStorage()` ở đây thì pattern mất tác dụng.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Có thể viết hai class `FakeStorage`, `FakeQueue`, hoặc dùng class ẩn danh như ở bài Factory Method.
- Hai sản phẩm phải ghi vào *cùng một* danh sách `log` thì mới thấy đúng thứ tự.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p16_abstract_factory.exercise;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

interface Storage {
    void save(String name, String content);

    String load(String name);
}

interface MessageQueue {
    void send(String message);

    String receive();
}

interface CloudFactory {
    Storage createStorage();

    MessageQueue createQueue();
}

class LocalStorage implements Storage {
    private final Map<String, String> files = new HashMap<>();

    public void save(String name, String content) {
        files.put(name, content);
    }

    public String load(String name) {
        return files.getOrDefault(name, "");
    }
}

class LocalQueue implements MessageQueue {
    private final Queue<String> messages = new ArrayDeque<>();

    public void send(String message) {
        messages.add(message);
    }

    public String receive() {
        return messages.isEmpty() ? "" : messages.remove();
    }
}

class LocalCloud implements CloudFactory {
    public Storage createStorage() {
        return new LocalStorage();
    }

    public MessageQueue createQueue() {
        return new LocalQueue();
    }
}

class Uploader {
    private final Storage storage;
    private final MessageQueue queue;

    Uploader(CloudFactory cloud) {
        this.storage = cloud.createStorage();
        this.queue = cloud.createQueue();
    }

    void upload(String name, String content) {
        storage.save(name, content);
        queue.send("Đã tải lên " + name);
    }
}

class FakeCloud implements CloudFactory {
    private final List<String> log;

    FakeCloud(List<String> log) {
        this.log = log;
    }

    public Storage createStorage() {
        return new Storage() {
            public void save(String name, String content) {
                log.add("save " + name);
            }

            public String load(String name) {
                return "";
            }
        };
    }

    public MessageQueue createQueue() {
        return new MessageQueue() {
            public void send(String message) {
                log.add("send " + message);
            }

            public String receive() {
                return "";
            }
        };
    }
}
```

Nhờ họ `Fake`, bạn kiểm tra được `Uploader` gọi đúng thứ tự mà không cần cloud thật. Đây là một lý do rất thực tế để dùng Abstract Factory.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Abstract Factory bảo đảm điều gì?</summary>

Các sản phẩm được tạo ra luôn cùng một họ.
</details>

<details>
<summary>2. Thêm gì thì dễ, thêm gì thì khó?</summary>

Dễ thêm họ mới, chỉ cần viết factory mới. Khó thêm loại sản phẩm mới, vì phải sửa mọi factory.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi chỉ có một loại sản phẩm, hoặc chỉ có một họ.
</details>

<details>
<summary>4. Khác Factory Method ở đâu?</summary>

Factory Method tạo *một* sản phẩm, qua việc class con ghi đè một method. Abstract Factory tạo *nhiều* sản phẩm cùng họ, qua một object factory được truyền vào.
</details>
