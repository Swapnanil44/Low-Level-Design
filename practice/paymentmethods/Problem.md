# Design Payment Methods

**Difficulty:** Medium · **Topics:** inheritance, abstract classes, polymorphism

Design a payment processing model for three methods: **Card**, **UPI** and **Wallet**. Every payment has a reference and a charge amount, and every payment can report its processing fee, merchant settlement and receipt. **What changes from one method to another is the fee calculation.**

The provided `PaymentGateway` class supports these operations:

| Member | Behaviour |
|---|---|
| `PaymentGateway()` | Creates a gateway with no payments recorded. |
| `int addCard(String reference, double amount)` | Records a card payment and returns the index it was stored at. |
| `int addUpi(String reference, double amount)` | Records a UPI payment and returns the index it was stored at. |
| `int addWallet(String reference, double amount)` | Records a wallet payment and returns the index it was stored at. |
| `double fee(int index)` | Returns the processing fee for the payment at `index` (rules below). |
| `double settlement(int index)` | Returns the amount the merchant receives: the amount less the fee. |
| `String receipt(int index)` | Returns `"<reference> (<method>): charged $<amount>, fee $<fee>, settled $<settlement>"`, where the method is `Card`, `UPI` or `Wallet` and every monetary value displays **exactly two decimal places**. |
| `double totalFees()` | Returns the sum of every payment's **full-precision** fee. |

Fee rules:

| Method | Fee |
|---|---|
| Card | 2% of the amount |
| UPI | free |
| Wallet | 1% of the amount, but **never more than 10** |

Indices are assigned in insertion order starting at 0. Adding a fourth payment method later must not require changing `receipt`, `settlement` or `totalFees`.

**Your task** is to implement the abstract `Payment` base class and the concrete `CardPayment`, `UpiPayment` and `WalletPayment` subclasses. Do not modify the provided `PaymentGateway` class. Keep shared settlement and receipt behaviour on the base class, and put each fee rule inside its own subclass.

## Examples

### Example 1
```
Input:
operations = ["PaymentGateway","addCard","addUpi","receipt","receipt","totalFees"]
args       = [[],["ORD-1",1000],["ORD-2",500],[0],[1],[]]

Output:
[null,0,1,
 "ORD-1 (Card): charged $1000.00, fee $20.00, settled $980.00",
 "ORD-2 (UPI): charged $500.00, fee $0.00, settled $500.00",
 20.0]
```
**Explanation:** The Card payment is stored at index 0 and charges a fee of 1000 × 2% = 20, leaving a settlement of 980. The UPI payment is stored at index 1, charges no fee, and settles the full 500. Together, the two payments produce 20.0 in fees.

### Example 2
```
Input:
operations = ["PaymentGateway","addWallet","fee","settlement","totalFees"]
args       = [[],["ORD-3",2000],[0],[0],[]]

Output:
[null,0,10.0,1990.0,10.0]
```
**Explanation:** The uncapped Wallet fee would be 2000 × 1% = 20. Because Wallet fees can't exceed 10, the actual fee is 10 and the merchant receives 1990.

## Constraints
- `1 <= reference.length <= 40`
- `0 <= amount <= 10^6`
- `index` always refers to a payment that has been recorded.
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Inheritance** | A base payment type holds the reference and amount and declares the fee calculation, with card, UPI and wallet subtypes supplying their own rule. | (heavily) `PaymentGateway` branches on a stored method flag, or uses an `if`/`switch` over payment kind instead of delegating to the payment. |
| **Rule containment** | Each fee rule, including the wallet cap, lives entirely inside its own subtype, and settlement is derived from amount and fee rather than recomputed per method. | The cap leaks into the gateway or into a sibling subtype, or a fee rule is duplicated. |
| **Structure and naming** | The receipt line is built once on the base type, rates are named rather than repeated as bare numbers, and the gateway stores payment objects rather than parallel arrays. | It prints to stdout, or keeps a running fee total in a field that can drift from the stored payments. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Define an abstract Payment class that stores the reference, method,
// and amount; declares fee(); and implements settlement() and receipt().
//
// Implement CardPayment, UpiPayment, and WalletPayment as subclasses.
// PaymentGateway is provided. Do not modify it.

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

/**
 * Your PaymentGateway object will be instantiated and called as such:
 * PaymentGateway obj = new PaymentGateway();
 * int param_1 = obj.addCard(reference, amount);
 * int param_2 = obj.addUpi(reference, amount);
 * int param_3 = obj.addWallet(reference, amount);
 * double param_4 = obj.fee(index);
 * double param_5 = obj.settlement(index);
 * String param_6 = obj.receipt(index);
 * double param_7 = obj.totalFees();
 */
```

---
## Check your answer
Put your code in [`code/PaymentGateway.java`](code/PaymentGateway.java). Keep its first lines, `package paymentmethods.code;` and the `java.util` imports that the judge adds for you, and write `Payment` and its three subclasses above `PaymentGateway` in the same file. Then run:
```bash
practice/test.sh paymentmethods
```
Try it yourself first, then compare with the [solution](Solution.md).
