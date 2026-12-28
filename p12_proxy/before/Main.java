package p12_proxy.before;

import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        ProductService service = new ProductService();
        System.out.println(service.findName(1));
        System.out.println(service.findName(1));
        System.out.println(service.findName(2));
    }
}

class ProductService {
    private final Map<Integer, String> cache = new HashMap<>();

    String findName(int id) {
        if (cache.containsKey(id)) {
            return cache.get(id);
        }
        System.out.println("  Truy vấn database, id=" + id);
        String name = "Sản phẩm " + id;
        cache.put(id, name);
        return name;
    }
}
