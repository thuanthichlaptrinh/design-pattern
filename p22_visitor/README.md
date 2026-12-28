# 22. Visitor

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/22-visitor.md) · Bài trước: [Flyweight](../p21_flyweight/README.md) · Bài tiếp theo: [Interpreter](../p23_interpreter/README.md)

> Thêm thao tác mới cho một nhóm class mà không phải sửa các class đó.

Giống các chuyên gia tới khám một tòa nhà: thợ điện, thợ nước, người thẩm định giá. Tòa nhà chỉ cần mở cửa, mỗi người tự biết phải làm gì ở từng phòng.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p22_visitor/before/Main.java
```

Bây giờ cần **xuất Markdown**: đoạn văn giữ nguyên, hình ảnh thành `![Sơ đồ lớp](uml.png)`. Hãy tự thêm vào, rồi trả lời:

1. Bạn phải sửa những class nào?
2. Nếu có 10 loại node thì sao?
3. Muốn đọc toàn bộ code xuất HTML, bạn phải mở những đâu?

<details>
<summary>Xem câu trả lời</summary>

1. `Node`, `Paragraph` và `Image`.
2. Phải sửa interface và cả 10 class.
3. Mọi class node, vì mỗi class giữ một mẩu.
</details>

## Bước 2. Hiểu ý tưởng

Đưa mỗi thao tác ra một class riêng gọi là *visitor*. Node chỉ có một method `accept()`, gọi lại đúng method dành cho loại của mình:

```mermaid
sequenceDiagram
    participant M as main
    participant P as Paragraph
    participant H as HtmlExporter
    M->>P: accept(html)
    P->>H: visitParagraph(this)
    H-->>P: thẻ p
    P-->>M: thẻ p
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Visitor | `NodeVisitor` | Một method cho mỗi loại node |
| Concrete Visitor | `HtmlExporter`, `WordCounter` | Mỗi class là một thao tác |
| Element | `Node` | Khai báo `accept()` |
| Concrete Element | `Paragraph`, `Image` | Gọi đúng method của mình |

Vì sao phải đi vòng qua `accept()`? Vì `main` chỉ biết đó là một `Node`. Chỉ chính `Paragraph` mới biết chắc nó là đoạn văn, nên để nó tự nói ra.

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p22_visitor/after/Main.java
```

Giờ thêm `MarkdownExporter` vào [after/Main.java](after/Main.java). Bạn viết một class, không sửa node nào.

**Cái giá phải trả:** thử thêm loại node mới là `Heading`, bạn sẽ phải sửa `NodeVisitor` và *mọi* visitor. Chỉ dùng khi các loại node ổn định còn thao tác hay thêm mới. Từ Java 21, `sealed interface` cùng `switch` theo kiểu làm được việc này gọn hơn, như [bản lý thuyết](../docs/22-visitor.md#khi-nào-không-nên-dùng) có nói.

## Bước 4. Tự làm

Cửa hàng bán sách, thực phẩm và đồ điện tử. Mỗi loại tính thuế và phí giao hàng một kiểu. Hoàn thành các chỗ `TODO` trong [exercise/Shop.java](exercise/Shop.java):

- **Mức 1 (TODO 1 và 2):** ba method `accept()`, và visitor tính thuế.
- **Mức 2 (TODO 3 và 4):** cho visitor đi qua cả giỏ hàng.
- **Mức 3 (TODO 5):** thêm thao tác tính phí giao hàng mà không sửa `Book`, `Food`, `Gadget`.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p22_visitor/exercise/*.java && java -cp out p22_visitor.exercise.Check
```

<details>
<summary>Gợi ý mức 1</summary>

- Mỗi `accept()` chỉ có một dòng, ví dụ `return visitor.visitBook(this);`
- Kiểu trả về là `Long`, nên viết `0L` thay vì `0`.
</details>

<details>
<summary>Gợi ý mức 2</summary>

- `visitAll()` gọi `item.accept(visitor)`, không cần `instanceof`.
- `sum()` dùng lại được `visitAll()`.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Cân nặng lấy bằng `food.grams()`. Nhân với `20L` để ra kiểu `long`.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p22_visitor.exercise;

import java.util.ArrayList;
import java.util.List;

interface ItemVisitor<R> {
    R visitBook(Book book);

    R visitFood(Food food);

    R visitGadget(Gadget gadget);
}

interface Item {
    <R> R accept(ItemVisitor<R> visitor);
}

record Book(String title, long price) implements Item {
    public <R> R accept(ItemVisitor<R> visitor) {
        return visitor.visitBook(this);
    }
}

record Food(String name, long price, int grams) implements Item {
    public <R> R accept(ItemVisitor<R> visitor) {
        return visitor.visitFood(this);
    }
}

record Gadget(String name, long price) implements Item {
    public <R> R accept(ItemVisitor<R> visitor) {
        return visitor.visitGadget(this);
    }
}

class TaxCalculator implements ItemVisitor<Long> {
    public Long visitBook(Book book) {
        return 0L;
    }

    public Long visitFood(Food food) {
        return food.price() * 5 / 100;
    }

    public Long visitGadget(Gadget gadget) {
        return gadget.price() * 10 / 100;
    }
}

class Cart {
    private final List<Item> items;

    Cart(List<Item> items) {
        this.items = items;
    }

    <R> List<R> visitAll(ItemVisitor<R> visitor) {
        List<R> results = new ArrayList<>();
        for (Item item : items) {
            results.add(item.accept(visitor));
        }
        return results;
    }

    long sum(ItemVisitor<Long> visitor) {
        long total = 0;
        for (Long value : visitAll(visitor)) {
            total += value;
        }
        return total;
    }
}

class ShippingCalculator implements ItemVisitor<Long> {
    public Long visitBook(Book book) {
        return 10_000L;
    }

    public Long visitFood(Food food) {
        return food.grams() * 20L;
    }

    public Long visitGadget(Gadget gadget) {
        return 30_000L;
    }
}
```

`Cart` chạy được với `LabelPrinter` trả về `String` lẫn `TaxCalculator` trả về `Long`, nhờ kiểu tổng quát `R`.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Visitor giúp thêm gì dễ hơn, và khiến thêm gì khó hơn?</summary>

Dễ thêm thao tác mới. Khó thêm loại phần tử mới, vì phải sửa mọi visitor.
</details>

<details>
<summary>2. <code>accept()</code> dùng để làm gì?</summary>

Để phần tử tự gọi đúng method dành cho loại của mình. Kỹ thuật này gọi là *double dispatch*.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi các loại phần tử hay thay đổi, hoặc chỉ có một hai thao tác.
</details>

<details>
<summary>4. Khác Strategy ở đâu?</summary>

Strategy thay *một* thuật toán cho một object. Visitor là một thao tác có *nhiều phiên bản*, mỗi loại phần tử một bản.
</details>
