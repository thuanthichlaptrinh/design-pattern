package p03_factory_method.after;

public class Main {
    public static void main(String[] args) {
        ReportExporter pdf = new PdfExporter();
        pdf.export("Doanh thu");

        ReportExporter csv = new CsvExporter();
        csv.export("Doanh thu");
    }
}

/** Product: điểm chung của mọi loại tài liệu. */
interface Document {
    String render(String content);
}

/** Concrete Product. */
class PdfDocument implements Document {
    public String render(String content) {
        return "[PDF] " + content;
    }
}

class CsvDocument implements Document {
    public String render(String content) {
        return "[CSV] " + content;
    }
}

/** Creator: chứa quy trình chung, không biết sẽ dùng loại tài liệu nào. */
abstract class ReportExporter {
    final void export(String content) {
        System.out.println("Bắt đầu xuất");
        Document document = createDocument();
        System.out.println("Đã xuất " + document.render(content));
    }

    /** Factory method: class con quyết định tạo object nào. */
    protected abstract Document createDocument();
}

/** Concrete Creator: mỗi class chỉ trả lời một câu "tạo cái gì?". */
class PdfExporter extends ReportExporter {
    protected Document createDocument() {
        return new PdfDocument();
    }
}

class CsvExporter extends ReportExporter {
    protected Document createDocument() {
        return new CsvDocument();
    }
}
