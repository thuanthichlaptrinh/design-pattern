# Giai đoạn 2: Pattern thường gặp

[Về lộ trình](../README.md) · Trước: [Giai đoạn 1](01-pattern-co-ban.md) · Tiếp theo: [Giai đoạn 3](03-pattern-nang-cao.md)

## 8. Template Method

**Class cha cố định thứ tự các bước, class con điền chi tiết cho từng bước.**

### Vấn đề

Bạn nhập dữ liệu từ CSV và JSON. Cả hai đều làm: đọc, phân tích, kiểm tra, lưu. Nếu viết hai class riêng, phần kiểm tra và lưu bị chép lại. Khi thêm bước ghi log, bạn phải sửa mọi nơi và dễ quên một chỗ.

### Ý tưởng

Đặt quy trình vào một method `final` của abstract class. Bước nào giống nhau thì viết luôn ở class cha. Bước nào khác nhau thì để `abstract`.

Ngoài ra có thể có **hook**: method đã có sẵn cách làm mặc định, class con ghi đè nếu cần.

### Các vai

- **Abstract Class:** `DataImporter`, chứa template method `run()`.
- **Bước bắt buộc:** `parse()`, class con phải viết.
- **Hook:** `isValid()`, class con có thể ghi đè.
- **Concrete Class:** `CsvImporter`, `LineImporter`.

### Ví dụ

```java
// TemplateMethodDemo.java
import java.util.List;

class TemplateMethodDemo {
    public static void main(String[] args) {
        new CsvImporter().run("An,,Bình");
        new LineImporter().run("Chi\nDũng");
    }
}

abstract class DataImporter {
    // Template method: final để class con không đổi được thứ tự các bước
    public final void run(String raw) {
        System.out.println("Bắt đầu " + getClass().getSimpleName());
        for (String item : parse(raw)) {
            if (isValid(item)) {
                save(item);
            }
        }
    }

    protected abstract List<String> parse(String raw);

    // Hook: mặc định chấp nhận mọi dòng
    protected boolean isValid(String item) { return true; }

    private void save(String item) { System.out.println("  Lưu: " + item); }
}

class CsvImporter extends DataImporter {
    @Override
    protected List<String> parse(String raw) { return List.of(raw.split(",")); }

    @Override
    protected boolean isValid(String item) { return !item.isBlank(); }
}

class LineImporter extends DataImporter {
    @Override
    protected List<String> parse(String raw) { return List.of(raw.split("\n")); }
}
```

```text
Bắt đầu CsvImporter
  Lưu: An
  Lưu: Bình
Bắt đầu LineImporter
  Lưu: Chi
  Lưu: Dũng
```

**So với Strategy:** cả hai đều thay được một phần của thuật toán. Template Method dùng kế thừa, chọn cách làm qua class con. Strategy dùng composition, truyền cách làm từ ngoài vào và đổi được lúc chạy.

### Khi nào dùng

- Nhiều class có cùng quy trình, chỉ khác vài bước.
- Bạn viết framework và muốn người dùng chỉ điền vào những chỗ cho phép.

### Khi nào không nên dùng

- Chỉ khác một bước: truyền một lambda (Strategy) gọn hơn.
- Các bước thay đổi độc lập với nhau: kế thừa sẽ sinh ra quá nhiều class con.
- Class con phải ghi đè gần hết các bước: quy trình thật ra không chung.

### Trong thực tế

- `java.util.AbstractList`: bạn viết `get()` và `size()`, các method như `indexOf()`, `iterator()` đã có sẵn.
- `HttpServlet`: `service()` điều phối tới `doGet()`, `doPost()`.
- `JdbcTemplate` của Spring lo mở kết nối, xử lý lỗi, đóng tài nguyên. Phần thay đổi được truyền vào bằng callback thay vì kế thừa.

### Bài tập

1. Viết `BeverageMaker` với các bước đun nước, pha, rót, thêm topping. Topping là hook. Tạo trà và cà phê.
2. Viết lại bài trên bằng Strategy với lambda. So sánh hai bản.

## 9. State

**Object đổi hành vi khi trạng thái bên trong thay đổi, nhờ giao việc cho một object trạng thái.**

### Vấn đề

Đơn hàng đi qua các trạng thái mới, đã thanh toán, đã giao. Mỗi thao tác hợp lệ hay không tùy vào trạng thái:

```java
class NaiveOrder {
    private String status = "NEW";

    void pay() {
        if (status.equals("NEW")) status = "PAID";
        else if (status.equals("PAID")) throw new IllegalStateException("Đã thanh toán");
        else throw new IllegalStateException("Không thể thanh toán");
    }

    void ship() {
        if (status.equals("PAID")) status = "SHIPPED";
        else throw new IllegalStateException("Không thể giao");
    }
}
```

Luật của một trạng thái nằm rải ở mọi method. Muốn biết đơn đã thanh toán làm được gì, bạn phải đọc hết class.

