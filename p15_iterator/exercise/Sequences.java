package p15_iterator.exercise;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Aggregate: các số từ from đến to, tính cả hai đầu. */
class Range implements Iterable<Integer> {
    private final int from;
    private final int to;

    Range(int from, int to) {
        this.from = from;
        this.to = to;
    }

    public Iterator<Integer> iterator() {
        return new RangeIterator(from, to);
    }
}

/** Iterator của Range. */
class RangeIterator implements Iterator<Integer> {
    private final int to;
    private int current;

    RangeIterator(int from, int to) {
        this.current = from;
        this.to = to;
    }

    public boolean hasNext() {
        throw new UnsupportedOperationException("TODO 1");
    }

    /** Hết phần tử thì ném NoSuchElementException. */
    public Integer next() {
        throw new UnsupportedOperationException("TODO 2");
    }
}

/** Aggregate: cây thư mục. Duyệt ra tên, cha trước con sau, con theo thứ tự trong danh sách. */
record Tree(String name, List<Tree> children) implements Iterable<String> {
    static Tree of(String name, Tree... children) {
        return new Tree(name, List.of(children));
    }

    public Iterator<String> iterator() {
        return new TreeIterator(this);
    }
}

/** Iterator duyệt cây theo chiều sâu, dùng một chồng các nút đang chờ. */
class TreeIterator implements Iterator<String> {
    private final Deque<Tree> waiting = new ArrayDeque<>();

    TreeIterator(Tree root) {
        waiting.push(root);
    }

    public boolean hasNext() {
        throw new UnsupportedOperationException("TODO 3");
    }

    /** Hết phần tử thì ném NoSuchElementException. */
    public String next() {
        throw new UnsupportedOperationException("TODO 4");
    }
}
