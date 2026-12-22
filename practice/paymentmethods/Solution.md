# Design Payment Methods: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
This problem has a natural **IS-A** relationship: a Card payment, a UPI payment and a Wallet payment are all payments. Each one has a reference and an amount, and each can produce a fee, a settlement and a receipt. **Only the fee rule changes** between methods.

That gives a clean inheritance boundary. The base `Payment` class owns the **common state and reusable behaviour**. Each subclass supplies only the **calculation that makes its method different**.

## Shared workflow, different fees
| Method | Fee rule | Fee on a charge of 5000 |
|---|---|---|
| Card | 2% of the amount | 100.00 |
| UPI | No processing fee | 0.00 |
| Wallet | 1% of the amount, capped at 10 | 10.00 |

The Wallet rule needs one extra step. A charge of 500 produces a fee of 5, which is below the cap. A charge of 5000 would produce 50, so the cap reduces the actual fee to 10.

```mermaid
classDiagram
    class Payment {
        <<abstract>>
        -String reference
        -String method
        #double amount
        #Payment(String reference, String method, double amount)
        +fee()* double
        +settlement() double
        +receipt() String
    }
    class CardPayment {
        -double RATE$ = 0.02
        +fee() double
    }
    class UpiPayment {
        +fee() double
    }
    class WalletPayment {
        -double RATE$ = 0.01
        -double MAX_FEE$ = 10
        +fee() double
    }
    class PaymentGateway {
        -List~Payment~ payments
        +addCard(String reference, double amount) int
        +addUpi(String reference, double amount) int
        +addWallet(String reference, double amount) int
        +fee(int index) double
        +settlement(int index) double
        +receipt(int index) String
        +totalFees() double
    }
    Payment <|-- CardPayment
    Payment <|-- UpiPayment
    Payment <|-- WalletPayment
    PaymentGateway o-- "*" Payment : payments
```

`Payment` stores the reference, the method name and the amount. It declares `fee` without choosing a formula, then implements `settlement` and `receipt` **once** for every subclass. The calls to `fee()` inside those shared methods are polymorphic, so they automatically use the concrete payment's rule.

## Designing the hierarchy
- **Start with `Payment`.** Its constructor receives the reference, method name and amount. `fee` stays `abstract` because no single calculation works for every method. `settlement` subtracts the fee from the amount, and `receipt` formats those values into the required line.
- **Visibility follows need.** The amount is `protected` because every subclass's fee calculation needs it. The reference and method name stay `private`, because only the base class uses them, when building a receipt.
- **The concrete classes are intentionally small:**
  - `CardPayment` returns 2% of the amount.
  - `UpiPayment` returns 0.
  - `WalletPayment` returns the smaller of 1% of the amount and the fee cap of 10.
- **Name the rates and caps.** Constants such as `RATE` and `MAX_FEE` make each rule read like a business decision instead of unexplained arithmetic, and each one lives inside the subclass it belongs to.
- **The gateway only delegates.** The provided `PaymentGateway` stores a single list of `Payment` objects. Its `add` methods create concrete payment types, while its query and aggregation methods go through the base type. A new method, such as a bank transfer with a flat fee, would need a new subclass and an `add` method, but **no change** to `settlement`, `receipt` or `totalFees`.

**Display precision is not calculation precision.** Receipts show two decimal places, whereas `totalFees` adds the original numeric fees. Round only when creating display text. `String.format` follows the machine's locale, so `receipt` passes `Locale.US` to keep the decimal separator a `.`.

> This is the same shape as `PaymentMethod` in [Pillars §2](../../oop/pillars/docs/02-abstraction.md), with an abstract class instead of an interface: here the subclasses share state (reference, amount) and behaviour (settlement, receipt), which is exactly when an abstract class beats an interface.

## Code
[`code/PaymentGateway.java`](code/PaymentGateway.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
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
```

## Test it
[`code/PaymentGatewayTest.java`](code/PaymentGatewayTest.java) replays both examples, each fee rule on its own (including the wallet cap below, at and above 1000), settlements, receipts (including on a machine with a German locale), full-precision totals, and the design rules from the grading criteria:
```bash
practice/test.sh paymentmethods
```
