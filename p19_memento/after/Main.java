package p19_memento.after;

import java.util.ArrayDeque;
import java.util.Deque;

public class Main {
    public static void main(String[] args) {
        Editor editor = new Editor();
        History history = new History();

        editor.type("Xin chào");
        history.push(editor.save());

        editor.type(" thế giới");
        System.out.println(editor);

        editor.restore(history.pop());
        System.out.println(editor);
    }
}

/** Originator: tự chụp và tự khôi phục trạng thái của mình. */
class Editor {
    private String content = "";
    private int cursor = 0;

    void type(String text) {
        content = content.substring(0, cursor) + text + content.substring(cursor);
        cursor += text.length();
    }

    Snapshot save() {
        return new Snapshot(content, cursor);
    }

    void restore(Snapshot snapshot) {
        content = snapshot.content;
        cursor = snapshot.cursor;
    }

    @Override
    public String toString() {
        return "\"" + content + "\", con trỏ ở " + cursor;
    }

    /** Memento: bất biến, các trường là private nên chỉ Editor đọc được. */
    static class Snapshot {
        private final String content;
        private final int cursor;

        private Snapshot(String content, int cursor) {
            this.content = content;
            this.cursor = cursor;
        }
    }
}

/** Caretaker: cất giữ bản chụp mà không mở ra xem. */
class History {
    private final Deque<Editor.Snapshot> snapshots = new ArrayDeque<>();

    void push(Editor.Snapshot snapshot) {
        snapshots.push(snapshot);
    }

    Editor.Snapshot pop() {
        return snapshots.pop();
    }
}
