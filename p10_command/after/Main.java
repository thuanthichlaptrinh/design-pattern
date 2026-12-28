package p10_command.after;

import java.util.ArrayDeque;
import java.util.Deque;

public class Main {
    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        CommandHistory history = new CommandHistory();
        history.run(new AppendCommand(editor, "Xin "));
        history.run(new AppendCommand(editor, "chào"));
        System.out.println("Sau khi gõ: [" + editor.text() + "]");
        history.run(new ClearCommand(editor));
        System.out.println("Sau khi xóa: [" + editor.text() + "]");
        history.undo();
        System.out.println("Hoàn tác: [" + editor.text() + "]");
    }
}

/** Command: một hành động biết cách tự hoàn tác. */
interface Command {
    void execute();

    void undo();
}

/** Receiver: làm việc thật, không biết gì về undo. */
class TextEditor {
    private String content = "";

    String text() {
        return content;
    }

    void setText(String text) {
        content = text;
    }
}

/** Concrete Command: nhớ đúng phần mình cần để hoàn tác. */
class AppendCommand implements Command {
    private final TextEditor editor;
    private final String text;

    AppendCommand(TextEditor editor, String text) {
        this.editor = editor;
        this.text = text;
    }

    public void execute() {
        editor.setText(editor.text() + text);
    }

    public void undo() {
        String current = editor.text();
        editor.setText(current.substring(0, current.length() - text.length()));
    }
}

class ClearCommand implements Command {
    private final TextEditor editor;
    private String backup = "";

    ClearCommand(TextEditor editor) {
        this.editor = editor;
    }

    public void execute() {
        backup = editor.text();
        editor.setText("");
    }

    public void undo() {
        editor.setText(backup);
    }
}

/** Invoker: chạy và ghi nhớ lệnh, không biết lệnh làm gì bên trong. */
class CommandHistory {
    private final Deque<Command> done = new ArrayDeque<>();

    void run(Command command) {
        command.execute();
        done.push(command);
    }

    void undo() {
        if (!done.isEmpty()) {
            done.pop().undo();
        }
    }
}