Thêm trạng thái cũng dễ sót. Ví dụ đơn "trả góp" vừa được trả tiền tiếp, vừa được giao, nên phải sửa cả `pay()` và `ship()`. Quên một chỗ thì trình biên dịch không báo, và nhánh `else` sẽ từ chối một thao tác đáng lẽ hợp lệ.

### Ý tưởng

Mỗi trạng thái là một class, biết mình cho phép thao tác nào và chuyển sang trạng thái nào. Đơn hàng chỉ giữ trạng thái hiện tại và chuyển lời gọi cho nó.

### Các vai

- **Context:** `Order`, giữ trạng thái hiện tại.
- **State:** `OrderState`, khai báo các thao tác. Mặc định là từ chối.
- **Concrete State:** `NewState`, `PaidState`, `ShippedState`.

### Ví dụ

```java
// StateDemo.java
class StateDemo {
    public static void main(String[] args) {
        Order order = new Order();
        tryRun(order::ship); // chưa thanh toán nên bị từ chối
        tryRun(order::pay);
        tryRun(order::ship);
        tryRun(order::pay);
    }

    static void tryRun(Runnable action) {
        try {
            action.run();
        } catch (IllegalStateException e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }
}

class Order {
    private OrderState state = new NewState();

    void pay() { state.pay(this); }

    void ship() { state.ship(this); }

    void changeState(OrderState next) {
        System.out.println(state.name() + " -> " + next.name());
        state = next;
    }
}

interface OrderState {
    String name();

    default void pay(Order order) {
        throw new IllegalStateException("Không thể thanh toán khi đơn " + name());
    }

    default void ship(Order order) {
        throw new IllegalStateException("Không thể giao khi đơn " + name());
    }
}

class NewState implements OrderState {
    public String name() { return "MỚI"; }

    @Override
    public void pay(Order order) { order.changeState(new PaidState()); }
}

class PaidState implements OrderState {
    public String name() { return "ĐÃ THANH TOÁN"; }

    @Override
    public void ship(Order order) { order.changeState(new ShippedState()); }
}

class ShippedState implements OrderState {
    public String name() { return "ĐÃ GIAO"; }
}
```

```text
Lỗi: Không thể giao khi đơn MỚI
MỚI -> ĐÃ THANH TOÁN
ĐÃ THANH TOÁN -> ĐÃ GIAO
Lỗi: Không thể thanh toán khi đơn ĐÃ GIAO
```

**So với Strategy:** cấu trúc gần như giống hệt, khác ở mục đích.

| | Strategy | State |
|---|---|---|
| Ai chọn | Thường là bên gọi | Thường là chính các trạng thái, hoặc context |
| Các lựa chọn có biết nhau không | Không | Có thể, vì trạng thái này chuyển sang trạng thái kia |
| Trả lời câu hỏi | Làm việc này *bằng cách nào*? | *Đang ở đâu* thì được làm gì? |

### Khi nào dùng

- Hành vi phụ thuộc nhiều vào trạng thái, và cùng một chuỗi `if/else` lặp lại ở nhiều method.
- Mỗi trạng thái có logic riêng đáng kể.

### Khi nào không nên dùng

- Ít trạng thái, logic đơn giản. Một `enum` kèm bảng các bước chuyển hợp lệ thường là đủ.
- Trạng thái chỉ để hiển thị, không làm đổi hành vi.

### Trong thực tế

- Spring Statemachine là thư viện để mô tả trạng thái và các bước chuyển.
- `Thread.State` của JDK chỉ là một `enum` cho biết trạng thái, **không** phải State pattern.

### Bài tập

1. Thêm trạng thái `CancelledState`: hủy được khi đơn mới hoặc đã thanh toán, không hủy được khi đã giao. Bạn phải sửa những class nào?
2. Viết lại bằng `enum OrderStatus` có method `canMoveTo(OrderStatus next)`. Bản nào dễ đọc hơn trong trường hợp này?

## 10. Command

**Đóng gói một hành động thành object, để có thể lưu lại, xếp hàng, hoàn tác hay chạy sau.**

### Vấn đề

Trình soạn thảo cần undo và redo. Nếu nút bấm gọi thẳng `editor.append("abc")` thì sau đó không còn dấu vết gì để biết phải hoàn tác điều gì.

### Ý tưởng

Mỗi hành động là một object có `execute()` và `undo()`, tự nhớ thông tin cần để hoàn tác. Nơi kích hoạt chỉ cần giữ danh sách các command, không cần biết bên trong chúng làm gì.

### Các vai

- **Command:** interface `Command`.
- **Concrete Command:** `AppendCommand`, `ClearCommand`.
- **Receiver:** `TextEditor`, nơi làm việc thật.
- **Invoker:** `CommandHistory`, chạy và ghi nhớ command.

### Ví dụ

