package p13_composite.before;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Folder images = new Folder("images");
        images.children.add(new TextFile("logo.png", 30));
        images.children.add(new TextFile("banner.png", 70));

        Folder root = new Folder("project");
        root.children.add(new TextFile("readme.md", 5));
        root.children.add(images);

        System.out.println(images.name + ": " + sizeOf(images) + " KB");
        System.out.println(root.name + ": " + sizeOf(root) + " KB");
    }

    static int sizeOf(Object item) {
        if (item instanceof TextFile) {
            return ((TextFile) item).size;
        } else if (item instanceof Folder) {
            int total = 0;
            for (Object child : ((Folder) item).children) {
                total += sizeOf(child);
            }
            return total;
        } else {
            throw new IllegalArgumentException("Không biết loại này: " + item);
        }
    }
}

class TextFile {
    final String name;
    final int size;

    TextFile(String name, int size) {
        this.name = name;
        this.size = size;
    }
}

class Folder {
    final String name;
    final List<Object> children = new ArrayList<>();

    Folder(String name) {
        this.name = name;
    }
}
