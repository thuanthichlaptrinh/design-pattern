package p16_abstract_factory.after;

public class Main {
    public static void main(String[] args) {
        new LoginScreen(new LightFactory()).render();
        new LoginScreen(new DarkFactory()).render();
    }
}

/** Abstract Product. */
interface Button {
    String draw();
}

interface Input {
    String draw();
}

/** Abstract Factory: mỗi method tạo một loại sản phẩm. */
interface UiFactory {
    Button createButton();

    Input createInput();
}

/** Client: chỉ biết interface, không biết đang dùng họ nào. */
class LoginScreen {
    private final Button button;
    private final Input input;

    LoginScreen(UiFactory factory) {
        this.button = factory.createButton();
        this.input = factory.createInput();
    }

    void render() {
        System.out.println(input.draw() + " + " + button.draw());
    }
}

/** Concrete Factory: mọi thứ tạo ra đều cùng một họ. */
class LightFactory implements UiFactory {
    public Button createButton() {
        return new LightButton();
    }

    public Input createInput() {
        return new LightInput();
    }
}

class DarkFactory implements UiFactory {
    public Button createButton() {
        return new DarkButton();
    }

    public Input createInput() {
        return new DarkInput();
    }
}

/** Concrete Product. */
class LightButton implements Button {
    public String draw() {
        return "nút sáng";
    }
}

class DarkButton implements Button {
    public String draw() {
        return "nút tối";
    }
}

class LightInput implements Input {
    public String draw() {
        return "ô nhập sáng";
    }
}

class DarkInput implements Input {
    public String draw() {
        return "ô nhập tối";
    }
}
