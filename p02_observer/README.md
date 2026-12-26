# 2. Observer

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/02-observer.md) · Bài trước: [Strategy](../p01_strategy/README.md) · Bài tiếp theo: [Factory Method](../p03_factory_method/README.md)

> Khi có sự kiện, mọi người đã đăng ký đều được báo, còn bên phát không cần biết họ là ai.

Giống kênh YouTube: chủ kênh đăng video, ai đã đăng ký thì nhận thông báo. Chủ kênh không gọi cho từng người.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p02_observer/before/Main.java
```

Bây giờ có yêu cầu mới: đặt đơn xong thì **gửi thêm SMS**. Hãy tự thêm vào, rồi trả lời:

1. Bạn phải sửa class nào? Class đó có liên quan gì tới SMS không?
2. Muốn tạm tắt việc cộng điểm lúc đang chạy thì làm thế nào?
3. Muốn test riêng việc đặt đơn, không gửi email thật, thì làm thế nào?

<details>
<summary>Xem câu trả lời</summary>

1. Phải sửa `OrderService`. Nó chỉ nên lo việc đặt đơn, nhưng lại phải biết mọi việc diễn ra sau đó.
2. Phải thêm cờ và câu `if` vào `OrderService`.
3. Không làm được, vì `OrderService` tự `new EmailSender()` bên trong.
</details>

## Bước 2. Hiểu ý tưởng

Phần **ổn định** là "đơn đã được đặt". Phần **hay thay đổi** là những ai cần phản ứng. Observer cho bên phát giữ một danh sách người nghe, ai quan tâm thì tự đăng ký:

```mermaid
classDiagram
    class OrderPublisher {
        -List~OrderListener~ listeners
        +subscribe(listener)
        +unsubscribe(listener)
        +placeOrder(orderId, total)
    }
    class OrderListener {
        <<interface>>
        +onOrderPlaced(event)
    }
    OrderPublisher --> OrderListener : báo cho từng người
    OrderListener <|.. EmailListener
    OrderListener <|.. LoyaltyListener
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Subject | `OrderPublisher` | Giữ danh sách và phát sự kiện |
| Observer | `OrderListener` | Khai báo điểm chung của người nghe |
| Concrete Observer | `EmailListener`, `LoyaltyListener` | Mỗi class một phản ứng |
| Event | `OrderPlaced` | Dữ liệu gửi cho người nghe |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p02_observer/after/Main.java
```

Giờ thêm gửi SMS vào [after/Main.java](after/Main.java). Bạn chỉ viết thêm `SmsListener` và đăng ký nó trong `main`, còn `OrderPublisher` không đổi dòng nào.

**Đừng biến mọi thứ thành listener.** Việc giữ hàng trong kho nên được gọi trực tiếp: hết hàng thì đơn phải dừng lại. Observer hợp với những việc lỗi thì làm lại sau được, như gửi email hay cộng điểm.

## Bước 4. Tự làm

Viết phần theo dõi giá cổ phiếu. Hoàn thành các chỗ `TODO` trong [exercise/Stock.java](exercise/Stock.java):

- **Mức 1 (TODO 1 đến 3):** đăng ký, hủy đăng ký, đổi giá và báo tin. Giá không đổi thì không báo.
- **Mức 2 (TODO 4, 5):** viết hai người nghe. `PriceHistory` ghi lại các giá mới. `PriceAlert` đếm số lần giá đi từ dưới ngưỡng lên bằng hoặc vượt ngưỡng.
- **Mức 3:** không có TODO mới. Hãy cải thiện `Stock` để một người nghe ném lỗi, hoặc tự hủy đăng ký ngay lúc được báo, không ảnh hưởng tới người khác.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p02_observer/exercise/*.java && java -cp out p02_observer.exercise.Check
```

<details>
<summary>Gợi ý mức 1 và 2</summary>

- Trong `setPrice`, nhớ giữ lại giá cũ trước khi gán giá mới, vì sự kiện cần cả hai.
- Gán giá mới xong rồi mới báo. Nếu không, người nghe gọi `price()` sẽ thấy giá cũ.
- `PriceAlert` cần so cả `oldPrice` lẫn `newPrice` với ngưỡng.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Đặt `try/catch` ở trong hay ngoài vòng lặp thì những người sau vẫn được báo?
- Xóa phần tử khỏi `ArrayList` trong lúc đang duyệt nó sẽ gây `ConcurrentModificationException` hoặc bỏ sót phần tử. Hãy duyệt trên một bản sao, hoặc tìm hiểu `CopyOnWriteArrayList`.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p02_observer.exercise;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

record PriceChanged(String symbol, long oldPrice, long newPrice) {}

interface PriceListener {
    void onPriceChanged(PriceChanged event);
}

class Stock {
    private final String symbol;
    private long price;
    private final List<PriceListener> listeners = new CopyOnWriteArrayList<>();

    Stock(String symbol, long price) {
        this.symbol = symbol;
        this.price = price;
    }

    long price() {
        return price;
    }

    void subscribe(PriceListener listener) {
        listeners.add(listener);
    }

    void unsubscribe(PriceListener listener) {
        listeners.remove(listener);
    }

    void setPrice(long newPrice) {
        if (newPrice == price) {
            return;
        }
        PriceChanged event = new PriceChanged(symbol, price, newPrice);
        price = newPrice;
        for (PriceListener listener : listeners) {
            try {
                listener.onPriceChanged(event);
            } catch (RuntimeException e) {
                System.err.println("Người nghe bị lỗi: " + e.getMessage());
            }
        }
    }
}

class PriceHistory implements PriceListener {
    private final List<Long> prices = new ArrayList<>();

    List<Long> prices() {
        return prices;
    }

    public void onPriceChanged(PriceChanged event) {
        prices.add(event.newPrice());
    }
}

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
        if (event.oldPrice() < threshold && event.newPrice() >= threshold) {
            count++;
        }
    }
}
```

`CopyOnWriteArrayList` tạo bản sao mỗi khi danh sách thay đổi, nên vòng lặp đang chạy không bị ảnh hưởng. Nó hợp với danh sách người nghe: duyệt nhiều, thay đổi ít.

Khi chạy lời giải, dòng "Người nghe bị lỗi" hiện ra là đúng, do bài kiểm tra cố ý gây lỗi.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Observer tách phần nào ra khỏi phần nào?</summary>

Tách nơi phát sinh sự kiện khỏi những nơi phản ứng với sự kiện đó.
</details>

<details>
<summary>2. Quên hủy đăng ký thì có hại gì?</summary>

Bên phát vẫn giữ tham chiếu, nên người nghe không được thu gom và vẫn bị gọi. Đây là nguồn rò rỉ bộ nhớ hay gặp.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi việc đó thất bại thì thao tác chính cũng phải thất bại, khi các bước phải chạy đúng thứ tự, hoặc khi chỉ có một nơi nhận và khó có thêm.
</details>

<details>
<summary>4. Khác Strategy ở đâu?</summary>

Strategy chọn <em>một</em> cách làm và cần kết quả của nó. Observer báo cho <em>nhiều</em> nơi và không cần họ trả về gì.
</details>