```java
// CommandDemo.java
import java.util.ArrayDeque;
import java.util.Deque;

class CommandDemo {
    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        CommandHistory history = new CommandHistory();

        history.run(new AppendCommand(editor, "Xin "));
        history.run(new AppendCommand(editor, "chào"));
        System.out.println("Sau khi gõ: [" + editor.text() + "]");

        history.run(new ClearCommand(editor));
        System.out.println("Sau khi xóa: [" + editor.text() + "]");

        history.undo();
        System.out.println("Undo: [" + editor.text() + "]");
        history.undo();
        System.out.println("Undo: [" + editor.text() + "]");
        history.redo();
        System.out.println("Redo: [" + editor.text() + "]");
    }
}

interface Command {
    void execute();

    void undo();
}

class TextEditor {
    private final StringBuilder content = new StringBuilder();

    void append(String text) { content.append(text); }

    void removeLast(int count) { content.setLength(content.length() - count); }

    void clear() { content.setLength(0); }

    String text() { return content.toString(); }
}

class AppendCommand implements Command {
    private final TextEditor editor;
    private final String text;

    AppendCommand(TextEditor editor, String text) {
        this.editor = editor;
        this.text = text;
    }

    public void execute() { editor.append(text); }

    public void undo() { editor.removeLast(text.length()); }
}

class ClearCommand implements Command {
    private final TextEditor editor;
    private String backup = ""; // nhớ nội dung cũ để hoàn tác

    ClearCommand(TextEditor editor) { this.editor = editor; }

    public void execute() {
        backup = editor.text();
        editor.clear();
    }

    public void undo() { editor.append(backup); }
}

class CommandHistory {
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    void run(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear(); // có hành động mới thì không redo nhánh cũ nữa
    }

    void undo() {
        if (undoStack.isEmpty()) return;
        Command command = undoStack.pop();
        command.undo();
        redoStack.push(command);
    }

    void redo() {
        if (redoStack.isEmpty()) return;
        Command command = redoStack.pop();
        command.execute();
        undoStack.push(command);
    }
}
```

```text
Sau khi gõ: [Xin chào]
Sau khi xóa: []
Undo: [Xin chào]
Undo: [Xin ]
Redo: [Xin chào]
```

### Khi nào dùng

- Cần undo/redo, hoặc cần lịch sử thao tác.
- Cần xếp hàng, lên lịch, thử lại một hành động.
- Nơi kích hoạt (nút bấm, phím tắt, menu) cần tách khỏi nơi thực hiện.

### Khi nào không nên dùng

- Chỉ cần gọi một method ngay lập tức. Gọi thẳng là đủ.
- Hành động không cần undo hay dữ liệu đi kèm: một `Runnable` hoặc lambda là đủ, không cần tạo class riêng.

### Trong thực tế

- `Runnable` và `Callable`: đóng gói công việc để `ExecutorService` chạy sau.
- `javax.swing.Action`: một hành động dùng chung cho nút, menu và phím tắt.

### Bài tập

1. Viết điều khiển nhà thông minh: bật/tắt đèn, chỉnh nhiệt độ, có undo. Lệnh chỉnh nhiệt độ phải khôi phục đúng nhiệt độ cũ.
2. Thêm `MacroCommand` chạy nhiều lệnh một lần. Khi undo thì phải đi theo thứ tự nào?

## 11. Facade

**Cung cấp một cửa vào đơn giản cho một nhóm class phức tạp bên trong.**

### Vấn đề

Để đặt một đơn hàng, controller phải kiểm tra kho, tính tiền, thanh toán, tạo vận đơn, đúng thứ tự. App mobile và trang quản trị cũng cần làm y như vậy. Mỗi nơi tự ghép các bước, và mọi nơi đều phụ thuộc vào cả bốn class.

### Ý tưởng

Tạo một class đứng trước, có method `placeOrder()` lo việc điều phối. Bên gọi chỉ biết class này. Các class bên trong vẫn dùng trực tiếp được khi thật sự cần.

### Các vai

- **Facade:** `CheckoutFacade`.
- **Subsystem:** `InventoryService`, `PaymentService`, `ShippingService`. Chúng không biết facade tồn tại.
- **Client:** `main`.

### Ví dụ

```java
// FacadeDemo.java
import java.util.HashMap;
import java.util.Map;

class FacadeDemo {
    public static void main(String[] args) {
        CheckoutFacade checkout = new CheckoutFacade(
                new InventoryService(), new PaymentService(), new ShippingService());

        System.out.println(checkout.placeOrder("Bàn phím", 500_000));
        System.out.println(checkout.placeOrder("Bàn phím", 500_000));
    }
}

class CheckoutFacade {
    private final InventoryService inventory;
    private final PaymentService payment;
    private final ShippingService shipping;

    CheckoutFacade(InventoryService inventory, PaymentService payment, ShippingService shipping) {
        this.inventory = inventory;
        this.payment = payment;
        this.shipping = shipping;
    }

    String placeOrder(String product, long price) {
        if (!inventory.reserve(product)) {
            return "Thất bại: hết hàng";
        }
        payment.charge(price);
        return "Thành công, mã vận đơn " + shipping.createShipment(product);
    }
}

class InventoryService {
    private final Map<String, Integer> stock = new HashMap<>(Map.of("Bàn phím", 1));

    boolean reserve(String product) {
        int quantity = stock.getOrDefault(product, 0);
        if (quantity == 0) return false;
        stock.put(product, quantity - 1);
        return true;
    }
}

class PaymentService {
    void charge(long amount) { System.out.println("Thu " + amount + " đồng"); }
}

class ShippingService {
    private int nextId = 1;

    String createShipment(String product) { return "VD-" + nextId++; }
}
```

