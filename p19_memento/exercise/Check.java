package p19_memento.exercise;

import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("Mức 1: lưu và khôi phục");
        check("Khôi phục máu", "100 máu, đồ []", () -> {
            Hero hero = new Hero();
            Hero.SavePoint point = hero.save();
            hero.takeDamage(70);
            hero.restore(point);
            return hero.toString();
        });

        System.out.println("Mức 2: bản chụp không bị thay đổi về sau");
        check("Nhặt đồ sau khi lưu không làm đổi bản chụp", "100 máu, đồ [kiếm]", () -> {
            Hero hero = new Hero();
            hero.pickUp("kiếm");
            Hero.SavePoint point = hero.save();
            hero.pickUp("khiên");
            hero.restore(point);
            return hero.toString();
        });
        check("Khôi phục xong vẫn nhặt đồ được", "100 máu, đồ [kiếm, cung]", () -> {
            Hero hero = new Hero();
            hero.pickUp("kiếm");
            hero.restore(hero.save());
            hero.pickUp("cung");
            return hero.toString();
        });
        check("Một bản chụp dùng được nhiều lần", "100 máu, đồ [kiếm]", () -> {
            Hero hero = new Hero();
            hero.pickUp("kiếm");
            Hero.SavePoint point = hero.save();
            hero.restore(point);
            hero.pickUp("cung");
            hero.takeDamage(50);
            hero.restore(point);
            return hero.toString();
        });

        System.out.println("Mức 3: nơi cất giữ có giới hạn");
        check("Lấy ra bản mới nhất trước", "80, 100", () -> {
            Hero hero = new Hero();
            SaveSlots slots = new SaveSlots(3);
            slots.push(hero.save());
            hero.takeDamage(20);
            slots.push(hero.save());
            hero.takeDamage(50);
            hero.restore(slots.pop());
            String first = health(hero);
            hero.restore(slots.pop());
            return first + ", " + health(hero);
        });
        check("Đầy thì bỏ bản cũ nhất", "2 bản, còn 80, 90", () -> {
            Hero hero = new Hero();
            SaveSlots slots = new SaveSlots(2);
            slots.push(hero.save());
            hero.takeDamage(10);
            slots.push(hero.save());
            hero.takeDamage(10);
            slots.push(hero.save());
            String result = slots.size() + " bản, còn ";
            hero.restore(slots.pop());
            result += health(hero) + ", ";
            hero.restore(slots.pop());
            return result + health(hero);
        });
        check("Hết bản lưu thì báo lỗi", "IllegalStateException", () -> {
            try {
                new SaveSlots(2).pop();
                return "không báo lỗi";
            } catch (IllegalStateException e) {
                return "IllegalStateException";
            }
        });

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static String health(Hero hero) {
        return hero.toString().split(" ")[0];
    }

    private static void check(String name, Object expected, Supplier<Object> actual) {
        total++;
        try {
            Object value = actual.get();
            if (expected.equals(value)) {
                passed++;
                System.out.println("  ✓ " + name);
            } else {
                System.out.println("  ✗ " + name + ": cần " + expected + ", nhận được " + value);
            }
        } catch (UnsupportedOperationException e) {
            System.out.println("  ✗ " + name + ": chưa làm " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("  ✗ " + name + ": lỗi " + e);
        }
    }
}
