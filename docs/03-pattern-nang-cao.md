# Giai đoạn 3: Pattern ít gặp hơn

[Về lộ trình](../README.md) · Trước: [Giai đoạn 2](02-pattern-trung-cap.md) · Tiếp theo: [Giai đoạn 4](04-tong-hop.md)

Bạn sẽ ít khi phải tự viết các pattern này từ đầu, nhưng hay gặp chúng trong thư viện. Mục tiêu là hiểu ý tưởng và nhận ra được, không cần thuộc lòng.

## 17. Bridge

**Tách một khái niệm có hai chiều thay đổi thành hai hệ class độc lập, nối với nhau bằng composition.**

### Vấn đề

Hệ thống gửi thông báo có hai chiều thay đổi:

- Mức độ: thường, khẩn cấp.
- Kênh gửi: email, SMS.

Nếu dùng kế thừa cho cả hai, mỗi tổ hợp là một class:

```text
Notification
├── NormalEmailNotification
├── NormalSmsNotification
├── UrgentEmailNotification
└── UrgentSmsNotification
```

2 mức độ × 2 kênh = 4 class. Thêm kênh Slack là phải thêm 2 class nữa. Với 4 mức độ và 5 kênh, bạn cần 20 class.

### Ý tưởng

Chia thành hai hệ class: `Notification` lo *nội dung và cách xử lý theo mức độ*, `Channel` lo *gửi đi bằng đường nào*. `Notification` giữ một tham chiếu tới `Channel`, và tham chiếu đó là "cây cầu".

Số class giờ là phép cộng thay vì phép nhân: 4 mức độ và 5 kênh chỉ cần 9 class.

### Các vai

- **Abstraction:** `Notification`, tầng mà code bên ngoài sử dụng.
- **Refined Abstraction:** `NormalNotification`, `UrgentNotification`.
- **Implementor:** `Channel`, tầng thao tác cơ bản.
- **Concrete Implementor:** `EmailChannel`, `SmsChannel`.

### Ví dụ

```java
// BridgeDemo.java
class BridgeDemo {
    public static void main(String[] args) {
        Channel email = new EmailChannel();
        Channel sms = new SmsChannel();

        new NormalNotification(email).notifyUser("Đơn hàng đã giao");
        new UrgentNotification(sms).notifyUser("Phát hiện đăng nhập lạ");
        new UrgentNotification(email).notifyUser("Máy chủ quá tải");
    }
}

interface Channel {
    void send(String text);
}

class EmailChannel implements Channel {
    public void send(String text) { System.out.println("[Email] " + text); }
}

class SmsChannel implements Channel {
    public void send(String text) { System.out.println("[SMS] " + text); }
}

abstract class Notification {
    protected final Channel channel; // cây cầu nối hai hệ class

    protected Notification(Channel channel) { this.channel = channel; }

    abstract void notifyUser(String message);
}

class NormalNotification extends Notification {
    NormalNotification(Channel channel) { super(channel); }

    void notifyUser(String message) { channel.send(message); }
}

class UrgentNotification extends Notification {
    UrgentNotification(Channel channel) { super(channel); }

    void notifyUser(String message) {
        channel.send("KHẨN: " + message);
        channel.send("Nhắc lại: " + message);
    }
}
```

```text
[Email] Đơn hàng đã giao
[SMS] KHẨN: Phát hiện đăng nhập lạ
[SMS] Nhắc lại: Phát hiện đăng nhập lạ
[Email] KHẨN: Máy chủ quá tải
[Email] Nhắc lại: Máy chủ quá tải
```

### Khi nào dùng

- Một khái niệm có từ hai chiều thay đổi độc lập, và tên class bắt đầu ghép kiểu `UrgentEmail...`, `NormalSms...`.
- Cần đổi phần hiện thực lúc chạy mà không ảnh hưởng tới phần trừu tượng.

### Khi nào không nên dùng

- Chỉ có một chiều thay đổi. Khi đó một interface là đủ.
- Hai chiều phụ thuộc chặt vào nhau, ví dụ mức khẩn cấp chỉ gửi được qua SMS.

**Phân biệt với pattern gần giống:**

- **Strategy** có cấu trúc rất giống, nhưng mục đích là thay một *thuật toán* trong một class. Bridge tách *cả hai hệ class* để mỗi bên tự phát triển.
- **Adapter** thường được thêm *về sau* để nối hai thứ có sẵn mà không khớp. Bridge được thiết kế *từ đầu* để hai bên tách rời.