```text
Thu 500000 đồng
Thành công, mã vận đơn VD-1
Thất bại: hết hàng
```

### Khi nào dùng

- Nhiều nơi phải lặp lại cùng một chuỗi lời gọi tới nhiều class.
- Muốn che một thư viện phức tạp, hoặc tạo ranh giới giữa các module.

### Khi nào không nên dùng

- Facade chỉ chuyển tiếp từng method một, không đơn giản hóa được gì.
- Facade phình ra thành class làm mọi việc. Hãy tách theo từng nghiệp vụ, và để logic chi tiết ở các class bên trong.

### Trong thực tế

- SLF4J: tên đầy đủ là *Simple Logging Facade for Java*, che các thư viện log phía sau.
- Trong ứng dụng Spring, một class `@Service` điều phối nhiều service và repository thường đóng vai trò facade.

### Bài tập

1. Viết `VideoConverterFacade` với một method `convert(file, format)`, bên trong gồm đọc file, giải mã, nén, ghi file (in ra console là được).
2. Sửa `charge()` để ném exception khi số tiền vượt 1.000.000. Lúc đó hàng đã giữ sẽ ra sao? Thêm method `release(product)` vào `InventoryService`, rồi sửa `placeOrder()` để trả hàng lại kho khi thanh toán lỗi.

## 12. Proxy

**Đặt một object đại diện có cùng interface trước object thật, để kiểm soát việc truy cập.**

### Vấn đề

`ProductService` đọc dữ liệu chậm. Bạn muốn thêm cache nhưng không muốn trộn code cache vào logic nghiệp vụ, cũng không muốn sửa các nơi đang gọi.

### Ý tưởng

Viết một class cùng implement `ProductService`, giữ object thật bên trong. Nó quyết định có gọi object thật hay không. Vì cùng interface nên bên gọi không nhận ra sự khác biệt.

Các loại proxy hay gặp:

- **Caching proxy:** trả kết quả đã lưu.
- **Protection proxy:** kiểm tra quyền trước khi cho gọi.
- **Virtual proxy:** trì hoãn tạo object nặng đến khi cần.
- **Remote proxy:** đại diện cho object ở máy khác.

### Các vai

- **Subject:** interface `ProductService`.
- **Real Subject:** `DatabaseProductService`.
- **Proxy:** `CachingProductProxy`.

### Ví dụ

```java
// ProxyDemo.java
import java.util.HashMap;
import java.util.Map;

class ProxyDemo {
    public static void main(String[] args) {
        ProductService service = new CachingProductProxy(new DatabaseProductService());
        System.out.println(service.findName(1));
        System.out.println(service.findName(1)); // lần hai lấy từ cache
        System.out.println(service.findName(2));
    }
}

interface ProductService {
    String findName(int id);
}

class DatabaseProductService implements ProductService {
    public String findName(int id) {
        System.out.println("  Truy vấn database, id=" + id);
        return "Sản phẩm " + id;
    }
}

class CachingProductProxy implements ProductService {
    private final ProductService target;
    private final Map<Integer, String> cache = new HashMap<>();

    CachingProductProxy(ProductService target) { this.target = target; }

    public String findName(int id) { return cache.computeIfAbsent(id, target::findName); }
}
```

```text
  Truy vấn database, id=1
Sản phẩm 1
Sản phẩm 1
  Truy vấn database, id=2
Sản phẩm 2
```

**Dynamic proxy.** Nếu muốn ghi log cho 50 interface thì không cần viết 50 class. JDK tạo được proxy lúc chạy, mọi lời gọi đều đi qua một `InvocationHandler`:

```java
// DynamicProxyDemo.java
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;

class DynamicProxyDemo {
    public static void main(String[] args) {
        Greeter greeter = withLogging(Greeter.class, name -> "Chào " + name);
        System.out.println(greeter.greet("An"));
    }

    static <T> T withLogging(Class<T> type, T target) {
        InvocationHandler handler = (proxy, method, args) -> {
            System.out.println("Trước " + method.getName());
            try {
                Object result = method.invoke(target, args);
                System.out.println("Sau " + method.getName());
                return result;
            } catch (InvocationTargetException e) {
                throw e.getCause(); // trả lại đúng exception gốc
            }
        };
        return type.cast(Proxy.newProxyInstance(
                type.getClassLoader(), new Class<?>[] {type}, handler));
    }
}

interface Greeter {
    String greet(String name);
}
```

