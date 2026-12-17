# 2. Abstraction

[← 1. Encapsulation](01-encapsulation.md) · [Overview](../README.md) · **Next:** [3. Inheritance →](03-inheritance.md)

---

## Concept
- **Abstraction** means showing **what** an object does and hiding **how** it does it. The caller works with a simple idea ("pay this amount for this ride") and never sees the details.
- **App analogy:** in the app you tap **Pay**. You don't see the card being tokenised, the request to the bank or the retries. The same way, a car driver uses a steering wheel and pedals, not the fuel-injection system.
- In Java you build abstractions with **interfaces** and **abstract classes** (the tools from [Building Blocks §4](../../buildingblocks/docs/04-interface.md) and [§5](../../buildingblocks/docs/05-abstract-class.md)), plus **`private` helper methods** that hide the steps.
- Abstraction exists at every level:
  - a **method** name hides its body (`distanceTo` hides the formula);
  - a **class** hides its private helpers (`CardPayment` hides `callGateway`);
  - an **interface** hides even *which class* is doing the work (`PaymentMethod`).

## Implement: `PaymentMethod.java`
```java
public interface PaymentMethod {
    boolean pay(String rideId, double amount);   // WHAT: "take this much money for this ride"
}
```
One method, phrased in the **caller's** language. It says nothing about wallets, cards or banks.

## Implement: the three payment methods
`WalletPayment.java`
```java
public class WalletPayment implements PaymentMethod {
    private final Wallet wallet;

    public WalletPayment(Wallet wallet) {
        this.wallet = wallet;
    }

    @Override
    public boolean pay(String rideId, double amount) {
        if (!wallet.debit(amount)) {
            System.out.println("  WALLET declined " + amount + " for " + rideId + " (balance " + wallet.getBalance() + ")");
            return false;
        }
        System.out.println("  WALLET paid " + amount + " for " + rideId + " (balance " + wallet.getBalance() + ")");
        return true;
    }
}
```
`CashPayment.java`
```java
public class CashPayment implements PaymentMethod {
    @Override
    public boolean pay(String rideId, double amount) {
        System.out.println("  CASH: driver collects " + amount + " for " + rideId);
        return true;
    }
}
```
`CardPayment.java`: the complicated one. All the complexity sits in `private` methods.
```java
public class CardPayment implements PaymentMethod {
    private static int nextTxn = 5001;

    private final String cardNumber;

    public CardPayment(String cardNumber) {
        if (!cardNumber.matches("\\d{16}")) {
            throw new IllegalArgumentException("Card number must be 16 digits");
        }
        this.cardNumber = cardNumber;
    }

    @Override
    public boolean pay(String rideId, double amount) {
        String token = tokenise();
        String txnId = callGateway(token, amount);
        System.out.println("  CARD " + masked() + " charged " + amount + " for " + rideId + " (" + txnId + ")");
        return true;
    }

    // ---- the HOW: hidden from every caller ----
    private String tokenise() {
        return "tok_" + cardNumber.substring(12);     // real code: never keep raw card numbers around
    }

    private String callGateway(String token, double amount) {
        // real code: HTTPS call, 3-D Secure OTP, retries on timeout, error-code mapping ...
        return "TXN" + nextTxn++;
    }

    private String masked() {
        return "**** " + cardNumber.substring(12);
    }
}
```

## Try it
```java
Wallet ashaWallet = new Wallet(300);
PaymentMethod p = new WalletPayment(ashaWallet);
p.pay("R1", 100);        //   WALLET paid 100.0 for R1 (balance 200.0)

p = new CardPayment("4111222233334444");
p.pay("R1", 100);        //   CARD **** 4444 charged 100.0 for R1 (TXN5001)

// p.tokenise();                                  // compile error: cannot find symbol (PaymentMethod has no tokenise)
// new CardPayment("4111222233334444").masked();  // compile error: masked() has private access in CardPayment
```
The code that calls `pay` is identical for every payment method. It can't even see the card steps, so it can't depend on them.

## Plug it into `Ride`
`Ride.complete` now takes the **interface** (the full version, with the fare, is in [§4](04-polymorphism.md)):
```java
public boolean complete(PaymentMethod payment) {
    requireStatus(RideStatus.STARTED, "complete");
    // ... work out the amount (§4) ...
    if (!payment.pay(id, amount)) {      // Ride doesn't know, or care, which kind of payment this is
        return false;                    // stays STARTED, so the rider can try another method
    }
    status = RideStatus.COMPLETED;
    return true;
}
```
Adding `UpiPayment` later means writing **one new class**. `Ride` doesn't change.

## Abstraction vs Encapsulation (the most-confused pair in interviews)
| | Abstraction | Encapsulation |
|---|---|---|
| Hides | **complexity**: how the work is done | **data**: the object's internal state |
| Question it answers | "What should the caller **see**?" | "Who is allowed to **touch** this data?" |
| Point of view | Outside: designing the public face | Inside: protecting the implementation |
| Java tools | interfaces, abstract classes, method signatures | `private` fields, validating methods, `final`, immutability |
| In this app | `PaymentMethod.pay()` hides tokenising and the gateway | `Wallet.balance` changes only through `debit`/`topUp` |

They work **together**. `CardPayment` uses both: the `PaymentMethod` interface is the abstraction, and the `private cardNumber` with `private` helpers is the encapsulation.

**Interview one-liner:**
> *"Abstraction hides **complexity**: the caller sees `pay(rideId, amount)` and not the bank calls behind it. Encapsulation hides **data**: the wallet's balance can only change through `debit` and `topUp`, which check the rules."*

## A good abstraction doesn't leak
```java
// ❌ A leaky abstraction
public interface PaymentMethod {
    boolean pay(String rideId, double amount);
    String getCardNumber();          // what does CashPayment return? null?
    int getGatewayTimeoutMs();       // a card detail, forced on every payment type
}
```
Once the interface exposes *how*, callers start depending on it, and every implementer has to answer questions that don't apply to it. Keep an interface about what the **caller needs**, and nothing more.

## Interview gotchas
- **Can you have abstraction without an interface or an abstract class?** Yes. Any class with clear public methods and private details is an abstraction. An interface is the strongest form, because the caller doesn't even know which class does the work.
- **Interface or abstract class for abstraction?** See [Building Blocks §6](../../buildingblocks/docs/06-interface-vs-abstract-class.md): CAN-DO across unrelated classes → interface; IS-A family sharing state → abstract class. ([§3](03-inheritance.md) below uses an abstract class.)
- **"Program to an interface, not an implementation."** Declare variables with the abstract type: `PaymentMethod p = new CardPayment(..)`, `List<Ride> rides = new ArrayList<>()`. Then you can swap the implementation without touching the code that uses it.

## ❌ Next problem
The app's fleet has three kinds of vehicles: **Bike**, **Auto** and **Car**. Written separately, they look like this:
```java
public class Bike {
    private final String regNumber;
    private final String driverName;
    private final int seats = 1;
    // getters, describe() ...
}
public class Auto {
    private final String regNumber;      // same again
    private final String driverName;     // same again
    private final int seats = 3;
    // same getters, same describe() ...
}
public class Car {
    // same again, plus a model name
}
```
Fixing a bug in `describe()` means fixing it three times. And `Ride` would need `accept(Bike)`, `accept(Auto)` and `accept(Car)`, because the three classes have **no common type**.

---

**Next:** [3. Inheritance →](03-inheritance.md)
