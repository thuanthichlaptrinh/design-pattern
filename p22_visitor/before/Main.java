package p22_visitor.before;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<Node> document = List.of(
                new Paragraph("Học pattern rất vui"),
                new Image("uml.png", "Sơ đồ lớp"));

        int words = 0;
        for (Node node : document) {
            System.out.println(node.toHtml());
            words += node.countWords();
        }
        System.out.println("Số từ: " + words);
    }
}

interface Node {
    String toHtml();

    int countWords();
}

class Paragraph implements Node {
    private final String text;

    Paragraph(String text) {
        this.text = text;
    }

    public String toHtml() {
        return "<p>" + text + "</p>";
    }

    public int countWords() {
        return text.split(" ").length;
    }
}

class Image implements Node {
    private final String url;
    private final String caption;

    Image(String url, String caption) {
        this.url = url;
        this.caption = caption;
    }

    public String toHtml() {
        return "<img src=\"" + url + "\" alt=\"" + caption + "\">";
    }

    public int countWords() {
        return caption.split(" ").length;
    }
}
