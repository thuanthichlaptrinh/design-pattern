package p09_state.exercise;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Context: bài viết trên một trang tin. */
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

    /** Gửi bài cho biên tập viên. */
    void submit() {
        state.submit(this);
    }

    /** Biên tập viên duyệt bài. */
    void approve() {
        state.approve(this);
    }

    /** Biên tập viên trả bài về để sửa. */
    void reject() {
        state.reject(this);
    }

    /** Hai method dưới đây dành cho các trạng thái gọi. */
    void setContent(String content) {
        this.content = content;
    }

    void changeState(ArticleState next) {
        this.state = next;
    }
}

/** State: thao tác nào không được ghi đè thì bị từ chối. */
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

/** Bản nháp: sửa được, gửi duyệt được. */
class Draft implements ArticleState {
    public String name() {
        return "NHÁP";
    }

    @Override
    public void edit(Article article, String newContent) {
        throw new UnsupportedOperationException("TODO 1");
    }

    @Override
    public void submit(Article article) {
        throw new UnsupportedOperationException("TODO 2");
    }
}

/** Đang chờ duyệt: duyệt thì thành đã đăng, trả bài thì về bản nháp. */
class InReview implements ArticleState {
    public String name() {
        return "CHỜ DUYỆT";
    }

    @Override
    public void approve(Article article) {
        throw new UnsupportedOperationException("TODO 3");
    }

    @Override
    public void reject(Article article) {
        throw new UnsupportedOperationException("TODO 4");
    }
}

/** Đã đăng: không làm được gì nữa. */
class Published implements ArticleState {
    public String name() {
        return "ĐÃ ĐĂNG";
    }
}

/** Cùng quy tắc trên, viết gọn bằng enum. */
enum ArticleStatus {
    DRAFT, IN_REVIEW, PUBLISHED;

    /** Có được chuyển thẳng từ trạng thái này sang next không? */
    boolean canMoveTo(ArticleStatus next) {
        throw new UnsupportedOperationException("TODO 5");
    }
}
