# 1. Encapsulation

[Overview](../README.md) · **Next:** [2. Abstraction →](02-abstraction.md)

---

## Concept
- **Encapsulation** means **bundling** data with the methods that work on it, and **protecting** that data so the object is never in an invalid state.
- The rules that must *always* be true for an object are called its **invariants**. "A wallet's balance is never negative" is one. Encapsulation is how an object keeps its invariants: nobody outside can break them, because nobody outside can touch the data directly.
- **Data hiding** (`private`) is the *tool*. Encapsulation is the *goal*.
- **App analogy:** you can't open the app's database and edit your wallet balance. You tap "Add money" or take a ride, and the app checks every change.

You already used the tool in [Building Blocks §3](../../buildingblocks/docs/03-access-modifiers.md) (`private balance` in `Account`). This section goes further: an invariant that spans **several fields**, a **state machine**, **immutable** objects, and why getters and setters on their own are *not* encapsulation.

## Start naive: what goes wrong
```java
public class Wallet {
    public double balance;
}

public class Ride {
    public String status;
    public String driverName;
}
```
```java
wallet.balance = -500;            // negative money
ride.status = "COMPLETED";        // completed, but no driver ever accepted it
ride.status = "COMPLETD";         // a typo: now the ride is in a status that doesn't exist
ride.driverName = null;           // an ACCEPTED ride with no driver
```
Every line compiles. The rules this code should enforce, but doesn't:
1. A wallet balance is never negative.
2. A ride's status is one of a **fixed set** of values.
3. A ride moves only along **allowed steps**: you can't start a ride nobody accepted, and you can't cancel a finished one.
4. Once a ride is accepted, it **has a driver**.

Let's fix them one at a time.

## Step 1: `RideStatus.java`, a fixed set of values (fixes rule 2)
```java
public enum RideStatus {
    REQUESTED, ACCEPTED, STARTED, COMPLETED, CANCELLED
}
```
A `String` status accepts any text. An `enum` accepts only these five values, so `RideStatus.COMPLETD` is a **compile error** instead of a bug in production.

The allowed steps (rule 3) form a **state machine**:
```
REQUESTED ──accept()──▶ ACCEPTED ──start()──▶ STARTED ──complete()──▶ COMPLETED
    │                       │
    └──────cancel()─────────┴──────────▶ CANCELLED
```

## Step 2: `Wallet.java` (fixes rule 1)
```java
public class Wallet {
    private double balance;

    public Wallet(double openingBalance) {
        if (openingBalance < 0) throw new IllegalArgumentException("Opening balance cannot be negative");
        this.balance = openingBalance;
    }

    public double getBalance() { return balance; }

    public void topUp(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Top-up must be positive");
        balance += amount;
    }

    public boolean debit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Debit must be positive");
        if (amount > balance) return false;          // not enough money: refuse, don't go negative
        balance -= amount;
        return true;
    }
}
```
Notice there is **no `setBalance`**. Every change goes through a method named after a real action (`topUp`, `debit`), and each one checks the rules first.

### Getters and setters are not encapsulation
A common beginner design is "make every field `private` and generate a getter and setter for each". Compare:
```java
// ASK style: the caller does the wallet's job, and EVERY caller must remember the rules
if (wallet.getBalance() >= fare) {
    wallet.setBalance(wallet.getBalance() - fare);
}
wallet.setBalance(-500);                   // ...and nothing stops the caller who forgot

// TELL style: the wallet enforces its own rules, in one place
boolean paid = wallet.debit(fare);
```
- A public setter with no checks is a public field with extra typing. The field is `private`, but the data isn't protected.
- **Tell, don't ask:** tell an object what you want (`debit(fare)`) instead of reading its data, deciding for it, and writing the result back.
- Add a setter only when the value really may change to *any* valid value, and validate inside it.

## Step 3: `Location.java`, an immutable class
The safest object is one that **can't change at all** after it's created. Then no invariant can ever be broken.
```java
public final class Location {                    // final: no subclass can add mutable state
    private final String name;
    private final double x;                      // km east of the city centre
    private final double y;                      // km north of the city centre

    public Location(String name, double x, double y) {
        this.name = name;
        this.x = x;
        this.y = y;
    }

    public String getName() { return name; }

    public double distanceTo(Location other) {
        return Math.hypot(other.x - x, other.y - y);   // straight-line distance in km
    }

    @Override
    public String toString() {
        return name;
    }
}
```
**Recipe for an immutable class**
1. Make every field `private final`.
2. Don't write setters.
3. Make the class `final`, so a subclass can't add setters or override methods.
4. If a field holds a **mutable** object (a `List`, an array, a `Date`), copy it on the way in and hand out a copy or a read-only view on the way out. `Location` has no such fields. `RideHistory` in [§3](03-inheritance.md) uses a read-only view.
5. To "change" it, return a **new** object, the way `"abc".toUpperCase()` returns a new `String` and leaves the original alone.

