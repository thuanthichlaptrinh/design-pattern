# 9. State

[Về lộ trình](../README.md) · [Bản lý thuyết đầy đủ](../docs/09-state.md) · Bài trước: [Template Method](../p08_template_method/README.md) · Bài tiếp theo: [Command](../p10_command/README.md)

> Mỗi trạng thái là một object, tự biết mình cho phép làm gì và sẽ chuyển sang trạng thái nào.

Giống đèn giao thông: cùng là hành động "đi qua ngã tư", nhưng được hay không là do đèn đang ở màu nào.

Chạy code bằng nút **Run** phía trên hàm `main` trong VS Code, hoặc dùng lệnh ghi ở từng bước. Các lệnh đều chạy từ thư mục gốc của repo.

## Bước 1. Thấy vấn đề

Mở [before/Main.java](before/Main.java) và chạy thử:

```bash
java p09_state/before/Main.java
```

Bây giờ cần thêm thao tác **hủy đơn** `cancel()`: hủy được khi đơn mới hoặc đã thanh toán, không hủy được khi đã giao. Hãy tự thêm vào, rồi trả lời:

1. Muốn biết một đơn "đã thanh toán" làm được những gì, bạn phải đọc bao nhiêu method?
2. Nếu thêm trạng thái "trả góp", vừa trả tiền tiếp được vừa giao được, bạn phải sửa những đâu?
3. Gõ nhầm `"ĐÃ THANH TOAN"` thì trình biên dịch có báo không?

<details>
<summary>Xem câu trả lời</summary>

1. Tất cả, vì quy tắc của một trạng thái nằm rải ở mọi method.
2. Mọi method có liên quan. Quên một chỗ thì nhánh `else` sẽ âm thầm từ chối một thao tác hợp lệ.
3. Không, lỗi chỉ lộ ra khi chạy.
</details>

## Bước 2. Hiểu ý tưởng

Mỗi trạng thái thành một class, gom mọi quy tắc của mình về một chỗ. `Order` chỉ chuyển lời gọi cho trạng thái hiện tại:

```mermaid
stateDiagram-v2
    [*] --> MOI
    MOI --> DA_THANH_TOAN : pay()
    DA_THANH_TOAN --> DA_GIAO : ship()
    DA_GIAO --> [*]
    MOI : MỚI
    DA_THANH_TOAN : ĐÃ THANH TOÁN
    DA_GIAO : ĐÃ GIAO
```

| Vai | Trong ví dụ | Việc của nó |
|---|---|---|
| Context | `Order` | Giữ trạng thái hiện tại |
| State | `OrderState` | Khai báo thao tác, mặc định từ chối |
| Concrete State | `NewState`, `PaidState`, `ShippedState` | Viết thao tác được phép, quyết định bước kế |

## Bước 3. So sánh

Mở hai bản cạnh nhau: bấm chuột phải vào `before/Main.java` chọn **Select for Compare**, rồi bấm chuột phải vào `after/Main.java` chọn **Compare with Selected**.

Chạy bản sau để thấy kết quả không đổi so với bản gốc:

```bash
java p09_state/after/Main.java
```

Giờ thêm `cancel()` vào [after/Main.java](after/Main.java). Bạn thêm method mặc định vào `OrderState`, thêm `CancelledState`, rồi ghi đè ở hai trạng thái cho phép hủy. `ShippedState` không cần sửa mà vẫn từ chối đúng.

**Cái giá phải trả:** nhiều class nhỏ, và muốn thấy toàn cảnh các bước chuyển thì phải mở từng class. Với ít trạng thái và logic đơn giản, một `enum` thường là đủ. Bạn sẽ thử cách đó ở mức 3.

## Bước 4. Tự làm

Một trang tin có quy trình viết bài: nháp, chờ duyệt, đã đăng. Bài đang chờ duyệt có thể bị trả về bản nháp. Hoàn thành các chỗ `TODO` trong [exercise/Article.java](exercise/Article.java):

- **Mức 1 (TODO 1 đến 4):** các thao tác được phép của `Draft` và `InReview`.
- **Mức 2:** không có TODO mới. Mức này kiểm tra các thao tác sai lúc đều bị từ chối.
- **Mức 3 (TODO 5):** viết lại các bước chuyển bằng `enum ArticleStatus`.