### Trong thực tế

- **JDBC:** code của bạn dùng API `java.sql`, còn driver của từng hãng database hiện thực phần bên dưới. Đây là ví dụ thường được nêu cho Bridge.
- **SLF4J:** API ghi log tách khỏi thư viện thực thi như Logback. Nhiều người cũng xem đây là Facade, tùy góc nhìn.

### Bài tập

1. Thêm `SlackChannel` và `ScheduledNotification` (in thêm giờ gửi). Đếm xem bạn phải sửa bao nhiêu class cũ. Đáp án đúng là 0.
2. Thiết kế điều khiển từ xa (cơ bản, nâng cao) và thiết bị (TV, radio) theo Bridge.

## 18. Mediator

**Cho các object giao tiếp qua một object trung gian, thay vì tham chiếu trực tiếp lẫn nhau.**

### Vấn đề

Một form đăng ký có ô chọn "Là công ty", ô nhập mã số thuế và nút Gửi. Tick ô chọn thì ô mã số thuế phải hiện ra, và nút Gửi chỉ bật khi dữ liệu hợp lệ.

Nếu ô chọn giữ tham chiếu tới ô nhập, ô nhập giữ tham chiếu tới nút, thì mọi thành phần dính chặt vào nhau. Bạn không thể mang ô chọn sang form khác. Với n thành phần, số liên kết có thể lên tới n × (n − 1).

### Ý tưởng

Mỗi thành phần chỉ biết một object trung gian. Khi có thay đổi, nó báo cho trung gian, và trung gian quyết định ai phải làm gì. Tháp điều khiển sân bay hoạt động đúng như vậy: các máy bay không tự thương lượng với nhau.

### Các vai

- **Mediator:** `FormMediator`, khai báo cách các thành phần báo tin.
- **Concrete Mediator:** `RegisterForm`, chứa quy tắc phối hợp.
- **Colleague:** `CheckBox`, `TextField`, `Button`. Chúng không biết đến nhau.

### Ví dụ

```java
// MediatorDemo.java
class MediatorDemo {
    public static void main(String[] args) {
        RegisterForm form = new RegisterForm();
        form.show();

        form.company.setChecked(true);
        form.show();

        form.taxCode.setText("0123456789");
        form.show();
    }
}

interface FormMediator {
    void changed();
}

class CheckBox {
    private final FormMediator mediator;
    private boolean checked;

    CheckBox(FormMediator mediator) { this.mediator = mediator; }

    boolean isChecked() { return checked; }

    void setChecked(boolean checked) {
        this.checked = checked;
        mediator.changed(); // chỉ báo tin, không biết ai sẽ phản ứng
    }
}

class TextField {
    private final FormMediator mediator;
    private String text = "";
    boolean visible;

    TextField(FormMediator mediator) { this.mediator = mediator; }

    String getText() { return text; }

    void setText(String text) {
        this.text = text;
        mediator.changed();
    }
}

class Button {
    boolean enabled;
}

class RegisterForm implements FormMediator {
    final CheckBox company = new CheckBox(this);
    final TextField taxCode = new TextField(this);
    final Button submit = new Button();

    RegisterForm() { changed(); }

    // Toàn bộ quy tắc phối hợp nằm ở một chỗ
    public void changed() {
        taxCode.visible = company.isChecked();
        submit.enabled = !company.isChecked() || !taxCode.getText().isBlank();
    }

    void show() {
        System.out.println("Hiện mã số thuế: " + taxCode.visible + ", bật nút Gửi: " + submit.enabled);
    }
}
```

```text
Hiện mã số thuế: false, bật nút Gửi: true
Hiện mã số thuế: true, bật nút Gửi: false
Hiện mã số thuế: true, bật nút Gửi: true
```

### Khi nào dùng

- Nhiều object tham chiếu chéo nhau, sửa một cái phải xem lại các cái khác.
- Muốn dùng lại một thành phần ở nơi khác nhưng nó kéo theo quá nhiều phụ thuộc.

### Khi nào không nên dùng

- Chỉ có hai object nói chuyện với nhau. Gọi trực tiếp dễ hiểu hơn.
- Mediator đang phình to và ôm cả logic nghiệp vụ. Khi đó nó trở thành **god object**: độ phức tạp không mất đi mà chỉ dồn về một chỗ. Hãy tách mediator theo từng nhóm chức năng và giữ nó ở vai trò *điều phối*.

