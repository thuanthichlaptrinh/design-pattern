package p18_mediator.before;

public class Main {
    public static void main(String[] args) {
        Button submit = new Button();
        TextField taxCode = new TextField(submit);
        CheckBox company = new CheckBox(taxCode, submit);
        show(taxCode, submit);

        company.setChecked(true);
        show(taxCode, submit);

        taxCode.setText("0123456789");
        show(taxCode, submit);
    }

    static void show(TextField taxCode, Button submit) {
        System.out.println("Hiện mã số thuế: " + taxCode.visible + ", bật nút Gửi: " + submit.enabled);
    }
}

class CheckBox {
    private final TextField taxCode;
    private final Button submit;

    CheckBox(TextField taxCode, Button submit) {
        this.taxCode = taxCode;
        this.submit = submit;
    }

    void setChecked(boolean checked) {
        taxCode.visible = checked;
        submit.enabled = !checked || !taxCode.text.isBlank();
    }
}

class TextField {
    private final Button submit;
    String text = "";
    boolean visible = false;

    TextField(Button submit) {
        this.submit = submit;
    }

    void setText(String text) {
        this.text = text;
        submit.enabled = !visible || !text.isBlank();
    }
}

class Button {
    boolean enabled = true;
}
