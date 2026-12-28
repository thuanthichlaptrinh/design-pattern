# 21. Flyweight

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/21-flyweight.md) · Bài trước: [Prototype](../p20_prototype/README.md) · Bài tiếp theo: [Visitor](../p22_visitor/README.md)

> Dùng chung phần dữ liệu giống nhau giữa rất nhiều object để tiết kiệm bộ nhớ.

Giống sách trong thư viện: cả trường học chung vài cuốn, mỗi người chỉ giữ riêng tấm thẻ ghi mình đang đọc tới trang nào.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p21_flyweight/before/Main.java
```

Chương trình trồng 1000 cây và nạp ảnh 1000 lần. Hãy trả lời:

1. Có bao nhiêu ảnh thật sự khác nhau?
2. Trong các trường của `Tree`, trường nào riêng cho từng cây, trường nào giống nhau giữa các cây cùng loài?
3. Với một triệu cây, riêng phần ảnh chiếm khoảng bao nhiêu bộ nhớ?

<details>
<summary>Xem câu trả lời</summary>

1. Hai, mỗi loài một ảnh.
2. Riêng: `x` và `y`. Giống nhau: `species` và `image`.
3. 1.000.000 × 10 KB, khoảng 10 GB.
</details>

## Bước 2. Hiểu ý tưởng

Tách dữ liệu thành hai phần. Phần **giống nhau** (nội tại, *intrinsic*) để dùng chung, phần **riêng** (ngoại tại, *extrinsic*) thì mỗi object tự giữ:

```mermaid
classDiagram
    class Tree {
        -x
        -y
        -type TreeType
    }
    class TreeType {
        -species
        -image
        +draw(x, y)
    }
    class TreeTypes {
        +get(species) TreeType
    }
    Tree "1000" --> "2" TreeType : dùng chung
    TreeTypes o--> TreeType : giữ mỗi loại một bản
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Flyweight | `TreeType` | Giữ phần chung, bất biến |
| Flyweight Factory | `TreeTypes` | Bảo đảm mỗi loại chỉ tạo một lần |
| Context | `Tree` | Giữ phần riêng và trỏ tới phần chung |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy số lần nạp ảnh giảm từ 1000 xuống 2:

```bash
java p21_flyweight/after/Main.java
```

Lần này dòng cuối **khác** bản gốc: số lần nạp ảnh giảm từ 1000 xuống 2, còn hình vẽ thì y hệt. Thử tăng số cây lên 100.000 ở cả hai bản để thấy khác biệt rõ hơn. Bản `before` khi đó cần khoảng 1 GB.

**Cái giá phải trả:** code khó đọc hơn, vì một cái cây giờ nằm ở hai nơi. Chỉ nên dùng khi đã đo và thấy bộ nhớ là vấn đề thật.

## Bước 4. Tự làm

Trình soạn thảo lưu kiểu chữ cho từng ký tự. Văn bản có hàng chục nghìn ký tự nhưng chỉ vài kiểu chữ. Hoàn thành các chỗ `TODO` trong [exercise/Document.java](exercise/Document.java):

- **Mức 1 (TODO 1):** factory trả về cùng một object cho cùng thông số.
- **Mức 2 (TODO 2):** thêm chữ vào văn bản.
- **Mức 3 (TODO 3):** làm đậm một ký tự mà không ảnh hưởng những ký tự đang dùng chung kiểu với nó.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p21_flyweight/exercise/*.java && java -cp out p21_flyweight.exercise.Check
```

<details>
<summary>Gợi ý mức 1</summary>

- `record` có sẵn `equals()` và `hashCode()` theo nội dung, nên dùng được làm khóa của `Map`.
- Ghép chuỗi `font + size` làm khóa thì `"Arial1"` cỡ 2 và `"Arial"` cỡ 12 sẽ trùng nhau.
</details>

<details>
<summary>Gợi ý mức 2</summary>

- `text.toCharArray()` cho từng ký tự. Lấy kiểu chữ một lần, dùng cho cả đoạn.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Đừng tìm cách sửa `CharStyle`. Hãy xin factory một kiểu chữ khác, rồi thay phần tử tại vị trí đó bằng `chars.set(...)`.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p21_flyweight.exercise;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

record CharStyle(String font, int size, boolean bold) {}

class StyleFactory {
    private final Map<CharStyle, CharStyle> cache = new HashMap<>();

    CharStyle get(String font, int size, boolean bold) {
        CharStyle style = new CharStyle(font, size, bold);
        CharStyle existing = cache.putIfAbsent(style, style);
        return existing == null ? style : existing;
    }

    int size() {
        return cache.size();
    }
}

class Document {
    private record StyledChar(char value, CharStyle style) {}

    private final StyleFactory styles;
    private final List<StyledChar> chars = new ArrayList<>();

    Document(StyleFactory styles) {
        this.styles = styles;
    }

    void append(String text, String font, int size, boolean bold) {
        CharStyle style = styles.get(font, size, bold);
        for (char value : text.toCharArray()) {
            chars.add(new StyledChar(value, style));
        }
    }

    int length() {
        return chars.size();
    }

    CharStyle styleAt(int index) {
        return chars.get(index).style();
    }

    void makeBold(int index) {
        StyledChar old = chars.get(index);
        CharStyle bold = styles.get(old.style().font(), old.style().size(), true);
        chars.set(index, new StyledChar(old.value(), bold));
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder();
        for (StyledChar item : chars) {
            text.append(item.value());
        }
        return text.toString();
    }
}
```

Nếu `CharStyle` sửa được, `makeBold(1)` sẽ làm đậm cả ba ký tự vì chúng trỏ tới cùng một object. Đó là lý do flyweight phải bất biến.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Dữ liệu nội tại và ngoại tại khác nhau thế nào?</summary>

Nội tại giống nhau giữa nhiều object và được dùng chung. Ngoại tại là phần riêng của từng object.
</details>

<details>
<summary>2. Vì sao flyweight phải bất biến?</summary>

Vì nhiều nơi dùng chung. Sửa ở một nơi là mọi nơi khác đổi theo.
</details>

<details>
<summary>3. Vì sao so sánh <code>Integer</code> bằng <code>==</code> lúc đúng lúc sai?</summary>

Java dùng chung object cho các giá trị từ -128 đến 127, ngoài khoảng đó thì thường là object khác nhau. Hãy dùng `equals()`.
</details>

<details>
<summary>4. Khác Singleton ở đâu?</summary>

Singleton chỉ có *một* object cho cả class. Flyweight có *nhiều* object, mỗi bộ giá trị một cái.
</details>
