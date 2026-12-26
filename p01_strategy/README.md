# 1. Strategy

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/01-strategy.md) · Bài tiếp theo: [Observer](../p02_observer/README.md)

> Tách mỗi cách làm thành một object riêng, để thay đổi qua lại mà không sửa nơi sử dụng.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p01_strategy/before/Main.java
```

Bây giờ cửa hàng cần thêm **giao tiết kiệm** (`ECONOMY`), tính theo thùng: mỗi thùng chứa tối đa 5 kg, giá 20.000 đồng, thùng lẻ vẫn tính tròn. Ví dụ 3 kg là 1 thùng, 7 kg là 2 thùng.

Hãy tự thêm vào và in thử với đơn 200.000 đồng, nặng 3 kg (kết quả đúng là 220000). Rồi trả lời:

1. Bạn phải sửa class nào?
2. Nếu có 10 cách giao thì method `total()` trông ra sao?
3. Muốn test riêng công thức giao nhanh thì làm thế nào?

<details>
<summary>Xem câu trả lời</summary>

1. Phải sửa `Checkout`, class đang chạy đúng. Sửa một công thức có thể làm hỏng công thức khác.
2. Dài thêm một nhánh cho mỗi cách giao, và `Checkout` phải biết hết mọi công thức.
3. Không test riêng được, phải đi qua `total()`.
</details>

## Bước 2. Hiểu ý tưởng

Phần **hay thay đổi** là công thức tính phí. Phần **ổn định** là "tổng tiền = tiền hàng + phí giao". Strategy tách hai phần này ra:

```mermaid
classDiagram
    class Checkout {
        -ShippingStrategy shipping
        +total(itemsPrice, weightKg) long
    }
    class ShippingStrategy {
        <<interface>>
        +fee(weightKg) long
    }
    Checkout --> ShippingStrategy : gọi fee()
    ShippingStrategy <|.. StandardShipping
    ShippingStrategy <|.. ExpressShipping
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Context | `Checkout` | Dùng strategy, không biết đó là loại nào |
| Strategy | `ShippingStrategy` | Khai báo điểm chung |
| Concrete Strategy | `StandardShipping`, `ExpressShipping` | Mỗi class một công thức |

## Bước 3. So sánh

Mở hai bản cạnh nhau: trong Explorer của VS Code, bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p01_strategy/after/Main.java
```

Giờ thêm giao tiết kiệm vào [after/Main.java](after/Main.java). Lần này bạn chỉ viết thêm một class và gọi nó trong `main`, còn `Checkout` không đổi dòng nào. Đó là điều Strategy mang lại.

Ba cách giao này có **cách tính khác hẳn nhau**: theo từng kg, trọn gói rồi tính phần vượt, theo thùng. Nếu chúng cùng một công thức và chỉ khác con số, bạn không cần Strategy, một `record ShippingRate(long base, long perKg)` là đủ.

Câu `if` không biến mất hoàn toàn: vẫn phải có một nơi quyết định dùng strategy nào. Bạn sẽ viết nơi đó ở mức 3 của bài tập.

## Bước 4. Tự làm

Giỏ hàng có nhiều cách giảm giá. Hoàn thành các chỗ `TODO` trong [exercise/Cart.java](exercise/Cart.java):

- **Mức 1 (TODO 1 đến 4):** không giảm, giảm theo phần trăm, giảm số tiền cố định. Số tiền phải trả không bao giờ âm.
- **Mức 2:** không có TODO mới. Mức này kiểm tra `Cart` có chạy được với một cách giảm giá nó chưa từng biết hay không.
- **Mức 3 (TODO 5):** chọn theo mã. `SALE10` giảm 10%, `GIAM50K` giảm 50.000, mã khác thì không giảm.

Mức 1 chỉ đạt sau khi bạn làm cả TODO 4, vì mọi bài kiểm tra đều gọi `total()`.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p01_strategy/exercise/*.java && java -cp out p01_strategy.exercise.Check
```

<details>
<summary>Gợi ý khi bí</summary>

- Nên đặt quy tắc "không âm" ở `Cart` hay ở từng cách giảm giá? Nghĩ xem ai sẽ viết các cách giảm giá sau này.
- Nếu `Cart` có `instanceof` hoặc `if` theo loại giảm giá thì bạn đang quay lại bản `before`.
- Ở mức 3, thử dùng `Map<String, DiscountStrategy>` với `getOrDefault`.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p01_strategy.exercise;

import java.util.Map;

class Cart {
    private final long price;
    private DiscountStrategy discount;

    Cart(long price, DiscountStrategy discount) {
        this.price = price;
        this.discount = discount;
    }

    void setDiscount(DiscountStrategy discount) {
        this.discount = discount;
    }

    long total() {
        return Math.max(0, discount.apply(price));
    }
}

interface DiscountStrategy {
    long apply(long price);
}

class NoDiscount implements DiscountStrategy {
    public long apply(long price) {
        return price;
    }
}

class PercentDiscount implements DiscountStrategy {
    private final int percent;

    PercentDiscount(int percent) {
        this.percent = percent;
    }

    public long apply(long price) {
        return price - price * percent / 100;
    }
}

class FixedDiscount implements DiscountStrategy {
    private final long amount;

    FixedDiscount(long amount) {
        this.amount = amount;
    }

    public long apply(long price) {
        return price - amount;
    }
}

class DiscountCodes {
    private static final Map<String, DiscountStrategy> CODES = Map.of(
            "SALE10", new PercentDiscount(10),
            "GIAM50K", new FixedDiscount(50_000));

    static DiscountStrategy find(String code) {
        return CODES.getOrDefault(code, new NoDiscount());
    }
}
```

Quy tắc "không âm" nằm ở `Cart` để đúng với mọi cách giảm giá, kể cả cách do người khác viết sau này.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Strategy tách phần nào ra khỏi phần nào?</summary>

Tách cách làm hay thay đổi (thuật toán) khỏi nơi sử dụng ổn định (context).
</details>

<details>
<summary>2. Khi nào không nên dùng?</summary>

Khi chỉ có một hai nhánh ngắn và hiếm khi thêm, hoặc khi các cách chỉ khác nhau một con số. Một câu `if` hay một tham số là đủ.
</details>

<details>
<summary>3. Bạn đã gặp Strategy ở đâu trong Java?</summary>

`Comparator`: cùng một `list.sort(...)`, truyền comparator khác thì thứ tự khác.
</details>
