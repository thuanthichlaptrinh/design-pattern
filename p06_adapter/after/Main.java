package p06_adapter.after;

public class Main {
    public static void main(String[] args) {
        CheckoutService checkout = new CheckoutService(new FastPayAdapter(new FastPaySdk()));
        checkout.checkout("DH01", 150_000);
        checkout.checkout("DH02", 99_000_000);
    }
}

/** Target: interface do ứng dụng tự đặt ra theo nhu cầu của mình. */
interface PaymentGateway {
    void pay(String orderId, long amountVnd);
}

class PaymentException extends RuntimeException {
    PaymentException(String message) {
        super(message);
    }
}

/** Client: chỉ biết PaymentGateway. */
class CheckoutService {
    private final PaymentGateway gateway;

    CheckoutService(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    void checkout(String orderId, long amount) {
        try {
            gateway.pay(orderId, amount);
            System.out.println(orderId + ": thành công");
        } catch (PaymentException e) {
            System.out.println(orderId + ": thất bại (" + e.getMessage() + ")");
        }
    }
}

/** Adapter: phiên dịch lời gọi, dữ liệu và cách báo lỗi. */
class FastPayAdapter implements PaymentGateway {
    private final FastPaySdk sdk;

    FastPayAdapter(FastPaySdk sdk) {
        this.sdk = sdk;
    }

    public void pay(String orderId, long amountVnd) {
        int code = sdk.makeTransaction(String.valueOf(amountVnd), "VND", orderId);
        if (code != 0) {
            throw new PaymentException("FastPay từ chối, mã " + code);
        }
    }
}

/** Adaptee: giả lập thư viện của đối tác, coi như bạn không sửa được. */
class FastPaySdk {
    int makeTransaction(String amount, String currency, String reference) {
        return Long.parseLong(amount) <= 50_000_000 ? 0 : 51;
    }
}