**Khác Observer thế nào?** Observer phát tin *một chiều*, nơi phát không quan tâm ai nhận và nhận để làm gì. Mediator *biết* các thành phần và chứa quy tắc phối hợp giữa chúng. Hai pattern có thể kết hợp: thành phần báo tin cho mediator bằng Observer.

### Trong thực tế

- **`ExecutorService`:** nơi gửi task và các thread chạy task không biết nhau, mọi thứ đi qua executor. Đây là ví dụ hay được nêu, dù nó không giống hệt cấu trúc gốc.
- **`DispatcherServlet` của Spring MVC:** điều phối giữa handler mapping, controller và view resolver. Tên gọi chính xác của nó là Front Controller, nhưng vai trò điều phối tương tự Mediator.

### Bài tập

1. Viết phòng chat: `User` gửi tin qua `ChatRoom`, và `ChatRoom` chuyển tới mọi người trừ người gửi.
2. Thêm tin nhắn riêng vào phòng chat mà không sửa cách các `User` liên hệ với nhau.

## 19. Memento

**Lưu lại trạng thái của một object để khôi phục sau này, mà không làm lộ chi tiết bên trong nó.**

### Vấn đề

Trình soạn thảo cần nút Undo. Cách dễ nghĩ tới là để class lịch sử đọc hết các trường của `Editor` rồi ghi ngược lại khi cần. Nhưng như vậy `Editor` phải mở getter và setter cho mọi trường, mất đóng gói. Thêm trường mới vào `Editor` thì class lịch sử cũng phải sửa.

### Ý tưởng

Để chính `Editor` tự tạo bản chụp (snapshot) và tự khôi phục từ bản chụp. Nơi giữ lịch sử chỉ cất bản chụp, không đọc nội dung bên trong.

### Các vai

- **Originator:** `Editor`, tạo và khôi phục bản chụp.
- **Memento:** `Editor.Snapshot`, bất biến, nội dung chỉ `Editor` đọc được.
- **Caretaker:** `History`, cất giữ bản chụp mà không mở ra xem.

### Ví dụ

```java
// MementoDemo.java
import java.util.ArrayDeque;
import java.util.Deque;

class MementoDemo {
    public static void main(String[] args) {
        Editor editor = new Editor();
        History history = new History();

        history.push(editor.save());
        editor.type("Xin chào");

        history.push(editor.save());
        editor.type(" thế giới");
        System.out.println(editor);

        editor.restore(history.pop());
        System.out.println(editor);

        editor.restore(history.pop());
        System.out.println(editor);
    }
}

class Editor {
    private String content = "";
    private int cursor = 0;

    void type(String text) {
        content = content.substring(0, cursor) + text + content.substring(cursor);
        cursor += text.length();
    }

    Snapshot save() { return new Snapshot(content, cursor); }

    void restore(Snapshot snapshot) {
        content = snapshot.content;
        cursor = snapshot.cursor;
    }

    @Override
    public String toString() { return "\"" + content + "\", con trỏ ở " + cursor; }

    // Các trường là private: Editor đọc được vì là class bao ngoài, History thì không
    static final class Snapshot {
        private final String content;
        private final int cursor;

        private Snapshot(String content, int cursor) {
            this.content = content;
            this.cursor = cursor;
        }
    }
}

class History {
    private final Deque<Editor.Snapshot> snapshots = new ArrayDeque<>();

    void push(Editor.Snapshot snapshot) { snapshots.push(snapshot); }

    Editor.Snapshot pop() { return snapshots.pop(); }
}
```

```text
"Xin chào thế giới", con trỏ ở 17
"Xin chào", con trỏ ở 8
"", con trỏ ở 0
```

### Khi nào dùng

- Cần undo, checkpoint, hoặc quay lại trạng thái cũ khi thao tác thất bại.
- Muốn lưu trạng thái mà vẫn giữ đóng gói.

### Khi nào không nên dùng

- Trạng thái lớn và chụp thường xuyên, vì tốn bộ nhớ. Nên giới hạn số bản chụp hoặc chỉ lưu phần thay đổi.
- Object vốn đã bất biến. Chỉ cần giữ tham chiếu tới bản cũ là xong.

