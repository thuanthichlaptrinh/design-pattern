package p08_template_method.after;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        new CsvImporter().run("An,,Bình");
        new LineImporter().run("Chi\nDũng");
    }
}

/** Abstract Class: giữ quy trình chung. */
abstract class DataImporter {
    /** Template method: final để class con không đổi được thứ tự các bước. */
    final void run(String raw) {
        System.out.println("Bắt đầu nhập");
        int count = 0;
        for (String item : parse(raw)) {
            if (isValid(item)) {
                System.out.println("  Lưu: " + item);
                count++;
            }
        }
        System.out.println("Đã lưu " + count + " dòng");
    }

    /** Bước bắt buộc: class con phải viết. */
    protected abstract List<String> parse(String raw);

    /** Hook: có sẵn cách làm mặc định, class con ghi đè nếu cần. */
    protected boolean isValid(String item) {
        return true;
    }
}

class CsvImporter extends DataImporter {
    protected List<String> parse(String raw) {
        return List.of(raw.split(","));
    }

    @Override
    protected boolean isValid(String item) {
        return !item.isBlank();
    }
}

class LineImporter extends DataImporter {
    protected List<String> parse(String raw) {
        return List.of(raw.split("\n"));
    }
}
