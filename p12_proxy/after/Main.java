package p12_proxy.after;

import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        ProductService service = new CachingProxy(new DatabaseProductService());
        System.out.println(service.findName(1));
        System.out.println(service.findName(1));
        System.out.println(service.findName(2));
    }
}

/** Subject: interface chung của object thật và proxy. */
interface ProductService {
    String findName(int id);
}

/** Real Subject: chỉ lo việc truy vấn. */
class DatabaseProductService implements ProductService {
    public String findName(int id) {
        System.out.println("  Truy vấn database, id=" + id);
        return "Sản phẩm " + id;
    }
}

/** Proxy: quyết định có cần chạm tới object thật hay không. */
class CachingProxy implements ProductService {
    private final ProductService target;
    private final Map<Integer, String> cache = new HashMap<>();

    CachingProxy(ProductService target) {
        this.target = target;
    }

    public String findName(int id) {
        if (!cache.containsKey(id)) {
            cache.put(id, target.findName(id));
        }
        return cache.get(id);
    }
}
