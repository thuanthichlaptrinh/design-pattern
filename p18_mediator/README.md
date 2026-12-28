# 18. Mediator

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/18-mediator.md) · Bài trước: [Bridge](../p17_bridge/README.md) · Bài tiếp theo: [Memento](../p19_memento/README.md)

> Các object không nói chuyện trực tiếp với nhau, mà qua một object trung gian giữ quy tắc phối hợp.

Giống đài kiểm soát không lưu: phi công chỉ nói chuyện với đài, không tự thương lượng với từng máy bay khác.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p18_mediator/before/Main.java
```

Bây giờ form cần thêm ô chọn **"Tôi đồng ý điều khoản"**, chưa tick thì không bật nút Gửi. Hãy tự thêm vào, rồi trả lời:

1. Bạn phải sửa những class nào?
2. Quy tắc bật nút Gửi đang nằm ở mấy nơi?
3. Muốn dùng `CheckBox` này ở một form khác, không có mã số thuế, thì có được không?

<details>
<summary>Xem câu trả lời</summary>

1. Ít nhất là `CheckBox` và `TextField`, vì cả hai đều tự tính `submit.enabled`.
2. Hai nơi, trong `setChecked()` và `setText()`. Sửa một nơi mà quên nơi kia là sai.
3. Không, constructor của nó đòi phải có ô mã số thuế và nút Gửi.
</details>

## Bước 2. Hiểu ý tưởng

Mỗi thành phần chỉ báo cho object trung gian rằng "tôi vừa thay đổi". Trung gian quyết định ai phải làm gì:

```mermaid
flowchart LR
    C[CheckBox] -->|changed| F{{RegisterForm}}
    T[TextField] -->|changed| F
    F -->|hiện hoặc ẩn| T
    F -->|bật hoặc tắt| B[Button]
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Mediator | `FormMediator` | Khai báo cách báo tin |
| Concrete Mediator | `RegisterForm` | Giữ mọi quy tắc phối hợp |
| Colleague | `CheckBox`, `TextField`, `Button` | Làm việc của mình, không biết nhau |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p18_mediator/after/Main.java
```

Giờ thêm ô đồng ý điều khoản vào [after/Main.java](after/Main.java). Bạn chỉ sửa `RegisterForm`: thêm một `CheckBox` nữa và sửa một dòng trong `changed()`.

**Cái giá phải trả:** sự phức tạp không mất đi mà dồn về trung gian. Nếu để nó ôm cả nghiệp vụ, nó sẽ thành một class khổng lồ. Chỉ có hai object nói chuyện với nhau thì gọi thẳng dễ hiểu hơn.

## Bước 4. Tự làm

Viết một phòng chat, trong đó người dùng không giữ tham chiếu tới nhau. Hoàn thành các chỗ `TODO` trong [exercise/ChatRoom.java](exercise/ChatRoom.java):

- **Mức 1 (TODO 1 đến 3):** vào phòng và nhắn cho cả phòng.
- **Mức 2 (TODO 4 và 5):** nhắn riêng cho một người.
- **Mức 3 (TODO 6):** cấm một người nhắn cho cả phòng. Bạn phải sửa thêm `broadcast()`, nhưng không được sửa `User`.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p18_mediator/exercise/*.java && java -cp out p18_mediator.exercise.Check
```

<details>
<summary>Gợi ý mức 1</summary>

- `User.send()` chỉ có một dòng: nhờ `room` gửi giúp.
- Trong `broadcast()`, bỏ qua người gửi khi đi qua danh sách.
</details>

<details>
<summary>Gợi ý mức 2</summary>

- `users.get(receiverName)` trả về `null` nếu không có ai tên đó.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Đã có sẵn tập `muted`. `mute()` thêm tên vào đó, còn `broadcast()` kiểm tra trước khi gửi.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p18_mediator.exercise;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

interface ChatMediator {
    void broadcast(User sender, String text);

    void sendPrivate(User sender, String receiverName, String text);
}

class User {
    private final String name;
    private final ChatMediator room;
    private final List<String> inbox = new ArrayList<>();

    User(String name, ChatMediator room) {
        this.name = name;
        this.room = room;
    }

    String name() {
        return name;
    }

    List<String> inbox() {
        return inbox;
    }

    void send(String text) {
        room.broadcast(this, text);
    }

    void sendTo(String receiverName, String text) {
        room.sendPrivate(this, receiverName, text);
    }

    void receive(String message) {
        inbox.add(message);
    }
}

class ChatRoom implements ChatMediator {
    private final Map<String, User> users = new LinkedHashMap<>();
    private final Set<String> muted = new HashSet<>();

    void join(User user) {
        users.put(user.name(), user);
    }

    public void broadcast(User sender, String text) {
        if (muted.contains(sender.name())) {
            return;
        }
        for (User user : users.values()) {
            if (user != sender) {
                user.receive(sender.name() + ": " + text);
            }
        }
    }

    public void sendPrivate(User sender, String receiverName, String text) {
        User receiver = users.get(receiverName);
        if (receiver == null) {
            throw new IllegalArgumentException("Không có ai tên " + receiverName);
        }
        receiver.receive(sender.name() + " (riêng): " + text);
    }

    void mute(String name) {
        muted.add(name);
    }
}
```

Quy tắc cấm nhắn tin được thêm vào mà `User` không đổi dòng nào. Đó là lợi ích chính: quy tắc phối hợp chỉ có một chỗ ở.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Mediator tách phần nào ra khỏi phần nào?</summary>

Tách quy tắc phối hợp khỏi từng thành phần tham gia.
</details>

<details>
<summary>2. Rủi ro lớn nhất của Mediator là gì?</summary>

Trở thành class ôm mọi việc. Hãy giữ nó ở vai trò điều phối, và tách theo nhóm chức năng khi nó lớn dần.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi chỉ có hai object nói chuyện với nhau, hoặc quan hệ giữa chúng đơn giản và một chiều.
</details>

<details>
<summary>4. Khác Observer ở đâu?</summary>

Observer phát tin *một chiều* và không quan tâm ai nhận. Mediator *biết* các bên tham gia và quyết định ai phải làm gì.
</details>