```text
Trước greet
Sau greet
Chào An
```

**So với Decorator và Adapter:** cả ba đều bọc một object khác.

| | Interface | Mục đích |
|---|---|---|
| Adapter | Đổi sang interface khác | Làm cho khớp |
| Decorator | Giữ nguyên | Thêm tính năng, thường xếp chồng nhiều lớp |
| Proxy | Giữ nguyên | Kiểm soát truy cập, có thể không gọi object thật |

Code của Decorator và Proxy có thể **giống hệt nhau**, nên đừng cố phân biệt bằng cấu trúc. Hãy hỏi mục đích: lớp bọc để *thêm tính năng* cho kết quả, hay để *quyết định có và khi nào chạm tới object thật*?

Cache nằm ngay ranh giới. Ở đây nó được gọi là Proxy vì quyết định có truy vấn database hay không. Nếu bạn xem nó là một lớp tính năng xếp chồng cùng log và retry, gọi là Decorator cũng không sai.

### Khi nào dùng

- Cần thêm cache, phân quyền, log, lazy loading mà không sửa class gốc.
- Cần đại diện cho một thứ ở xa hoặc tốn kém khi khởi tạo.

### Khi nào không nên dùng

- Class gốc là của bạn, và việc cần thêm chính là nghiệp vụ của nó. Viết thẳng vào đó.
- Độ trễ hoặc hành vi ẩn làm người đọc bối rối, ví dụ một getter đơn giản lại âm thầm gọi mạng.

### Trong thực tế

- Spring AOP dùng proxy cho `@Transactional`, `@Cacheable`, `@Async`.
- Hibernate dùng proxy cho quan hệ lazy: dữ liệu chỉ được nạp khi bạn truy cập.

**Bẫy tự gọi trong Spring.** Ở chế độ proxy mặc định, giao dịch chỉ được mở khi lời gọi đi *qua proxy*. Gọi method trong cùng class là gọi thẳng `this`, nên annotation của method được gọi bị bỏ qua:

```text
@Service
class OrderService {
    void importAll(List<Order> orders) {
        orders.forEach(this::saveOne);   // gọi qua this, bỏ qua proxy
    }

    @Transactional
    public void saveOne(Order order) { ... }   // annotation này bị bỏ qua
}
```

"Bị bỏ qua" không có nghĩa là chắc chắn không có transaction:

- `importAll` không chạy trong transaction nào: `saveOne` cũng không có transaction.
- `importAll` đang chạy trong một transaction: `saveOne` chạy chung transaction đó. Các thiết lập riêng của `saveOne`, như `REQUIRES_NEW`, không có hiệu lực.

Cách xử lý thường gặp: chuyển `saveOne` sang một bean khác, hoặc dùng `TransactionTemplate`.

### Bài tập

1. Viết `DocumentService` với `read()` và `delete()`. Tạo protection proxy chỉ cho `ADMIN` gọi `delete()`.
2. Dùng dynamic proxy để đo thời gian chạy của mọi method trong một interface.

## 13. Composite

**Xếp các object thành cây, và xử lý một phần tử đơn lẻ hay cả nhóm theo cùng một cách.**

### Vấn đề

Bạn cần tính dung lượng thư mục. Thư mục chứa file và chứa cả thư mục khác, lồng nhau không biết bao nhiêu tầng. Nếu tách hai kiểu riêng, code phải liên tục hỏi "đây là file hay thư mục?".

### Ý tưởng

Cho file và thư mục cùng implement một interface có `size()`. File trả về dung lượng của nó. Thư mục cộng `size()` của các phần tử con. Đệ quy tự diễn ra nhờ đa hình.

### Các vai

- **Component:** `FileSystemItem`.
- **Leaf:** `FileItem`, không có con.
- **Composite:** `Folder`, chứa các component khác.

### Ví dụ

```java
// CompositeDemo.java
import java.util.ArrayList;
import java.util.List;

class CompositeDemo {
    public static void main(String[] args) {
        Folder images = new Folder("images")
                .add(new FileItem("logo.png", 30))
                .add(new FileItem("banner.png", 70));
        Folder root = new Folder("project")
                .add(new FileItem("readme.md", 5))
                .add(images);

        root.print("");
        System.out.println("Tổng: " + root.size() + " KB");
    }
}

interface FileSystemItem {
    int size();

    void print(String indent);
}

class FileItem implements FileSystemItem {
    private final String name;
    private final int size;

    FileItem(String name, int size) {
        this.name = name;
        this.size = size;
    }

    public int size() { return size; }

    public void print(String indent) { System.out.println(indent + name + " (" + size + ")"); }
}

class Folder implements FileSystemItem {
    private final String name;
    private final List<FileSystemItem> children = new ArrayList<>();

    Folder(String name) { this.name = name; }

    Folder add(FileSystemItem item) {
        children.add(item);
        return this;
    }

    public int size() { return children.stream().mapToInt(FileSystemItem::size).sum(); }

    public void print(String indent) {
        System.out.println(indent + name + "/ (" + size() + ")");
        children.forEach(child -> child.print(indent + "  "));
    }
}
```

