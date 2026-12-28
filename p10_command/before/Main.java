package p10_command.before;

public class Main {
    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        editor.append("Xin ");
        editor.append("chào");
        System.out.println("Sau khi gõ: [" + editor.text() + "]");
        editor.clear();
        System.out.println("Sau khi xóa: [" + editor.text() + "]");
        editor.undo();
        System.out.println("Hoàn tác: [" + editor.text() + "]");
    }
}

class TextEditor {
    private String content = "";
    private String lastAction = "";
    private String lastText = "";

    String text() {
        return content;
    }

    void append(String text) {
        content = content + text;
        lastAction = "APPEND";
        lastText = text;
    }

    void clear() {
        lastAction = "CLEAR";
        lastText = content;
        content = "";
    }

    void undo() {
        if (lastAction.equals("APPEND")) {
            content = content.substring(0, content.length() - lastText.length());
        } else if (lastAction.equals("CLEAR")) {
            content = lastText;
        }
        lastAction = "";
    }
}
