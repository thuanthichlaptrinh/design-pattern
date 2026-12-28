# 23. Interpreter

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/23-interpreter.md) · Bài trước: [Visitor](../p22_visitor/README.md)

> Biểu diễn một ngôn ngữ nhỏ bằng cây object, mỗi object biết tự tính giá trị của mình.

Giống xếp hình Lego: vài loại mảnh ghép cơ bản, ghép lại thành vô số quy tắc khác nhau mà không cần đúc thêm mảnh mới.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p23_interpreter/before/Main.java
```

Bộ phận marketing muốn có khuyến mãi mới **"SINH VIÊN"**: tuổi từ 18 trở lên và đơn từ 200. Hãy tự thêm vào, rồi trả lời:

1. Quy tắc đổi hằng tuần thì mỗi lần đổi phải làm những gì?
2. Người không biết lập trình có tự tạo được quy tắc mới không?
3. Muốn lưu quy tắc vào database rồi đọc lên thì phải lưu cái gì?

<details>
<summary>Xem câu trả lời</summary>

1. Sửa code, kiểm tra lại, rồi triển khai lại ứng dụng.
2. Không, vì quy tắc nằm cứng trong `if`.
3. Không có gì để lưu cả. Quy tắc là code, không phải dữ liệu.
</details>

## Bước 2. Hiểu ý tưởng

Xem điều kiện như một ngôn ngữ nhỏ. Mỗi loại mảnh ghép là một class, và một quy tắc là một cái cây:

```mermaid
flowchart TD
    A[And] --> B["AtLeast(age, 18)"]
    A --> C[Or]
    C --> D["AtLeast(vip, 1)"]
    C --> E["AtLeast(total, 500)"]
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Abstract Expression | `Expression` | Khai báo `interpret()` |
| Terminal Expression | `AtLeast` | Lá, tự trả lời |
| Nonterminal Expression | `And`, `Or` | Hỏi các con rồi gộp lại |
| Context | `Map<String, Integer>` | Dữ liệu dùng khi tính |

Hình dạng cây này chính là Composite. Interpreter thêm vào ý nghĩa: mỗi nút là một phần của ngôn ngữ.

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p23_interpreter/after/Main.java
```

Giờ thêm khuyến mãi "SINH VIÊN" vào [after/Main.java](after/Main.java). Bạn chỉ ghép các mảnh có sẵn, không viết thêm class hay `if` nào.

**Cái giá phải trả:** mỗi loại phép tính là một class, nên ngôn ngữ phức tạp sẽ có rất nhiều class. Khi đó hãy dùng công cụ sẵn có như SpEL hoặc ANTLR. Quy tắc hiếm khi đổi thì một câu `if` là đủ.

## Bước 4. Tự làm

Viết một máy tính nhỏ cho biểu thức số học. Hoàn thành các chỗ `TODO` trong [exercise/Calculator.java](exercise/Calculator.java):

- **Mức 1 (TODO 1 đến 3):** số, phép cộng, phép nhân.
- **Mức 2 (TODO 4):** biến, để một biểu thức tính được với nhiều giá trị.
- **Mức 3 (TODO 5):** đọc biểu thức từ chuỗi. Bài dùng cách viết *hậu tố* vì không cần dấu ngoặc và dễ đọc bằng một `Deque`.

Pattern Interpreter chỉ nói về cây và cách tính. Mức 3 là phần thêm, để bạn thấy cây được tạo ra từ đâu.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p23_interpreter/exercise/*.java && java -cp out p23_interpreter.exercise.Check
```

<details>
<summary>Gợi ý mức 1 và 2</summary>

- `Add` gọi `interpret(variables)` ở cả hai bên rồi cộng lại. Nó không cần biết hai bên là gì.
- `variables.get(name)` trả về `null` khi không có biến đó. Kiểm tra trước khi đổi sang `int`.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Gặp số hoặc biến: đẩy vào chồng. Gặp phép tính: lấy ra hai biểu thức, ghép lại, rồi đẩy kết quả vào.
- Cái lấy ra *trước* là vế phải.
- Đọc xong, trong chồng phải còn đúng một biểu thức.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p23_interpreter.exercise;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;

interface Expression {
    int interpret(Map<String, Integer> variables);
}

record Num(int value) implements Expression {
    public int interpret(Map<String, Integer> variables) {
        return value;
    }
}

record Add(Expression left, Expression right) implements Expression {
    public int interpret(Map<String, Integer> variables) {
        return left.interpret(variables) + right.interpret(variables);
    }
}

record Multiply(Expression left, Expression right) implements Expression {
    public int interpret(Map<String, Integer> variables) {
        return left.interpret(variables) * right.interpret(variables);
    }
}

record Var(String name) implements Expression {
    public int interpret(Map<String, Integer> variables) {
        Integer value = variables.get(name);
        if (value == null) {
            throw new IllegalArgumentException("Chưa có giá trị cho " + name);
        }
        return value;
    }
}

class PostfixParser {
    static Expression parse(String text) {
        Deque<Expression> stack = new ArrayDeque<>();
        for (String token : text.split(" ")) {
            if (token.equals("+") || token.equals("*")) {
                if (stack.size() < 2) {
                    throw new IllegalArgumentException("Thiếu số cho phép " + token);
                }
                Expression right = stack.pop();
                Expression left = stack.pop();
                stack.push(token.equals("+") ? new Add(left, right) : new Multiply(left, right));
            } else if (token.matches("\\d+")) {
                stack.push(new Num(Integer.parseInt(token)));
            } else {
                stack.push(new Var(token));
            }
        }
        if (stack.size() != 1) {
            throw new IllegalArgumentException("Thiếu phép tính: " + text);
        }
        return stack.pop();
    }
}
```

Biểu thức giờ là dữ liệu: lưu được dưới dạng chuỗi, đọc lên thành cây rồi tính với bất kỳ giá trị nào. Bản `before` không làm được việc này.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Interpreter gồm hai loại biểu thức nào?</summary>

Biểu thức lá (terminal) tự trả lời, và biểu thức ghép (nonterminal) hỏi các biểu thức con.
</details>

<details>
<summary>2. Pattern này có bao gồm việc đọc chuỗi thành cây không?</summary>

Không. Việc đó gọi là parsing, là một phần riêng.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi ngữ pháp phức tạp, khi đã có công cụ sẵn như SpEL, hoặc khi quy tắc hiếm khi đổi.
</details>

<details>
<summary>4. Khác Composite ở đâu?</summary>

Cấu trúc cây giống nhau. Composite nói về *cách tổ chức* phần tử và nhóm. Interpreter dùng cây đó để *tính giá trị* của một ngôn ngữ nhỏ.
</details>