```text
project/ (105)
  readme.md (5)
  images/ (100)
    logo.png (30)
    banner.png (70)
Tổng: 105 KB
```

**Đặt `add()` ở đâu?** Ở đây `add()` chỉ có trong `Folder`, nên không thể gọi nhầm trên file. Nếu đưa lên interface chung, bên gọi khỏi cần phân biệt kiểu, nhưng `FileItem` sẽ phải có một `add()` vô nghĩa.

### Khi nào dùng

- Dữ liệu vốn có dạng cây: danh mục, menu, sơ đồ tổ chức, giao diện.
- Muốn bên gọi xử lý một phần tử và cả nhóm như nhau.

### Khi nào không nên dùng

- Dữ liệu chỉ có một tầng. Một `List` là đủ.
- Các phần tử khác nhau quá nhiều, ép chung một interface sẽ gượng.
- Lưu ý: cần tránh tạo vòng lặp trong cây, nếu không đệ quy sẽ không dừng.

### Trong thực tế

- `java.awt.Container` vừa là một `Component`, vừa chứa các `Component` khác.
- Cây DOM của HTML/XML cũng có cấu trúc này.

### Bài tập

1. Viết sơ đồ tổ chức: nhân viên và trưởng nhóm. Tính tổng lương của cả một nhánh.
2. Làm giỏ hàng có sản phẩm lẻ và combo. Combo được giảm 10% trên tổng giá các món bên trong, và có thể chứa combo khác.

## 14. Chain of Responsibility

**Cho yêu cầu đi qua một chuỗi bộ xử lý, mỗi bộ quyết định xử lý, chặn lại hay chuyển tiếp.**

### Vấn đề

Trước khi xử lý một request, bạn phải kiểm tra đăng nhập, giới hạn số lần gọi, rồi mới chạy nghiệp vụ. Nhồi hết vào một method thì khó thêm, bớt, đổi thứ tự, và không dùng lại được cho API khác.

### Ý tưởng

Mỗi bước kiểm tra là một class, giữ tham chiếu tới bước kế tiếp. Làm xong phần mình, nó chuyển tiếp hoặc dừng lại.

Có hai biến thể:

- **Chỉ một bộ xử lý nhận việc:** ví dụ đơn xin nghỉ được chuyển lên đến người đủ quyền duyệt.
- **Đường ống:** mọi bộ xử lý đều chạy, trừ khi có một bộ chặn lại. Filter của web hoạt động theo kiểu này.

### Các vai

- **Handler:** abstract class `Handler`, giữ `next`.
- **Concrete Handler:** `AuthHandler`, `RateLimitHandler`, `BusinessHandler`.
- **Client:** nơi ghép chuỗi và gửi request.

### Ví dụ

```java
// ChainDemo.java
import java.util.HashMap;
import java.util.Map;

class ChainDemo {
    public static void main(String[] args) {
        Handler chain = new AuthHandler(new RateLimitHandler(2, new BusinessHandler()));

        System.out.println(chain.handle(new Request("", "/orders")));
        System.out.println(chain.handle(new Request("an", "/orders")));
        System.out.println(chain.handle(new Request("an", "/profile")));
        System.out.println(chain.handle(new Request("an", "/orders")));
    }
}

record Request(String user, String path) {}

abstract class Handler {
    private final Handler next;

    Handler(Handler next) { this.next = next; }

    abstract String handle(Request request);

    protected String passOn(Request request) {
        if (next == null) return "404 Không có bộ xử lý";
        return next.handle(request);
    }
}

class AuthHandler extends Handler {
    AuthHandler(Handler next) { super(next); }

    @Override
    String handle(Request request) {
        if (request.user().isBlank()) return "401 Chưa đăng nhập"; // chặn lại
        return passOn(request);
    }
}

class RateLimitHandler extends Handler {
    private final int limit;
    private final Map<String, Integer> counts = new HashMap<>();

    RateLimitHandler(int limit, Handler next) {
        super(next);
        this.limit = limit;
    }

    @Override
    String handle(Request request) {
        int count = counts.merge(request.user(), 1, Integer::sum);
        if (count > limit) return "429 Gọi quá nhiều";
        return passOn(request);
    }
}

class BusinessHandler extends Handler {
    BusinessHandler() { super(null); }

    @Override
    String handle(Request request) { return "200 " + request.user() + " xem " + request.path(); }
}
```

```text
401 Chưa đăng nhập
200 an xem /orders
200 an xem /profile
429 Gọi quá nhiều
```

