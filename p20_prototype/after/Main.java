package p20_prototype.after;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Report template = new Report("Mẫu", "Arial", new ArrayList<>(List.of("Doanh thu", "Chi phí")));

        Report january = template.copy();
        january.rename("Tháng 1");
        january.addSection("Dự báo");

        Report february = template.copy();
        february.rename("Tháng 2");

        System.out.println(template);
        System.out.println(january);
        System.out.println(february);
    }
}

/** Prototype: thứ biết tự sao chép. */
interface Copyable<T> {
    T copy();
}

/** Concrete Prototype: mọi trường đều private, chỉ nó biết cách chép cho đúng. */
class Report implements Copyable<Report> {
    private String title;
    private final String font;
    private final List<String> sections;

    Report(String title, String font, List<String> sections) {
        this.title = title;
        this.font = font;
        this.sections = sections;
    }

    /** Chép luôn danh sách bên trong, để hai bản không dùng chung. */
    public Report copy() {
        return new Report(title, font, new ArrayList<>(sections));
    }

    void rename(String title) {
        this.title = title;
    }

    void addSection(String section) {
        sections.add(section);
    }

    @Override
    public String toString() {
        return title + " (" + font + "): " + sections;
    }
}
