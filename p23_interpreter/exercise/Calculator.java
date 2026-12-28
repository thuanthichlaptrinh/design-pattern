package p23_interpreter.exercise;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Abstract Expression: một biểu thức số học. */
interface Expression {
    /** variables chứa giá trị của các biến, ví dụ {x=5}. */
    int interpret(Map<String, Integer> variables);
}

/** Terminal Expression: một số cố định. */
record Num(int value) implements Expression {
    public int interpret(Map<String, Integer> variables) {
        throw new UnsupportedOperationException("TODO 1");
    }
}

/** Nonterminal Expression: phép cộng. */
record Add(Expression left, Expression right) implements Expression {
    public int interpret(Map<String, Integer> variables) {
        throw new UnsupportedOperationException("TODO 2");
    }
}

/** Nonterminal Expression: phép nhân. */
record Multiply(Expression left, Expression right) implements Expression {
    public int interpret(Map<String, Integer> variables) {
        throw new UnsupportedOperationException("TODO 3");
    }
}

/** Terminal Expression: một biến. Không có giá trị thì ném IllegalArgumentException. */
record Var(String name) implements Expression {
    public int interpret(Map<String, Integer> variables) {
        throw new UnsupportedOperationException("TODO 4");
    }
}

/** Đọc biểu thức viết theo kiểu hậu tố, toán tử đứng sau: "2 3 4 * +" nghĩa là 2 + 3 * 4. */
class PostfixParser {
    /**
     * Các phần cách nhau bằng một dấu cách. "+" và "*" là phép tính,
     * số không âm là Num, còn lại là tên biến.
     * Biểu thức viết thiếu hoặc thừa thì ném IllegalArgumentException.
     */
    static Expression parse(String text) {
        throw new UnsupportedOperationException("TODO 5");
    }
}