Thứ tự rất quan trọng. Nếu đặt `RateLimitHandler` trước `AuthHandler`, mọi request chưa đăng nhập sẽ bị đếm chung dưới một tên rỗng.

### Khi nào dùng

- Nhiều bước kiểm tra độc lập, cần thêm bớt hoặc đổi thứ tự.
- Bên gửi không cần biết ai sẽ xử lý yêu cầu.

### Khi nào không nên dùng

- Các bước cố định và ít: gọi lần lượt vài method dễ đọc hơn.
- Cần chắc chắn yêu cầu được xử lý nhưng chuỗi có thể đi hết mà không ai nhận. Khi đó phải có bộ xử lý mặc định ở cuối.

### Trong thực tế

- `Filter` của Servlet: gọi `chain.doFilter()` để chuyển tiếp, không gọi thì chặn lại.
- Spring Security xử lý bảo mật bằng một chuỗi filter.
- `java.util.logging.Logger` chuyển log lên logger cha.

### Bài tập

1. Duyệt chi phí: trưởng nhóm duyệt đến 5 triệu, trưởng phòng đến 50 triệu, giám đốc duyệt phần còn lại.
2. Thêm `LoggingHandler` in cả request và kết quả trả về. Nên đặt nó ở đâu trong chuỗi?

## 15. Iterator

**Duyệt lần lượt các phần tử mà không cần biết chúng được lưu trữ ra sao.**

### Vấn đề

API trả danh sách người dùng theo từng trang. Mỗi nơi cần duyệt hết đều phải tự viết vòng lặp: giữ số trang, gọi trang kế, kiểm tra hết chưa. Rất dễ sai ở trang cuối.

### Ý tưởng

Đưa phần "đang ở đâu, còn nữa không, lấy phần tử kế" vào một object riêng. Trong Java, chỉ cần implement `Iterable` là dùng được vòng lặp `for-each`, phần phân trang được giấu đi.

### Các vai

- **Iterator:** `java.util.Iterator`, với `hasNext()` và `next()`.
- **Concrete Iterator:** `PageIterator`, nhớ vị trí hiện tại.
- **Aggregate:** `java.lang.Iterable`.
- **Concrete Aggregate:** `PagedUsers`.

### Ví dụ

```java
// IteratorDemo.java
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

class IteratorDemo {
    public static void main(String[] args) {
        for (String user : new PagedUsers(new UserApi())) {
            System.out.println(user);
        }
    }
}

class UserApi {
    private static final List<List<String>> PAGES =
            List.of(List.of("An", "Bình"), List.of("Chi"));

    // Trả danh sách rỗng khi đã hết trang
    List<String> fetchPage(int page) {
        System.out.println("  Tải trang " + page);
        return page < PAGES.size() ? PAGES.get(page) : List.of();
    }
}

class PagedUsers implements Iterable<String> {
    private final UserApi api;

    PagedUsers(UserApi api) { this.api = api; }

    @Override
    public Iterator<String> iterator() { return new PageIterator(api); }
}

class PageIterator implements Iterator<String> {
    private final UserApi api;
    private List<String> current = List.of();
    private int index = 0;
    private int nextPage = 0;
    private boolean finished = false;

    PageIterator(UserApi api) { this.api = api; }

    @Override
    public boolean hasNext() {
        if (index < current.size()) return true;
        if (finished) return false;
        current = api.fetchPage(nextPage++); // chỉ tải khi cần
        index = 0;
        finished = current.isEmpty();
        return !finished;
    }

    @Override
    public String next() {
        if (!hasNext()) throw new NoSuchElementException();
        return current.get(index++);
    }
}
```

```text
  Tải trang 0
An
Bình
  Tải trang 1
Chi
  Tải trang 2
```

Hai điều cần giữ đúng khi tự viết iterator:

- `hasNext()` gọi nhiều lần liên tiếp không được làm nhảy phần tử.
- `iterator()` trả về object mới mỗi lần, để hai vòng lặp không ảnh hưởng nhau.

### Khi nào dùng

- Cấu trúc dữ liệu tự viết, hoặc nguồn dữ liệu tải dần: phân trang, file lớn, kết quả truy vấn.
- Cần nhiều cách duyệt trên cùng dữ liệu, ví dụ duyệt cây theo chiều sâu và chiều rộng.

### Khi nào không nên dùng

- Dữ liệu đã nằm trong `List` hay `Set`. Chúng có sẵn iterator.
- Chỉ cần lọc, biến đổi: dùng `Stream`.

### Trong thực tế

- Mọi `Collection` của Java. Vòng lặp `for-each` trên `Iterable` được biên dịch thành lời gọi iterator.
- `Scanner` implement `Iterator<String>`.
- Sửa `ArrayList` trong lúc duyệt bằng `for-each` thường gây `ConcurrentModificationException`. Hãy dùng `Iterator.remove()` hoặc `removeIf()`.

### Bài tập

