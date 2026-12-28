package p12_proxy.exercise;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.function.Supplier;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Subject. */
interface DocumentService {
    String read(String name);

    void delete(String name);
}

enum Role {
    USER, ADMIN
}

/** Protection proxy: ai cũng đọc được, chỉ ADMIN được xóa. */
class ProtectedDocuments implements DocumentService {
    private final DocumentService target;
    private final Role role;

    ProtectedDocuments(DocumentService target, Role role) {
        this.target = target;
        this.role = role;
    }

    public String read(String name) {
        throw new UnsupportedOperationException("TODO 1");
    }

    /** Không phải ADMIN thì ném SecurityException và không chạm tới object thật. */
    public void delete(String name) {
        throw new UnsupportedOperationException("TODO 2");
    }
}

/** Virtual proxy: chỉ tạo object thật khi có người dùng lần đầu, và chỉ tạo một lần. */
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
        throw new UnsupportedOperationException("TODO 3");
    }
}

/** Dynamic proxy: một đoạn code dùng được cho mọi interface. */
class CallLogger {
    /** Trả về proxy ghi tên method vào calls rồi mới gọi object thật. */
    static <T> T wrap(Class<T> type, T target, List<String> calls) {
        InvocationHandler handler = (proxy, method, args) -> {
            throw new UnsupportedOperationException("TODO 4");
        };
        return type.cast(Proxy.newProxyInstance(
                type.getClassLoader(), new Class<?>[] {type}, handler));
    }
}
