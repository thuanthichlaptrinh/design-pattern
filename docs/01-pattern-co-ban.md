# Giai đoạn 1: Pattern dùng hằng ngày

[Về lộ trình](../README.md) · Trước: [Giai đoạn 0](00-nen-tang.md) · Tiếp theo: [Giai đoạn 2](02-pattern-trung-cap.md)

Bảy pattern này xuất hiện nhiều nhất trong code thực tế. Với mỗi pattern, hãy để ý xem nó tách **phần hay thay đổi** nào ra khỏi phần ổn định.

## 1. Strategy

**Tách mỗi thuật toán thành một object riêng để thay đổi qua lại mà không sửa nơi sử dụng.**

### Vấn đề

Cửa hàng có nhiều cách tính phí giao hàng. Cách viết đầu tiên thường là:

```java
class ShippingCalculator {
    long fee(String type, int weightKg) {
        if (type.equals("STANDARD")) {
            return 15_000 + 2_000L * weightKg;
        } else if (type.equals("EXPRESS")) {
            // trọn gói 2 kg đầu, sau đó tính từng kg vượt
            return 40_000 + 10_000L * Math.max(0, weightKg - 2);
        }
        throw new IllegalArgumentException("Không hỗ trợ: " + type);
    }
}
```

Mỗi cách giao mới lại phải sửa method này. Càng về sau, các nhánh càng dài, khó test riêng và dễ sửa nhầm lẫn nhau.

### Ý tưởng

Đưa mỗi nhánh thành một class cùng implement một interface. Nơi sử dụng giữ một tham chiếu tới interface đó và gọi nó, không cần biết đang dùng thuật toán nào.

### Các vai

- **Strategy** (interface chung): `ShippingStrategy`
- **Concrete Strategy** (từng thuật toán): `StandardShipping`, `ExpressShipping`
- **Context** (nơi sử dụng): `Checkout`

### Ví dụ

```java
// StrategyDemo.java
class StrategyDemo {
    public static void main(String[] args) {
        Checkout checkout = new Checkout(new StandardShipping());
        System.out.println("Thường: " + checkout.total(200_000, 3));

        checkout.setShipping(new ExpressShipping());
        System.out.println("Nhanh: " + checkout.total(200_000, 3));

        // Interface chỉ có một method nên dùng lambda được
        checkout.setShipping(weightKg -> 0);
        System.out.println("Miễn phí: " + checkout.total(200_000, 3));
    }
}

@FunctionalInterface
interface ShippingStrategy {
    long fee(int weightKg);
}

class StandardShipping implements ShippingStrategy {
    public long fee(int weightKg) { return 15_000 + 2_000L * weightKg; }
}

class ExpressShipping implements ShippingStrategy {
    // Trọn gói 2 kg đầu, sau đó tính từng kg vượt
    public long fee(int weightKg) { return 40_000 + 10_000L * Math.max(0, weightKg - 2); }
}

class Checkout {
    private ShippingStrategy shipping;

    Checkout(ShippingStrategy shipping) { this.shipping = shipping; }

    void setShipping(ShippingStrategy shipping) { this.shipping = shipping; }

    long total(long itemsPrice, int weightKg) {
        return itemsPrice + shipping.fee(weightKg);
    }
}
```

```text
Thường: 221000
Nhanh: 250000
Miễn phí: 200000
```

`Checkout` không đổi dòng nào khi có thêm cách giao mới. Thuật toán ngắn thì dùng lambda. Thuật toán dài hoặc có cấu hình riêng thì nên viết thành class có tên.

Ở đây hai cách giao có **cách tính khác nhau**, nên tách class là đáng. Nếu mọi cách giao đều là "phí cơ bản + giá mỗi kg" và chỉ khác con số, một `record ShippingRate(long base, long perKg)` là đủ.

### Khi nào dùng

- Có nhiều cách làm cùng một việc và cần chọn lúc chạy.
- Chuỗi `if/else` hoặc `switch` chọn thuật toán cứ dài ra theo thời gian.
- Muốn test từng thuật toán độc lập.

### Khi nào không nên dùng

- Chỉ có hai nhánh ngắn và gần như không bao giờ thêm. Một câu `if` dễ đọc hơn.
- Các "thuật toán" chỉ khác nhau một con số. Khi đó truyền tham số là đủ.

Strategy không làm việc chọn lựa biến mất. Vẫn phải có một nơi quyết định dùng strategy nào, thường là một `Map` hoặc một factory.

### Trong thực tế

- `java.util.Comparator`: cùng một `list.sort(...)`, truyền comparator khác thì thứ tự khác.
- `java.util.concurrent.RejectedExecutionHandler`: cách `ThreadPoolExecutor` xử lý khi không nhận thêm được việc.
- Spring Security có `PasswordEncoder`, với nhiều cách mã hóa mật khẩu khác nhau.

