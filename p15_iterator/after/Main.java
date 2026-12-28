package p15_iterator.after;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class Main {
    public static void main(String[] args) {
        PagedUsers users = new PagedUsers(new UserApi());
        printAll(users);
        System.out.println("Tên dài nhất: " + longestName(users));
    }

    static void printAll(Iterable<String> users) {
        for (String user : users) {
            System.out.println(user);
        }
    }

    static String longestName(Iterable<String> users) {
        String longest = "";
        for (String user : users) {
            if (user.length() > longest.length()) {
                longest = user;
            }
        }
        return longest;
    }
}

/** Concrete Aggregate: implement Iterable nên dùng được với for-each. */
class PagedUsers implements Iterable<String> {
    private final UserApi api;

    PagedUsers(UserApi api) {
        this.api = api;
    }

    /** Mỗi lần duyệt có một iterator riêng, bắt đầu lại từ đầu. */
    public Iterator<String> iterator() {
        return new PageIterator(api);
    }
}

/** Concrete Iterator: nơi duy nhất biết về phân trang. */
class PageIterator implements Iterator<String> {
    private final UserApi api;
    private List<String> current;
    private int page = 0;
    private int index = 0;

    PageIterator(UserApi api) {
        this.api = api;
        this.current = api.fetchPage(0);
    }

    public boolean hasNext() {
        if (index == current.size() && !current.isEmpty()) {
            page++;
            index = 0;
            current = api.fetchPage(page);
        }
        return !current.isEmpty();
    }

    public String next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        String user = current.get(index);
        index++;
        return user;
    }
}

/** Giả lập API trả dữ liệu theo trang. Hết trang thì trả danh sách rỗng. */
class UserApi {
    private static final List<List<String>> PAGES =
            List.of(List.of("An", "Bình"), List.of("Chi"));

    List<String> fetchPage(int page) {
        return page < PAGES.size() ? PAGES.get(page) : List.of();
    }
}
