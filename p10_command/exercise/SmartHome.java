package p10_command.exercise;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Command. */
interface Command {
    void execute();

    /** Đưa mọi thứ về đúng như trước khi execute() chạy. */
    void undo();
}

/** Receiver: đèn. */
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

/** Receiver: máy điều hòa. */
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

/** Bật đèn. */
class TurnOnCommand implements Command {
    private final Light light;

    TurnOnCommand(Light light) {
        this.light = light;
    }

    public void execute() {
        throw new UnsupportedOperationException("TODO 1");
    }

    public void undo() {
        throw new UnsupportedOperationException("TODO 1");
    }
}

/** Đặt nhiệt độ. */
class SetTemperatureCommand implements Command {
    private final AirConditioner device;
    private final int target;

    SetTemperatureCommand(AirConditioner device, int target) {
        this.device = device;
        this.target = target;
    }

    public void execute() {
        throw new UnsupportedOperationException("TODO 2");
    }

    public void undo() {
        throw new UnsupportedOperationException("TODO 2");
    }
}

/** Invoker: điều khiển từ xa, không biết lệnh làm gì bên trong. */
class RemoteControl {
    private final Deque<Command> done = new ArrayDeque<>();

    /** Chạy lệnh và ghi nhớ để hoàn tác. */
    void press(Command command) {
        throw new UnsupportedOperationException("TODO 3");
    }

    /** Hoàn tác lệnh gần nhất chưa hoàn tác. Không còn lệnh nào thì không làm gì. */
    void undo() {
        throw new UnsupportedOperationException("TODO 4");
    }
}

/** Một lệnh gồm nhiều lệnh con. */
class MacroCommand implements Command {
    private final List<Command> commands;

    MacroCommand(List<Command> commands) {
        this.commands = commands;
    }

    public void execute() {
        throw new UnsupportedOperationException("TODO 5");
    }

    public void undo() {
        throw new UnsupportedOperationException("TODO 5");
    }
}
