package p14_chain_of_responsibility.exercise;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    /** Người duyệt mà Approval.java chưa từng biết: từ chối số tiền không hợp lệ. */
    private static class Validator extends Approver {
        Validator(Approver next) {
            super(next);
        }

        String approve(long amount) {
            return amount <= 0 ? "Số tiền không hợp lệ" : passOn(amount);
        }
    }

    public static void main(String[] args) {
        System.out.println("Mức 1: chuỗi duyệt của công ty");
        check("3 triệu", "Trưởng nhóm duyệt", () -> Approvals.standard().approve(3_000_000));
        check("Đúng 5 triệu vẫn là trưởng nhóm", "Trưởng nhóm duyệt",
                () -> Approvals.standard().approve(5_000_000));
        check("Hơn 5 triệu một đồng", "Trưởng phòng duyệt",
                () -> Approvals.standard().approve(5_000_001));
        check("200 triệu", "Giám đốc duyệt", () -> Approvals.standard().approve(200_000_000));
        check("Quá quyền của mọi người", "Không ai duyệt",
                () -> Approvals.standard().approve(1_000_000_000));

        System.out.println("Mức 2: ghép chuỗi khác từ các mắt xích có sẵn");
        check("Thêm bước kiểm tra vào đầu chuỗi", "Số tiền không hợp lệ, Trưởng nhóm duyệt", () -> {
            Approver chain = new Validator(Approvals.standard());
            return chain.approve(0) + ", " + chain.approve(1);
        });
        check("Chuỗi chỉ có một người", "Chủ quán duyệt, Không ai duyệt", () -> {
            Approver owner = new LimitApprover("Chủ quán", 100, null);
            return owner.approve(100) + ", " + owner.approve(101);
        });

        System.out.println("Mức 3: ghi nhật ký");
        check("Ghi cả số tiền và kết quả", "Trưởng nhóm duyệt [700: Trưởng nhóm duyệt]", () -> {
            List<String> log = new ArrayList<>();
            return new LoggingApprover(log, Approvals.standard()).approve(700) + " " + log;
        });
        check("Đặt sau bước kiểm tra thì không thấy yêu cầu đã bị chặn", List.of(), () -> {
            List<String> log = new ArrayList<>();
            Approver logging = new LoggingApprover(log, Approvals.standard());
            logging.approve(1); // báo "chưa làm" ngay tại đây nếu thiếu TODO 4
            log.clear();
            new Validator(logging).approve(0);
            return log;
        });

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static void check(String name, Object expected, Supplier<Object> actual) {
        total++;
        try {
            Object value = actual.get();
            if (expected.equals(value)) {
                passed++;
                System.out.println("  ✓ " + name);
            } else {
                System.out.println("  ✗ " + name + ": cần " + expected + ", nhận được " + value);
            }
        } catch (UnsupportedOperationException e) {
            System.out.println("  ✗ " + name + ": chưa làm " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("  ✗ " + name + ": lỗi " + e);
        }
    }
}
