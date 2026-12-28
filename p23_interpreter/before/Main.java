package p23_interpreter.before;

public class Main {
    public static void main(String[] args) {
        PromotionRules rules = new PromotionRules();
        System.out.println("An: " + rules.matches("HÈ", 20, true, 100));
        System.out.println("Bình: " + rules.matches("HÈ", 25, false, 300));
        System.out.println("Chi: " + rules.matches("TẾT", 16, false, 900));
    }
}

class PromotionRules {
    boolean matches(String promotion, int age, boolean vip, int total) {
        if (promotion.equals("HÈ")) {
            return age >= 18 && (vip || total >= 500);
        } else if (promotion.equals("TẾT")) {
            return total >= 800;
        } else {
            throw new IllegalArgumentException("Không có khuyến mãi: " + promotion);
        }
    }
}
