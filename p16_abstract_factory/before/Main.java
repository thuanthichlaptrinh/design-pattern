package p16_abstract_factory.before;

public class Main {
    public static void main(String[] args) {
        new LoginScreen("SÁNG").render();
        new LoginScreen("TỐI").render();
    }
}

class LoginScreen {
    private final String theme;

    LoginScreen(String theme) {
        this.theme = theme;
    }

    void render() {
        String input;
        if (theme.equals("SÁNG")) {
            input = new LightInput().draw();
        } else {
            input = new DarkInput().draw();
        }

        String button;
        if (theme.equals("SÁNG")) {
            button = new LightButton().draw();
        } else {
            button = new DarkButton().draw();
        }

        System.out.println(input + " + " + button);
    }
}

class LightButton {
    String draw() {
        return "nút sáng";
    }
}

class DarkButton {
    String draw() {
        return "nút tối";
    }
}

class LightInput {
    String draw() {
        return "ô nhập sáng";
    }
}

class DarkInput {
    String draw() {
        return "ô nhập tối";
    }
}
