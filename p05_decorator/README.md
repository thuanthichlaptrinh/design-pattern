# 5. Decorator

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/05-decorator.md) · Bài trước: [Builder](../p04_builder/README.md) · Bài tiếp theo: [Adapter](../p06_adapter/README.md)

> Bọc object trong một lớp vỏ cùng interface để thêm tính năng, và vỏ có thể bọc vỏ.

Giống mặc áo: thấy lạnh thì khoác thêm áo len, trời mưa thì thêm áo mưa. Bạn vẫn là bạn, và mặc bao nhiêu lớp là tùy lúc.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p05_decorator/before/Main.java
```

Bây giờ có nơi cần **viết hoa** tin nhắn trước khi gửi. Hãy tự thêm vào, rồi trả lời:

1. Bạn phải sửa những chỗ nào, kể cả nơi đang gọi `new SmsSender(...)`?
2. Đọc `new SmsSender(true, false)`, bạn có biết tính năng nào đang bật không?
3. Muốn gửi email cũng có chữ ký và log thì làm sao?

<details>
<summary>Xem câu trả lời</summary>

1. Thêm trường, thêm tham số constructor, thêm `if` trong `send()`, và sửa mọi lời gọi `new SmsSender(...)`.
2. Không, phải mở constructor ra xem thứ tự.
3. Phải chép lại phần chữ ký và log sang class mới, vì chúng dính liền với việc gửi SMS.
</details>

## Bước 2. Hiểu ý tưởng

Mỗi tính năng là một lớp vỏ. Vỏ cũng là một `MessageSender`, nên nó bọc được object gốc và bọc được cả vỏ khác:

```mermaid
classDiagram
    class MessageSender {
        <<interface>>
        +send(message)
    }
    class SenderDecorator {
        <<abstract>>
        #inner MessageSender
    }
    MessageSender <|.. SmsSender
    MessageSender <|.. SenderDecorator
    SenderDecorator o--> MessageSender : bọc
    SenderDecorator <|-- SignedSender
    SenderDecorator <|-- LoggingSender
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Component | `MessageSender` | Interface chung |
| Concrete Component | `SmsSender` | Làm việc chính |
| Decorator | `SenderDecorator` | Giữ object bên trong |
| Concrete Decorator | `SignedSender`, `LoggingSender` | Thêm một tính năng |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p05_decorator/after/Main.java
```

Giờ thêm tính năng viết hoa vào [after/Main.java](after/Main.java). Bạn chỉ viết `UpperCaseSender`, không sửa class nào đang có. Thử đặt nó ở trong rồi ở ngoài `SignedSender` để thấy **thứ tự bọc làm đổi kết quả**.

**Cái giá phải trả:** nhiều class nhỏ, và khi gỡ lỗi bạn phải đi qua từng lớp vỏ. Tính năng luôn bật và chỉ dùng một chỗ thì viết thẳng vào class là đủ.

## Bước 4. Tự làm

Một nguồn văn bản cần được xử lý theo nhiều cách, ghép tùy ý. Hoàn thành các chỗ `TODO` trong [exercise/TextSource.java](exercise/TextSource.java):

- **Mức 1 (TODO 1 và 2):** vỏ bỏ khoảng trắng và vỏ thêm ngoặc vuông.
- **Mức 2:** không có TODO mới. Trước khi chạy, hãy đoán kết quả của hai thứ tự bọc với nội dung `"  xin chào  "`.
- **Mức 3 (TODO 3):** vỏ nhớ kết quả. Bạn cần tự thêm trường để lưu.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p05_decorator/exercise/*.java && java -cp out p05_decorator.exercise.Check
```

<details>
<summary>Gợi ý mức 1 và 2</summary>

- Luôn lấy nội dung bằng `inner.read()`, rồi mới xử lý.
- Đừng kiểm tra kiểu của `inner`. Vỏ không cần biết mình đang bọc cái gì.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Thêm trường `private String cached;`. Nếu nó còn `null` thì mới gọi `inner.read()`.
- Đừng đọc sẵn trong constructor, vì có thể sẽ không ai cần tới nội dung.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p05_decorator.exercise;

interface TextSource {
    String read();
}

class PlainText implements TextSource {
    private final String content;

    PlainText(String content) {
        this.content = content;
    }

    public String read() {
        return content;
    }
}

abstract class SourceDecorator implements TextSource {
    protected final TextSource inner;

    protected SourceDecorator(TextSource inner) {
        this.inner = inner;
    }
}

class TrimSource extends SourceDecorator {
    TrimSource(TextSource inner) {
        super(inner);
    }

    public String read() {
        return inner.read().trim();
    }
}

class BracketSource extends SourceDecorator {
    BracketSource(TextSource inner) {
        super(inner);
    }

    public String read() {
        return "[" + inner.read() + "]";
    }
}

class CachedSource extends SourceDecorator {
    private String cached;

    CachedSource(TextSource inner) {
        super(inner);
    }

    public String read() {
        if (cached == null) {
            cached = inner.read();
        }
        return cached;
    }
}
```

`CachedSource` quyết định *có gọi* object bên trong hay không, nên nhiều người gọi nó là Proxy. Bạn sẽ gặp lại chỗ giao nhau này ở bài Proxy.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Vì sao vỏ phải cùng interface với object bên trong?</summary>

Để bên gọi không nhận ra khác biệt, và để vỏ này bọc được vỏ kia.
</details>

<details>
<summary>2. Thứ tự bọc có quan trọng không?</summary>

Có. Lớp ngoài xử lý kết quả của lớp trong, nên đổi thứ tự có thể ra kết quả khác.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi interface có quá nhiều method phải chuyển tiếp, hoặc tính năng luôn bật và chỉ dùng ở một chỗ.
</details>

<details>
<summary>4. Khác kế thừa ở đâu?</summary>

Kế thừa cố định tính năng lúc viết code và cần một class cho mỗi tổ hợp. Decorator ghép tính năng lúc chạy.
</details>
