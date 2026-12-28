package p15_iterator.before;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        UserApi api = new UserApi();
        printAll(api);
        System.out.println("Tên dài nhất: " + longestName(api));
    }

    static void printAll(UserApi api) {
        int page = 0;
        List<String> users = api.fetchPage(page);
        while (!users.isEmpty()) {
            for (String user : users) {
                System.out.println(user);
            }
            page++;
            users = api.fetchPage(page);
        }
    }

    static String longestName(UserApi api) {
        String longest = "";
        int page = 0;
        List<String> users = api.fetchPage(page);
        while (!users.isEmpty()) {
            for (String user : users) {
                if (user.length() > longest.length()) {
                    longest = user;
                }
            }
            page++;
            users = api.fetchPage(page);
        }
        return longest;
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