1. Viết `Range` implement `Iterable<Integer>` để chạy được `for (int i : new Range(1, 5))`.
2. Viết iterator duyệt cây ở phần Composite theo chiều sâu, dùng một `Deque`. Bạn cần thêm method `children()` vào `Folder`; hãy trả về danh sách chỉ đọc để bên ngoài không sửa được cây.

## 16. Abstract Factory

**Tạo ra cả một họ object đi cùng nhau, đảm bảo chúng khớp với nhau.**

### Vấn đề

Ứng dụng có giao diện sáng và tối. Mỗi giao diện có nút và ô nhập riêng. Nếu mỗi nơi tự `new LightButton()` hay `new DarkInput()`, sẽ có lúc một màn hình lẫn lộn cả hai.

### Ý tưởng

Tạo một interface factory có method tạo cho từng loại sản phẩm. Mỗi họ có một factory riêng. Ứng dụng chọn factory **một lần** lúc khởi động, sau đó mọi thứ tạo ra đều cùng họ.

### Các vai

- **Abstract Factory:** `UiFactory`.
- **Concrete Factory:** `LightFactory`, `DarkFactory`.
- **Abstract Product:** `Button`, `Input`.
- **Concrete Product:** `LightButton`, `DarkButton`, `LightInput`, `DarkInput`.
- **Client:** `LoginScreen`, chỉ biết các interface.

### Ví dụ

```java
// AbstractFactoryDemo.java
class AbstractFactoryDemo {
    public static void main(String[] args) {
        new LoginScreen(new LightFactory()).render();
        new LoginScreen(new DarkFactory()).render();
    }
}

interface Button {
    String draw();
}

interface Input {
    String draw();
}

interface UiFactory {
    Button createButton();

    Input createInput();
}

class LightButton implements Button {
    public String draw() { return "nút sáng"; }
}

class LightInput implements Input {
    public String draw() { return "ô nhập sáng"; }
}

class DarkButton implements Button {
    public String draw() { return "nút tối"; }
}

class DarkInput implements Input {
    public String draw() { return "ô nhập tối"; }
}

class LightFactory implements UiFactory {
    public Button createButton() { return new LightButton(); }

    public Input createInput() { return new LightInput(); }
}

class DarkFactory implements UiFactory {
    public Button createButton() { return new DarkButton(); }

    public Input createInput() { return new DarkInput(); }
}

class LoginScreen {
    private final Button button;
    private final Input input;

    LoginScreen(UiFactory factory) {
        this.button = factory.createButton();
        this.input = factory.createInput();
    }

    void render() { System.out.println(input.draw() + " + " + button.draw()); }
}
```

```text
ô nhập sáng + nút sáng
ô nhập tối + nút tối
```

**So với Factory Method:**

| | Factory Method | Abstract Factory |
|---|---|---|
| Tạo | Một loại sản phẩm | Nhiều loại đi cùng nhau |
| Cách làm | Kế thừa: class con ghi đè một method | Composition: truyền object factory vào |
| Dễ thêm | Loại sản phẩm mới, qua class con mới | Họ mới, qua factory mới |
| Khó thêm | | Loại sản phẩm mới, vì phải sửa mọi factory |

### Khi nào dùng

- Các sản phẩm phải dùng cùng họ, trộn lẫn là sai.
- Cần đổi cả bộ một lúc: giao diện, nhà cung cấp cloud, loại database.

### Khi nào không nên dùng

- Chỉ có một loại sản phẩm, hoặc chỉ có một họ.
- Danh sách loại sản phẩm thay đổi thường xuyên.

### Trong thực tế

- `java.sql.Connection` tạo ra `Statement`, `PreparedStatement`, `CallableStatement` cùng thuộc một driver.
- `javax.xml.parsers.DocumentBuilderFactory` thường được nêu làm ví dụ, chủ yếu ở điểm chọn bản hiện thực mà bên gọi không cần biết.

### Bài tập

1. Thêm `Checkbox` vào ví dụ. Đếm số class phải sửa để thấy điểm yếu của pattern.
2. Viết `CloudFactory` tạo `Storage` và `Queue`, với hai họ: `Local` (lưu trong bộ nhớ) và `Fake` (chỉ in log).

## Tự kiểm tra

1. Template Method và Strategy đều thay được một bước của thuật toán. Khi nào chọn cái nào?
2. State và Strategy có cấu trúc giống nhau. Nhìn vào đâu để biết code đang dùng pattern nào?
3. Decorator và Proxy đều giữ nguyên interface. Một class thêm cache nên gọi là gì, vì sao?
4. Vì sao `@Transactional` bị bỏ qua khi method được gọi từ một method khác trong cùng class? Khi đó code có thể vẫn chạy trong transaction không?
5. Trong Command, vì sao phải xóa redo stack khi chạy một lệnh mới?
6. **Bài tập tổng hợp:** viết menu nhà hàng dạng cây (Composite), duyệt được mọi món bằng `for-each` (Iterator), và gọi món có hoàn tác (Command).
