package p21_flyweight.after;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        TreeTypes types = new TreeTypes();
        List<Tree> forest = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            String species = i % 2 == 0 ? "Thông" : "Phong";
            forest.add(new Tree(i, i * 2, types.get(species)));
        }

        forest.get(0).draw();
        forest.get(1).draw();
        System.out.println("Số cây: " + forest.size());
        System.out.println("Số lần nạp ảnh: " + TreeType.loadedImages);
    }
}

/** Flyweight: phần giống nhau, được dùng chung nên phải bất biến. */
class TreeType {
    static int loadedImages = 0;

    private final String species;
    private final byte[] image;

    TreeType(String species) {
        this.species = species;
        this.image = loadImage();
    }

    /** Giả lập một ảnh 10 KB. */
    private static byte[] loadImage() {
        loadedImages++;
        return new byte[10_000];
    }

    /** Phần riêng của từng cây được truyền vào từ ngoài. */
    void draw(int x, int y) {
        System.out.println("Vẽ " + species + " tại (" + x + ", " + y + "), ảnh " + image.length + " byte");
    }
}

/** Flyweight Factory: mỗi loài chỉ tạo một lần. */
class TreeTypes {
    private final Map<String, TreeType> cache = new HashMap<>();

    TreeType get(String species) {
        if (!cache.containsKey(species)) {
            cache.put(species, new TreeType(species));
        }
        return cache.get(species);
    }
}

/** Context: chỉ giữ phần riêng và một tham chiếu tới phần chung. */
class Tree {
    private final int x;
    private final int y;
    private final TreeType type;

    Tree(int x, int y, TreeType type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    void draw() {
        type.draw(x, y);
    }
}
