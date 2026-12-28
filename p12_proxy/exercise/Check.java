package p12_proxy.exercise;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    /** Object thật, ghi lại những gì đã làm. */
    private static class RealDocuments implements DocumentService {
        final List<String> work = new ArrayList<>();

        public String read(String name) {
            work.add("đọc " + name);
            return "nội dung " + name;
        }

        public void delete(String name) {
            work.add("xóa " + name);
        }
    }

    public static void main(String[] args) {
        System.out.println("Mức 1: kiểm tra quyền");
        check("USER đọc được", "nội dung a.txt",
                () -> new ProtectedDocuments(new RealDocuments(), Role.USER).read("a.txt"));
        check("ADMIN xóa được", List.of("xóa a.txt"), () -> {
            RealDocuments real = new RealDocuments();
            new ProtectedDocuments(real, Role.ADMIN).delete("a.txt");
            return real.work;
        });
        check("USER xóa thì bị chặn, object thật không bị chạm tới", "bị chặn []", () -> {
            RealDocuments real = new RealDocuments();
            try {
                new ProtectedDocuments(real, Role.USER).delete("a.txt");
                return "không bị chặn " + real.work;
            } catch (SecurityException e) {
                return "bị chặn " + real.work;
            }
        });

        System.out.println("Mức 2: trì hoãn việc tạo object nặng");
        check("Chưa dùng thì chưa tạo, dùng nhiều lần chỉ tạo một lần", "0 rồi 1", () -> {
            int[] created = {0};
            DocumentService documents = new LazyDocuments(() -> {
                created[0]++;
                return new RealDocuments();
            });
            int before = created[0];
            documents.read("a.txt");
            documents.read("b.txt");
            documents.delete("a.txt");
            return before + " rồi " + created[0];
        });
        check("Proxy bọc proxy", "nội dung a.txt", () -> new ProtectedDocuments(
                new LazyDocuments(RealDocuments::new), Role.USER).read("a.txt"));

        System.out.println("Mức 3: một proxy cho mọi interface");
        check("Ghi lại tên method và vẫn trả về kết quả", "nội dung a.txt [read, delete]", () -> {
            List<String> calls = new ArrayList<>();
            DocumentService documents =
                    CallLogger.wrap(DocumentService.class, new RealDocuments(), calls);
            String content = documents.read("a.txt");
            documents.delete("a.txt");
            return content + " " + calls;
        });
        check("Dùng được cho interface không liên quan", "3 [length]", () -> {
            List<String> calls = new ArrayList<>();
            CharSequence text = CallLogger.wrap(CharSequence.class, "abc", calls);
            return text.length() + " " + calls;
        });
        check("Lỗi của object thật được giữ nguyên", "SecurityException", () -> {
            DocumentService documents = CallLogger.wrap(DocumentService.class,
                    new ProtectedDocuments(new RealDocuments(), Role.USER), new ArrayList<>());
            try {
                documents.delete("a.txt");
                return "không có lỗi";
            } catch (SecurityException | java.lang.reflect.UndeclaredThrowableException e) {
                return e.getClass().getSimpleName();
            }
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
