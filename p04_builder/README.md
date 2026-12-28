# 4. Builder

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/04-builder.md) · Bài trước: [Factory Method](../p03_factory_method/README.md) · Bài tiếp theo: [Decorator](../p05_decorator/README.md)

> Dựng một object phức tạp theo từng bước có tên rõ ràng, rồi kiểm tra và tạo nó ở bước cuối.

Giống điền phiếu gọi món: bạn đánh dấu dần từng mục, nộp phiếu thì bếp mới làm, và món đã làm xong thì không đổi theo phiếu nữa.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p04_builder/before/Main.java
```

Bây giờ email cần thêm **giờ hẹn gửi**, cũng là thông tin tùy chọn. Hãy tự thêm vào, rồi trả lời:

1. Muốn gửi email chỉ có giờ hẹn, không có CC, bạn phải viết lời gọi như thế nào?
2. Nhìn dòng `new Email("binh@example.com", "Họp nhóm", "9 giờ sáng mai", null, true)`, `null` và `true` nghĩa là gì?
3. Nếu đổi nhầm chỗ tiêu đề và nội dung, trình biên dịch có báo không?

<details>
<summary>Xem câu trả lời</summary>

1. Phải truyền đủ mọi tham số đứng trước, kể cả `null` và `false`, hoặc viết thêm constructor cho tổ hợp đó.
2. Phải mở class `Email` ra đếm vị trí mới biết: không có CC, và là email gấp.
3. Không, vì cả hai đều là `String`.
</details>

## Bước 2. Hiểu ý tưởng

Một object `Builder` nhận từng giá trị qua method có tên. Gọi `build()` thì nó kiểm tra rồi mới tạo `Email`:

```mermaid
classDiagram
    class Email {
        -Email(Builder)
        +builder(to, subject)$ Builder
    }
    class Builder {
        +body(text) Builder
        +cc(address) Builder
        +urgent() Builder
        +build() Email
    }
    Builder ..> Email : tạo
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Product | `Email` | Object cần tạo, bất biến |
| Builder | `Email.Builder` | Thu thập giá trị, kiểm tra rồi tạo |

Thông tin bắt buộc nằm ở `builder(to, subject)`. Thông tin tùy chọn là các method gọi sau đó.

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p04_builder/after/Main.java
```

Giờ thêm giờ hẹn gửi vào [after/Main.java](after/Main.java). Bạn thêm một trường và một method `sendAt(...)`. Ba lời gọi đang có trong `main` không phải sửa.

**Cái giá phải trả:** mỗi trường xuất hiện ở cả `Email` lẫn `Builder`, code dài gần gấp đôi. Object chỉ có hai, ba tham số bắt buộc thì constructor hoặc `record` gọn hơn.

## Bước 4. Tự làm

Tiệm pizza nhận bánh với kích cỡ bắt buộc, topping và ghi chú tùy chọn. Hoàn thành các chỗ `TODO` trong [exercise/Pizza.java](exercise/Pizza.java):

- **Mức 1 (TODO 1 đến 3):** `topping()`, `note()` và `build()`. Bánh có tối đa 5 topping.
- **Mức 2:** không có TODO mới. Bánh đã tạo không được đổi theo builder. Xem lại constructor của `Pizza`.
- **Mức 3 (TODO 4):** viết `toBuilder()` để làm một bánh gần giống bánh có sẵn.

Nên làm cả ba TODO của mức 1 rồi mới chạy kiểm tra, vì bài nào cũng cần `build()`.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p04_builder/exercise/*.java && java -cp out p04_builder.exercise.Check
```

<details>
<summary>Gợi ý mức 1</summary>

- `topping()` và `note()` đều kết thúc bằng `return this;`
- `build()` kiểm tra trước, rồi `return new Pizza(this);`
</details>

<details>
<summary>Gợi ý mức 2</summary>

- Constructor đang giữ chung một danh sách với builder. Ai thêm vào builder là bánh đổi theo.
- `List.copyOf(...)` vừa sao chép vừa trả về danh sách chỉ đọc.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Tạo `new Builder(size)`, rồi đưa ghi chú và từng topping của bánh hiện tại vào đó.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p04_builder.exercise;

import java.util.ArrayList;
import java.util.List;

enum Size {
    SMALL, MEDIUM, LARGE
}

class Pizza {
    static final int MAX_TOPPINGS = 5;

    private final Size size;
    private final List<String> toppings;
    private final String note;

    private Pizza(Builder builder) {
        this.size = builder.size;
        this.toppings = List.copyOf(builder.toppings);
        this.note = builder.note;
    }

    static Builder builder(Size size) {
        return new Builder(size);
    }

    Size size() {
        return size;
    }

    List<String> toppings() {
        return toppings;
    }

    String note() {
        return note;
    }

    Builder toBuilder() {
        Builder builder = new Builder(size).note(note);
        toppings.forEach(builder::topping);
        return builder;
    }

    static class Builder {
        private final Size size;
        private final List<String> toppings = new ArrayList<>();
        private String note = "";

        private Builder(Size size) {
            this.size = size;
        }

        Builder topping(String name) {
            toppings.add(name);
            return this;
        }

        Builder note(String note) {
            this.note = note;
            return this;
        }

        Pizza build() {
            if (toppings.size() > MAX_TOPPINGS) {
                throw new IllegalStateException("Tối đa " + MAX_TOPPINGS + " topping");
            }
            return new Pizza(this);
        }
    }
}
```

`List.copyOf` giải quyết cả hai bài của mức 2: bánh có danh sách riêng, và danh sách đó không sửa được.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Builder tách phần nào ra khỏi phần nào?</summary>

Tách quá trình thu thập và kiểm tra giá trị khỏi object hoàn chỉnh.
</details>

<details>
<summary>2. Thông tin bắt buộc nên đặt ở đâu?</summary>

Ở tham số của `builder(...)`. Thiếu là lỗi biên dịch, không phải đợi tới lúc chạy.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi object chỉ có vài tham số và đều bắt buộc. Constructor hoặc `record` là đủ.
</details>

<details>
<summary>4. Khác Factory Method ở đâu?</summary>

Factory Method trả lời "tạo *loại* nào". Builder trả lời "tạo *bằng những giá trị* nào", qua nhiều bước.
</details>
