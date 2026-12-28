package p14_chain_of_responsibility.before;

import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Server server = new Server();
        System.out.println(server.handle(new Request("", "/orders")));
        System.out.println(server.handle(new Request("an", "/orders")));
        System.out.println(server.handle(new Request("an", "/profile")));
        System.out.println(server.handle(new Request("an", "/orders")));
    }
}

record Request(String user, String path) {}

class Server {
    private final Map<String, Integer> counts = new HashMap<>();

    String handle(Request request) {
        if (request.user().isBlank()) {
            return "401 Chưa đăng nhập";
        }
        int count = counts.merge(request.user(), 1, Integer::sum);
        if (count > 2) {
            return "429 Gọi quá nhiều";
        }
        return "200 " + request.user() + " xem " + request.path();
    }
}
