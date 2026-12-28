package p17_bridge.exercise;

import java.util.function.Supplier;

/** Bài kiểm tra tự chấm. Bạn không cần sửa file này. */
public class Check {
    private static int passed = 0;
    private static int total = 0;

    /** Thiết bị mà Remote.java chưa từng biết: loa chỉ có âm lượng chẵn chục, luôn bật. */
    private static class SmartSpeaker implements Device {
        private int level = 3;

        public boolean isOn() {
            return true;
        }

        public void setOn(boolean on) {
            // loa này không tắt được
        }

        public int volume() {
            return level * 10;
        }

        public void setVolume(int volume) {
            level = volume / 10;
        }
    }

    public static void main(String[] args) {
        System.out.println("Mức 1: điều khiển cơ bản");
        check("Bật rồi tắt TV", "true, false", () -> {
            Device tv = new Tv();
            Remote remote = new Remote(tv);
            remote.togglePower();
            boolean first = tv.isOn();
            remote.togglePower();
            return first + ", " + tv.isOn();
        });
        check("Tăng rồi giảm âm lượng", "30, 20", () -> {
            Device tv = new Tv();
            Remote remote = new Remote(tv);
            remote.volumeUp();
            int up = tv.volume();
            remote.volumeDown();
            return up + ", " + tv.volume();
        });
        check("Mỗi thiết bị có giới hạn riêng", "TV 100, radio 50", () -> {
            Device tv = new Tv();
            Device radio = new Radio();
            for (int i = 0; i < 20; i++) {
                new Remote(tv).volumeUp();
                new Remote(radio).volumeUp();
            }
            return "TV " + tv.volume() + ", radio " + radio.volume();
        });
        check("Âm lượng không xuống dưới 0", 0, () -> {
            Device radio = new Radio();
            for (int i = 0; i < 5; i++) {
                new Remote(radio).volumeDown();
            }
            return radio.volume();
        });

        System.out.println("Mức 2: điều khiển chạy với thiết bị chưa từng biết");
        check("Loa thông minh", "40, true", () -> {
            Device speaker = new SmartSpeaker();
            Remote remote = new Remote(speaker);
            remote.volumeUp();
            remote.togglePower();
            return speaker.volume() + ", " + speaker.isOn();
        });

        System.out.println("Mức 3: thêm loại điều khiển mới");
        check("Tắt tiếng rồi mở lại", "0, 30", () -> muteTwice(new Tv()));
        check("Tắt tiếng dùng được cho thiết bị chưa từng biết", "0, 40",
                () -> muteTwice(new SmartSpeaker()));
        check("Tắt tiếng hai lượt, lượt sau nhớ âm lượng mới", 40, () -> {
            Device tv = new Tv();
            AdvancedRemote remote = new AdvancedRemote(tv);
            remote.mute();
            remote.mute();
            remote.volumeUp();
            remote.volumeUp();
            remote.mute();
            remote.mute();
            return tv.volume();
        });

        System.out.println();
        System.out.println("Đạt " + passed + "/" + total);
        if (passed < total) {
            System.exit(1);
        }
    }

    private static String muteTwice(Device device) {
        AdvancedRemote remote = new AdvancedRemote(device);
        remote.volumeUp();
        remote.mute();
        int muted = device.volume();
        remote.mute();
        return muted + ", " + device.volume();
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
