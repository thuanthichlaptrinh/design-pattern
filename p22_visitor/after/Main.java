package p22_visitor.after;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<Node> document = List.of(
                new Paragraph("Học pattern rất vui"),
                new Image("uml.png", "Sơ đồ lớp"));

        HtmlExporter html = new HtmlExporter();
        WordCounter counter = new WordCounter();

        int words = 0;
        for (Node node : document) {
            System.out.println(node.accept(html));
            words += node.accept(counter);
        }
        System.out.println("Số từ: " + words);
    }
}

/** Visitor: mỗi loại node có một method. R là kiểu kết quả của thao tác. */
interface NodeVisitor<R> {
    R visitParagraph(Paragraph paragraph);

    R visitImage(Image image);
}

/** Element: chỉ cần biết đón visitor. */
interface Node {
    <R> R accept(NodeVisitor<R> visitor);
}

/** Concrete Element: gọi lại đúng method dành cho mình. */
record Paragraph(String text) implements Node {
    public <R> R accept(NodeVisitor<R> visitor) {
        return visitor.visitParagraph(this);
    }
}

record Image(String url, String caption) implements Node {
    public <R> R accept(NodeVisitor<R> visitor) {
        return visitor.visitImage(this);
    }
}

/** Concrete Visitor: mỗi class là một thao tác trọn vẹn. */
class HtmlExporter implements NodeVisitor<String> {
    public String visitParagraph(Paragraph paragraph) {
        return "<p>" + paragraph.text() + "</p>";
    }

    public String visitImage(Image image) {
        return "<img src=\"" + image.url() + "\" alt=\"" + image.caption() + "\">";
    }
}

class WordCounter implements NodeVisitor<Integer> {
    public Integer visitParagraph(Paragraph paragraph) {
        return paragraph.text().split(" ").length;
    }

    public Integer visitImage(Image image) {
        return image.caption().split(" ").length;
    }
}