### Bài tập

1. Viết hệ thống giảm giá gồm: giảm theo phần trăm, giảm số tiền cố định, không giảm. Bảo đảm tổng tiền không bao giờ âm.
2. Dùng `Map<String, ShippingStrategy>` để chọn cách giao theo mã do người dùng nhập. Xử lý trường hợp mã không tồn tại.

## 2. Observer

**Khi một object có sự kiện, mọi object đã đăng ký đều được báo mà bên phát không cần biết họ là ai.**

### Vấn đề

Sau khi đặt hàng thành công, hệ thống phải gửi email và cộng điểm thưởng. Nếu `OrderService` gọi thẳng từng nơi, mỗi yêu cầu mới (gửi SMS, ghi thống kê) lại phải sửa nó:

```java
class OrderService {
    private final EmailSender email = new EmailSender();
    private final LoyaltyPoints points = new LoyaltyPoints();

    void placeOrder(String orderId) {
        System.out.println("Đã đặt " + orderId);
        email.sendConfirmation(orderId);
        points.add(orderId);
        // rồi gửi SMS, ghi thống kê...
    }
}

class EmailSender {
    void sendConfirmation(String orderId) { System.out.println("Email: " + orderId); }
}

class LoyaltyPoints {
    void add(String orderId) { System.out.println("Cộng điểm: " + orderId); }
}
```

### Ý tưởng

Bên phát giữ một danh sách người nghe. Ai quan tâm thì tự đăng ký. Khi có sự kiện, bên phát duyệt danh sách và báo cho từng người.

### Các vai

- **Subject** (bên phát): `OrderPublisher`
- **Observer** (interface người nghe): `OrderListener`
- **Concrete Observer:** `EmailListener`, `LoyaltyListener`
- **Event** (dữ liệu gửi đi): `OrderPlaced`

### Ví dụ

```java
// ObserverDemo.java
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

class ObserverDemo {
    public static void main(String[] args) {
        OrderPublisher publisher = new OrderPublisher();
        OrderListener email = new EmailListener();

        publisher.subscribe(email);
        publisher.subscribe(new LoyaltyListener());
        publisher.placeOrder("DH01", 200_000);

        publisher.unsubscribe(email);
        publisher.placeOrder("DH02", 500_000);
    }
}

record OrderPlaced(String orderId, long total) {}

interface OrderListener {
    void onOrderPlaced(OrderPlaced event);
}

class OrderPublisher {
    // An toàn khi có người đăng ký hoặc hủy trong lúc đang duyệt
    private final List<OrderListener> listeners = new CopyOnWriteArrayList<>();

    void subscribe(OrderListener listener) { listeners.add(listener); }

    void unsubscribe(OrderListener listener) { listeners.remove(listener); }

    void placeOrder(String orderId, long total) {
        System.out.println("Đã đặt đơn " + orderId);
        OrderPlaced event = new OrderPlaced(orderId, total);
        for (OrderListener listener : listeners) {
            listener.onOrderPlaced(event);
        }
    }
}

class EmailListener implements OrderListener {
    public void onOrderPlaced(OrderPlaced event) {
        System.out.println("  Email xác nhận " + event.orderId());
    }
}

class LoyaltyListener implements OrderListener {
    public void onOrderPlaced(OrderPlaced event) {
        System.out.println("  Cộng " + event.total() / 10_000 + " điểm");
    }
}
```

```text
Đã đặt đơn DH01
  Email xác nhận DH01
  Cộng 20 điểm
Đã đặt đơn DH02
  Cộng 50 điểm
```

Vài điểm dễ vấp:

- **Rò rỉ bộ nhớ:** bên phát giữ tham chiếu tới người nghe. Người nghe hết việc mà không `unsubscribe` thì không được thu gom khi bên phát còn sống.
- **Lỗi lan truyền:** ví dụ trên chạy đồng bộ. Một người nghe ném exception thì những người sau không được báo và `placeOrder` cũng hỏng theo. Code thật cần quyết định rõ cách xử lý lỗi.
- **Thứ tự:** đừng để người nghe này phụ thuộc vào việc người nghe kia đã chạy trước.

### Khi nào dùng

- Một thay đổi kéo theo nhiều phản ứng, và danh sách phản ứng còn thay đổi.
- Muốn thêm phản ứng mới mà không sửa nơi phát sinh sự kiện.

### Khi nào không nên dùng

