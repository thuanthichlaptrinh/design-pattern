package p20_prototype.exercise;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Bạn chỉ cần sửa file này. Đề bài nằm trong README.md của thư mục cha.

/** Vũ khí: sửa được, nên hai quái vật không được dùng chung một object. */
class Weapon {
    private final String name;
    private int damage;

    Weapon(String name, int damage) {
        this.name = name;
        this.damage = damage;
    }

    void upgrade(int bonus) {
        damage += bonus;
    }

    Weapon copy() {
        throw new UnsupportedOperationException("TODO 1");
    }

    @Override
    public String toString() {
        return name + " " + damage;
    }
}

/** Prototype: quái vật thường. */
class Monster {
    private final String name;
    private final Weapon weapon;

    Monster(String name, Weapon weapon) {
        this.name = name;
        this.weapon = weapon;
    }

    String name() {
        return name;
    }

    Weapon weapon() {
        return weapon;
    }

    /** Trả về một bản độc lập hoàn toàn với bản gốc. */
    Monster copy() {
        throw new UnsupportedOperationException("TODO 2");
    }

    @Override
    public String toString() {
        return name + " (" + weapon + ")";
    }
}

/** Concrete Prototype: trùm, có thêm danh sách kỹ năng. */
class Boss extends Monster {
    private final List<String> skills;

    Boss(String name, Weapon weapon, List<String> skills) {
        super(name, weapon);
        this.skills = skills;
    }

    void learn(String skill) {
        skills.add(skill);
    }

    /** Bản sao của trùm cũng phải là trùm. */
    @Override
    Boss copy() {
        throw new UnsupportedOperationException("TODO 3");
    }

    @Override
    public String toString() {
        return super.toString() + " " + skills;
    }
}

/** Kho các con mẫu, tạo quái vật mới theo tên. */
class MonsterRegistry {
    private final Map<String, Monster> prototypes = new HashMap<>();

    /** Cất một con mẫu. Sau này ai sửa monster thì con mẫu trong kho không được đổi theo. */
    void register(String key, Monster monster) {
        throw new UnsupportedOperationException("TODO 4");
    }

    /** Trả về một bản sao của con mẫu. Không có mẫu này thì ném IllegalArgumentException. */
    Monster spawn(String key) {
        throw new UnsupportedOperationException("TODO 5");
    }
}
