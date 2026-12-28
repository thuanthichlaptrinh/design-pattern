package p13_composite.exercise;

import java.util.ArrayList;
import java.util.List;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Component: thứ có thể bỏ vào giỏ hàng. */
interface CartItem {
    long price();

    /** Số sản phẩm lẻ bên trong, tính cả các tầng con. */
    int count();

    /** item có phải chính là phần tử này, hoặc nằm đâu đó bên trong nó không? */
    default boolean contains(CartItem item) {
        return this == item;
    }
}

/** Leaf: một sản phẩm lẻ. */
class Product implements CartItem {
    private final long price;

    Product(long price) {
        this.price = price;
    }

    public long price() {
        throw new UnsupportedOperationException("TODO 1");
    }

    public int count() {
        throw new UnsupportedOperationException("TODO 1");
    }
}

/** Composite: combo, giảm 10% trên tổng giá các món bên trong. Có thể chứa combo khác. */
class Combo implements CartItem {
    private final List<CartItem> items = new ArrayList<>();

    /** Thêm một món. Nếu việc này tạo thành vòng lặp thì ném IllegalArgumentException. */
    Combo add(CartItem item) {
        items.add(item);
        return this;
    }

    public long price() {
        throw new UnsupportedOperationException("TODO 2");
    }

    public int count() {
        throw new UnsupportedOperationException("TODO 3");
    }

    @Override
    public boolean contains(CartItem target) {
        throw new UnsupportedOperationException("TODO 4");
    }
}
