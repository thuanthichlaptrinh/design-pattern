package p14_chain_of_responsibility.after;

import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Handler server = new AuthHandler(new RateLimitHandler(2, new PageHandler()));
        System.out.println(server.handle(new Request("", "/orders")));
        System.out.println(server.handle(new Request("an", "/orders")));
        System.out.println(server.handle(new Request("an", "/profile")));
        System.out.println(server.handle(new Request("an", "/orders")));
    }
}

record Request(String user, String path) {}

/** Handler: biết bộ xử lý kế tiếp. */
abstract class Handler {
    private final Handler next;

    Handler(Handler next) {
        this.next = next;
    }

    abstract String handle(Request request);

    protected String passOn(Request request) {
        if (next == null) {
            return "404 Không có bộ xử lý";
        }
        return next.handle(request);
    }
}

/** Concrete Handler: chặn lại, hoặc chuyển tiếp. */
class AuthHandler extends Handler {
    AuthHandler(Handler next) {
        super(next);
    }

    String handle(Request request) {
        if (request.user().isBlank()) {
            return "401 Chưa đăng nhập";
        }
        return passOn(request);
    }
}

class RateLimitHandler extends Handler {
    private final int limit;
    private final Map<String, Integer> counts = new HashMap<>();

    RateLimitHandler(int limit, Handler next) {
        super(next);
        this.limit = limit;
    }

    String handle(Request request) {
        int count = counts.merge(request.user(), 1, Integer::sum);
        if (count > limit) {
            return "429 Gọi quá nhiều";
        }
        return passOn(request);
    }
}

/** Mắt xích cuối: làm việc chính. */
class PageHandler extends Handler {
    PageHandler() {
        super(null);
    }

    String handle(Request request) {
        return "200 " + request.user() + " xem " + request.path();
    }
}
