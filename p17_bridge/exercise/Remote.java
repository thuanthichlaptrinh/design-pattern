package p17_bridge.exercise;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Implementor: thiết bị, chỉ có các thao tác cơ bản. */
interface Device {
    boolean isOn();

    void setOn(boolean on);

    int volume();

    /** Thiết bị tự giới hạn âm lượng trong khoảng nó chịu được. */
    void setVolume(int volume);
}

/** Phần giống nhau của các thiết bị. Lúc đầu tắt, âm lượng 20. */
abstract class BaseDevice implements Device {
    private final int maxVolume;
    private boolean on = false;
    private int volume = 20;

    BaseDevice(int maxVolume) {
        this.maxVolume = maxVolume;
    }

    public boolean isOn() {
        return on;
    }

    public void setOn(boolean on) {
        this.on = on;
    }

    public int volume() {
        return volume;
    }

    /** Dưới 0 thì thành 0, quá maxVolume thì thành maxVolume. */
    public void setVolume(int volume) {
        throw new UnsupportedOperationException("TODO 1");
    }
}

/** Concrete Implementor. */
class Tv extends BaseDevice {
    Tv() {
        super(100);
    }
}

class Radio extends BaseDevice {
    Radio() {
        super(50);
    }
}

/** Abstraction: điều khiển từ xa cơ bản. */
class Remote {
    /** Cây cầu sang thiết bị. */
    protected final Device device;

    Remote(Device device) {
        this.device = device;
    }

    /** Đang tắt thì bật, đang bật thì tắt. */
    void togglePower() {
        throw new UnsupportedOperationException("TODO 2");
    }

    /** Tăng âm lượng 10 nấc. */
    void volumeUp() {
        throw new UnsupportedOperationException("TODO 3");
    }

    /** Giảm âm lượng 10 nấc. */
    void volumeDown() {
        throw new UnsupportedOperationException("TODO 3");
    }
}

/** Refined Abstraction: thêm nút tắt tiếng, chạy được với mọi thiết bị. */
class AdvancedRemote extends Remote {
    AdvancedRemote(Device device) {
        super(device);
    }

    /** Bấm lần một: âm lượng về 0. Bấm lần hai: trở về âm lượng trước khi tắt tiếng. */
    void mute() {
        throw new UnsupportedOperationException("TODO 4");
    }
}
