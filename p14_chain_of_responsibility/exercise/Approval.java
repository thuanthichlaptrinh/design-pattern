package p14_chain_of_responsibility.exercise;

import java.util.List;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Handler: một người trong chuỗi duyệt chi phí. */
abstract class Approver {
    private final Approver next;

    /** next là người kế tiếp, null nếu đây là người cuối. */
    Approver(Approver next) {
        this.next = next;
    }

    /** Trả về kết quả duyệt, ví dụ "Trưởng nhóm duyệt". */
    abstract String approve(long amount);

    /** Chuyển cho người kế tiếp. Không còn ai thì trả về "Không ai duyệt". */
    protected String passOn(long amount) {
        throw new UnsupportedOperationException("TODO 1");
    }
}

/** Duyệt được số tiền từ limit trở xuống, hơn thì chuyển tiếp. */
class LimitApprover extends Approver {
    private final String title;
    private final long limit;

    LimitApprover(String title, long limit, Approver next) {
        super(next);
        this.title = title;
        this.limit = limit;
    }

    String approve(long amount) {
        throw new UnsupportedOperationException("TODO 2");
    }
}

/** Nơi ghép chuỗi. */
class Approvals {
    /**
     * Quy định của công ty: "Trưởng nhóm" duyệt đến 5 triệu,
     * "Trưởng phòng" đến 50 triệu, "Giám đốc" đến 500 triệu.
     */
    static Approver standard() {
        throw new UnsupportedOperationException("TODO 3");
    }
}

/** Không duyệt gì cả, chỉ ghi lại số tiền và kết quả của phần còn lại trong chuỗi. */
class LoggingApprover extends Approver {
    private final List<String> log;

    LoggingApprover(List<String> log, Approver next) {
        super(next);
        this.log = log;
    }

    /** Ghi một dòng dạng "700: Trưởng nhóm duyệt", rồi trả lại nguyên kết quả đó. */
    String approve(long amount) {
        throw new UnsupportedOperationException("TODO 4");
    }
}
