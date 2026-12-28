package p22_visitor.exercise;

import java.util.ArrayList;
import java.util.List;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Visitor: mỗi loại hàng có một method. */
interface ItemVisitor<R> {
    R visitBook(Book book);

    R visitFood(Food food);

    R visitGadget(Gadget gadget);
}

/** Element. */
interface Item {
    <R> R accept(ItemVisitor<R> visitor);
}

/** Concrete Element: sách. */
record Book(String title, long price) implements Item {
    public <R> R accept(ItemVisitor<R> visitor) {
        throw new UnsupportedOperationException("TODO 1");
    }
}

/** Concrete Element: thực phẩm, có cân nặng. */
record Food(String name, long price, int grams) implements Item {
    public <R> R accept(ItemVisitor<R> visitor) {
        throw new UnsupportedOperationException("TODO 1");
    }
}

/** Concrete Element: đồ điện tử. */
record Gadget(String name, long price) implements Item {
    public <R> R accept(ItemVisitor<R> visitor) {
        throw new UnsupportedOperationException("TODO 1");
    }
}

/** Concrete Visitor: tiền thuế. Sách miễn thuế, thực phẩm 5%, đồ điện tử 10% giá bán. */
class TaxCalculator implements ItemVisitor<Long> {
    public Long visitBook(Book book) {
        throw new UnsupportedOperationException("TODO 2");
    }

    public Long visitFood(Food food) {
        throw new UnsupportedOperationException("TODO 2");
    }

    public Long visitGadget(Gadget gadget) {
        throw new UnsupportedOperationException("TODO 2");
    }
}

/** Giỏ hàng: không biết gì về từng loại hàng hay từng thao tác. */
class Cart {
    private final List<Item> items;

    Cart(List<Item> items) {
        this.items = items;
    }

    /** Cho visitor đi qua mọi món, trả về các kết quả theo thứ tự. */
    <R> List<R> visitAll(ItemVisitor<R> visitor) {
        throw new UnsupportedOperationException("TODO 3");
    }

    /** Cộng kết quả của một visitor trả về số. */
    long sum(ItemVisitor<Long> visitor) {
        throw new UnsupportedOperationException("TODO 4");
    }
}

/** Phí giao hàng: sách 10.000, thực phẩm 20 đồng mỗi gam, đồ điện tử 30.000. */
class ShippingCalculator implements ItemVisitor<Long> {
    public Long visitBook(Book book) {
        throw new UnsupportedOperationException("TODO 5");
    }

    public Long visitFood(Food food) {
        throw new UnsupportedOperationException("TODO 5");
    }

    public Long visitGadget(Gadget gadget) {
        throw new UnsupportedOperationException("TODO 5");
    }
}
