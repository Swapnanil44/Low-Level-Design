package paymentmethods.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design Payment Methods. Run from anywhere:  practice/test.sh paymentmethods */
public class PaymentGatewayTest {
    private static final List<Class<?>> SUBCLASSES = List.of(CardPayment.class, UpiPayment.class, WalletPayment.class);

    public static void main(String[] args) {
        System.out.println("Design Payment Methods");

        section("Examples from the problem");
        test("Example 1: a card and a UPI payment", () -> {
            PaymentGateway gateway = new PaymentGateway();
            eq(0, gateway.addCard("ORD-1", 1000));
            eq(1, gateway.addUpi("ORD-2", 500));
            eq("ORD-1 (Card): charged $1000.00, fee $20.00, settled $980.00", gateway.receipt(0));
            eq("ORD-2 (UPI): charged $500.00, fee $0.00, settled $500.00", gateway.receipt(1));
            near(20.0, gateway.totalFees());
        });
        test("Example 2: a capped wallet payment", () -> {
            PaymentGateway gateway = new PaymentGateway();
            eq(0, gateway.addWallet("ORD-3", 2000));
            near(10.0, gateway.fee(0));
            near(1990.0, gateway.settlement(0));
            near(10.0, gateway.totalFees());
        });

        section("Fee rules, one payment type at a time");
        test("Card: 2% of the amount", () -> {
            near(20.0, new CardPayment("C", 1000).fee());
            near(0.5, new CardPayment("C", 25).fee());
            near(20000.0, new CardPayment("C", 1_000_000).fee());   // no cap on cards
        });
        test("UPI: always free", () -> {
            near(0.0, new UpiPayment("U", 500).fee());
            near(0.0, new UpiPayment("U", 1_000_000).fee());
        });
        test("Wallet: 1% below the cap (500 pays 5)", () -> {
            near(5.0, new WalletPayment("W", 500).fee());
            near(9.99, new WalletPayment("W", 999).fee());
        });
        test("Wallet: exactly at the cap (1000 pays 10)", () -> {
            near(10.0, new WalletPayment("W", 1000).fee());
        });
        test("Wallet: capped at 10 above it (5000 pays 10, not 50)", () -> {
            near(10.0, new WalletPayment("W", 5000).fee());
            near(10.0, new WalletPayment("W", 1_000_000).fee());
        });
        test("a zero amount has a zero fee for every method", () -> {
            near(0.0, new CardPayment("Z", 0).fee());
            near(0.0, new UpiPayment("Z", 0).fee());
            near(0.0, new WalletPayment("Z", 0).fee());
        });

        section("Settlement and receipts");
        test("settlement is the amount less the fee, for every method", () -> {
            near(4900.0, new CardPayment("S", 5000).settlement());
            near(5000.0, new UpiPayment("S", 5000).settlement());
            near(4990.0, new WalletPayment("S", 5000).settlement());
            near(495.0, new WalletPayment("S", 500).settlement());
        });
        test("each method names itself in the receipt: Card, UPI, Wallet", () -> {
            eq("A (Card): charged $5000.00, fee $100.00, settled $4900.00", new CardPayment("A", 5000).receipt());
            eq("B (UPI): charged $5000.00, fee $0.00, settled $5000.00", new UpiPayment("B", 5000).receipt());
            eq("C (Wallet): charged $5000.00, fee $10.00, settled $4990.00", new WalletPayment("C", 5000).receipt());
        });
        test("amounts with cents show two decimal places", () -> {
            eq("ORD-9 (Card): charged $12.50, fee $0.25, settled $12.25", new CardPayment("ORD-9", 12.5).receipt());
        });
        test("large amounts print without thousand separators", () -> {
            eq("BIG (UPI): charged $1000000.00, fee $0.00, settled $1000000.00", new UpiPayment("BIG", 1_000_000).receipt());
        });
        test("same receipt on a machine with a German locale", () -> {
            Locale original = Locale.getDefault();
            Locale.setDefault(Locale.GERMANY);
            try {
                eq("ORD-1 (Card): charged $1000.00, fee $20.00, settled $980.00", new CardPayment("ORD-1", 1000).receipt());
            } finally {
                Locale.setDefault(original);
            }
        });

        section("Gateway");
        test("indices follow insertion order across all three methods", () -> {
            PaymentGateway gateway = new PaymentGateway();
            eq(0, gateway.addWallet("W1", 100));
            eq(1, gateway.addCard("C1", 100));
            eq(2, gateway.addUpi("U1", 100));
            eq(3, gateway.addCard("C2", 300));
            near(1.0, gateway.fee(0));
            near(2.0, gateway.fee(1));
            near(0.0, gateway.fee(2));
            near(6.0, gateway.fee(3));
        });
        test("an empty gateway has no fees", () -> {
            near(0.0, new PaymentGateway().totalFees());
        });
        test("totalFees adds full-precision fees, not the rounded ones", () -> {
            PaymentGateway gateway = new PaymentGateway();
            gateway.addCard("A", 0.25);    // fee 0.005, shown as $0.01
            gateway.addCard("B", 0.25);
            gateway.addCard("C", 0.25);
            near(0.015, gateway.totalFees());   // rounding each first would give 0.03
        });
        test("totalFees mixes every rule, cap included", () -> {
            PaymentGateway gateway = new PaymentGateway();
            gateway.addCard("A", 1000);     // 20
            gateway.addUpi("B", 1000);      // 0
            gateway.addWallet("C", 500);    // 5
            gateway.addWallet("D", 9000);   // 10 (capped)
            near(35.0, gateway.totalFees());
        });
        test("two gateways are independent", () -> {
            PaymentGateway a = new PaymentGateway();
            PaymentGateway b = new PaymentGateway();
            a.addCard("A", 1000);
            eq(0, b.addCard("B", 50));
            near(20.0, a.totalFees());
            near(1.0, b.totalFees());
        });

        section("Design (from the grading criteria)");
        test("Payment is abstract and declares an abstract fee()", () -> {
            isTrue(Modifier.isAbstract(Payment.class.getModifiers()), "Payment should be abstract");
            Method fee = method(Payment.class, "fee");
            isTrue(fee != null && Modifier.isAbstract(fee.getModifiers()), "Payment should declare abstract fee()");
        });
        test("Card, UPI and Wallet payments extend Payment and each supply fee()", () -> {
            for (Class<?> c : SUBCLASSES) {
                isTrue(c.getSuperclass() == Payment.class, c.getSimpleName() + " should extend Payment");
                isTrue(!Modifier.isAbstract(c.getModifiers()), c.getSimpleName() + " should be concrete");
                isTrue(method(c, "fee") != null, c.getSimpleName() + " should implement its own fee()");
            }
        });
        test("settlement and receipt are written once, on Payment, and not overridden", () -> {
            for (String name : List.of("settlement", "receipt")) {
                Method m = method(Payment.class, name);
                isTrue(m != null && !Modifier.isAbstract(m.getModifiers()), "Payment should implement " + name + "()");
                for (Class<?> c : SUBCLASSES) {
                    isTrue(method(c, name) == null, c.getSimpleName() + " should not override " + name + "()");
                }
            }
        });
        test("Payment holds the reference, method and amount; subclasses add no state", () -> {
            eq(2, instanceFields(Payment.class, String.class).size());
            eq(1, instanceFields(Payment.class, double.class).size());
            List<String> extra = new ArrayList<>();
            for (Class<?> c : SUBCLASSES) {
                for (Field f : c.getDeclaredFields()) {
                    if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) extra.add(c.getSimpleName() + "." + f.getName());
                }
            }
            isTrue(extra.isEmpty(), "subclasses should only add a fee rule, but found fields " + extra);
        });
        test("no public fields anywhere in the hierarchy", () -> {
            List<String> open = new ArrayList<>();
            for (Class<?> c : List.of(Payment.class, CardPayment.class, UpiPayment.class, WalletPayment.class)) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isPublic(f.getModifiers())) open.add(c.getSimpleName() + "." + f.getName());
                }
            }
            isTrue(open.isEmpty(), "found public fields " + open);
        });
        test("PaymentGateway is unchanged: it holds only a List of Payment (no running total)", () -> {
            List<String> fields = new ArrayList<>();
            for (Field f : PaymentGateway.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(f.getGenericType().getTypeName().replaceAll("[\\w.]*\\.", "") + " " + f.getName());
            }
            eq(List.of("List<Payment> payments"), fields);
        });
        test("PaymentGateway is unchanged: only its seven methods", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : PaymentGateway.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("addCard", "addUpi", "addWallet", "fee", "receipt", "settlement", "totalFees")), methods);
        });
        test("no shared mutable static state (rates must be final)", () -> {
            List<String> statics = new ArrayList<>();
            for (Class<?> c : List.of(Payment.class, CardPayment.class, UpiPayment.class, WalletPayment.class, PaymentGateway.class)) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                PaymentGateway gateway = new PaymentGateway();
                gateway.addCard("A", 100);
                gateway.addUpi("B", 100);
                gateway.addWallet("C", 5000);
                for (int i = 0; i < 3; i++) {
                    gateway.fee(i);
                    gateway.settlement(i);
                    gateway.receipt(i);
                }
                gateway.totalFees();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    /** The no-argument method with this name declared directly on the class, or null. */
    private static Method method(Class<?> c, String name) {
        for (Method m : c.getDeclaredMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == 0 && !m.isSynthetic()) return m;
        }
        return null;
    }
}