Lưu ý: nếu trạng thái chứa object sửa được, chẳng hạn một `List`, bản chụp phải sao chép nó. Nếu không, sửa bản hiện tại sẽ làm hỏng luôn bản chụp.

**Khác undo bằng Command thế nào?** Command lưu *thao tác* và chạy thao tác ngược lại, tốn ít bộ nhớ nhưng phải viết được phép đảo ngược. Memento lưu *trạng thái*, dễ viết hơn nhưng tốn bộ nhớ hơn. Hai pattern hay đi cùng nhau: mỗi command giữ một memento để hoàn tác.

### Trong thực tế

- **`java.sql.Savepoint`:** đánh dấu một điểm trong transaction để `rollback` về. Ý tưởng tương tự Memento, còn trạng thái do database giữ.
- **`StateEditable` và `StateEdit` trong Swing** (`javax.swing.undo`): object tự ghi và tự khôi phục trạng thái của mình để phục vụ undo.

### Bài tập

1. Giới hạn `History` còn tối đa 10 bản chụp, bỏ bản cũ nhất khi đầy.
2. Thêm Redo bằng một stack thứ hai.
   - Trước khi undo, hãy `save()` trạng thái hiện tại vào stack redo. Nếu không, bạn không còn gì để quay lại.
   - Khi redo thì làm ngược lại: lưu trạng thái hiện tại vào stack undo.
   - Khi người dùng gõ nội dung mới sau khi undo, stack redo phải bị xóa.

## 20. Prototype

**Tạo object mới bằng cách sao chép một object có sẵn, thay vì dựng lại từ đầu.**

### Vấn đề

Bạn có một báo cáo đã cấu hình xong với nhiều mục, và muốn tạo bản mới chỉ khác tiêu đề. Dựng lại từ đầu thì dài và dễ sót.

Tự chép từng trường ở bên ngoài cũng không ổn: có trường `private`, và nếu bạn chỉ có biến kiểu interface thì không biết class thật để `new`.

### Ý tưởng

Để object tự biết cách sao chép chính nó. Bên ngoài chỉ gọi `copy()`.

Điều quan trọng nhất là phân biệt hai kiểu sao chép:

- **Shallow copy (nông):** chép giá trị các trường. Trường là tham chiếu thì hai bản *dùng chung* object bên trong.
- **Deep copy (sâu):** chép cả các object bên trong. Hai bản độc lập hoàn toàn.

Trường bất biến như `String` thì dùng chung vẫn an toàn, không cần chép sâu.

### Các vai

- **Prototype:** `Copyable`, khai báo `copy()`.
- **Concrete Prototype:** `Report`, tự sao chép qua copy constructor.
- **Client:** `PrototypeDemo`, tạo bản mới từ bản mẫu.

### Ví dụ

```java
// PrototypeDemo.java
import java.util.ArrayList;
import java.util.List;

class PrototypeDemo {
    public static void main(String[] args) {
        Report template = new Report("Mẫu", new ArrayList<>(List.of("Doanh thu", "Chi phí")));

        Report shallow = template.shallowCopy();
        shallow.sections.add("Lỗi: lan sang bản mẫu");
        System.out.println("Mẫu sau khi sửa bản nông: " + template.sections);

        template.sections.remove(2);

        Report deep = template.copy();
        deep.title = "Tháng 1";
        deep.sections.add("Dự báo");
        System.out.println("Mẫu sau khi sửa bản sâu: " + template.sections);
        System.out.println(deep.title + ": " + deep.sections);
    }
}

interface Copyable<T> {
    T copy();
}

class Report implements Copyable<Report> {
    String title;
    final List<String> sections;

    Report(String title, List<String> sections) {
        this.title = title;
        this.sections = sections;
    }

    // Copy constructor: sao chép sâu danh sách
    Report(Report other) {
        this(other.title, new ArrayList<>(other.sections));
    }

    public Report copy() { return new Report(this); }

    // Chỉ để minh họa lỗi: hai báo cáo dùng chung một danh sách
    Report shallowCopy() { return new Report(title, sections); }
}
```

```text
Mẫu sau khi sửa bản nông: [Doanh thu, Chi phí, Lỗi: lan sang bản mẫu]
Mẫu sau khi sửa bản sâu: [Doanh thu, Chi phí]
Tháng 1: [Doanh thu, Chi phí, Dự báo]
```

