# 10. Command

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/10-command.md) · Bài trước: [State](../p09_state/README.md) · Bài tiếp theo: [Facade](../p11_facade/README.md)

> Biến một hành động thành object, để có thể lưu lại, chạy sau hoặc hoàn tác.

Giống phiếu gọi món trong nhà hàng: phiếu có thể xếp hàng, đọc lại, hủy đi. Người phục vụ chỉ cần chuyển phiếu, không cần biết nấu.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p10_command/before/Main.java
```

Bản này chỉ hoàn tác được **một** bước. Hãy thử gọi `editor.undo()` hai lần, rồi trả lời:

1. Muốn hoàn tác được nhiều bước thì cần lưu thêm những gì?
2. Thêm thao tác "viết hoa toàn bộ" thì phải sửa những method nào?
3. `TextEditor` đang làm mấy việc?

<details>
<summary>Xem câu trả lời</summary>

1. Một danh sách các thao tác đã làm, kèm dữ liệu riêng của từng thao tác.
2. Thêm method mới, và thêm một nhánh `else if` trong `undo()`.
3. Hai việc: sửa văn bản, và ghi nhớ lịch sử.
</details>

## Bước 2. Hiểu ý tưởng

Mỗi thao tác là một object, tự nhớ dữ liệu cần để hoàn tác. Lịch sử chỉ còn là một chồng các object đó:

```mermaid
classDiagram
    class Command {
        <<interface>>
        +execute()
        +undo()
    }
    class CommandHistory {
        +run(command)
        +undo()
    }
    CommandHistory o--> "*" Command : ghi nhớ
    Command <|.. AppendCommand
    Command <|.. ClearCommand
    AppendCommand --> TextEditor
    ClearCommand --> TextEditor
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Command | `Command` | Khai báo `execute()` và `undo()` |
| Concrete Command | `AppendCommand`, `ClearCommand` | Biết làm và biết hoàn tác |
| Receiver | `TextEditor` | Nơi làm việc thật |
| Invoker | `CommandHistory` | Chạy và ghi nhớ lệnh |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p10_command/after/Main.java
```

Giờ gọi `history.undo()` ba lần trong [after/Main.java](after/Main.java), bạn sẽ về lại văn bản rỗng ban đầu. Thử thêm `UpperCaseCommand`: không class nào đang có phải sửa.

**Cái giá phải trả:** mỗi thao tác là một class. Nếu không cần hoàn tác hay lưu lại, gọi thẳng method hoặc truyền một `Runnable` là đủ.

## Bước 4. Tự làm

Một ngôi nhà thông minh có đèn, điều hòa và một điều khiển từ xa có nút hoàn tác. Hoàn thành các chỗ `TODO` trong [exercise/SmartHome.java](exercise/SmartHome.java):

- **Mức 1 (TODO 1 và 2):** lệnh bật đèn và lệnh đặt nhiệt độ. Bạn cần tự thêm trường để nhớ tình trạng cũ.
- **Mức 2 (TODO 3 và 4):** nút bấm và nút hoàn tác của `RemoteControl`.
- **Mức 3 (TODO 5):** `MacroCommand` gộp nhiều lệnh thành một. Khi hoàn tác thì phải đi theo thứ tự nào?

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p10_command/exercise/*.java && java -cp out p10_command.exercise.Check
```

<details>
<summary>Gợi ý mức 1</summary>

- Ghi lại tình trạng cũ ngay đầu `execute()`, trước khi thay đổi.
- Hoàn tác "bật đèn" không phải lúc nào cũng là "tắt đèn": có thể đèn vốn đã bật.
</details>

<details>
<summary>Gợi ý mức 2</summary>

- `done.push(...)` để cất, `done.pop()` để lấy cái mới nhất.
- `pop()` trên một `Deque` rỗng sẽ ném lỗi, nên kiểm tra trước.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Mặc áo rồi khoác áo ngoài: khi cởi thì cởi cái nào trước?
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p10_command.exercise;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

interface Command {
    void execute();

    void undo();
}

class Light {
    private boolean on;

    Light(boolean on) {
        this.on = on;
    }

    boolean isOn() {
        return on;
    }

    void setOn(boolean on) {
        this.on = on;
    }
}

class AirConditioner {
    private int temperature;

    AirConditioner(int temperature) {
        this.temperature = temperature;
    }

    int temperature() {
        return temperature;
    }

    void setTemperature(int temperature) {
        this.temperature = temperature;
    }
}

class TurnOnCommand implements Command {
    private final Light light;
    private boolean wasOn;

    TurnOnCommand(Light light) {
        this.light = light;
    }

    public void execute() {
        wasOn = light.isOn();
        light.setOn(true);
    }

    public void undo() {
        light.setOn(wasOn);
    }
}

class SetTemperatureCommand implements Command {
    private final AirConditioner device;
    private final int target;
    private int previous;

    SetTemperatureCommand(AirConditioner device, int target) {
        this.device = device;
        this.target = target;
    }

    public void execute() {
        previous = device.temperature();
        device.setTemperature(target);
    }

    public void undo() {
        device.setTemperature(previous);
    }
}

class RemoteControl {
    private final Deque<Command> done = new ArrayDeque<>();

    void press(Command command) {
        command.execute();
        done.push(command);
    }

    void undo() {
        if (!done.isEmpty()) {
            done.pop().undo();
        }
    }
}

class MacroCommand implements Command {
    private final List<Command> commands;

    MacroCommand(List<Command> commands) {
        this.commands = commands;
    }

    public void execute() {
        for (Command command : commands) {
            command.execute();
        }
    }

    public void undo() {
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }
}
```

`MacroCommand` cũng là một `Command`, nên `RemoteControl` không cần biết nó gồm nhiều lệnh. Đây là ý tưởng của Composite mà bạn sẽ gặp ở bài 13.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Command tách phần nào ra khỏi phần nào?</summary>

Tách nơi kích hoạt hành động khỏi nơi thực hiện, và biến hành động thành thứ lưu lại được.
</details>

<details>
<summary>2. Dữ liệu để hoàn tác nằm ở đâu?</summary>

Trong chính object lệnh, được ghi lại lúc `execute()` chạy.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi chỉ cần gọi ngay một method, không cần lưu, xếp hàng hay hoàn tác.
</details>

<details>
<summary>4. Khác Strategy ở đâu?</summary>

Strategy là *nhiều cách* làm cùng một việc. Command là *nhiều việc* khác nhau, được đóng gói để chạy, lưu hoặc hoàn tác.
</details>
