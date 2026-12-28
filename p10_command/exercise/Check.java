package p10_command.exercise;

import java.util.List;
import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("Mức 1: từng lệnh");
        check("Bật đèn", true, () -> {
            Light light = new Light(false);
            new TurnOnCommand(light).execute();
            return light.isOn();
        });
        check("Hoàn tác bật đèn", false, () -> {
            Light light = new Light(false);
            return runThenUndo(new TurnOnCommand(light), light);
        });
        check("Đèn vốn đang bật thì hoàn tác xong vẫn bật", true, () -> {
            Light light = new Light(true);
            return runThenUndo(new TurnOnCommand(light), light);
        });
        check("Đổi nhiệt độ rồi hoàn tác", "20, 26", () -> {
            AirConditioner device = new AirConditioner(26);
            Command command = new SetTemperatureCommand(device, 20);
            command.execute();
            int changed = device.temperature();
            command.undo();
            return changed + ", " + device.temperature();
        });

        System.out.println("Mức 2: điều khiển từ xa");
        check("Hoàn tác từng bước về đầu", "18, 22, 26", () -> {
            AirConditioner device = new AirConditioner(26);
            RemoteControl remote = new RemoteControl();
            remote.press(new SetTemperatureCommand(device, 22));
            remote.press(new SetTemperatureCommand(device, 18));
            String result = String.valueOf(device.temperature());
            remote.undo();
            result += ", " + device.temperature();
            remote.undo();
            return result + ", " + device.temperature();
        });
        check("Hoàn tác khi không còn gì thì không lỗi", 26, () -> {
            AirConditioner device = new AirConditioner(26);
            RemoteControl remote = new RemoteControl();
            remote.press(new SetTemperatureCommand(device, 22));
            remote.undo();
            remote.undo();
            return device.temperature();
        });

        System.out.println("Mức 3: một nút cho nhiều lệnh");
        check("Chạy đủ các lệnh con", "true, 20", () -> {
            Light light = new Light(false);
            AirConditioner device = new AirConditioner(26);
            new RemoteControl().press(new MacroCommand(List.of(
                    new TurnOnCommand(light), new SetTemperatureCommand(device, 20))));
            return light.isOn() + ", " + device.temperature();
        });
        check("Hoàn tác lệnh gộp phải đi đúng thứ tự", 26, () -> {
            AirConditioner device = new AirConditioner(26);
            RemoteControl remote = new RemoteControl();
            remote.press(new MacroCommand(List.of(
                    new SetTemperatureCommand(device, 22), new SetTemperatureCommand(device, 18))));
            remote.undo();
            return device.temperature();
        });

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static boolean runThenUndo(Command command, Light light) {
        command.execute();
        command.undo();
        return light.isOn();
    }

    private static void check(String name, Object expected, Supplier<Object> actual) {
        total++;
        try {
            Object value = actual.get();
            if (expected.equals(value)) {
                passed++;
                System.out.println("  ✓ " + name);
            } else {
                System.out.println("  ✗ " + name + ": cần " + expected + ", nhận được " + value);
            }
        } catch (UnsupportedOperationException e) {
            System.out.println("  ✗ " + name + ": chưa làm " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("  ✗ " + name + ": lỗi " + e);
        }
    }
}
