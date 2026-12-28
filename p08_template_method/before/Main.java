package p08_template_method.before;

public class Main {
    public static void main(String[] args) {
        new CsvImporter().run("An,,Bình");
        new LineImporter().run("Chi\nDũng");
    }
}

class CsvImporter {
    void run(String raw) {
        System.out.println("Bắt đầu nhập");
        int count = 0;
        for (String item : raw.split(",")) {
            if (!item.isBlank()) {
                System.out.println("  Lưu: " + item);
                count++;
            }
        }
        System.out.println("Đã lưu " + count + " dòng");
    }
}

class LineImporter {
    void run(String raw) {
        System.out.println("Bắt đầu nhập");
        int count = 0;
        for (String item : raw.split("\n")) {
            System.out.println("  Lưu: " + item);
            count++;
        }
        System.out.println("Đã lưu " + count + " dòng");
    }
}
