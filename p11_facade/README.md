# 11. Facade

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/11-facade.md) · Bài trước: [Command](../p10_command/README.md) · Bài tiếp theo: [Proxy](../p12_proxy/README.md)

> Tạo một cửa vào đơn giản cho một nhóm class phức tạp.

Giống lễ tân khách sạn: bạn gọi một số, họ tự liên hệ với buồng phòng, bếp và bảo vệ.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p11_facade/before/Main.java
```

Bây giờ mỗi đơn hàng cần **gửi email xác nhận** sau khi tạo vận đơn. Hãy tự thêm vào, rồi trả lời:

1. Bạn phải sửa những class nào?
2. `WebPage` phải biết bao nhiêu class chỉ để đặt một đơn hàng?
3. Nếu `MobileApp` gọi thu tiền trước khi giữ hàng thì có ai phát hiện không?

<details>
<summary>Xem câu trả lời</summary>

1. Cả `WebPage` và `MobileApp`, và nơi tạo ra hai class đó.
2. Ba class, thêm email là bốn.
3. Không. Mỗi nơi tự ghép các bước nên rất dễ lệch nhau.
</details>

## Bước 2. Hiểu ý tưởng

Đưa chuỗi các bước vào một class đứng trước. Bên gọi chỉ biết class đó:

```mermaid
classDiagram
    class CheckoutFacade {
        +placeOrder(product, price) String
    }
    WebPage --> CheckoutFacade
    MobileApp --> CheckoutFacade
    CheckoutFacade --> Inventory
    CheckoutFacade --> Payment
    CheckoutFacade --> Shipping
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Facade | `CheckoutFacade` | Điều phối các bước đúng thứ tự |
| Subsystem | `Inventory`, `Payment`, `Shipping` | Làm việc thật, không biết facade |
| Client | `WebPage`, `MobileApp` | Chỉ gọi facade |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p11_facade/after/Main.java
```

Giờ thêm email xác nhận vào [after/Main.java](after/Main.java). Bạn chỉ sửa `CheckoutFacade` và chỗ tạo nó trong `main`, còn `WebPage` và `MobileApp` giữ nguyên.

**Cái giá phải trả:** facade dễ phình thành class làm mọi việc. Hãy để nó chỉ điều phối, logic chi tiết vẫn nằm ở các class bên trong. Nếu nó chỉ chuyển tiếp từng method một thì không cần có nó.

## Bước 4. Tự làm

Viết facade đặt hàng cho một cửa hàng. Lần này các bước có thể **thất bại giữa chừng**. Chỉ có một chỗ `TODO`, là `placeOrder()` trong [exercise/Checkout.java](exercise/Checkout.java). Hãy viết dần theo từng mức:

- **Mức 1:** đặt hàng thành công: giữ hàng, trừ tiền, tạo vận đơn.
- **Mức 2:** hết hàng thì dừng ngay. Không đủ tiền thì phải trả món hàng đã giữ lại kho.
- **Mức 3:** không giao được thì phải hoàn tiền *và* trả hàng.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p11_facade/exercise/*.java && java -cp out p11_facade.exercise.Check
```

<details>
<summary>Gợi ý mức 1</summary>

- `inventory.reserve()` trả về `boolean`, còn hai bước sau báo lỗi bằng exception.
</details>

<details>
<summary>Gợi ý mức 2 và 3</summary>

- Dùng hai khối `try/catch` riêng, vì mỗi bước lỗi thì cần hoàn lại những thứ khác nhau.
- Trước khi viết `catch`, hãy liệt kê: tới lúc này đã làm xong những bước nào?
- `e.getMessage()` chính là nội dung lỗi cần trả về.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p11_facade.exercise;

class Inventory {
    private int quantity;

    Inventory(int quantity) {
        this.quantity = quantity;
    }

    int quantity() {
        return quantity;
    }

    boolean reserve() {
        if (quantity == 0) {
            return false;
        }
        quantity--;
        return true;
    }

    void release() {
        quantity++;
    }
}

class Wallet {
    private long balance;

    Wallet(long balance) {
        this.balance = balance;
    }

    long balance() {
        return balance;
    }

    void charge(long amount) {
        if (amount > balance) {
            throw new IllegalStateException("Không đủ tiền");
        }
        balance -= amount;
    }

    void refund(long amount) {
        balance += amount;
    }
}

class Shipping {
    private int nextId = 1;

    String createShipment(String address) {
        if (address.isBlank()) {
            throw new IllegalStateException("Thiếu địa chỉ");
        }
        return "VD-" + nextId++;
    }
}

class CheckoutFacade {
    private final Inventory inventory;
    private final Wallet wallet;
    private final Shipping shipping;

    CheckoutFacade(Inventory inventory, Wallet wallet, Shipping shipping) {
        this.inventory = inventory;
        this.wallet = wallet;
        this.shipping = shipping;
    }

    String placeOrder(long price, String address) {
        if (!inventory.reserve()) {
            return "Thất bại: Hết hàng";
        }
        try {
            wallet.charge(price);
        } catch (IllegalStateException e) {
            inventory.release();
            return "Thất bại: " + e.getMessage();
        }
        try {
            return "Thành công: " + shipping.createShipment(address);
        } catch (IllegalStateException e) {
            wallet.refund(price);
            inventory.release();
            return "Thất bại: " + e.getMessage();
        }
    }
}
```

Việc hoàn lại theo thứ tự ngược như thế này gọi là *compensation* (bù trừ). Nếu không có facade, `WebPage` và `MobileApp` đều phải tự viết đúng đoạn này.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Facade giấu đi điều gì?</summary>

Các class bên trong và thứ tự gọi chúng.
</details>

<details>
<summary>2. Có facade rồi thì còn được dùng thẳng class bên trong không?</summary>

Được. Facade là lối vào tiện hơn, không phải hàng rào.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi nó chỉ chuyển tiếp từng method mà không đơn giản hóa được gì.
</details>

<details>
<summary>4. Khác Adapter ở đâu?</summary>

Adapter đổi một interface có sẵn cho *khớp* với thứ bạn cần. Facade tạo interface *mới, đơn giản hơn* cho cả một nhóm class.
</details>
