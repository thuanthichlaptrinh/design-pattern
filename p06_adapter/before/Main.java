package p06_adapter.before;

public class Main {
    public static void main(String[] args) {
        CheckoutService checkout = new CheckoutService();
        checkout.checkout("DH01", 150_000);
        checkout.checkout("DH02", 99_000_000);
    }
}

class CheckoutService {
    private final FastPaySdk sdk = new FastPaySdk();

    void checkout(String orderId, long amount) {
        int code = sdk.makeTransaction(String.valueOf(amount), "VND", orderId);
        if (code == 0) {
            System.out.println(orderId + ": thành công");
        } else {
            System.out.println(orderId + ": thất bại (FastPay từ chối, mã " + code + ")");
        }
    }
}

/** Giả lập thư viện của đối tác, coi như bạn không sửa được. */
class FastPaySdk {
    int makeTransaction(String amount, String currency, String reference) {
        return Long.parseLong(amount) <= 50_000_000 ? 0 : 51;
    }
}