- Các bước phải chạy theo thứ tự và phụ thuộc kết quả của nhau. Gọi thẳng rõ ràng hơn.
- Việc đó thất bại thì thao tác chính cũng phải thất bại. Ví dụ giữ hàng trong kho: hết hàng thì không được đặt đơn, nên hãy gọi thẳng kho và kiểm tra kết quả. Gửi email hay cộng điểm thì có thể làm lại sau.
- Chỉ có đúng một nơi nhận và không có dấu hiệu sẽ thêm.
- Luồng xử lý quan trọng cần đọc phát hiểu ngay. Sự kiện làm luồng khó lần theo hơn.

### Trong thực tế

- `java.beans.PropertyChangeListener` và các listener của Swing như `ActionListener`.
- `java.util.concurrent.Flow` (từ Java 9): chuẩn publish/subscribe có kiểm soát tốc độ nhận.
- Spring: `ApplicationEventPublisher` và `@EventListener`. Mặc định listener chạy đồng bộ, trong cùng luồng với bên phát.
- `java.util.Observer` và `Observable` bị deprecated từ Java 9. Hãy tự viết interface như ví dụ trên.

### Bài tập

1. Viết `Stock` báo cho người theo dõi khi giá cổ phiếu đổi. Chỉ báo khi giá thật sự khác giá cũ.
2. Sửa `OrderPublisher` để một listener ném lỗi không làm hỏng các listener còn lại.

## 3. Factory Method

**Class cha định nghĩa quy trình và một method tạo object, class con quyết định tạo object cụ thể nào.**

### Vấn đề

Chức năng xuất báo cáo luôn gồm các bước giống nhau: tạo file, ghi nội dung, báo kết quả. Chỉ loại file là khác. Nếu quy trình tự `new` từng loại, nó bị buộc chặt vào các class cụ thể:

```java
class ReportExporter {
    void export(String type, String content) {
        String result;
        if (type.equals("PDF")) {
            result = new PdfFile().render(content);
        } else {
            result = new CsvFile().render(content);
        }
        System.out.println("Đã xuất " + result);
    }
}

class PdfFile {
    String render(String content) { return "[PDF] " + content; }
}

class CsvFile {
    String render(String content) { return "[CSV] " + content; }
}
```

### Ý tưởng

Thay lệnh `new` bằng lời gọi tới một method trừu tượng, ví dụ `createDocument()`. Quy trình chung nằm ở class cha. Mỗi class con override method đó để trả về loại sản phẩm của mình.

### Các vai

- **Product** (interface sản phẩm): `Document`
- **Concrete Product:** `PdfDocument`, `CsvDocument`
- **Creator** (chứa quy trình và factory method): `ReportExporter`
- **Concrete Creator:** `PdfExporter`, `CsvExporter`

### Ví dụ

```java
// FactoryMethodDemo.java
import java.util.List;

class FactoryMethodDemo {
    public static void main(String[] args) {
        List<ReportExporter> exporters = List.of(new PdfExporter(), new CsvExporter());
        for (ReportExporter exporter : exporters) {
            exporter.export("Doanh thu");
        }
    }
}

interface Document {
    String render(String content);
}

class PdfDocument implements Document {
    public String render(String content) { return "[PDF] " + content; }
}

class CsvDocument implements Document {
    public String render(String content) { return "[CSV] " + content; }
}

abstract class ReportExporter {
    // Quy trình chung, không biết đang dùng loại Document nào
    void export(String content) {
        Document document = createDocument();
        System.out.println("Đã xuất " + document.render(content));
    }

    // Đây là factory method
    protected abstract Document createDocument();
}

class PdfExporter extends ReportExporter {
    protected Document createDocument() { return new PdfDocument(); }
}

class CsvExporter extends ReportExporter {
    protected Document createDocument() { return new CsvDocument(); }
}
```

```text
Đã xuất [PDF] Doanh thu
Đã xuất [CSV] Doanh thu
```

Thêm định dạng Excel nghĩa là thêm `ExcelDocument` và `ExcelExporter`. `ReportExporter` giữ nguyên.

### Ba thứ cùng có chữ "factory"

| Tên | Là gì | Ví dụ |
|---|---|---|
| **Factory Method** (GoF) | Method được class con override để chọn loại object | `createDocument()` ở trên |
| **Simple Factory** | Một class có method chứa `switch` để tạo object. Không thuộc 23 pattern GoF nhưng rất hay dùng | `DocumentFactory.create("PDF")` |
| **Static factory method** | Method static trả về instance, thay cho constructor | `List.of(...)`, `Integer.valueOf(5)` |

Simple Factory trông như thế này:

```java
class DocumentFactory {
    static Document create(String type) {
        return switch (type) {
            case "PDF" -> content -> "[PDF] " + content;
            case "CSV" -> content -> "[CSV] " + content;
            default -> throw new IllegalArgumentException("Không hỗ trợ: " + type);
        };
    }
}

interface Document {
    String render(String content);
}
```

