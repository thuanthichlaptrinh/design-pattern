package p08_template_method.exercise;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Abstract Class: quy trình pha đồ uống. */
abstract class BeverageMaker {
    /**
     * Template method. Trả về các bước theo đúng thứ tự:
     * "Đun nước", bước pha, "Rót ra cốc", rồi "Thêm ..." cho từng topping nếu có.
     */
    final List<String> make() {
        throw new UnsupportedOperationException("TODO 1");
    }

    /** Bước bắt buộc: mô tả cách pha. */
    protected abstract String brew();

    /** Hook: mặc định không có topping. */
    protected List<String> toppings() {
        return List.of();
    }
}

/** Trà: bước pha là "Ngâm trà", topping là "chanh". */
class Tea extends BeverageMaker {
    protected String brew() {
        throw new UnsupportedOperationException("TODO 2");
    }
}

/** Cà phê đen: bước pha là "Lọc cà phê", không có topping. */
class BlackCoffee extends BeverageMaker {
    protected String brew() {
        throw new UnsupportedOperationException("TODO 3");
    }
}

/** Cùng quy trình, nhưng nhận phần thay đổi từ ngoài vào thay vì qua class con. */
class RecipeMaker {
    private final Supplier<String> brew;
    private final List<String> toppings;

    RecipeMaker(Supplier<String> brew, List<String> toppings) {
        this.brew = brew;
        this.toppings = toppings;
    }

    /** Trả về các bước, thứ tự giống hệt BeverageMaker.make(). */
    List<String> make() {
        throw new UnsupportedOperationException("TODO 4");
    }
}
