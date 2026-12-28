# 12. Proxy

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/12-proxy.md) · Bài trước: [Facade](../p11_facade/README.md) · Bài tiếp theo: [Composite](../p13_composite/README.md)

> Đặt một object đứng thay object thật, cùng interface, để kiểm soát việc truy cập.

Giống thẻ ngân hàng thay cho tiền mặt: vẫn dùng để trả tiền, nhưng có thêm một lớp kiểm tra trước khi chạm tới tiền thật.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p12_proxy/before/Main.java
```

Bây giờ có một màn hình quản trị **luôn cần dữ liệu mới nhất**, không được lấy từ cache. Hãy thử thêm vào, rồi trả lời:

1. Bạn làm cách nào để có lúc dùng cache, có lúc không?
2. Trong `findName()`, dòng nào là việc truy vấn, dòng nào là việc cache?
3. Nếu `ProductService` là class của thư viện mà bạn không sửa được thì thêm cache ở đâu?

<details>
<summary>Xem câu trả lời</summary>

1. Phải thêm tham số hoặc method khác, như `findNameNoCache()`, và mọi nơi gọi phải biết để chọn.
2. Chỉ dòng in "Truy vấn database" và dòng tạo tên là truy vấn. Bốn dòng còn lại là cache.
3. Phải đặt nó ở một class khác, đứng trước class thật.
</details>

## Bước 2. Hiểu ý tưởng

Proxy cùng interface với object thật và giữ object thật bên trong. Mỗi lời gọi đi qua proxy trước, và nó quyết định có chuyển tiếp hay không:

```mermaid
classDiagram
    class ProductService {
        <<interface>>
        +findName(id) String
    }
    ProductService <|.. DatabaseProductService
    ProductService <|.. CachingProxy
    CachingProxy o--> ProductService : giữ object thật
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Subject | `ProductService` | Interface chung |
| Real Subject | `DatabaseProductService` | Làm việc thật |
| Proxy | `CachingProxy` | Quyết định có và khi nào gọi object thật |

Ngoài cache, proxy còn hay dùng để kiểm tra quyền (*protection proxy*) và trì hoãn việc tạo object nặng (*virtual proxy*). Bạn sẽ viết cả hai ở bước 4.

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p12_proxy/after/Main.java
```

Giờ thêm màn hình quản trị vào [after/Main.java](after/Main.java). Nó dùng thẳng `new DatabaseProductService()`, các nơi khác dùng bản có proxy. Không class nào phải sửa.

**Cái giá phải trả:** hành vi bị giấu đi. Người đọc thấy `service.findName(1)` mà không biết nó lấy từ cache hay database, và dữ liệu trong cache có thể đã cũ.

## Bước 4. Tự làm

Một kho tài liệu cần kiểm soát việc truy cập. Hoàn thành các chỗ `TODO` trong [exercise/Documents.java](exercise/Documents.java):

- **Mức 1 (TODO 1 và 2):** proxy kiểm tra quyền, chỉ `ADMIN` được xóa.
- **Mức 2 (TODO 3):** proxy chỉ tạo object thật khi có người dùng tới.
- **Mức 3 (TODO 4):** *dynamic proxy* ghi lại tên method, dùng được cho mọi interface. Đây là cách Spring AOP làm với các interface.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p12_proxy/exercise/*.java && java -cp out p12_proxy.exercise.Check
```

<details>
<summary>Gợi ý mức 1</summary>

- Kiểm tra quyền trước, gọi `target` sau. Làm ngược lại thì tài liệu đã mất rồi mới báo lỗi.
</details>

<details>
<summary>Gợi ý mức 2</summary>

- Trường `target` ban đầu là `null`. Lần đầu cần tới thì gọi `factory.get()` rồi cất lại.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- `method.getName()` cho tên method, `method.invoke(target, args)` gọi object thật.
- Khi object thật ném lỗi, `invoke` gói lỗi đó trong `InvocationTargetException`. Hãy bắt nó và ném lại `e.getCause()`.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p12_proxy.exercise;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.function.Supplier;

interface DocumentService {
    String read(String name);

    void delete(String name);
}

enum Role {
    USER, ADMIN
}

class ProtectedDocuments implements DocumentService {
    private final DocumentService target;
    private final Role role;

    ProtectedDocuments(DocumentService target, Role role) {
        this.target = target;
        this.role = role;
    }

    public String read(String name) {
        return target.read(name);
    }

    public void delete(String name) {
        if (role != Role.ADMIN) {
            throw new SecurityException("Chỉ ADMIN được xóa");
        }
        target.delete(name);
    }
}

class LazyDocuments implements DocumentService {
    private final Supplier<DocumentService> factory;
    private DocumentService target;

    LazyDocuments(Supplier<DocumentService> factory) {
        this.factory = factory;
    }

    public String read(String name) {
        return target().read(name);
    }

    public void delete(String name) {
        target().delete(name);
    }

    private DocumentService target() {
        if (target == null) {
            target = factory.get();
        }
        return target;
    }
}

class CallLogger {
    static <T> T wrap(Class<T> type, T target, List<String> calls) {
        InvocationHandler handler = (proxy, method, args) -> {
            calls.add(method.getName());
            try {
                return method.invoke(target, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        };
        return type.cast(Proxy.newProxyInstance(
                type.getClassLoader(), new Class<?>[] {type}, handler));
    }
}
```

`LazyDocuments` ở đây chưa an toàn khi nhiều luồng cùng gọi lần đầu. Nếu cần, thêm `synchronized` cho method `target()`.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Proxy tách phần nào ra khỏi phần nào?</summary>

Tách việc kiểm soát truy cập (cache, quyền, trì hoãn) khỏi việc chính của object thật.
</details>

<details>
<summary>2. Kể ba loại proxy hay gặp.</summary>

Caching proxy, protection proxy, virtual proxy. Ngoài ra còn remote proxy, đại diện cho object ở máy khác.
</details>

<details>
<summary>3. Trong Spring, vì sao gọi <code>this.save()</code> thì <code>@Transactional</code> không có tác dụng?</summary>

Vì ở chế độ mặc định, giao dịch do proxy mở. Gọi qua `this` là gọi thẳng object thật, không đi qua proxy.
</details>

<details>
<summary>4. Khác Decorator ở đâu?</summary>

Code có thể giống hệt nhau, khác ở mục đích. Decorator *thêm tính năng* và hay xếp chồng. Proxy *kiểm soát* việc chạm tới object thật.
</details>