Thêm loại mới vẫn phải sửa `switch`, nhưng chỉ ở một chỗ. Với nhiều dự án, vậy là đủ.

### Khi nào dùng

- Class cha có quy trình chung nhưng chưa biết trước phải tạo loại object nào.
- Viết thư viện hoặc framework và muốn người dùng cắm loại object của họ vào bằng kế thừa.

### Khi nào không nên dùng

- Chỉ cần gom lệnh `new` về một chỗ. Simple Factory gọn hơn.
- Phải tạo cả một nhánh class con chỉ để đổi một object. Truyền object đó, hoặc một `Supplier<Document>`, qua constructor thường đơn giản hơn.

### Trong thực tế

- `Collection.iterator()`: mỗi loại collection trả về loại `Iterator` riêng của nó.
- `java.util.concurrent.ThreadFactory.newThread(...)`: cho phép tự quyết định cách tạo thread. Biến thể này dùng composition, không dùng kế thừa.
- Spring: `FactoryBean<T>.getObject()` cho phép bạn tự viết cách tạo một bean.

### Bài tập

1. Viết `Dialog` có method `show()` và factory method `createButton()`. Tạo `WindowsDialog` và `MacDialog`.
2. Viết lại ví dụ xuất báo cáo bằng cách truyền `Supplier<Document>` vào `ReportExporter`. So sánh số class và cho biết bạn thích cách nào hơn, vì sao.

## 4. Builder

**Tạo một object phức tạp theo từng bước dễ đọc, rồi kiểm tra và trả về object hoàn chỉnh ở bước cuối.**

### Vấn đề

Một email có người nhận và tiêu đề bắt buộc, còn nội dung, CC, mức ưu tiên là tùy chọn. Viết constructor cho từng tổ hợp dẫn tới *telescoping constructor*:

```java
class Email {
    Email(String to, String subject) { this(to, subject, ""); }

    Email(String to, String subject, String body) { this(to, subject, body, null); }

    Email(String to, String subject, String body, String cc) {
        this(to, subject, body, cc, false);
    }

    Email(String to, String subject, String body, String cc, boolean urgent) {
        // gán trường
    }
}
```

Nơi gọi sẽ thành `new Email("a@x.vn", "Chào", "", null, true)`. Rất khó biết từng giá trị nghĩa là gì, và đổi nhầm hai chuỗi thì trình biên dịch cũng không báo.

Dùng setter thì dễ đọc hơn, nhưng object thay đổi được và có lúc ở trạng thái thiếu dữ liệu.

### Ý tưởng

Một object `Builder` thu thập giá trị qua các method có tên rõ ràng. Mỗi method trả về chính builder để gọi nối tiếp. `build()` kiểm tra tính hợp lệ rồi tạo object bất biến.

### Các vai

- **Product** (object cần tạo): `Email`
- **Builder** (thu thập giá trị và tạo): `Email.Builder`
- **Director** (tùy chọn, đóng gói một trình tự dựng hay dùng): `EmailTemplates`

Bản GoF gốc có interface Builder với nhiều cách hiện thực và thường có Director. Trong Java, dạng phổ biến hơn là builder lồng trong class như dưới đây, được nói đến trong *Effective Java*.

### Ví dụ

```java
// BuilderDemo.java
import java.util.ArrayList;
import java.util.List;

class BuilderDemo {
    public static void main(String[] args) {
        Email email = Email.builder("an@example.com", "Họp nhóm")
                .body("9 giờ sáng mai")
                .cc("binh@example.com")
                .cc("chi@example.com")
                .urgent()
                .build();
        System.out.println(email);

        System.out.println(EmailTemplates.welcome("dung@example.com"));

        try {
            Email.builder("khong-hop-le", "Chào").build();
        } catch (IllegalStateException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }
}

final class Email {
    private final String to;
    private final String subject;
    private final String body;
    private final List<String> cc;
    private final boolean urgent;

    private Email(Builder builder) {
        this.to = builder.to;
        this.subject = builder.subject;
        this.body = builder.body;
        this.cc = List.copyOf(builder.cc); // sao chép để builder không sửa được nữa
        this.urgent = builder.urgent;
    }

    // Tham số bắt buộc nằm ngay ở đây, không thể quên
    static Builder builder(String to, String subject) {
        return new Builder(to, subject);
    }

    @Override
    public String toString() {
        return (urgent ? "[GẤP] " : "") + subject + " -> " + to + ", cc=" + cc + ", body=" + body;
    }

    static final class Builder {
        private final String to;
        private final String subject;
        private String body = "(trống)"; // giá trị mặc định
        private final List<String> cc = new ArrayList<>();
        private boolean urgent;

        private Builder(String to, String subject) {
            this.to = to;
            this.subject = subject;
        }

        Builder body(String body) {
            this.body = body;
            return this;
        }

        Builder cc(String address) {
            this.cc.add(address);
            return this;
        }

        Builder urgent() {
            this.urgent = true;
            return this;
        }

        Email build() {
            if (to == null || !to.contains("@")) {
                throw new IllegalStateException("Địa chỉ nhận không hợp lệ: " + to);
            }
            return new Email(this);
        }
    }
}

// Director: đóng gói một cách dựng hay dùng
class EmailTemplates {
    static Email welcome(String to) {
        return Email.builder(to, "Chào mừng").body("Cảm ơn bạn đã đăng ký").build();
    }
}
```