### Vì sao nên tránh `clone()`

Java có sẵn `Object.clone()`, nhưng *Effective Java* khuyên nên hạn chế:

- `Cloneable` không khai báo method nào. Quên implement nó thì `super.clone()` ném `CloneNotSupportedException` lúc chạy.
- Mặc định chỉ sao chép nông.
- Tạo object mà không gọi constructor, nên bỏ qua bước kiểm tra trong đó.
- Khó dùng với trường `final` cần chép sâu.

Copy constructor hoặc method `copy()` rõ ràng hơn. Ngoại lệ hợp lý là mảng: `array.clone()` dùng tốt, nhưng cũng chỉ sao chép nông.

### Khi nào dùng

- Khởi tạo tốn kém, ví dụ phải đọc file hay tính toán lâu, còn sao chép thì rẻ.
- Có nhiều cấu hình mẫu và cần các biến thể khác nhau chút ít.
- Cần sao chép mà chỉ biết interface, không biết class cụ thể.

### Khi nào không nên dùng

- Object bất biến. Dùng chung luôn, không cần chép.
- Object đơn giản, `new` là đủ.
- Object có tham chiếu vòng hoặc giữ tài nguyên như file, kết nối. Sao chép đúng rất khó.

### Trong thực tế

- **Copy constructor của collection:** `new ArrayList<>(other)` chép danh sách, nhưng các phần tử vẫn dùng chung.
- **`Object.clone()`:** cách hỗ trợ Prototype có sẵn của Java, với các hạn chế ở trên.
- **Đừng nhầm với scope `prototype` của Spring.** Scope này nghĩa là mỗi lần xin bean, container *tạo mới* một instance. Nó không sao chép từ object mẫu nào.

### Bài tập

1. Đổi `sections` từ `List<String>` sang `List<Section>`, với `Section` có trường sửa được. Kiểm tra `copy()` còn sao chép sâu không, rồi sửa lại.
2. Viết `ReportRegistry` lưu các bản mẫu theo tên, và `create(name)` trả về một bản sao.

## 21. Flyweight

**Dùng chung phần dữ liệu giống nhau giữa rất nhiều object để tiết kiệm bộ nhớ.**

### Vấn đề

Bản đồ game có một triệu cây. Mỗi cây có tọa độ riêng, nhưng tên loài, màu và ảnh texture chỉ có vài kiểu. Nếu mỗi object `Tree` giữ riêng một texture vài trăm KB thì không máy nào chứa nổi.

### Ý tưởng

Tách trạng thái thành hai phần:

- **Intrinsic (nội tại):** giống nhau giữa nhiều object và không đổi, như loài, màu, texture. Phần này được dùng chung.
- **Extrinsic (ngoại tại):** riêng của từng object, như tọa độ. Phần này để ở ngoài và truyền vào khi cần.

Một factory giữ bộ nhớ đệm, đảm bảo mỗi bộ dữ liệu nội tại chỉ được tạo một lần. Vì được dùng chung, flyweight **phải bất biến**.

### Các vai

- **Flyweight:** `TreeType`, chứa trạng thái nội tại.
- **Flyweight Factory:** `TreeTypeFactory`, tạo và dùng lại flyweight.
- **Context:** `Tree`, giữ trạng thái ngoại tại và tham chiếu tới flyweight.

### Ví dụ

```java
// FlyweightDemo.java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class FlyweightDemo {
    public static void main(String[] args) {
        TreeTypeFactory factory = new TreeTypeFactory();
        List<Tree> forest = new ArrayList<>();

        for (int i = 0; i < 1000; i++) {
            TreeType type = i % 2 == 0 ? factory.get("Thông", "xanh đậm") : factory.get("Phong", "đỏ");
            forest.add(new Tree(i, i * 2, type));
        }

        forest.get(0).draw();
        forest.get(1).draw();
        System.out.println("Số cây: " + forest.size());
        System.out.println("Số TreeType: " + factory.size());
    }
}

// Flyweight: bất biến, dùng chung. Thực tế sẽ chứa cả texture nặng
record TreeType(String species, String color) {
    void draw(int x, int y) { // tọa độ được truyền vào từ ngoài
        System.out.println("Vẽ " + species + " màu " + color + " tại (" + x + ", " + y + ")");
    }
}

class TreeTypeFactory {
    private final Map<String, TreeType> cache = new HashMap<>();

    TreeType get(String species, String color) {
        return cache.computeIfAbsent(species + "|" + color, key -> new TreeType(species, color));
    }

    int size() { return cache.size(); }
}

record Tree(int x, int y, TreeType type) {
    void draw() { type.draw(x, y); }
}
```

