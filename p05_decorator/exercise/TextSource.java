package p05_decorator.exercise;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Component: một nguồn văn bản. */
interface TextSource {
    String read();
}

/** Concrete Component: trả về đúng nội dung được đưa vào. */
class PlainText implements TextSource {
    private final String content;

    PlainText(String content) {
        this.content = content;
    }

    public String read() {
        return content;
    }
}

/** Decorator: giữ nguồn bên trong. */
abstract class SourceDecorator implements TextSource {
    protected final TextSource inner;

    protected SourceDecorator(TextSource inner) {
        this.inner = inner;
    }
}

/** Bỏ khoảng trắng ở hai đầu. */
class TrimSource extends SourceDecorator {
    TrimSource(TextSource inner) {
        super(inner);
    }

    public String read() {
        throw new UnsupportedOperationException("TODO 1");
    }
}

/** Thêm "[" vào đầu và "]" vào cuối. */
class BracketSource extends SourceDecorator {
    BracketSource(TextSource inner) {
        super(inner);
    }

    public String read() {
        throw new UnsupportedOperationException("TODO 2");
    }
}

/** Chỉ đọc nguồn bên trong một lần, những lần sau trả lại kết quả đã nhớ. */
class CachedSource extends SourceDecorator {
    CachedSource(TextSource inner) {
        super(inner);
    }

    public String read() {
        throw new UnsupportedOperationException("TODO 3");
    }
}
