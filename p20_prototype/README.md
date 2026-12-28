# 20. Prototype

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/20-prototype.md) · Bài trước: [Memento](../p19_memento/README.md) · Bài tiếp theo: [Flyweight](../p21_flyweight/README.md)

> Tạo object mới bằng cách sao chép một object mẫu, thay vì dựng lại từ đầu.

Giống nhân bản một file văn bản mẫu: chép ra một bản rồi chỉ sửa vài chỗ, bản mẫu vẫn còn nguyên.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p20_prototype/before/Main.java
```

Bây giờ báo cáo có thêm trường **màu nền**, và mọi bản mới phải giống bản mẫu. Hãy tự thêm vào, rồi trả lời:

1. Bạn phải sửa bao nhiêu chỗ trong `main`?
2. Thử bỏ `new ArrayList<>(...)` ở dòng tạo `january`, chỉ truyền `template.sections`. Bản mẫu và bản tháng 2 thay đổi ra sao?
3. Nếu các trường của `Report` là `private` thì `main` có chép được như thế này không?

<details>
<summary>Xem câu trả lời</summary>

1. Mọi chỗ đang chép báo cáo, giờ là hai.
2. Mục "Dự báo" xuất hiện ở cả ba bản, vì chúng dùng chung một danh sách.
3. Không, `main` không đọc được `font` và `sections`.
</details>

## Bước 2. Hiểu ý tưởng

Để object tự biết cách chép chính nó. Bên ngoài chỉ gọi `copy()` rồi sửa phần khác biệt:

```mermaid
classDiagram
    class Copyable~T~ {
        <<interface>>
        +copy() T
    }
    class Report {
        -title
        -font
        -sections
        +copy() Report
    }
    Copyable <|.. Report
    Report ..> Report : tạo bản sao
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Prototype | `Copyable` | Khai báo `copy()` |
| Concrete Prototype | `Report` | Tự sao chép đúng cách |
| Client | `main` | Xin bản sao rồi chỉnh sửa |

Có hai kiểu sao chép. **Chép nông** thì hai bản dùng chung các object bên trong. **Chép sâu** thì chép luôn cả chúng. Trường bất biến như `String` dùng chung vẫn an toàn.

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p20_prototype/after/Main.java
```

Giờ thêm màu nền vào [after/Main.java](after/Main.java). Hai chỗ gọi `template.copy()` không phải sửa, chỉ có `Report` và nơi tạo bản mẫu thay đổi.

**Cái giá phải trả:** thêm trường mới mà quên chép sâu thì lỗi rất khó thấy, vì chỉ lộ ra khi có người sửa một trong hai bản. Object bất biến thì khỏi cần chép, cứ dùng chung.

## Bước 4. Tự làm

Trò chơi tạo quái vật từ các con mẫu. Hoàn thành các chỗ `TODO` trong [exercise/Monsters.java](exercise/Monsters.java):

- **Mức 1 (TODO 1 và 2):** sao chép vũ khí và quái vật thường.
- **Mức 2 (TODO 3):** sao chép trùm, kể cả khi bên gọi chỉ biết đó là một `Monster`.
- **Mức 3 (TODO 4 và 5):** kho con mẫu, tạo quái vật mới theo tên.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p20_prototype/exercise/*.java && java -cp out p20_prototype.exercise.Check
```

<details>
<summary>Gợi ý mức 1</summary>

- `Weapon` sửa được, nên bản sao của quái vật phải có vũ khí riêng: `weapon.copy()`.
</details>

<details>
<summary>Gợi ý mức 2</summary>

- `Boss` ghi đè `copy()` và tạo `new Boss(...)`. Java tự gọi đúng bản của `Boss`, dù biến có kiểu `Monster`.
- Danh sách kỹ năng cũng cần chép riêng.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Cần chép ở cả hai chỗ: lúc cất vào kho và lúc lấy ra.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p20_prototype.exercise;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Weapon {
    private final String name;
    private int damage;

    Weapon(String name, int damage) {
        this.name = name;
        this.damage = damage;
    }

    void upgrade(int bonus) {
        damage += bonus;
    }

    Weapon copy() {
        return new Weapon(name, damage);
    }

    @Override
    public String toString() {
        return name + " " + damage;
    }
}

class Monster {
    private final String name;
    private final Weapon weapon;

    Monster(String name, Weapon weapon) {
        this.name = name;
        this.weapon = weapon;
    }

    String name() {
        return name;
    }

    Weapon weapon() {
        return weapon;
    }

    Monster copy() {
        return new Monster(name, weapon.copy());
    }

    @Override
    public String toString() {
        return name + " (" + weapon + ")";
    }
}

class Boss extends Monster {
    private final List<String> skills;

    Boss(String name, Weapon weapon, List<String> skills) {
        super(name, weapon);
        this.skills = skills;
    }

    void learn(String skill) {
        skills.add(skill);
    }

    @Override
    Boss copy() {
        return new Boss(name(), weapon().copy(), new ArrayList<>(skills));
    }

    @Override
    public String toString() {
        return super.toString() + " " + skills;
    }
}

class MonsterRegistry {
    private final Map<String, Monster> prototypes = new HashMap<>();

    void register(String key, Monster monster) {
        prototypes.put(key, monster.copy());
    }

    Monster spawn(String key) {
        Monster prototype = prototypes.get(key);
        if (prototype == null) {
            throw new IllegalArgumentException("Không có mẫu: " + key);
        }
        return prototype.copy();
    }
}
```

`MonsterRegistry` không có `if` nào theo loại quái vật. Thêm loại mới thì kho vẫn giữ nguyên.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Chép nông và chép sâu khác nhau ở đâu?</summary>

Chép nông dùng chung các object bên trong. Chép sâu thì chép luôn cả chúng.
</details>

<details>
<summary>2. Vì sao nên tránh <code>clone()</code> có sẵn của Java?</summary>

Nó chép nông, bỏ qua constructor, và phải implement `Cloneable`. Viết `copy()` hoặc copy constructor rõ ràng hơn.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi object bất biến, hoặc đơn giản tới mức `new` là đủ.
</details>

<details>
<summary>4. Khác Factory Method ở đâu?</summary>

Factory Method tạo object *mới từ đầu* qua class con. Prototype tạo object bằng cách *chép một object có sẵn*, kèm cả giá trị của nó.
</details>
