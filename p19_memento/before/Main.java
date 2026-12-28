package p19_memento.before;

public class Main {
    public static void main(String[] args) {
        Editor editor = new Editor();
        History history = new History();

        editor.type("Xin chào");
        history.backup(editor);

        editor.type(" thế giới");
        System.out.println(editor);

        history.undo(editor);
        System.out.println(editor);
    }
}

class Editor {
    private String content = "";
    private int cursor = 0;

    void type(String text) {
        content = content.substring(0, cursor) + text + content.substring(cursor);
        cursor += text.length();
    }

    String getContent() {
        return content;
    }

    void setContent(String content) {
        this.content = content;
    }

    int getCursor() {
        return cursor;
    }

    void setCursor(int cursor) {
        this.cursor = cursor;
    }

    @Override
    public String toString() {
        return "\"" + content + "\", con trỏ ở " + cursor;
    }
}

class History {
    private String content;
    private int cursor;

    void backup(Editor editor) {
        content = editor.getContent();
        cursor = editor.getCursor();
    }

    void undo(Editor editor) {
        editor.setContent(content);
        editor.setCursor(cursor);
    }
}
