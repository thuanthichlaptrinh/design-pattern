# 3. Factory Method

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/03-factory-method.md) · Bài trước: [Observer](../p02_observer/README.md) · Bài tiếp theo: [Builder](../p04_builder/README.md)

> Class cha giữ quy trình chung, class con quyết định tạo object nào.

Giống công thức làm bánh có dòng "cho nhân vào": các bước luôn như nhau, còn nhân gì thì mỗi tiệm tự chọn.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p03_factory_method/before/Main.java
```

Bây giờ cần xuất thêm **HTML**, kết quả là `[HTML] Doanh thu`. Hãy tự thêm vào, rồi trả lời:

1. Ngoài viết class `HtmlDocument`, bạn phải sửa thêm chỗ nào?
2. Trong `export()`, phần nào luôn giống nhau, phần nào thay đổi theo loại file?
3. Nếu `ReportExporter` nằm trong thư viện mà bạn không sửa được thì có thêm HTML được không?

<details>
<summary>Xem câu trả lời</summary>

1. Phải sửa `ReportExporter.export()`, thêm một nhánh `else if`.
2. In "Bắt đầu xuất" và "Đã xuất" luôn giống nhau. Chỉ lệnh `new` là thay đổi.
3. Không, vì các loại file bị viết cứng bên trong nó.
</details>

## Bước 2. Hiểu ý tưởng

Thay lệnh `new` nằm giữa quy trình bằng lời gọi `createDocument()`. Class cha không biết sẽ nhận được gì, class con ghi đè method đó để trả lời:

```mermaid
classDiagram
    class ReportExporter {
        <<abstract>>
        +export(content)
        #createDocument() Document
    }
    class Document {
        <<interface>>
        +render(content) String
    }
    ReportExporter <|-- PdfExporter
    ReportExporter <|-- CsvExporter
    ReportExporter --> Document : dùng
    Document <|.. PdfDocument
    Document <|.. CsvDocument
    PdfExporter ..> PdfDocument : tạo
    CsvExporter ..> CsvDocument : tạo
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Creator | `ReportExporter` | Giữ quy trình, khai báo factory method |
| Concrete Creator | `PdfExporter`, `CsvExporter` | Quyết định tạo object nào |
| Product | `Document` | Khai báo điểm chung của thứ được tạo ra |
| Concrete Product | `PdfDocument`, `CsvDocument` | Object thật |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p03_factory_method/after/Main.java
```

Giờ thêm HTML vào [after/Main.java](after/Main.java). Bạn viết `HtmlDocument` và `HtmlExporter`, còn `ReportExporter` không đổi dòng nào.

**Cái giá phải trả:** mỗi loại file cần tới hai class. Nếu bạn chỉ muốn gom lệnh `new` về một chỗ mà không có quy trình chung, một method chứa `switch` (gọi là *Simple Factory*) gọn hơn. [Bản lý thuyết](../docs/03-factory-method.md#ba-thứ-cùng-có-chữ-factory) so sánh kỹ hơn.

## Bước 4. Tự làm

Một công ty giao hàng dùng xe máy trong thành phố và xe tải đi liên tỉnh. Hoàn thành các chỗ `TODO` trong [exercise/Delivery.java](exercise/Delivery.java):

- **Mức 1 (TODO 1 đến 5):** hai loại xe, quy trình `ship()`, và hai dịch vụ giao hàng. Số chuyến được làm tròn lên: 70 kg bằng xe máy 30 kg là 3 chuyến.
- **Mức 2:** không có TODO mới. Mức này kiểm tra `ship()` có chạy được với phương tiện nó chưa từng biết hay không.
- **Mức 3 (TODO 6):** viết `using(...)` nhận một `Supplier<Vehicle>`, để tạo dịch vụ mới mà không cần đặt tên cho class con.

Nên làm lần lượt từ TODO 1 đến TODO 4, rồi mới chạy kiểm tra, vì `ship()` cần cả bốn phần này.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p03_factory_method/exercise/*.java && java -cp out p03_factory_method.exercise.Check
```

<details>
<summary>Gợi ý mức 1 và 2</summary>

- Trong `ship()`, gọi `createVehicle()` một lần rồi giữ kết quả trong biến.
- Chia làm tròn lên với số nguyên dương: `(a + b - 1) / b`.
- Nếu `ship()` có `new Motorbike()` hoặc `if` theo loại xe thì bạn đang quay lại bản `before`.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- `using` có thể trả về một class ẩn danh: `return new DeliveryService() { ... };`
- Bên trong, `createVehicle()` lấy xe từ `vehicles.get()`.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p03_factory_method.exercise;

import java.util.function.Supplier;

interface Vehicle {
    String name();

    int capacityKg();
}

class Motorbike implements Vehicle {
    public String name() {
        return "Xe máy";
    }

    public int capacityKg() {
        return 30;
    }
}

class Truck implements Vehicle {
    public String name() {
        return "Xe tải";
    }

    public int capacityKg() {
        return 1000;
    }
}

abstract class DeliveryService {
    final String ship(String goods, int weightKg) {
        if (weightKg <= 0) {
            throw new IllegalArgumentException("Khối lượng phải lớn hơn 0");
        }
        Vehicle vehicle = createVehicle();
        int capacity = vehicle.capacityKg();
        int trips = (weightKg + capacity - 1) / capacity;
        return vehicle.name() + " chở " + goods + ", " + trips + " chuyến";
    }

    protected abstract Vehicle createVehicle();

    static DeliveryService using(Supplier<Vehicle> vehicles) {
        return new DeliveryService() {
            protected Vehicle createVehicle() {
                return vehicles.get();
            }
        };
    }
}

class CityDelivery extends DeliveryService {
    protected Vehicle createVehicle() {
        return new Motorbike();
    }
}

class ProvinceDelivery extends DeliveryService {
    protected Vehicle createVehicle() {
        return new Truck();
    }
}
```

`ship()` là `final` để class con chỉ chọn được phương tiện, không sửa được quy trình. Bạn sẽ gặp lại ý này ở bài Template Method.

Mức 3 cho thấy khi class con chỉ khác nhau đúng một lệnh `new`, truyền `Supplier` thường gọn hơn là viết thêm class.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Factory Method tách phần nào ra khỏi phần nào?</summary>

Tách việc chọn object để tạo khỏi quy trình sử dụng object đó.
</details>

<details>
<summary>2. <code>List.of(...)</code> có phải Factory Method của GoF không?</summary>

Không. Đó là static factory method: một method tĩnh trả về object, không có class con nào ghi đè.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi không có quy trình chung, chỉ cần gom lệnh <code>new</code> về một chỗ, hoặc khi phải tạo cả một nhánh class con chỉ để đổi một object. Simple Factory hoặc <code>Supplier</code> gọn hơn.
</details>

<details>
<summary>4. Khác Strategy ở đâu?</summary>

Strategy thay <em>cách làm</em>, bằng cách truyền object từ ngoài vào. Factory Method thay <em>object được tạo</em>, bằng cách cho class con ghi đè một method.
</details>
