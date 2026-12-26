package p03_factory_method.before;

public class Main {
    public static void main(String[] args) {
        ReportExporter exporter = new ReportExporter();
        exporter.export("PDF", "Doanh thu");
        exporter.export("CSV", "Doanh thu");
    }
}

class ReportExporter {
    void export(String type, String content) {
        System.out.println("Bắt đầu xuất");

        String result;
        if (type.equals("PDF")) {
            result = new PdfDocument().render(content);
        } else if (type.equals("CSV")) {
            result = new CsvDocument().render(content);
        } else {
            throw new IllegalArgumentException("Không hỗ trợ: " + type);
        }

        System.out.println("Đã xuất " + result);
    }
}

class PdfDocument {
    String render(String content) {
        return "[PDF] " + content;
    }
}

class CsvDocument {
    String render(String content) {
        return "[CSV] " + content;
    }
}