```text
[GẤP] Họp nhóm -> an@example.com, cc=[binh@example.com, chi@example.com], body=9 giờ sáng mai
Chào mừng -> dung@example.com, cc=[], body=Cảm ơn bạn đã đăng ký
Lỗi: Địa chỉ nhận không hợp lệ: khong-hop-le
```

### Khi nào dùng

- Object có nhiều tham số, trong đó nhiều cái tùy chọn hoặc cùng kiểu dữ liệu.
- Muốn object bất biến nhưng vẫn dựng dần từng bước.
- Có ràng buộc giữa nhiều trường cần kiểm tra một lần trước khi tạo.

### Khi nào không nên dùng

- Object có hai, ba tham số và đều bắt buộc. Constructor hoặc `record` là đủ.
- Quên trường bắt buộc là lỗi nghiêm trọng mà builder lại chỉ báo lúc chạy. Hãy đưa trường đó vào tham số của `builder(...)` như ví dụ.

### Trong thực tế

- `java.net.http.HttpRequest.newBuilder()`: đặt URI, header, method rồi gọi `build()`.
- `java.util.Locale.Builder` và `java.util.stream.Stream.Builder`.
- Lombok `@Builder` sinh sẵn builder. Nó không tự kiểm tra trường bắt buộc, trừ khi bạn thêm ràng buộc, ví dụ `@NonNull`.
- `StringBuilder` chỉ giống Builder ở mức lỏng: có dựng từng bước và gọi nối tiếp, nhưng mục đích chính là ghép chuỗi hiệu quả, không phải tạo object nhiều cấu hình.

### Bài tập

1. Viết `Pizza.Builder` với kích cỡ bắt buộc, nhiều loại topping tùy chọn. `build()` từ chối pizza có hơn 5 topping.
2. Thêm `toBuilder()` vào `Email` để tạo bản sao rồi chỉnh vài trường. Bản gốc phải giữ nguyên.

## 5. Decorator

**Bọc một object bằng object khác có cùng interface để thêm tính năng mà không sửa class gốc.**

### Vấn đề

Bạn có class gửi tin nhắn. Giờ có nơi cần ghi log, có nơi cần tự thử lại khi lỗi, có nơi cần cả hai. Dùng kế thừa thì phải tạo `LoggingSender`, `RetrySender`, `LoggingRetrySender`... Thêm một tính năng nữa là số tổ hợp lại nhân lên.

### Ý tưởng

Mỗi tính năng là một lớp vỏ. Vỏ implement cùng interface với object bên trong, làm thêm việc của mình trước hoặc sau, rồi chuyển lời gọi vào trong. Vì cùng interface nên vỏ có thể bọc vỏ khác.

### Các vai

- **Component** (interface chung): `MessageSender`
- **Concrete Component** (object gốc): `SmsSender`
- **Decorator** (vỏ cơ sở, giữ object bên trong): `SenderDecorator`
- **Concrete Decorator:** `LoggingSender`, `RetrySender`

### Ví dụ

`SmsSender` ở đây được cố ý viết để lần gửi đầu tiên luôn lỗi, nhờ đó thấy được `RetrySender` hoạt động.