```text
Vẽ Thông màu xanh đậm tại (0, 0)
Vẽ Phong màu đỏ tại (1, 2)
Số cây: 1000
Số TreeType: 2
```

### Khi nào dùng

Khi có đủ cả ba điều kiện:

- Số lượng object rất lớn.
- Đã đo và thấy bộ nhớ là vấn đề thật.
- Phần lớn dữ liệu trong mỗi object giống nhau và có thể bất biến.

### Khi nào không nên dùng

- Số object ít. Bạn chỉ làm code phức tạp thêm.
- Dữ liệu chung cần sửa theo từng object.
- Số tổ hợp dữ liệu nội tại không có giới hạn. Bộ đệm sẽ phình mãi và gây rò rỉ bộ nhớ.

### Trong thực tế

- **String pool:** các chuỗi literal giống nhau dùng chung một object.
- **`Integer.valueOf()`:** luôn dùng lại object cho giá trị từ -128 đến 127.

Bộ đệm của `Integer` gây ra một cái bẫy nổi tiếng:

```java
// IntegerCacheDemo.java
class IntegerCacheDemo {
    public static void main(String[] args) {
        Integer a = 127, b = 127;
        Integer c = 1000, d = 1000;
        System.out.println(a == b);      // cùng object trong bộ đệm
        System.out.println(c == d);      // hai object khác nhau
        System.out.println(c.equals(d)); // cách so sánh đúng
    }
}
```

```text
true
false
true
```

`==` trên object so sánh *tham chiếu*. Hãy luôn dùng `equals()` cho kiểu bao như `Integer`, `Long`. Kết quả của `c == d` là `false` với thiết lập mặc định của JVM.

### Bài tập

1. Viết trình soạn thảo lưu từng ký tự. Font, cỡ chữ, màu là nội tại, còn vị trí là ngoại tại. In số object `CharStyle` được tạo cho một văn bản dài.
2. Vì sao `TreeType` phải bất biến? Để thấy rõ, đổi `TreeType` từ `record` thành class có method `setColor()`. Sau đó đổi màu loại cây của `forest.get(0)` rồi vẽ `forest.get(2)`, một cây bạn không hề đụng tới.

## 22. Visitor

**Thêm thao tác mới cho một họ class mà không phải sửa các class đó.**

### Vấn đề

Tài liệu gồm nhiều loại node: đoạn văn, hình ảnh. Bạn cần xuất HTML, đếm từ, rồi sau này xuất Markdown, kiểm tra chính tả...

Nếu mỗi thao tác là một method trong từng node, mọi node sẽ phình ra với những việc không liên quan nhau. Mỗi thao tác mới lại buộc bạn sửa tất cả các node.

### Ý tưởng

Đưa mỗi thao tác ra một class riêng gọi là visitor, có một method cho từng loại node. Node chỉ cần một method `accept(visitor)`, gọi ngược lại đúng method dành cho mình.

Kỹ thuật này gọi là **double dispatch**. Method được chạy phụ thuộc vào *hai* kiểu thật lúc chạy:

1. `node.accept(visitor)`: Java chọn theo kiểu thật của `node`.
2. `visitor.visitParagraph(this)`: Java chọn theo kiểu thật của `visitor`.

Cần làm vậy vì Java chỉ chọn method theo kiểu thật của object được gọi. Với tham số, method nạp chồng được chọn theo kiểu khai báo, ngay lúc biên dịch.

### Các vai

- **Visitor:** `NodeVisitor`, có một method cho mỗi loại node.
- **Concrete Visitor:** `HtmlExporter`, `WordCounter`, mỗi class là một thao tác.
- **Element:** `Node`, khai báo `accept`.
- **Concrete Element:** `Paragraph`, `Image`.

### Ví dụ

