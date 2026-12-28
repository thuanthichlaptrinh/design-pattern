package p19_memento.exercise;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Originator: nhân vật trong game. */
class Hero {
    private int health = 100;
    private List<String> items = new ArrayList<>();

    void takeDamage(int amount) {
        health -= amount;
    }

    void pickUp(String item) {
        items.add(item);
    }

    @Override
    public String toString() {
        return health + " máu, đồ " + items;
    }

    /** Chụp lại trạng thái hiện tại. */
    SavePoint save() {
        throw new UnsupportedOperationException("TODO 1");
    }

    /** Quay về trạng thái trong bản chụp. Một bản chụp có thể dùng nhiều lần. */
    void restore(SavePoint point) {
        throw new UnsupportedOperationException("TODO 2");
    }

    /** Memento: chỉ Hero đọc được nội dung. */
    static class SavePoint {
        private final int health;
        private final List<String> items;

        private SavePoint(int health, List<String> items) {
            this.health = health;
            this.items = items; // mức 2: dòng này có an toàn không?
        }
    }
}

/** Caretaker: giữ tối đa limit bản chụp mới nhất. */
class SaveSlots {
    private final int limit;
    private final Deque<Hero.SavePoint> points = new ArrayDeque<>();

    SaveSlots(int limit) {
        this.limit = limit;
    }

    int size() {
        return points.size();
    }

    /** Cất một bản chụp. Nếu đã đầy thì bỏ bản cũ nhất. */
    void push(Hero.SavePoint point) {
        throw new UnsupportedOperationException("TODO 3");
    }

    /** Lấy ra bản chụp mới nhất. Không còn bản nào thì ném IllegalStateException. */
    Hero.SavePoint pop() {
        throw new UnsupportedOperationException("TODO 4");
    }
}
