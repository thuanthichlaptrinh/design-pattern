# 15. Iterator

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/15-iterator.md) · Bài trước: [Chain of Responsibility](../p14_chain_of_responsibility/README.md) · Bài tiếp theo: [Abstract Factory](../p16_abstract_factory/README.md)

> Duyệt lần lượt từng phần tử mà không cần biết bên trong dữ liệu được tổ chức ra sao.

Giống nút "bài tiếp theo" của máy nghe nhạc: bạn chỉ bấm, còn nhạc nằm trên đĩa hay trên mạng là việc của máy.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p15_iterator/before/Main.java
```

Hãy tự viết thêm `countUsers(api)` để đếm số người dùng, rồi trả lời:

1. Bạn phải chép lại những dòng nào?
2. Nếu API đổi, báo hết trang bằng `null` thay vì danh sách rỗng, bạn phải sửa mấy chỗ?
3. `longestName()` có cần biết dữ liệu được chia trang không?

<details>
<summary>Xem câu trả lời</summary>

1. Cả phần quản lý trang: biến `page`, vòng `while`, và hai lần gọi `fetchPage`.
2. Mọi hàm có duyệt người dùng, giờ là ba.
3. Không. Nó chỉ cần từng cái tên.
</details>

## Bước 2. Hiểu ý tưởng

Đưa phần "đang ở đâu, còn nữa không, lấy cái kế tiếp" vào một object riêng. Java có sẵn hai interface cho việc này, và `for-each` tự làm việc với chúng:

```mermaid
classDiagram
    class Iterable~T~ {
        <<interface>>
        +iterator() Iterator
    }
    class Iterator~T~ {
        <<interface>>
        +hasNext() boolean
        +next() T
    }
    Iterable <|.. PagedUsers
    Iterator <|.. PageIterator
    PagedUsers ..> PageIterator : tạo mới mỗi lần duyệt
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Aggregate | `Iterable` | Thứ duyệt được |
| Concrete Aggregate | `PagedUsers` | Tạo iterator mới cho mỗi lần duyệt |
| Iterator | `Iterator` | Khai báo `hasNext()` và `next()` |
| Concrete Iterator | `PageIterator` | Nhớ vị trí, giấu việc phân trang |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p15_iterator/after/Main.java
```

Giờ viết `countUsers` trong [after/Main.java](after/Main.java). Nó chỉ còn là một vòng `for-each`, và chạy được với cả `List.of("An", "Bình")`.

**Cái giá phải trả:** tự viết iterator dễ sai ở phần tử đầu và cuối. Dữ liệu đã nằm trong `List` hay `Set` thì chúng có sẵn iterator, đừng viết lại.

## Bước 4. Tự làm

Viết iterator cho một dãy số và cho một cái cây. Hoàn thành các chỗ `TODO` trong [exercise/Sequences.java](exercise/Sequences.java):

- **Mức 1 (TODO 1 và 2):** iterator của `Range`, để chạy được `for (int i : new Range(1, 5))`.
- **Mức 2:** không có TODO mới. Mức này kiểm tra các quy ước mà mọi iterator phải giữ.
- **Mức 3 (TODO 3 và 4):** duyệt cây theo chiều sâu bằng một `Deque`.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p15_iterator/exercise/*.java && java -cp out p15_iterator.exercise.Check
```

<details>
<summary>Gợi ý mức 1 và 2</summary>

- `hasNext()` chỉ trả lời câu hỏi, không thay đổi gì. Việc tiến lên một bước là của `next()`.
- `next()` nên bắt đầu bằng việc kiểm tra `hasNext()`.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Lấy một nút khỏi chồng, đưa các con của nó vào chồng, rồi trả về tên nút đó.
- Chồng trả ra cái vào *sau cùng* trước. Muốn con đầu tiên ra trước thì phải đưa nó vào sau cùng, tức là đi ngược danh sách con.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p15_iterator.exercise;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

class Range implements Iterable<Integer> {
    private final int from;
    private final int to;

    Range(int from, int to) {
        this.from = from;
        this.to = to;
    }

    public Iterator<Integer> iterator() {
        return new RangeIterator(from, to);
    }
}

class RangeIterator implements Iterator<Integer> {
    private final int to;
    private int current;

    RangeIterator(int from, int to) {
        this.current = from;
        this.to = to;
    }

    public boolean hasNext() {
        return current <= to;
    }

    public Integer next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        int value = current;
        current++;
        return value;
    }
}

record Tree(String name, List<Tree> children) implements Iterable<String> {
    static Tree of(String name, Tree... children) {
        return new Tree(name, List.of(children));
    }

    public Iterator<String> iterator() {
        return new TreeIterator(this);
    }
}

class TreeIterator implements Iterator<String> {
    private final Deque<Tree> waiting = new ArrayDeque<>();

    TreeIterator(Tree root) {
        waiting.push(root);
    }

    public boolean hasNext() {
        return !waiting.isEmpty();
    }

    public String next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        Tree node = waiting.pop();
        List<Tree> children = node.children();
        for (int i = children.size() - 1; i >= 0; i--) {
            waiting.push(children.get(i));
        }
        return node.name();
    }
}
```

Đổi chồng (`push`/`pop`) thành hàng đợi (`addLast`/`pollFirst`) và thêm các con theo thứ tự xuôi, bạn sẽ được cách duyệt theo từng tầng. Bên gọi vẫn chỉ viết `for-each`.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Iterator tách phần nào ra khỏi phần nào?</summary>

Tách cách duyệt khỏi cách dữ liệu được tổ chức bên trong.
</details>

<details>
<summary>2. Hai quy ước quan trọng khi tự viết iterator?</summary>

Gọi `hasNext()` nhiều lần không làm nhảy phần tử, và `iterator()` trả về object mới mỗi lần.
</details>

<details>
<summary>3. Khi nào không nên tự viết?</summary>

Khi dữ liệu đã nằm trong collection có sẵn, hoặc khi chỉ cần lọc và biến đổi, lúc đó dùng `Stream`.
</details>

<details>
<summary>4. Vì sao xóa phần tử của <code>ArrayList</code> trong vòng <code>for-each</code> hay bị lỗi?</summary>

Vì iterator phát hiện danh sách đã bị sửa và ném `ConcurrentModificationException`. Hãy dùng `removeIf()` hoặc `Iterator.remove()`.
</details>
