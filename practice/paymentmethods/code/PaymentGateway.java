package paymentmethods.code;

import java.util.ArrayList;
import java.util.List;

abstract class Payment {
    private final String reference;
    private final String method;
    protected final double amount;

    protected Payment(String reference, String method, double amount) {
        this.reference = reference;
        this.method = method;
        this.amount = amount;
    }

    public abstract double fee();

    public double settlement() {
        return amount - fee();
    }

    public String receipt() {
        return String.format(java.util.Locale.US,
            "%s (%s): charged $%.2f, fee $%.2f, settled $%.2f",
            reference, method, amount, fee(), settlement());
    }
}

class CardPayment extends Payment {
    private static final double RATE = 0.02;

    CardPayment(String reference, double amount) {
        super(reference, "Card", amount);
    }

    @Override
    public double fee() {
        return amount * RATE;
    }
}

class UpiPayment extends Payment {
    UpiPayment(String reference, double amount) {
        super(reference, "UPI", amount);
    }

    @Override
    public double fee() {
        return 0.0;
    }
}

class WalletPayment extends Payment {
    private static final double RATE = 0.01;
    private static final double MAX_FEE = 10;

    WalletPayment(String reference, double amount) {
        super(reference, "Wallet", amount);
    }

    @Override
    public double fee() {
        return Math.min(amount * RATE, MAX_FEE);
    }
}

class PaymentGateway {
    private final List<Payment> payments = new ArrayList<>();

    public PaymentGateway() {
    }

    public int addCard(String reference, double amount) {
        payments.add(new CardPayment(reference, amount));
        return payments.size() - 1;
    }

    public int addUpi(String reference, double amount) {
        payments.add(new UpiPayment(reference, amount));
        return payments.size() - 1;
    }

    public int addWallet(String reference, double amount) {
        payments.add(new WalletPayment(reference, amount));
        return payments.size() - 1;
    }

    public double fee(int index) {
        return payments.get(index).fee();
    }

    public double settlement(int index) {
        return payments.get(index).settlement();
    }

    public String receipt(int index) {
        return payments.get(index).receipt();
    }

    public double totalFees() {
        double total = 0;
        for (Payment payment : payments) {
            total += payment.fee();
        }
        return total;
    }
}
