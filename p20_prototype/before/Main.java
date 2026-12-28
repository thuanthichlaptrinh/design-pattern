package p20_prototype.before;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Report template = new Report("Mẫu", "Arial", new ArrayList<>(List.of("Doanh thu", "Chi phí")));

        Report january = new Report("Tháng 1", template.font, new ArrayList<>(template.sections));
        january.sections.add("Dự báo");

        Report february = new Report("Tháng 2", template.font, new ArrayList<>(template.sections));

        System.out.println(template);
        System.out.println(january);
        System.out.println(february);
    }
}

class Report {
    String title;
    final String font;
    final List<String> sections;

    Report(String title, String font, List<String> sections) {
        this.title = title;
        this.font = font;
        this.sections = sections;
    }

    @Override
    public String toString() {
        return title + " (" + font + "): " + sections;
    }
}
