# 19. Memento

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/19-memento.md) · Bài trước: [Mediator](../p18_mediator/README.md) · Bài tiếp theo: [Prototype](../p20_prototype/README.md)

> Chụp lại trạng thái của một object để khôi phục sau này, mà không để lộ bên trong nó có gì.

Giống điểm lưu trong game: bạn cất file lưu đi, chơi hỏng thì nạp lại. Bạn không cần biết trong file đó ghi những gì.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p19_memento/before/Main.java
```

Bây giờ `Editor` có thêm trường **`bold`** (đang bật chữ đậm hay không), và hoàn tác phải khôi phục cả trường này. Hãy tự thêm vào, rồi trả lời:

1. Bạn phải sửa những class nào?
2. Các method `setContent` và `setCursor` sinh ra để phục vụ ai?
3. Ai đó gọi `editor.setCursor(999)` thì chuyện gì xảy ra ở lần gõ tiếp theo?

<details>
<summary>Xem câu trả lời</summary>

1. Cả `Editor` lẫn `History`. Quên `History` thì hoàn tác thiếu mà không ai báo.
2. Chỉ để phục vụ `History`, nhưng mọi nơi khác cũng gọi được.
3. `substring` ném lỗi, vì con trỏ nằm ngoài nội dung.
</details>

## Bước 2. Hiểu ý tưởng

Để chính `Editor` chụp và khôi phục. `History` chỉ cất bản chụp, không nhìn vào trong:

```mermaid
sequenceDiagram
    participant M as main
    participant E as Editor
    participant H as History
    M->>E: save()
    E-->>M: Snapshot
    M->>H: push(snapshot)
    Note over M,E: gõ thêm, rồi muốn hoàn tác
    M->>H: pop()
    H-->>M: Snapshot
    M->>E: restore(snapshot)
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Originator | `Editor` | Tự chụp và tự khôi phục |
| Memento | `Editor.Snapshot` | Bất biến, chỉ `Editor` đọc được |
| Caretaker | `History` | Cất giữ, không mở ra xem |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p19_memento/after/Main.java
```

Giờ thêm `bold` vào [after/Main.java](after/Main.java). Mọi thay đổi đều nằm trong `Editor` và `Snapshot` lồng bên trong nó, `History` không đổi.

**Cái giá phải trả:** mỗi bản chụp giữ toàn bộ trạng thái, nên chụp thường xuyên với dữ liệu lớn sẽ tốn bộ nhớ. Object vốn đã bất biến thì không cần pattern này, chỉ cần giữ lại bản cũ.

## Bước 4. Tự làm

Làm điểm lưu cho một trò chơi. Hoàn thành các chỗ `TODO` trong [exercise/Game.java](exercise/Game.java):

- **Mức 1 (TODO 1 và 2):** `save()` và `restore()` của `Hero`.
- **Mức 2:** không có TODO mới. Bản chụp không được đổi theo nhân vật. Xem lại constructor của `SavePoint` và method `restore()`.
- **Mức 3 (TODO 3 và 4):** nơi cất bản lưu, chỉ giữ một số bản mới nhất.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p19_memento/exercise/*.java && java -cp out p19_memento.exercise.Check
```

<details>
<summary>Gợi ý mức 1</summary>

- `Hero` đọc được các trường `private` của `SavePoint`, vì `SavePoint` nằm bên trong nó.
</details>

<details>
<summary>Gợi ý mức 2</summary>

- `items` là một `List` sửa được. Giữ chung danh sách thì nhặt đồ sau khi lưu sẽ làm hỏng bản chụp.
- Cần sao chép ở *cả hai chiều*: lúc chụp và lúc khôi phục.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Thống nhất một đầu là "mới nhất". Chẳng hạn thêm bằng `addLast`, lấy ra bằng `removeLast`, bỏ bản cũ bằng `removeFirst`.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p19_memento.exercise;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

class Hero {
    private int health = 100;
    private List<String> items = new ArrayList<>();

    void takeDamage(int amount) {
        health -= amount;
    }

    void pickUp(String item) {
        items.add(item);
    }

    @Override
    public String toString() {
        return health + " máu, đồ " + items;
    }

    SavePoint save() {
        return new SavePoint(health, items);
    }

    void restore(SavePoint point) {
        health = point.health;
        items = new ArrayList<>(point.items);
    }

    static class SavePoint {
        private final int health;
        private final List<String> items;

        private SavePoint(int health, List<String> items) {
            this.health = health;
            this.items = List.copyOf(items);
        }
    }
}

class SaveSlots {
    private final int limit;
    private final Deque<Hero.SavePoint> points = new ArrayDeque<>();

    SaveSlots(int limit) {
        this.limit = limit;
    }

    int size() {
        return points.size();
    }

    void push(Hero.SavePoint point) {
        points.addLast(point);
        if (points.size() > limit) {
            points.removeFirst();
        }
    }

    Hero.SavePoint pop() {
        if (points.isEmpty()) {
            throw new IllegalStateException("Không còn bản lưu nào");
        }
        return points.removeLast();
    }
}
```

Nếu `restore()` gán thẳng `items = point.items`, lần nhặt đồ kế tiếp sẽ lỗi vì `List.copyOf` trả về danh sách chỉ đọc. Lỗi hiện ra ngay như vậy tốt hơn là bản lưu bị hỏng trong im lặng.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Vì sao Caretaker không được đọc nội dung bản chụp?</summary>

Để giữ đóng gói: thêm trường vào Originator thì Caretaker không phải sửa.
</details>

<details>
<summary>2. Trạng thái có chứa <code>List</code> thì cần chú ý gì?</summary>

Phải sao chép danh sách, cả lúc chụp và lúc khôi phục.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi trạng thái lớn và chụp liên tục, hoặc khi object vốn đã bất biến.
</details>

<details>
<summary>4. Khác hoàn tác bằng Command ở đâu?</summary>

Command nhớ *thao tác* và làm ngược lại, tốn ít bộ nhớ. Memento nhớ *trạng thái*, dễ viết đúng hơn nhưng tốn bộ nhớ hơn.
</details>