Why bother? An immutable object is safe to share between rides and between threads, can't be corrupted by a caller, and works well as a `HashMap` key. `String`, `Integer` and `LocalDate` are all immutable.

> **Java 16+ shortcut:** `public record Location(String name, double x, double y) {}` produces private final fields, the constructor, `equals`, `hashCode` and `toString` for you. We write it by hand here so you can see the rules. (Accessors on a record are `name()`, not `getName()`.)

## Step 4: `Ride.java` (v1), a state machine guarded by methods (fixes rules 3 and 4)
```java
public class Ride {
    private static int nextId = 1;

    private final String id;
    private final String riderName;
    private final Location pickup;
    private final Location drop;

    private RideStatus status = RideStatus.REQUESTED;
    private String driverName;                          // null until a driver accepts

    public Ride(String riderName, Location pickup, Location drop) {
        this.id = "R" + nextId++;
        this.riderName = riderName;
        this.pickup = pickup;
        this.drop = drop;
    }

    public String getId()         { return id; }
    public RideStatus getStatus() { return status; }

    public void accept(String driverName) {
        requireStatus(RideStatus.REQUESTED, "accept");
        this.driverName = driverName;                   // driver and status change TOGETHER
        status = RideStatus.ACCEPTED;
    }

    public void start() {
        requireStatus(RideStatus.ACCEPTED, "start");
        status = RideStatus.STARTED;
    }

    public void complete() {
        requireStatus(RideStatus.STARTED, "complete");
        status = RideStatus.COMPLETED;
    }

    public void cancel() {
        if (status != RideStatus.REQUESTED && status != RideStatus.ACCEPTED) {
            throw new IllegalStateException("Cannot cancel ride " + id + " when it is " + status);
        }
        status = RideStatus.CANCELLED;
    }

    private void requireStatus(RideStatus expected, String action) {
        if (status != expected) {
            throw new IllegalStateException("Cannot " + action + " ride " + id + " when it is " + status);
        }
    }

    @Override
    public String toString() {
        return id + " " + riderName + ": " + pickup + " -> " + drop + " by " + driverName + ", " + status;
    }
}
```
```java
Location home = new Location("Home", 0, 0);
Location office = new Location("Office", 6, 8);

Ride ride = new Ride("Asha", home, office);
// ride.start();          // IllegalStateException: Cannot start ride R1 when it is REQUESTED
ride.accept("Ravi");
ride.start();
ride.complete();
// ride.cancel();         // IllegalStateException: Cannot cancel ride R1 when it is COMPLETED
// ride.status = ...;     // compile error: status has private access in Ride
System.out.println(ride); // R1 Asha: Home -> Office by Ravi, COMPLETED
```

## Why each choice was made
| Member | Choice | Reason |
|---|---|---|
| `status` | `private`, no setter | It may only move along the arrows of the state machine |
| `accept(driverName)` | sets the driver **and** the status in one method | Two fields that must agree are changed together, so they can never disagree |
| `requireStatus` | `private` helper | The rule check is written once; outsiders don't need it |
| `id`, `pickup`, `drop` | `private final` | Fixed for the life of the ride |
| `Location` | immutable | Shared by many rides; nobody can move "Home" by accident |

## Interview gotchas
- **Encapsulation vs data hiding?** Data hiding is making fields `private`. Encapsulation is the bigger idea: keep the data and the rules together so the object is always valid.
- **Is a class with private fields and a public getter and setter for every field encapsulated?** Barely. The data is hidden, but no rule is enforced.
- **Can a getter break encapsulation?** Yes, if it returns a mutable internal object (a `List`, an array). Callers can change your state through it. Return a copy or `Collections.unmodifiableList(..)` ([Building Blocks §3](../../buildingblocks/docs/03-access-modifiers.md)).
- **`private` is per class, not per object.** Inside `Wallet`, a method can read `other.balance` of a *different* `Wallet` object. That compiles.
- **Benefits:** the rules live in one place; you can change the inside (say `double` → `long` paise) without breaking callers; bugs are easier to find because only a few methods can change the data.

## ❌ Next problem
When a ride ends, the rider must pay. Asha pays from her **wallet**, Ravi pays **cash**, and corporate riders use a **card**. Card payments are complicated: tokenise the card number, call the bank's gateway, handle a one-time password, retry on timeout. The first attempt puts all of it inside `Ride`:
```java
public void complete(String method, Wallet wallet, String cardNumber) {
    if (method.equals("WALLET")) {
        // debit the wallet, handle "not enough money"
    } else if (method.equals("CASH")) {
        // tell the driver to collect cash
    } else if (method.equals("CARD")) {
        // check it's 16 digits, tokenise it, call the gateway over HTTPS,
        // handle the OTP, retry on timeout, map 20 bank error codes ...
    }
}
```
`Ride` is now an expert in payments, half the parameters are unused in each call, and adding UPI means editing `Ride` again.

---

**Next:** [2. Abstraction →](02-abstraction.md)