```java
// VisitorDemo.java
import java.util.List;

class VisitorDemo {
    public static void main(String[] args) {
        List<Node> document = List.of(
                new Paragraph("Học pattern rất vui"),
                new Image("uml.png", "Sơ đồ lớp"));

        HtmlExporter exporter = new HtmlExporter();
        WordCounter counter = new WordCounter();

        int words = 0;
        for (Node node : document) {
            System.out.println(node.accept(exporter));
            words += node.accept(counter);
        }
        System.out.println("Số từ: " + words);
    }
}

interface NodeVisitor<R> {
    R visitParagraph(Paragraph paragraph);

    R visitImage(Image image);
}

interface Node {
    <R> R accept(NodeVisitor<R> visitor);
}

record Paragraph(String text) implements Node {
    public <R> R accept(NodeVisitor<R> visitor) { return visitor.visitParagraph(this); }
}

record Image(String url, String caption) implements Node {
    public <R> R accept(NodeVisitor<R> visitor) { return visitor.visitImage(this); }
}

class HtmlExporter implements NodeVisitor<String> {
    public String visitParagraph(Paragraph paragraph) { return "<p>" + paragraph.text() + "</p>"; }

    public String visitImage(Image image) {
        return "<img src=\"" + image.url() + "\" alt=\"" + image.caption() + "\">";
    }
}

class WordCounter implements NodeVisitor<Integer> {
    public Integer visitParagraph(Paragraph paragraph) { return count(paragraph.text()); }

    public Integer visitImage(Image image) { return count(image.caption()); }

    private int count(String text) { return text.split("\\s+").length; }
}
```

```text
<p>Học pattern rất vui</p>
<img src="uml.png" alt="Sơ đồ lớp">
Số từ: 7
```

### Khi nào dùng

- Các loại node **ổn định**, còn thao tác thì **hay thêm mới**. Cây cú pháp của trình biên dịch là ví dụ điển hình.
- Muốn gom code của một thao tác về một chỗ, thay vì rải khắp các node.

### Khi nào không nên dùng

- Loại node hay thay đổi. Thêm một loại node là phải sửa *mọi* visitor.
- Chỉ có một hai thao tác. Method đa hình thông thường đơn giản hơn.

Đây là sự đánh đổi cốt lõi:

| | Thêm loại node | Thêm thao tác |
|---|---|---|
| Method đa hình | Dễ: thêm một class | Khó: sửa mọi node |
| Visitor | Khó: sửa mọi visitor | Dễ: thêm một class |

**Cách hiện đại:** từ Java 21, pattern matching cho `switch` là tính năng chính thức. Bạn khai báo `Node` là `sealed interface`, rồi viết mỗi thao tác là một method chứa `switch` theo kiểu của node. Trình biên dịch sẽ báo lỗi nếu bạn quên một loại, nên không cần `accept` nữa. Java 17 đã có `sealed`, nhưng `switch` theo kiểu mới chỉ ở dạng thử nghiệm (preview).

### Trong thực tế

- **`FileVisitor` với `Files.walkFileTree()`:** bạn viết việc cần làm với mỗi file và thư mục, JDK lo phần duyệt cây. Nó không dùng double dispatch đầy đủ như bản GoF.
- **`ElementVisitor` trong `javax.lang.model.element`:** dùng khi viết annotation processor, có đúng cặp `accept` và `visit`.

### Bài tập

1. Thêm visitor `MarkdownExporter`. Xác nhận bạn không phải sửa `Paragraph` hay `Image`.
2. Thêm loại node `Heading`. Đếm số class phải sửa, rồi đối chiếu với bảng đánh đổi ở trên.

## 23. Interpreter

**Biểu diễn mỗi quy tắc của một ngôn ngữ nhỏ bằng một class, rồi ghép chúng thành cây để diễn giải biểu thức.**

### Vấn đề

Bộ phận marketing muốn tự đặt điều kiện khuyến mãi: "tuổi từ 18 trở lên **và** (là VIP **hoặc** đơn từ 500)". Điều kiện đổi hằng tuần. Viết cứng bằng `if` thì mỗi lần đổi đều phải sửa code và triển khai lại.

### Ý tưởng

Xem điều kiện như một ngôn ngữ nhỏ. Mỗi loại biểu thức là một class có method `interpret(context)`. Biểu thức đơn giản là lá, còn `And`, `Or` là nút chứa biểu thức con:

```text
And
├── AtLeast(age, 18)
└── Or
    ├── IsTrue(vip)
    └── AtLeast(total, 500)
```

