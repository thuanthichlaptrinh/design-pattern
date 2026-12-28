package p13_composite.after;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Folder images = new Folder("images");
        images.add(new TextFile("logo.png", 30));
        images.add(new TextFile("banner.png", 70));

        Folder root = new Folder("project");
        root.add(new TextFile("readme.md", 5));
        root.add(images);

        System.out.println(images.name() + ": " + images.size() + " KB");
        System.out.println(root.name() + ": " + root.size() + " KB");
    }
}

/** Component: điểm chung của file và thư mục. */
interface FileSystemItem {
    String name();

    int size();
}

/** Leaf: không chứa gì bên trong. */
class TextFile implements FileSystemItem {
    private final String name;
    private final int size;

    TextFile(String name, int size) {
        this.name = name;
        this.size = size;
    }

    public String name() {
        return name;
    }

    public int size() {
        return size;
    }
}

/** Composite: chứa các component khác, kể cả thư mục. */
class Folder implements FileSystemItem {
    private final String name;
    private final List<FileSystemItem> children = new ArrayList<>();

    Folder(String name) {
        this.name = name;
    }

    void add(FileSystemItem item) {
        children.add(item);
    }

    public String name() {
        return name;
    }

    /** Hỏi từng phần tử con, không cần biết đó là file hay thư mục. */
    public int size() {
        int total = 0;
        for (FileSystemItem child : children) {
            total += child.size();
        }
        return total;
    }
}