```java
// DecoratorDemo.java
class DecoratorDemo {
    public static void main(String[] args) {
        System.out.println("-- Log nằm ngoài");
        MessageSender logOutside = new LoggingSender(new RetrySender(new SmsSender(), 3));
        logOutside.send("Xin chào");

        System.out.println("-- Retry nằm ngoài");
        MessageSender retryOutside = new RetrySender(new LoggingSender(new SmsSender()), 3);
        retryOutside.send("Xin chào");
    }
}

interface MessageSender {
    void send(String message);
}

class SmsSender implements MessageSender {
    private boolean firstCall = true;

    public void send(String message) {
        if (firstCall) {
            firstCall = false;
            throw new IllegalStateException("Mạng lỗi");
        }
        System.out.println("SMS: " + message);
    }
}

abstract class SenderDecorator implements MessageSender {
    protected final MessageSender inner;

    protected SenderDecorator(MessageSender inner) { this.inner = inner; }
}

class LoggingSender extends SenderDecorator {
    LoggingSender(MessageSender inner) { super(inner); }

    public void send(String message) {
        System.out.println("[log] bắt đầu gửi");
        inner.send(message);
        System.out.println("[log] gửi xong");
    }
}

class RetrySender extends SenderDecorator {
    private final int maxAttempts;

    RetrySender(MessageSender inner, int maxAttempts) {
        super(inner);
        if (maxAttempts < 1) throw new IllegalArgumentException("maxAttempts phải >= 1");
        this.maxAttempts = maxAttempts;
    }

    public void send(String message) {
        for (int attempt = 1; ; attempt++) {
            try {
                inner.send(message);
                return;
            } catch (IllegalStateException e) {
                if (attempt == maxAttempts) throw e;
                System.out.println("[retry] lần " + attempt + " lỗi: " + e.getMessage());
            }
        }
    }
}
```

```text
-- Log nằm ngoài
[log] bắt đầu gửi
[retry] lần 1 lỗi: Mạng lỗi
SMS: Xin chào
[log] gửi xong
-- Retry nằm ngoài
[log] bắt đầu gửi
[retry] lần 1 lỗi: Mạng lỗi
[log] bắt đầu gửi
SMS: Xin chào
[log] gửi xong
```

**Thứ tự bọc có ý nghĩa.** Log nằm ngoài thì chỉ ghi một lần cho cả quá trình. Retry nằm ngoài thì mỗi lần thử đều được ghi. Không có thứ tự nào luôn đúng, bạn phải chọn theo điều mình cần.

**Cẩn thận khi tự thử lại.** Lỗi mạng không có nghĩa là bên kia chưa xử lý. Gửi trùng một tin nhắn thì phiền, còn trừ tiền hai lần thì nghiêm trọng. Chỉ thử lại những thao tác làm lại được an toàn, hoặc gửi kèm mã chống trùng (idempotency key) để bên nhận bỏ qua lần lặp.

### Khi nào dùng

- Cần thêm tính năng phụ như log, cache, retry, nén, mã hóa, và kết hợp chúng linh hoạt.
- Không sửa được class gốc, hoặc không muốn nó phình to.

### Khi nào không nên dùng

- Interface có quá nhiều method. Mỗi vỏ phải chuyển tiếp tất cả, rất dài dòng.
- Code cần biết kiểu thật của object, vì `instanceof SmsSender` sẽ sai khi object đã bị bọc.
- Tính năng luôn bật và chỉ dùng ở một chỗ. Viết thẳng vào class là đủ.

### Trong thực tế

- `java.io`: `new BufferedReader(new FileReader("a.txt"))` thêm bộ đệm cho một `Reader`.
- `Collections.unmodifiableList(...)` và `Collections.synchronizedList(...)` bọc một `List` có sẵn.
- `HttpServletRequestWrapper` trong Servlet API là vỏ có sẵn để bạn kế thừa và thay đổi vài hành vi của request.

### Bài tập

