package p18_mediator.after;

public class Main {
    public static void main(String[] args) {
        RegisterForm form = new RegisterForm();
        form.show();

        form.company.setChecked(true);
        form.show();

        form.taxCode.setText("0123456789");
        form.show();
    }
}

/** Mediator: cách các thành phần báo tin. */
interface FormMediator {
    void changed();
}

/** Colleague: chỉ biết mediator, không biết các thành phần khác. */
class CheckBox {
    private final FormMediator mediator;
    private boolean checked = false;

    CheckBox(FormMediator mediator) {
        this.mediator = mediator;
    }

    boolean isChecked() {
        return checked;
    }

    void setChecked(boolean checked) {
        this.checked = checked;
        mediator.changed();
    }
}

class TextField {
    private final FormMediator mediator;
    private String text = "";
    boolean visible = false;

    TextField(FormMediator mediator) {
        this.mediator = mediator;
    }

    String text() {
        return text;
    }

    void setText(String text) {
        this.text = text;
        mediator.changed();
    }
}

class Button {
    boolean enabled = true;
}

/** Concrete Mediator: toàn bộ quy tắc phối hợp nằm ở đây. */
class RegisterForm implements FormMediator {
    final CheckBox company = new CheckBox(this);
    final TextField taxCode = new TextField(this);
    final Button submit = new Button();

    public void changed() {
        taxCode.visible = company.isChecked();
        submit.enabled = !company.isChecked() || !taxCode.text().isBlank();
    }

    void show() {
        System.out.println("Hiện mã số thuế: " + taxCode.visible + ", bật nút Gửi: " + submit.enabled);
    }
}
