package p04_builder.exercise;

import java.util.ArrayList;
import java.util.List;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

enum Size {
    SMALL, MEDIUM, LARGE
}

/** Product: bánh pizza, không đổi được sau khi tạo. */
class Pizza {
    static final int MAX_TOPPINGS = 5;

    private final Size size;
    private final List<String> toppings;
    private final String note;

    private Pizza(Builder builder) {
        this.size = builder.size;
        this.toppings = builder.toppings; // mức 2: dòng này có an toàn không?
        this.note = builder.note;
    }

    static Builder builder(Size size) {
        return new Builder(size);
    }

    Size size() {
        return size;
    }

    List<String> toppings() {
        return toppings;
    }

    String note() {
        return note;
    }

    /** Tạo builder có sẵn mọi giá trị của bánh này, để làm một bản gần giống. */
    Builder toBuilder() {
        throw new UnsupportedOperationException("TODO 4");
    }

    /** Builder. */
    static class Builder {
        private final Size size;
        private final List<String> toppings = new ArrayList<>();
        private String note = "";

        private Builder(Size size) {
            this.size = size;
        }

        /** Thêm một loại topping, gọi được nhiều lần. */
        Builder topping(String name) {
            throw new UnsupportedOperationException("TODO 1");
        }

        /** Ghi chú cho bếp. */
        Builder note(String note) {
            throw new UnsupportedOperationException("TODO 2");
        }

        /** Tạo bánh. Quá MAX_TOPPINGS loại topping thì ném IllegalStateException. */
        Pizza build() {
            throw new UnsupportedOperationException("TODO 3");
        }
    }
}