1. Viết `TextSource` với method `read()`. Tạo hai decorator: `TrimSource` bỏ khoảng trắng hai đầu và `BracketSource` thêm `[` và `]` vào hai đầu. Với nội dung `"  xin chào  "`, hãy đoán kết quả của từng thứ tự bọc rồi chạy thử.
2. Viết `CachingPriceService` bọc một `PriceService` chậm. Lần gọi thứ hai với cùng mã sản phẩm không được chạm tới service gốc. Bạn sẽ gặp lại cache ở [Proxy](02-pattern-trung-cap.md#12-proxy), nơi giải thích vì sao hai pattern này dễ lẫn.

## 6. Adapter

**Chuyển interface của một class có sẵn thành interface mà code của bạn đang cần.**

### Vấn đề

Ứng dụng thanh toán qua interface `PaymentGateway`, với số tiền tính bằng đồng và lỗi báo qua exception. Bạn phải tích hợp SDK của đối tác "FastPay" (tên hư cấu). SDK này đặt tên method khác, nhận số tiền dạng chuỗi và báo kết quả bằng mã số. Bạn không sửa được SDK, cũng không muốn chi tiết của nó rải khắp ứng dụng.

### Ý tưởng

Viết một class đứng giữa. Nó implement interface của bạn, bên trong giữ object của đối tác, và phiên dịch cả ba thứ: lời gọi, dữ liệu, lỗi.

### Các vai

- **Target** (interface ứng dụng cần): `PaymentGateway`
- **Adaptee** (class có sẵn, không khớp): `FastPaySdk`
- **Adapter** (phiên dịch): `FastPayAdapter`
- **Client:** `CheckoutService`

### Ví dụ

```java
// AdapterDemo.java
class AdapterDemo {
    public static void main(String[] args) {
        CheckoutService checkout = new CheckoutService(new FastPayAdapter(new FastPaySdk()));
        checkout.checkout("DH01", 150_000);
        checkout.checkout("DH02", 99_000_000);
    }
}

// Interface của ứng dụng
interface PaymentGateway {
    void pay(String orderId, long amountVnd);
}

class PaymentException extends RuntimeException {
    PaymentException(String message) { super(message); }
}

// Giả lập thư viện của đối tác, không được sửa
class FastPaySdk {
    int makeTransaction(String amount, String currency, String reference) {
        System.out.println("FastPay nhận " + amount + " " + currency + " cho " + reference);
        return Long.parseLong(amount) <= 50_000_000 ? 0 : 51;
    }
}

class FastPayAdapter implements PaymentGateway {
    private final FastPaySdk sdk;

    FastPayAdapter(FastPaySdk sdk) { this.sdk = sdk; }

    public void pay(String orderId, long amountVnd) {
        int code = sdk.makeTransaction(String.valueOf(amountVnd), "VND", orderId);
        if (code != 0) {
            throw new PaymentException("FastPay từ chối, mã " + code);
        }
    }
}

class CheckoutService {
    private final PaymentGateway gateway;

    CheckoutService(PaymentGateway gateway) { this.gateway = gateway; }

    void checkout(String orderId, long amount) {
        try {
            gateway.pay(orderId, amount);
            System.out.println(orderId + ": thành công");
        } catch (PaymentException e) {
            System.out.println(orderId + ": thất bại (" + e.getMessage() + ")");
        }
    }
}
```

```text
FastPay nhận 150000 VND cho DH01
DH01: thành công
FastPay nhận 99000000 VND cho DH02
DH02: thất bại (FastPay từ chối, mã 51)
```

Đổi sang đối tác khác chỉ cần viết adapter mới. `CheckoutService` giữ nguyên, và khi test bạn có thể truyền một `PaymentGateway` giả.

Ví dụ trên là **object adapter**, dùng composition. Còn có **class adapter**, tức là `extends` luôn class của đối tác. Cách này ít dùng hơn vì chiếm mất suất kế thừa duy nhất và làm lộ các method của class cha.

### Khi nào dùng

- Tích hợp thư viện ngoài hoặc code cũ có interface không khớp.
- Muốn cô lập phụ thuộc bên ngoài vào một chỗ để dễ thay và dễ test.

### Khi nào không nên dùng

- Bạn sở hữu cả hai phía và sửa được. Sửa cho khớp thường gọn hơn là thêm một lớp phiên dịch.
- Adapter bắt đầu chứa logic nghiệp vụ như tính giảm giá. Hãy đưa phần đó ra ngoài, adapter chỉ nên phiên dịch.

### Trong thực tế

- `InputStreamReader`: biến `InputStream` (byte) thành `Reader` (ký tự).
- `Arrays.asList(array)`: cho phép dùng mảng qua interface `List`. Kích thước cố định, và `set` sẽ sửa luôn mảng gốc.
- Spring MVC: `HandlerAdapter` giúp `DispatcherServlet` gọi nhiều kiểu handler khác nhau theo một cách chung.

### Bài tập

1. Có class cũ `FahrenheitSensor` với method `double readF()`. Viết adapter để dùng nó qua interface `TemperatureSensor` với method `double celsius()`.
2. Viết thêm một SDK thanh toán hư cấu báo lỗi bằng cách trả về `null`. Viết adapter cho nó và chạy với cùng `CheckoutService`.

## 7. Singleton

**Bảo đảm một class chỉ có một instance và cung cấp một điểm truy cập tới nó.**

### Vấn đề

Một số thứ chỉ nên có một bản trong ứng dụng, chẳng hạn bộ cấu hình đã nạp hoặc một registry dùng chung. Nếu ai cũng `new` được, mỗi nơi có thể giữ một bản khác nhau.

Cách viết đầu tiên thường có lỗi khi chạy nhiều luồng:

```java
class UnsafeConfig {
    private static UnsafeConfig instance;

    private UnsafeConfig() {}

    static UnsafeConfig getInstance() {
        if (instance == null) {            // hai luồng có thể cùng thấy null
            instance = new UnsafeConfig(); // và tạo ra hai object
        }
        return instance;
    }
}
```

### Ý tưởng

Giấu constructor để bên ngoài không tạo được, class tự giữ instance duy nhất. Trong Java, hãy tận dụng việc JVM bảo đảm mỗi class chỉ được khởi tạo một lần và an toàn giữa các luồng, thay vì tự viết khóa.

### Các vai

- **Singleton** (tự quản lý instance duy nhất): `Counter` và `AppConfig`

### Ví dụ

```java
// SingletonDemo.java
class SingletonDemo {
    public static void main(String[] args) {
        Counter.INSTANCE.increment();
        Counter.INSTANCE.increment();
        System.out.println("Đếm: " + Counter.INSTANCE.value());

        System.out.println("Chưa ai dùng AppConfig");
        AppConfig first = AppConfig.getInstance();
        AppConfig second = AppConfig.getInstance();
        System.out.println("Cùng một object: " + (first == second));
    }
}

// Cách 1: enum. Ngắn gọn, an toàn cả với serialization và reflection
enum Counter {
    INSTANCE;

    private int value;

    synchronized void increment() { value++; }

    synchronized int value() { return value; }
}

// Cách 2: holder idiom. Chỉ tạo khi được gọi lần đầu
final class AppConfig {
    private AppConfig() { System.out.println("Nạp cấu hình"); }

    static AppConfig getInstance() { return Holder.INSTANCE; }

    private static class Holder {
        private static final AppConfig INSTANCE = new AppConfig();
    }
}
```

```text
Đếm: 2
Chưa ai dùng AppConfig
Nạp cấu hình
Cùng một object: true
```

Dòng "Nạp cấu hình" chỉ in ra một lần và in sau dòng "Chưa ai dùng", cho thấy object được tạo đúng lúc cần.

Bạn sẽ còn gặp hai cách khác trong code cũ:

- **Trường `static final`** khởi tạo sẵn: đơn giản và an toàn, hợp khi không cần trì hoãn việc tạo.
- **Double-checked locking:** kiểm tra null hai lần quanh khối `synchronized`. Bắt buộc trường phải là `volatile`, thiếu là sai. Holder idiom thường dễ viết đúng hơn.

**Lưu ý:** Singleton chỉ an toàn ở bước *tạo*. Nếu object có dữ liệu thay đổi được, bạn vẫn phải tự lo đồng bộ, như `synchronized` trong `Counter`.

### Khi nào dùng

- Thật sự chỉ được phép có một instance, không phải chỉ vì *hiện tại* cần một.
- Object không có trạng thái, hoặc trạng thái không đổi sau khi tạo.

### Khi nào không nên dùng

Singleton là pattern bị lạm dụng nhiều nhất, vì nó thực chất là biến toàn cục:

- **Giấu phụ thuộc:** nhìn constructor không biết class cần gì, phải đọc hết thân method mới thấy `AppConfig.getInstance()`.
- **Khó test:** khó thay bằng bản giả, và dữ liệu từ test này có thể dính sang test khác.
- **Coupling cao:** mọi nơi gắn với class cụ thể thay vì interface.

Cách thay thế thường tốt hơn: tạo **một** instance ở nơi khởi động ứng dụng, rồi truyền vào constructor của những class cần nó. Ứng dụng vẫn chỉ có một object, nhưng phụ thuộc hiện rõ và thay được.

### Trong thực tế

- `Runtime.getRuntime()` trả về object `Runtime` duy nhất của ứng dụng.
- Bean trong Spring mặc định có scope `singleton`, nghĩa là một instance cho **mỗi bean definition trong mỗi container**. Đây không phải Singleton của GoF: class vẫn có constructor bình thường, và bạn vẫn có thể tạo thêm object. Bean này được nhiều luồng dùng chung, nên tránh để trạng thái thay đổi trong trường của nó.

### Bài tập

1. Viết `IdGenerator` bằng enum, trả về số tăng dần. Cho 10 luồng cùng gọi, mỗi luồng 1000 lần, và kiểm tra không có số nào trùng.
2. Viết một class gọi thẳng `AppConfig.getInstance()`, rồi refactor để nhận cấu hình qua constructor bằng một interface. Viết thử một bản cấu hình giả để thấy việc test dễ hơn ra sao.

## Tự kiểm tra

1. Strategy và Factory Method đều dùng đa hình. Pattern nào thay đổi *cách làm*, pattern nào thay đổi *object được tạo*?
2. Decorator và Adapter đều bọc một object. Cái nào giữ nguyên interface, cái nào đổi interface?
3. Vì sao quên `unsubscribe` trong Observer có thể gây rò rỉ bộ nhớ?
4. Khi nào bạn chọn `record` thay cho Builder?
5. `new RetrySender(new LoggingSender(sms), 3)` và `new LoggingSender(new RetrySender(sms, 3))` khác nhau thế nào về log?
6. Bean singleton của Spring khác Singleton của GoF ở điểm nào?
