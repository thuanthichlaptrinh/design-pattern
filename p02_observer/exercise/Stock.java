package p02_observer.exercise;

import java.util.ArrayList;
import java.util.List;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Event: giá của một mã cổ phiếu vừa đổi. */
record PriceChanged(String symbol, long oldPrice, long newPrice) {}

/** Observer: ai muốn theo dõi giá thì implement interface này. */
interface PriceListener {
    void onPriceChanged(PriceChanged event);
}

/** Subject: cổ phiếu, báo cho người nghe khi giá đổi. */
class Stock {
    private final String symbol;
    private long price;
    private final List<PriceListener> listeners = new ArrayList<>();

    Stock(String symbol, long price) {
        this.symbol = symbol;
        this.price = price;
    }

    long price() {
        return price;
    }

    void subscribe(PriceListener listener) {
        throw new UnsupportedOperationException("TODO 1");
    }

    void unsubscribe(PriceListener listener) {
        throw new UnsupportedOperationException("TODO 2");
    }

    /** Cập nhật giá rồi báo cho mọi người nghe. Giá không đổi thì không báo. */
    void setPrice(long newPrice) {
        throw new UnsupportedOperationException("TODO 3");
    }
}

/** Concrete Observer: ghi lại mọi giá mới, theo thứ tự nhận được. */
class PriceHistory implements PriceListener {
    private final List<Long> prices = new ArrayList<>();

    List<Long> prices() {
        return prices;
    }

    public void onPriceChanged(PriceChanged event) {
        throw new UnsupportedOperationException("TODO 4");
    }
}

/** Concrete Observer: đếm số lần giá đi từ dưới ngưỡng lên bằng hoặc vượt ngưỡng. */
class PriceAlert implements PriceListener {
    private final long threshold;
    private int count = 0;

    PriceAlert(long threshold) {
        this.threshold = threshold;
    }

    int count() {
        return count;
    }

    public void onPriceChanged(PriceChanged event) {
        throw new UnsupportedOperationException("TODO 5");
    }
}
