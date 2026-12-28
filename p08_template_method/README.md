# 8. Template Method

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/08-template-method.md) · Bài trước: [Singleton](../p07_singleton/README.md) · Bài tiếp theo: [State](../p09_state/README.md)

> Class cha cố định thứ tự các bước, class con chỉ điền vào những bước được phép thay.

Giống mẫu đơn in sẵn: các mục và thứ tự đã có, bạn chỉ điền vào chỗ trống.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p08_template_method/before/Main.java
```

Bây giờ mọi lần nhập đều phải in thêm dòng `Kiểm tra quyền` ngay sau `Bắt đầu nhập`. Hãy tự thêm vào, rồi trả lời:

1. Bạn phải sửa mấy chỗ? Nếu có 10 loại file thì sao?
2. Trong hai method `run()`, phần nào giống nhau, phần nào khác nhau?
3. Có gì bảo đảm người viết `JsonImporter` sau này sẽ in đủ các dòng đó không?

<details>
<summary>Xem câu trả lời</summary>

1. Hai chỗ, mỗi class một chỗ. 10 loại file là 10 chỗ.
2. Giống nhau: thứ tự các bước, việc lưu và đếm. Khác nhau: cách tách dữ liệu, và điều kiện bỏ qua dòng trống.
3. Không có gì cả, chỉ trông vào trí nhớ của người viết.
</details>

## Bước 2. Hiểu ý tưởng

Quy trình nằm trong một method `final` của class cha. Bước nào khác nhau thì để class con trả lời:

```mermaid
classDiagram
    class DataImporter {
        <<abstract>>
        +run(raw)
        #parse(raw)* List
        #isValid(item) boolean
    }
    DataImporter <|-- CsvImporter
    DataImporter <|-- LineImporter
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Template method | `run()` | Cố định thứ tự các bước |
| Bước bắt buộc | `parse()` | Class con phải viết |
| Hook | `isValid()` | Có sẵn mặc định, ghi đè nếu cần |
| Concrete Class | `CsvImporter`, `LineImporter` | Điền phần còn thiếu |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p08_template_method/after/Main.java
```

Giờ thêm dòng `Kiểm tra quyền` vào [after/Main.java](after/Main.java). Bạn chỉ sửa `DataImporter.run()`, và mọi loại file đều có.

**Cái giá phải trả:** class con dính chặt vào class cha, đọc một class phải mở cả class kia. Nếu chỉ khác nhau đúng một bước thì truyền một lambda vào gọn hơn.

## Bước 4. Tự làm

Quán nước pha mọi đồ uống theo cùng một quy trình. Hoàn thành các chỗ `TODO` trong [exercise/Beverages.java](exercise/Beverages.java):

- **Mức 1 (TODO 1 đến 3):** quy trình `make()`, trà và cà phê đen. Trà cần ghi đè thêm hook `toppings()`, bạn tự viết method này.
- **Mức 2:** không có TODO mới. Mức này kiểm tra `make()` với đồ uống nó chưa từng biết.
- **Mức 3 (TODO 4):** viết lại bằng cách truyền phần thay đổi từ ngoài vào, rồi so sánh hai bản.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p08_template_method/exercise/*.java && java -cp out p08_template_method.exercise.Check
```

<details>
<summary>Gợi ý mức 1 và 2</summary>

- `make()` gọi `brew()` và `toppings()`, không cần biết class con là ai.
- Không cần `if` cho trường hợp không có topping: vòng lặp trên danh sách rỗng sẽ không chạy lần nào.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Các bước giống hệt `make()` ở trên, chỉ đổi `brew()` thành `brew.get()`.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p08_template_method.exercise;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

abstract class BeverageMaker {
    final List<String> make() {
        List<String> steps = new ArrayList<>();
        steps.add("Đun nước");
        steps.add(brew());
        steps.add("Rót ra cốc");
        for (String topping : toppings()) {
            steps.add("Thêm " + topping);
        }
        return steps;
    }

    protected abstract String brew();

    protected List<String> toppings() {
        return List.of();
    }
}

class Tea extends BeverageMaker {
    protected String brew() {
        return "Ngâm trà";
    }

    @Override
    protected List<String> toppings() {
        return List.of("chanh");
    }
}

class BlackCoffee extends BeverageMaker {
    protected String brew() {
        return "Lọc cà phê";
    }
}

class RecipeMaker {
    private final Supplier<String> brew;
    private final List<String> toppings;

    RecipeMaker(Supplier<String> brew, List<String> toppings) {
        this.brew = brew;
        this.toppings = toppings;
    }

    List<String> make() {
        List<String> steps = new ArrayList<>();
        steps.add("Đun nước");
        steps.add(brew.get());
        steps.add("Rót ra cốc");
        for (String topping : toppings) {
            steps.add("Thêm " + topping);
        }
        return steps;
    }
}
```

Ở mức 3, bạn tạo được đồ uống mới mà không cần viết class. Đổi lại, không còn chỗ nào nhắc người dùng rằng "đây là bước bắt buộc" ngoài tham số của constructor.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Template Method tách phần nào ra khỏi phần nào?</summary>

Tách thứ tự các bước (cố định) khỏi chi tiết của từng bước (thay đổi).
</details>

<details>
<summary>2. Hook khác bước bắt buộc ở đâu?</summary>

Bước bắt buộc là `abstract`, class con phải viết. Hook đã có cách làm mặc định, ghi đè hay không cũng được.
</details>

<details>
<summary>3. Vì sao nên để template method là <code>final</code>?</summary>

Để class con không vô tình đổi thứ tự hoặc bỏ mất một bước.
</details>

<details>
<summary>4. Khác Strategy ở đâu?</summary>

Template Method thay một phần qua *kế thừa*, cố định theo class. Strategy thay qua *object truyền vào*, đổi được lúc chạy.
</details>
