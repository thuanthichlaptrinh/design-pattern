package p21_flyweight.exercise;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Flyweight: kiểu chữ, dùng chung giữa rất nhiều ký tự nên phải bất biến. */
record CharStyle(String font, int size, boolean bold) {}

/** Flyweight Factory. */
class StyleFactory {
    private final Map<CharStyle, CharStyle> cache = new HashMap<>();

    /** Cùng font, cỡ và độ đậm thì luôn trả về cùng một object. */
    CharStyle get(String font, int size, boolean bold) {
        throw new UnsupportedOperationException("TODO 1");
    }

    /** Số kiểu chữ khác nhau đã tạo. */
    int size() {
        return cache.size();
    }
}

/** Context: văn bản. Mỗi ký tự chỉ giữ chữ của mình và một tham chiếu tới kiểu dùng chung. */
class Document {
    private record StyledChar(char value, CharStyle style) {}

    private final StyleFactory styles;
    private final List<StyledChar> chars = new ArrayList<>();

    Document(StyleFactory styles) {
        this.styles = styles;
    }

    /** Thêm từng ký tự của text vào cuối văn bản, với kiểu chữ lấy từ factory. */
    void append(String text, String font, int size, boolean bold) {
        throw new UnsupportedOperationException("TODO 2");
    }

    int length() {
        return chars.size();
    }

    CharStyle styleAt(int index) {
        return chars.get(index).style();
    }

    /** Làm đậm đúng một ký tự, giữ nguyên font và cỡ. Các ký tự khác không đổi. */
    void makeBold(int index) {
        throw new UnsupportedOperationException("TODO 3");
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder();
        for (StyledChar item : chars) {
            text.append(item.value());
        }
        return text.toString();
    }
}
