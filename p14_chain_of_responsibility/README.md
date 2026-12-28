# 14. Chain of Responsibility

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/14-chain-of-responsibility.md) · Bài trước: [Composite](../p13_composite/README.md) · Bài tiếp theo: [Iterator](../p15_iterator/README.md)

> Cho yêu cầu đi qua một chuỗi bộ xử lý, mỗi bộ tự quyết định xử lý hay chuyển tiếp.

Giống gọi tổng đài hỗ trợ: nhân viên không giải quyết được thì chuyển lên cấp trên. Bạn không cần biết cuối cùng ai sẽ trả lời.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p14_chain_of_responsibility/before/Main.java
```

Bây giờ cần chặn thêm các địa chỉ bắt đầu bằng `/admin`, trừ khi người gọi là `sep`. Hãy tự thêm vào, rồi trả lời:

1. Bạn phải sửa class nào?
2. Nếu có một server khác chỉ cần kiểm tra đăng nhập, không giới hạn số lần, bạn dùng lại được phần nào?
3. Đảo thứ tự kiểm tra đăng nhập và đếm số lần gọi thì chuyện gì xảy ra với người chưa đăng nhập?

<details>
<summary>Xem câu trả lời</summary>

1. `Server.handle()`, method này cứ dài thêm theo từng quy định.
2. Không phần nào, vì mọi bước dính trong một method.
3. Họ bị đếm chung dưới một tên rỗng, nên người này có thể làm người kia bị chặn.
</details>

## Bước 2. Hiểu ý tưởng

Mỗi bước thành một class, giữ tham chiếu tới bước kế tiếp:

```mermaid
flowchart LR
    R([Request]) --> A[AuthHandler]
    A -->|đã đăng nhập| L[RateLimitHandler]
    A -->|chưa| E1([401])
    L -->|còn lượt| P[PageHandler]
    L -->|hết lượt| E2([429])
    P --> OK([200])
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Handler | `Handler` | Giữ bộ kế tiếp, có sẵn `passOn()` |
| Concrete Handler | `AuthHandler`, `RateLimitHandler`, `PageHandler` | Xử lý, chặn hoặc chuyển tiếp |
| Client | `main` | Ghép chuỗi và gửi yêu cầu |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p14_chain_of_responsibility/after/Main.java
```

Giờ thêm `AdminHandler` vào [after/Main.java](after/Main.java). Bạn viết một class và sửa một dòng ghép chuỗi trong `main`.

**Cái giá phải trả:** khó thấy ngay yêu cầu dừng ở đâu, và một yêu cầu có thể đi hết chuỗi mà không ai xử lý. Nếu các bước ít và cố định, gọi lần lượt vài method dễ đọc hơn.

## Bước 4. Tự làm

Công ty duyệt chi phí theo cấp. Hoàn thành các chỗ `TODO` trong [exercise/Approval.java](exercise/Approval.java):

- **Mức 1 (TODO 1 đến 3):** chuyển tiếp, duyệt theo hạn mức, và ghép chuỗi theo quy định của công ty.
- **Mức 2:** không có TODO mới. Mức này ghép các mắt xích thành những chuỗi khác.
- **Mức 3 (TODO 4):** một mắt xích chỉ ghi nhật ký. Hãy nghĩ xem nên đặt nó ở đâu trong chuỗi.

Nên làm cả ba TODO của mức 1 rồi mới chạy kiểm tra.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p14_chain_of_responsibility/exercise/*.java && java -cp out p14_chain_of_responsibility.exercise.Check
```

<details>
<summary>Gợi ý mức 1 và 2</summary>

- Ghép chuỗi từ cuối lên đầu: tạo giám đốc trước, rồi trưởng phòng, rồi trưởng nhóm.
- `LimitApprover` không cần biết ai đứng sau mình, chỉ gọi `passOn(amount)`.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Gọi `passOn(amount)` *trước* để có kết quả, rồi mới ghi nhật ký, rồi trả kết quả đó về.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p14_chain_of_responsibility.exercise;

import java.util.List;

abstract class Approver {
    private final Approver next;

    Approver(Approver next) {
        this.next = next;
    }

    abstract String approve(long amount);

    protected String passOn(long amount) {
        if (next == null) {
            return "Không ai duyệt";
        }
        return next.approve(amount);
    }
}

class LimitApprover extends Approver {
    private final String title;
    private final long limit;

    LimitApprover(String title, long limit, Approver next) {
        super(next);
        this.title = title;
        this.limit = limit;
    }

    String approve(long amount) {
        if (amount <= limit) {
            return title + " duyệt";
        }
        return passOn(amount);
    }
}

class Approvals {
    static Approver standard() {
        Approver director = new LimitApprover("Giám đốc", 500_000_000, null);
        Approver manager = new LimitApprover("Trưởng phòng", 50_000_000, director);
        return new LimitApprover("Trưởng nhóm", 5_000_000, manager);
    }
}

class LoggingApprover extends Approver {
    private final List<String> log;

    LoggingApprover(List<String> log, Approver next) {
        super(next);
        this.log = log;
    }

    String approve(long amount) {
        String result = passOn(amount);
        log.add(amount + ": " + result);
        return result;
    }
}
```

`LoggingApprover` làm việc *sau khi* phần còn lại của chuỗi đã xong. Filter của Servlet cũng làm được như vậy: code viết sau `chain.doFilter()` sẽ chạy lúc quay ra. Muốn ghi lại mọi yêu cầu, hãy đặt nó ở đầu chuỗi.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. Mỗi bộ xử lý có những lựa chọn nào?</summary>

Tự xử lý và dừng, hoặc chuyển cho bộ kế tiếp.
</details>

<details>
<summary>2. Điều gì có thể xảy ra ở cuối chuỗi?</summary>

Không ai xử lý yêu cầu. Cần có cách trả lời mặc định cho trường hợp đó.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi các bước ít và không đổi. Gọi lần lượt vài method là đủ.
</details>

<details>
<summary>4. Khác Decorator ở đâu?</summary>

Cấu trúc gần giống nhau. Decorator thường luôn gọi vào trong để *thêm tính năng*. Mắt xích của chuỗi được quyền *dừng lại*, không chuyển tiếp.
</details>
