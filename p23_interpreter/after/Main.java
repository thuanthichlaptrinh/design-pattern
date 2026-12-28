package p23_interpreter.after;

import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Expression summer = new And(
                new AtLeast("age", 18),
                new Or(new AtLeast("vip", 1), new AtLeast("total", 500)));
        Expression newYear = new AtLeast("total", 800);

        System.out.println("An: " + summer.interpret(Map.of("age", 20, "vip", 1, "total", 100)));
        System.out.println("Bình: " + summer.interpret(Map.of("age", 25, "vip", 0, "total", 300)));
        System.out.println("Chi: " + newYear.interpret(Map.of("age", 16, "vip", 0, "total", 900)));
    }
}

/** Abstract Expression: mọi mảnh ghép đều biết tự tính. */
interface Expression {
    boolean interpret(Map<String, Integer> context);
}

/** Terminal Expression: lá của cây. */
record AtLeast(String field, int min) implements Expression {
    public boolean interpret(Map<String, Integer> context) {
        return context.get(field) >= min;
    }
}

/** Nonterminal Expression: ghép từ các biểu thức con. */
record And(Expression left, Expression right) implements Expression {
    public boolean interpret(Map<String, Integer> context) {
        return left.interpret(context) && right.interpret(context);
    }
}

record Or(Expression left, Expression right) implements Expression {
    public boolean interpret(Map<String, Integer> context) {
        return left.interpret(context) || right.interpret(context);
    }
}