Tự chấm bằng cách chạy [exercise/Check.java](exercise/Check.java), hoặc:

```bash
javac -d out p09_state/exercise/*.java && java -cp out p09_state.exercise.Check
```

<details>
<summary>Gợi ý mức 1 và 2</summary>

- Mỗi TODO chỉ cần một dòng, gọi `article.setContent(...)` hoặc `article.changeState(...)`.
- Không cần `if` nào cả. Thao tác không được phép đã bị từ chối sẵn trong `ArticleState`.
</details>

<details>
<summary>Gợi ý mức 3</summary>

- Dùng `switch (this)`, mỗi trạng thái trả lời nó đi được tới đâu.
- Từ `IN_REVIEW` có hai đường đi.
</details>

<details>
<summary>Lời giải tham khảo (chỉ mở sau khi đã tự làm)</summary>

```java
package p09_state.exercise;

class Article {
    private ArticleState state = new Draft();
    private String content = "";

    String content() {
        return content;
    }

    String status() {
        return state.name();
    }

    void edit(String newContent) {
        state.edit(this, newContent);
    }

    void submit() {
        state.submit(this);
    }

    void approve() {
        state.approve(this);
    }

    void reject() {
        state.reject(this);
    }

    void setContent(String content) {
        this.content = content;
    }

    void changeState(ArticleState next) {
        this.state = next;
    }
}

interface ArticleState {
    String name();

    default void edit(Article article, String newContent) {
        throw new IllegalStateException("Không thể sửa khi " + name());
    }

    default void submit(Article article) {
        throw new IllegalStateException("Không thể gửi duyệt khi " + name());
    }

    default void approve(Article article) {
        throw new IllegalStateException("Không thể duyệt khi " + name());
    }

    default void reject(Article article) {
        throw new IllegalStateException("Không thể trả bài khi " + name());
    }
}

class Draft implements ArticleState {
    public String name() {
        return "NHÁP";
    }

    @Override
    public void edit(Article article, String newContent) {
        article.setContent(newContent);
    }

    @Override
    public void submit(Article article) {
        article.changeState(new InReview());
    }
}

class InReview implements ArticleState {
    public String name() {
        return "CHỜ DUYỆT";
    }

    @Override
    public void approve(Article article) {
        article.changeState(new Published());
    }

    @Override
    public void reject(Article article) {
        article.changeState(new Draft());
    }
}

class Published implements ArticleState {
    public String name() {
        return "ĐÃ ĐĂNG";
    }
}

enum ArticleStatus {
    DRAFT, IN_REVIEW, PUBLISHED;

    boolean canMoveTo(ArticleStatus next) {
        return switch (this) {
            case DRAFT -> next == IN_REVIEW;
            case IN_REVIEW -> next == PUBLISHED || next == DRAFT;
            case PUBLISHED -> false;
        };
    }
}
```

Bản `enum` cho thấy toàn bộ bước chuyển trong vài dòng, nhưng không chứa được hành vi riêng của từng trạng thái như việc sửa nội dung. Càng nhiều hành vi riêng thì bản class càng có lợi.
</details>

## Nhớ lại

Trả lời không nhìn bài, rồi mở ra so:

<details>
<summary>1. State gom phần nào về một chỗ?</summary>

Mọi quy tắc của cùng một trạng thái, thay vì để chúng nằm rải ở nhiều method.
</details>

<details>
<summary>2. Ai quyết định trạng thái kế tiếp?</summary>

Thường là chính trạng thái hiện tại, đôi khi là context.
</details>

<details>
<summary>3. Khi nào không nên dùng?</summary>

Khi ít trạng thái và logic đơn giản, hoặc khi trạng thái chỉ để hiển thị. `enum` là đủ.
</details>

<details>
<summary>4. Khác Strategy ở đâu?</summary>

Strategy: bên gọi chọn *cách làm*, và các cách không biết nhau. State: object *đang ở đâu* thì làm được gì, và các trạng thái chuyển sang nhau.
</details>