Cấu trúc cây này chính là Composite. Interpreter thêm vào đó ý nghĩa "tính giá trị biểu thức". Lưu ý: pattern chỉ nói về *cây và cách tính*, không nói về việc phân tích chuỗi văn bản thành cây (parsing).

### Các vai

- **Abstract Expression:** `Expression`.
- **Terminal Expression:** `AtLeast`, `IsTrue`, là các lá.
- **Nonterminal Expression:** `And`, `Or`, chứa biểu thức con.
- **Context:** `Map<String, Integer>`, dữ liệu dùng khi tính.

### Ví dụ

```java
// InterpreterDemo.java
import java.util.Map;

class InterpreterDemo {
    public static void main(String[] args) {
        Expression rule = new And(
                new AtLeast("age", 18),
                new Or(new IsTrue("vip"), new AtLeast("total", 500)));

        System.out.println("Quy tắc: " + rule);
        System.out.println("An: " + rule.interpret(Map.of("age", 20, "vip", 1, "total", 100)));
        System.out.println("Bình: " + rule.interpret(Map.of("age", 25, "vip", 0, "total", 300)));
        System.out.println("Chi: " + rule.interpret(Map.of("age", 16, "vip", 1, "total", 900)));
    }
}

interface Expression {
    boolean interpret(Map<String, Integer> context);
}

record AtLeast(String field, int min) implements Expression {
    public boolean interpret(Map<String, Integer> context) { return context.get(field) >= min; }

    public String toString() { return field + " >= " + min; }
}

record IsTrue(String field) implements Expression {
    public boolean interpret(Map<String, Integer> context) { return context.get(field) == 1; }

    public String toString() { return field; }
}

record And(Expression left, Expression right) implements Expression {
    public boolean interpret(Map<String, Integer> context) {
        return left.interpret(context) && right.interpret(context);
    }

    public String toString() { return "(" + left + " AND " + right + ")"; }
}

record Or(Expression left, Expression right) implements Expression {
    public boolean interpret(Map<String, Integer> context) {
        return left.interpret(context) || right.interpret(context);
    }

    public String toString() { return "(" + left + " OR " + right + ")"; }
}
```

```text
Quy tắc: (age >= 18 AND (vip OR total >= 500))
An: true
Bình: false
Chi: false
```

### Khi nào dùng

- Ngôn ngữ nhỏ, ít quy tắc: điều kiện lọc, công thức, quy tắc khuyến mãi.
- Quy tắc cần ghép lại lúc chạy, ví dụ đọc từ database.

### Khi nào không nên dùng

- Ngữ pháp phức tạp. Số class tăng nhanh và khó bảo trì. Hãy dùng công cụ sinh parser như ANTLR.
- Đã có sẵn công cụ phù hợp, chẳng hạn SpEL hoặc một rule engine.
- Quy tắc hiếm khi đổi. Một câu `if` là đủ.

### Trong thực tế

- **`java.util.regex.Pattern`:** biên dịch chuỗi regex thành cấu trúc bên trong rồi dùng nó để so khớp.
- **Spring Expression Language (SpEL):** biểu thức trong `@PreAuthorize("hasRole('ADMIN')")` được phân tích thành cây rồi tính giá trị.

Trong Java hiện đại, với điều kiện đơn giản, bạn có thể ghép `Predicate` bằng `and()`, `or()`, `negate()` thay cho việc tự viết class. Tự viết class có lợi khi cần in ra, lưu lại hoặc phân tích biểu thức.

### Bài tập

1. Thêm `Not`, rồi viết quy tắc "không phải VIP và tổng từ 1000".
2. Viết Interpreter cho biểu thức số học với `Num`, `Add`, `Multiply`, rồi tính `2 + 3 * 4`.

## Tự kiểm tra

1. Bridge và Strategy có cấu trúc gần giống nhau. Mục đích khác nhau ở đâu?
2. Khi nào Mediator trở thành god object, và bạn xử lý thế nào?
3. Undo bằng Memento và undo bằng Command: mỗi cách tốn gì và được gì?
4. `new ArrayList<>(other)` là sao chép nông hay sâu? Khi nào điều đó gây lỗi?
5. Vì sao flyweight phải bất biến? Vì sao so sánh hai `Integer` bằng `==` có lúc đúng, có lúc sai?
6. Bạn có 3 loại node ổn định và mỗi tháng thêm một thao tác mới. Nên dùng method đa hình hay Visitor? Nếu ngược lại thì sao?
