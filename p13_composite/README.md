# 13. Composite

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/13-composite.md) · Bài trước: [Proxy](../p12_proxy/README.md) · Bài tiếp theo: [Chain of Responsibility](../p14_chain_of_responsibility/README.md)

> Xếp object thành cây, và cho phép xử lý một phần tử hay cả một nhóm theo cùng một cách.

Giống thùng hàng: trong thùng có món lẻ và có cả thùng nhỏ hơn. Muốn biết nặng bao nhiêu thì cứ cộng những thứ bên trong.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p13_composite/before/Main.java
```

Bây giờ có thêm **lối tắt** (shortcut), luôn chiếm 1 KB. Hãy tự thêm vào, rồi trả lời:

1. Ngoài viết class `Shortcut`, bạn phải sửa thêm chỗ nào?
2. Nếu còn có `countFiles()`, `print()`, `search()` viết theo kiểu `sizeOf()` thì sao?
3. `children` là `List<Object>`. Ai đó thêm một chuỗi vào đó thì lỗi lộ ra lúc nào?

<details>
<summary>Xem câu trả lời</summary>

1. Thêm một nhánh `else if` trong `sizeOf()`.
2. Mỗi hàm đều có chuỗi `instanceof` riêng, và đều phải sửa.
3. Tới lúc chạy `sizeOf()` mới lộ, trình biên dịch không báo.
</details>

## Bước 2. Hiểu ý tưởng

File và thư mục cùng một interface. Thư mục chỉ việc hỏi từng phần tử con, và nếu con lại là thư mục thì nó tự hỏi tiếp:

```mermaid
classDiagram
    class FileSystemItem {
        <<interface>>
        +name() String
        +size() int
    }
    FileSystemItem <|.. TextFile
    FileSystemItem <|.. Folder
    Folder o--> "*" FileSystemItem : chứa
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Component | `FileSystemItem` | Điểm chung của lá và nhóm |
| Leaf | `TextFile` | Phần tử cuối, trả lời trực tiếp |
| Composite | `Folder` | Hỏi các con rồi gộp kết quả |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p13_composite/after/Main.java
```

Giờ thêm `Shortcut` vào [after/Main.java](after/Main.java). Bạn chỉ viết một class, `Folder` không đổi.

**Cái giá phải trả:** mọi loại phần tử phải chung một interface, nên những phần tử quá khác nhau sẽ bị gượng ép. Dữ liệu chỉ có một tầng thì một `List` là đủ.

## Bước 4. Tự làm

Cửa hàng bán món lẻ và combo. Combo được giảm 10% trên tổng giá bên trong, và có thể chứa combo khác. Hoàn thành các chỗ `TODO` trong [exercise/Cart.java](exercise/Cart.java):

- **Mức 1 (TODO 1 đến 3):** giá và số lượng của món lẻ, của combo.
- **Mức 2:** không có TODO mới. Mức này kiểm tra combo lồng nhau và món chưa từng biết.
- **Mức 3 (TODO 4):** viết `contains()`, rồi dùng nó để sửa `add()` sao cho không tạo được vòng lặp.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p13_composite/exercise/*.java && java -cp out p13_composite.exercise.Check
```

<details>
<summary>Gợi ý mức 1 và 2</summary>

- Trong `Combo`, chỉ gọi `item.price()` và `item.count()`. Không cần `instanceof`.
- Tính 10% trên tổng: `total * 90 / 100`.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- `contains()` trả lời đúng nếu chính nó là món cần tìm, hoặc *một trong các con* chứa món đó.
- Trong `add(item)`, vòng lặp xuất hiện khi `item` đã chứa `this`.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p13_composite.exercise;

import java.util.ArrayList;
import java.util.List;

interface CartItem {
    long price();

    int count();

    default boolean contains(CartItem item) {
        return this == item;
    }
}

class Product implements CartItem {
    private final long price;

    Product(long price) {
        this.price = price;
    }

    public long price() {
        return price;
    }

    public int count() {
        return 1;
    }
}

class Combo implements CartItem {
    private final List<CartItem> items = new ArrayList<>();

    Combo add(CartItem item) {
        if (item.contains(this)) {
            throw new IllegalArgumentException("Combo không thể chứa chính nó");
        }
        items.add(item);
        return this;
    }

    public long price() {
        long total = 0;
        for (CartItem item : items) {
            total += item.price();
        }
        return total * 90 / 100;
    }

    public int count() {
        int total = 0;
        for (CartItem item : items) {
            total += item.count();
        }
        return total;
    }

    @Override
    public boolean contains(CartItem target) {
        if (this == target) {
            return true;
        }
        for (CartItem item : items) {
            if (item.contains(target)) {
                return true;
            }
        }
        return false;
    }
}
```

Nếu để lọt vòng lặp, `price()` sẽ gọi mãi không dừng cho tới khi `StackOverflowError`. Chặn ngay lúc thêm vào thì dễ tìm lỗi hơn nhiều.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Composite giúp bên gọi điều gì?</summary>

Không cần phân biệt một phần tử với cả nhóm, chỉ gọi cùng một method.
</details>

<details>
<summary>2. Nên đặt <code>add()</code> ở interface chung hay chỉ ở Composite?</summary>

Đặt ở Composite thì an toàn hơn, vì không gọi nhầm trên lá. Đặt ở interface thì bên gọi đỡ phải phân biệt kiểu.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi dữ liệu không có dạng cây, hoặc các phần tử khác nhau quá nhiều.
</details>

<details>
<summary>4. Khác Decorator ở đâu?</summary>

Cả hai đều chứa object cùng interface. Decorator bọc *một* object để thêm tính năng. Composite chứa *nhiều* object để gộp kết quả.
</details>
