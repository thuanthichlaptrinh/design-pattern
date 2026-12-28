package p09_state.exercise;

import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("Mức 1: đường đi bình thường");
        check("Sửa bản nháp", "Xin chào", () -> {
            Article article = new Article();
            article.edit("Xin chào");
            return article.content();
        });
        check("Gửi duyệt", "CHỜ DUYỆT", () -> inReview().status());
        check("Duyệt bài", "ĐÃ ĐĂNG", () -> published().status());
        check("Trả bài rồi sửa tiếp được", "NHÁP: Bản 2", () -> {
            Article article = inReview();
            article.reject();
            article.edit("Bản 2");
            return article.status() + ": " + article.content();
        });

        System.out.println("Mức 2: thao tác sai lúc thì bị từ chối, bài viết giữ nguyên");
        check("Không sửa được khi chờ duyệt", "bị từ chối, CHỜ DUYỆT: Bản 1", () -> {
            Article article = inReview();
            return tryRun(article, () -> article.edit("Sửa lén"));
        });
        check("Không gửi duyệt hai lần", "bị từ chối, CHỜ DUYỆT: Bản 1", () -> {
            Article article = inReview();
            return tryRun(article, article::submit);
        });
        check("Không trả lại bài đã đăng", "bị từ chối, ĐÃ ĐĂNG: Bản 1", () -> {
            Article article = published();
            return tryRun(article, article::reject);
        });

        System.out.println("Mức 3: cùng quy tắc, viết bằng enum");
        check("Các bước chuyển hợp lệ", "DRAFT>IN_REVIEW IN_REVIEW>DRAFT IN_REVIEW>PUBLISHED", () -> {
            StringBuilder moves = new StringBuilder();
            for (ArticleStatus from : ArticleStatus.values()) {
                for (ArticleStatus to : ArticleStatus.values()) {
                    if (from.canMoveTo(to)) {
                        moves.append(from).append(">").append(to).append(" ");
                    }
                }
            }
            return moves.toString().trim();
        });

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static Article inReview() {
        Article article = new Article();
        article.edit("Bản 1");
        article.submit();
        return article;
    }

    private static Article published() {
        Article article = inReview();
        article.approve();
        return article;
    }

    private static String tryRun(Article article, Runnable action) {
        String result = "không bị từ chối";
        try {
            action.run();
        } catch (IllegalStateException e) {
            result = "bị từ chối";
        }
        return result + ", " + article.status() + ": " + article.content();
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
