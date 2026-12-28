package p21_flyweight.before;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<Tree> forest = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            String species = i % 2 == 0 ? "Thông" : "Phong";
            forest.add(new Tree(i, i * 2, species));
        }

        forest.get(0).draw();
        forest.get(1).draw();
        System.out.println("Số cây: " + forest.size());
        System.out.println("Số lần nạp ảnh: " + Tree.loadedImages);
    }
}

class Tree {
    static int loadedImages = 0;

    private final int x;
    private final int y;
    private final String species;
    private final byte[] image;

    Tree(int x, int y, String species) {
        this.x = x;
        this.y = y;
        this.species = species;
        this.image = loadImage();
    }

    /** Giả lập một ảnh 10 KB. */
    private static byte[] loadImage() {
        loadedImages++;
        return new byte[10_000];
    }

    void draw() {
        System.out.println("Vẽ " + species + " tại (" + x + ", " + y + "), ảnh " + image.length + " byte");
    }
}
