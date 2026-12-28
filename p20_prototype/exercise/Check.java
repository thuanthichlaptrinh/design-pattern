package p20_prototype.exercise;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("Mức 1: sao chép quái vật thường");
        check("Bản sao giống bản gốc", "Yêu tinh (Gậy 5)", () -> goblin().copy().toString());
        check("Bản sao là object khác", true, () -> {
            Monster original = goblin();
            return original.copy() != original;
        });
        check("Nâng cấp vũ khí của bản sao, bản gốc giữ nguyên",
                "Yêu tinh (Gậy 5), Yêu tinh (Gậy 15)", () -> {
                    Monster original = goblin();
                    Monster copy = original.copy();
                    copy.weapon().upgrade(10);
                    return original + ", " + copy;
                });

        System.out.println("Mức 2: sao chép qua kiểu cha");
        check("Bản sao của trùm vẫn là trùm", "Rồng (Lửa 50) [bay]", () -> {
            Monster monster = dragon();
            return monster.copy().toString();
        });
        check("Trùm bản sao học kỹ năng mới, bản gốc giữ nguyên",
                "Rồng (Lửa 50) [bay], Rồng (Lửa 50) [bay, gầm]", () -> {
                    Boss original = dragon();
                    Boss copy = original.copy();
                    copy.learn("gầm");
                    return original + ", " + copy;
                });

        System.out.println("Mức 3: kho con mẫu");
        check("Mỗi lần gọi ra một con riêng", "Yêu tinh (Gậy 105), Yêu tinh (Gậy 5)", () -> {
            MonsterRegistry registry = new MonsterRegistry();
            registry.register("dễ", goblin());
            Monster first = registry.spawn("dễ");
            first.weapon().upgrade(100);
            return first + ", " + registry.spawn("dễ");
        });
        check("Sửa con gốc sau khi đăng ký không ảnh hưởng kho", "Yêu tinh (Gậy 5)", () -> {
            MonsterRegistry registry = new MonsterRegistry();
            Monster original = goblin();
            registry.register("dễ", original);
            original.weapon().upgrade(100);
            return registry.spawn("dễ").toString();
        });
        check("Kho giữ đúng loại của con mẫu", true, () -> {
            MonsterRegistry registry = new MonsterRegistry();
            registry.register("khó", dragon());
            return registry.spawn("khó") instanceof Boss;
        });
        check("Không có mẫu thì báo lỗi", "bị từ chối", () -> {
            try {
                return "không bị từ chối: " + new MonsterRegistry().spawn("lạ");
            } catch (IllegalArgumentException e) {
                return "bị từ chối";
            }
        });

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static Monster goblin() {
        return new Monster("Yêu tinh", new Weapon("Gậy", 5));
    }

    private static Boss dragon() {
        return new Boss("Rồng", new Weapon("Lửa", 50), new ArrayList<>(List.of("bay")));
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
