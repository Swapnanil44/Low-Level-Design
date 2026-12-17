# The Four Pillars of OOP in Java

## The scenario: a small ride-booking app

You'll build a small ride-booking app (think of a city taxi app) one step at a time. Each section starts with a **problem** in the current code, and the pillar from that section fixes it. That way you learn *why* each pillar exists, not only its definition.

This topic builds on [Building Blocks](../buildingblocks/README.md). There you learned the **tools**: classes, constructors, access modifiers, interfaces and abstract classes. Here you learn the four **ideas** those tools exist for.

| # | Pillar | Problem it solves in the app | What you build |
|---|--------|------------------------------|----------------|
| 1 | Encapsulation | Anyone can set a wallet to `-500` or mark a ride `COMPLETED` before a driver even accepted it | `RideStatus`, `Wallet`, `Location`, `Ride` (v1) |
| 2 | Abstraction | `Ride` has to know how card payments talk to a bank | `PaymentMethod`, `WalletPayment`, `CashPayment`, `CardPayment` |
| 3 | Inheritance | `Bike`, `Auto` and `Car` copy-paste the same fields and methods | `Vehicle`, `Bike`, `Auto`, `Car`, `LuxuryCar`, `RideHistory` |
| 4 | Polymorphism | Fare rules per vehicle turn into a fragile `if (vehicle instanceof ...)` chain | `Vehicle` (final), `Ride` (final) |
| 5 | Putting it together | Run a full day of rides | `RideApp` |
| 6 | How the pillars connect + rapid-fire Q&A | Last-minute revision | — |

### Final file layout
Every file in this topic starts with `package pillars;`. The **source root** is `oop/`, so the package name is the same as the folder name.
```
oop/
└── pillars/
    ├── README.md            these notes
    ├── RideApp.java         main()                          §5 (use it to test every stage)
    ├── RideStatus.java      enum                            §1
    ├── Wallet.java          encapsulation                   §1
    ├── Location.java        immutable class                 §1
    ├── Ride.java            evolves: v1 §1 → final §4
    ├── PaymentMethod.java   interface (abstraction)         §2
    ├── WalletPayment.java   implements PaymentMethod        §2
    ├── CashPayment.java     implements PaymentMethod        §2
    ├── CardPayment.java     implements PaymentMethod        §2
    ├── Vehicle.java         evolves: v1 §3 → final §4
    ├── Bike.java            extends Vehicle                 §3 → §4
    ├── Auto.java            extends Vehicle                 §3 → §4
    ├── Car.java             extends Vehicle                 §3 → §4
    ├── LuxuryCar.java       extends Car (multilevel)        §3 → §4
    └── RideHistory.java     composition over inheritance    §3
```

### Compile & run (from inside `oop/`, not `oop/pillars/`)
```bash
javac -d out pillars/*.java && java -cp out pillars.RideApp
```
- The code snippets below leave out the `package pillars;` line to keep them short. Your real files need it.
- Until §4, `RideApp` can only use the classes you've written so far. Keep it small and grow it with each section.

### The city map used in every example
To keep the maths simple, places sit on a grid measured in km, and distance is a straight line:
```
 y (km north)
 28 ┤                                   ● Airport (21, 28)
    │
 12 ┤              ● Mall (9, 12)
  8 ┤          ● Office (6, 8)
  0 ●──────────────────────────────────────────▶ x (km east)
   Home (0, 0)

 Home → Office = 10 km     Office → Mall = 5 km     Mall → Airport = 20 km
```

---

## 1. Encapsulation

### Concept
- **Encapsulation** means **bundling** data with the methods that work on it, and **protecting** that data so the object is never in an invalid state.
- The rules that must *always* be true for an object are called its **invariants**. "A wallet's balance is never negative" is one. Encapsulation is how an object keeps its invariants: nobody outside can break them, because nobody outside can touch the data directly.
- **Data hiding** (`private`) is the *tool*. Encapsulation is the *goal*.
- **App analogy:** you can't open the app's database and edit your wallet balance. You tap "Add money" or take a ride, and the app checks every change.

You already used the tool in Building Blocks §3 (`private balance` in `Account`). This section goes further: an invariant that spans **several fields**, a **state machine**, **immutable** objects, and why getters and setters on their own are *not* encapsulation.

### Start naive: what goes wrong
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

### Step 1: `RideStatus.java`, a fixed set of values (fixes rule 2)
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

### Step 2: `Wallet.java` (fixes rule 1)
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

#### Getters and setters are not encapsulation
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

### Step 3: `Location.java`, an immutable class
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
4. If a field holds a **mutable** object (a `List`, an array, a `Date`), copy it on the way in and hand out a copy or a read-only view on the way out. `Location` has no such fields. `RideHistory` in §3 uses a read-only view.
5. To "change" it, return a **new** object, the way `"abc".toUpperCase()` returns a new `String` and leaves the original alone.

Why bother? An immutable object is safe to share between rides and between threads, can't be corrupted by a caller, and works well as a `HashMap` key. `String`, `Integer` and `LocalDate` are all immutable.

> **Java 16+ shortcut:** `public record Location(String name, double x, double y) {}` produces private final fields, the constructor, `equals`, `hashCode` and `toString` for you. We write it by hand here so you can see the rules. (Accessors on a record are `name()`, not `getName()`.)

### Step 4: `Ride.java` (v1), a state machine guarded by methods (fixes rules 3 and 4)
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

### Why each choice was made
| Member | Choice | Reason |
|---|---|---|
| `status` | `private`, no setter | It may only move along the arrows of the state machine |
| `accept(driverName)` | sets the driver **and** the status in one method | Two fields that must agree are changed together, so they can never disagree |
| `requireStatus` | `private` helper | The rule check is written once; outsiders don't need it |
| `id`, `pickup`, `drop` | `private final` | Fixed for the life of the ride |
| `Location` | immutable | Shared by many rides; nobody can move "Home" by accident |

### Interview gotchas
- **Encapsulation vs data hiding?** Data hiding is making fields `private`. Encapsulation is the bigger idea: keep the data and the rules together so the object is always valid.
- **Is a class with private fields and a public getter and setter for every field encapsulated?** Barely. The data is hidden, but no rule is enforced.
- **Can a getter break encapsulation?** Yes, if it returns a mutable internal object (a `List`, an array). Callers can change your state through it. Return a copy or `Collections.unmodifiableList(..)` (Building Blocks §3).
- **`private` is per class, not per object.** Inside `Wallet`, a method can read `other.balance` of a *different* `Wallet` object. That compiles.
- **Benefits:** the rules live in one place; you can change the inside (say `double` → `long` paise) without breaking callers; bugs are easier to find because only a few methods can change the data.

### ❌ Next problem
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

## 2. Abstraction

### Concept
- **Abstraction** means showing **what** an object does and hiding **how** it does it. The caller works with a simple idea ("pay this amount for this ride") and never sees the details.
- **App analogy:** in the app you tap **Pay**. You don't see the card being tokenised, the request to the bank or the retries. The same way, a car driver uses a steering wheel and pedals, not the fuel-injection system.
- In Java you build abstractions with **interfaces** and **abstract classes** (the tools from Building Blocks §4 and §5), plus **`private` helper methods** that hide the steps.
- Abstraction exists at every level:
  - a **method** name hides its body (`distanceTo` hides the formula);
  - a **class** hides its private helpers (`CardPayment` hides `callGateway`);
  - an **interface** hides even *which class* is doing the work (`PaymentMethod`).

### Implement: `PaymentMethod.java`
```java
public interface PaymentMethod {
    boolean pay(String rideId, double amount);   // WHAT: "take this much money for this ride"
}
```
One method, phrased in the **caller's** language. It says nothing about wallets, cards or banks.

### Implement: the three payment methods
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

### Try it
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

### Plug it into `Ride`
`Ride.complete` now takes the **interface** (the full version, with the fare, is in §4):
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

### Abstraction vs Encapsulation (the most-confused pair in interviews)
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

### A good abstraction doesn't leak
```java
// ❌ A leaky abstraction
public interface PaymentMethod {
    boolean pay(String rideId, double amount);
    String getCardNumber();          // what does CashPayment return? null?
    int getGatewayTimeoutMs();       // a card detail, forced on every payment type
}
```
Once the interface exposes *how*, callers start depending on it, and every implementer has to answer questions that don't apply to it. Keep an interface about what the **caller needs**, and nothing more.

### Interview gotchas
- **Can you have abstraction without an interface or an abstract class?** Yes. Any class with clear public methods and private details is an abstraction. An interface is the strongest form, because the caller doesn't even know which class does the work.
- **Interface or abstract class for abstraction?** See Building Blocks §6: CAN-DO across unrelated classes → interface; IS-A family sharing state → abstract class. (§3 below uses an abstract class.)
- **"Program to an interface, not an implementation."** Declare variables with the abstract type: `PaymentMethod p = new CardPayment(..)`, `List<Ride> rides = new ArrayList<>()`. Then you can swap the implementation without touching the code that uses it.

### ❌ Next problem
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

## 3. Inheritance

### Concept
- **Inheritance** lets a class **reuse** the fields and methods of another class and **add to** them: `class Car extends Vehicle`.
- The parent is called the **superclass** (or base class). The child is the **subclass** (or derived class).
- It models **IS-A**: a `Car` **is a** `Vehicle`.
- It gives you two things:
  1. **Code reuse:** `regNumber`, `driverName`, `seats` and `describe()` are written once, in `Vehicle`.
  2. **A common type:** `Ride.accept(Vehicle v)` works for every kind of vehicle, including ones written next year. This is what makes polymorphism (§4) possible.
- **The IS-A test:** "X is a Y" must be true **always**, not just sometimes. A `Car` is a `Vehicle` ✅. A `Driver` is a `Vehicle` ❌: a driver **has** a vehicle.

### Implement: `Vehicle.java` (v1)
```java
public abstract class Vehicle {
    private final String regNumber;
    private final String driverName;
    private final int seats;

    protected Vehicle(String regNumber, String driverName, int seats) {
        this.regNumber = regNumber;
        this.driverName = driverName;
        this.seats = seats;
    }

    public String getRegNumber()  { return regNumber; }
    public String getDriverName() { return driverName; }
    public int getSeats()         { return seats; }

    public String describe() {
        return getClass().getSimpleName() + " " + regNumber + " (" + driverName + ", " + seats + "-seater)";
    }
}
```
- It is `abstract` because a plain "vehicle" can't be booked. Every real one is a bike, an auto or a car. (An abstract class with **zero** abstract methods is legal, as Building Blocks §5 showed. §4 adds one.)
- `getClass().getSimpleName()` returns the name of the **real object's** class, so the same line prints `Bike` or `Car`. That's polymorphism already peeking through.

### Implement: the subclasses (v1)
`Bike.java` and `Auto.java` only pass their seat count up:
```java
public class Bike extends Vehicle {
    public Bike(String regNumber, String driverName) {
        super(regNumber, driverName, 1);     // runs Vehicle's constructor; must be the first line
    }
}
```
```java
public class Auto extends Vehicle {
    public Auto(String regNumber, String driverName) {
        super(regNumber, driverName, 3);
    }
}
```
`Car.java` **adds** state and **overrides** a method:
```java
public class Car extends Vehicle {
    private final String model;                         // state only cars have

    public Car(String regNumber, String driverName, String model) {
        super(regNumber, driverName, 4);
        this.model = model;
    }

    public String getModel() { return model; }

    @Override
    public String describe() {
        return super.describe() + " " + model;          // reuse the parent's version, then add to it
    }
}
```
`LuxuryCar.java` extends `Car`, which extends `Vehicle` (**multilevel** inheritance):
```java
public class LuxuryCar extends Car {
    public LuxuryCar(String regNumber, String driverName, String model) {
        super(regNumber, driverName, model);
    }

    @Override
    public String describe() {
        return super.describe() + " [luxury]";          // super = Car's describe(), which calls Vehicle's
    }
}
```

### Try it
```java
Vehicle bike   = new Bike("KA01EX1111", "Ravi");
Car car        = new Car("KA01EX3333", "John", "Swift");
Vehicle luxury = new LuxuryCar("KA01EX4444", "Arjun", "Mercedes E");

System.out.println(bike.describe());     // Bike KA01EX1111 (Ravi, 1-seater)                   <- inherited as-is
System.out.println(car.describe());      // Car KA01EX3333 (John, 4-seater) Swift                <- Car's override
System.out.println(luxury.describe());   // LuxuryCar KA01EX4444 (Arjun, 4-seater) Mercedes E [luxury]
System.out.println(car.getDriverName()); // John                                                 <- inherited getter
// new Vehicle("X", "Y", 2);             // compile error: Vehicle is abstract; cannot be instantiated
```
`Ride` can now take any vehicle. Change `Ride` v1's `String driverName` field to `Vehicle vehicle`, and `accept(String driverName)` to `accept(Vehicle vehicle)`. One method serves every vehicle type.

### What happens when you write `new LuxuryCar(...)`
Constructors run **top-down**: the parent's part of the object is built before the child's.
```
new LuxuryCar("KA01EX4444", "Arjun", "Mercedes E")
 └─ LuxuryCar(...)  calls super(reg, driver, model)
     └─ Car(...)    calls super(reg, driver, 4)
         └─ Vehicle(...)   calls super()            (added by the compiler)
             └─ Object()                            1. runs FIRST
             Vehicle sets regNumber, driverName, seats   2.
         Car sets model                                  3.
     LuxuryCar's body (nothing extra)                    4. runs LAST
```
The result is **one** object on the heap, holding the fields of every level, not three objects:
```
 HEAP
 ┌──────────────────────────────────────────┐
 │ LuxuryCar object                         │
 │   from Vehicle:  regNumber  = KA01EX4444 │
 │                  driverName = Arjun      │
 │                  seats      = 4          │
 │   from Car:      model      = Mercedes E │
 └──────────────────────────────────────────┘
```

### What a subclass inherits
| Member of the parent | Inherited? | Notes |
|---|---|---|
| `public` / `protected` fields and methods | ✅ | `car.getDriverName()` |
| default (package-private) members | ✅ only in the same package | |
| `private` fields | The field **exists** in the object, but the subclass **can't use it by name** | `Car` can't write `regNumber`; it calls `getRegNumber()` |
| `private` methods | ❌ | Invisible, so they can't be overridden either |
| Constructors | ❌ | The child calls them with `super(...)` |
| `static` members | Reachable through the child, but they still belong to the parent | Static methods are *hidden*, not overridden (§4) |
| `final` methods | ✅ | Can be called, can't be overridden |

### Types of inheritance
| Type | Shape | In this app | Allowed in Java? |
|---|---|---|---|
| Single | `B extends A` | `Bike extends Vehicle` | ✅ |
| Multilevel | `C extends B`, `B extends A` | `LuxuryCar → Car → Vehicle` | ✅ |
| Hierarchical | many children, one parent | `Bike`, `Auto`, `Car` → `Vehicle` | ✅ |
| Multiple | `C extends A, B` | `ElectricCar extends Car, Battery` | ❌ for classes, ✅ for interfaces |
| Hybrid | a mix of the above | | Only through interfaces |

**Why no multiple inheritance of classes? The diamond problem:**
```
              Vehicle               describe(), regNumber
             ▲       ▲
           Car     Battery          both override describe()
             ▲       ▲
           ElectricCar              which describe()? and one regNumber, or two?
```
Java avoids the question by allowing only **one** parent class. Interfaces are allowed many times, because they carry **no state**, and if two `default` methods clash the compiler makes you choose (Building Blocks §4).

### Every class inherits from `Object`
A class with no `extends` silently `extends Object`. That's why every object has `toString()`, `equals()`, `hashCode()` and `getClass()`. `Ride` overrides `toString()`, and `Vehicle.describe()` uses `getClass()`.

### `final` stops inheritance
- A `final` **class** can't be extended: `String`, and our `Location`. Writing `class FakeLocation extends Location` gives *"cannot inherit from final Location"*.
- A `final` **method** can't be overridden: `Vehicle.fare()` in §4.
- Use it when a subclass could break your rules (immutability, security) or when an algorithm must not change.

### ⚠️ The inheritance trap: use it for IS-A, not for "I want those methods"
The app needs a rider's **ride history**, which should accept only completed rides. It's tempting to write:
```java
public class RideHistory extends ArrayList<Ride> {      // "a history IS-A list of rides", right?
    @Override
    public boolean add(Ride ride) {
        if (ride.getStatus() != RideStatus.COMPLETED) {
            throw new IllegalArgumentException("Only completed rides go into history");
        }
        return super.add(ride);
    }
}
```
```java
history.add(cancelledRide);                // blocked ✅
history.addAll(List.of(cancelledRide));    // gets in! ArrayList.addAll() doesn't call add()
history.add(0, cancelledRide);             // gets in! a different add() overload
history.clear();                           // the whole history is wiped
```
`RideHistory` inherited **every** public method of `ArrayList`, roughly 40 doors, and guarded only one. It also depends on a hidden detail of `ArrayList`: whether `addAll` happens to call `add`. If the parent's internals change, the child breaks. This is called the **fragile base class** problem.

**The fix: composition (HAS-A).** The history *has* a list instead of *being* one:
```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RideHistory {                              // HAS-A list, not IS-A list
    private final List<Ride> rides = new ArrayList<>();

    public void add(Ride ride) {
        if (ride.getStatus() != RideStatus.COMPLETED) {
            throw new IllegalArgumentException("Only completed rides go into history");
        }
        rides.add(ride);
    }

    public List<Ride> getRides() {
        return Collections.unmodifiableList(rides);     // read-only view
    }

    public double totalSpent() {
        double total = 0;
        for (Ride ride : rides) {
            total += ride.getFare();                    // getFare() is added to Ride in §4
        }
        return total;
    }
}
```
Now there are only three doors, and all of them are guarded. (Composition is a full topic of its own: see `relations`, the next topic.)

**Use inheritance only when all of these are true:**
1. The IS-A relationship is real and permanent.
2. The child can be used **anywhere** the parent is expected, with no surprises. This is the **Liskov Substitution Principle**, the "L" in SOLID. If a subclass has to throw `UnsupportedOperationException` for a parent method, it isn't really a kind of that parent.
3. The parent was designed to be extended, or you control it.

Otherwise, **prefer composition over inheritance**.

### Interview gotchas
- **Are private fields inherited?** They are part of the child object in memory, but the child can't access them by name. It uses the parent's getters or `protected` methods.
- **Are constructors inherited?** No. The child calls them with `super(...)`.
- **Why must `super(...)` be the first line?** The parent's part of the object has to be ready before the child's code can use it.
- **Does Java support multiple inheritance?** Of classes, no (the diamond problem). Of types, yes, through interfaces.
- **IS-A vs HAS-A?** `Car extends Vehicle` (inheritance) vs `RideHistory` holding a `List<Ride>` (composition).

### ❌ Next problem
Each vehicle type has its own fare: **base fare + rate per km**.

| Vehicle | Base fare | Per km |
|---|---|---|
| Bike | 20 | 8 |
| Auto | 30 | 12 |
| Car | 50 | 15 |
| LuxuryCar | 50 | 30 (twice a car's) |

The first attempt puts the rules in `Ride`:
```java
private double calculateFare(double km) {
    if (vehicle instanceof Bike)           return 20 + 8 * km;
    else if (vehicle instanceof Auto)      return 30 + 12 * km;
    else if (vehicle instanceof Car)       return 50 + 15 * km;
    else if (vehicle instanceof LuxuryCar) return 50 + 30 * km;   // never reached!
    throw new IllegalStateException("Unknown vehicle " + vehicle);
}
```
- **Bug:** a `LuxuryCar` **is a** `Car`, so the `Car` branch catches it first and luxury rides are charged as normal cars. The order of the branches decides the answer.
- **Every new vehicle type** (electric car, e-rickshaw) means editing `Ride`.
- The fare is knowledge **about the vehicle**, but it lives in another class.

---

## 4. Polymorphism

### Concept
- **Polymorphism** ("many forms") means **one call, different behaviour**, depending on the object. `vehicle.fare(10)` returns 100, 150, 200 or 350 depending on which vehicle it is.
- **App analogy:** riders tap the same "Book" button. What they pay depends on the vehicle that turns up, not on the button.
- Java has two kinds:

| | Compile-time (static) polymorphism | Runtime (dynamic) polymorphism |
|---|---|---|
| Mechanism | **Overloading**: same name, different parameters | **Overriding**: a subclass replaces a parent method |
| Decided by | The **compiler**, using the declared types of the arguments | The **JVM**, using the actual object |
| Where | In one class (or one class plus inherited methods) | Between a parent and its children |
| In this app | `fare(km)`, `fare(km, waitingMinutes)`, `fare(from, to)` | `ratePerKm()` and `baseFare()` in `Bike`, `Auto`, `Car`, `LuxuryCar` |

### Implement: `Vehicle.java` (final version)
The fare rule moves **into the vehicles**. `Vehicle` asks two questions, and each subclass answers them its own way.
```java
public abstract class Vehicle {
    public static final double WAITING_CHARGE_PER_MIN = 2;

    private final String regNumber;
    private final String driverName;
    private final int seats;

    protected Vehicle(String regNumber, String driverName, int seats) {
        this.regNumber = regNumber;
        this.driverName = driverName;
        this.seats = seats;
    }

    public String getRegNumber()  { return regNumber; }
    public String getDriverName() { return driverName; }
    public int getSeats()         { return seats; }

    public String describe() {
        return getClass().getSimpleName() + " " + regNumber + " (" + driverName + ", " + seats + "-seater)";
    }

    // ---- runtime polymorphism: each vehicle type answers differently ----
    public abstract double ratePerKm();                 // every subclass MUST answer

    public double baseFare() {
        return 30;                                      // a sensible default; subclasses MAY override
    }

    // ---- compile-time polymorphism: overloads of fare() ----
    public final double fare(double km) {
        return baseFare() + ratePerKm() * km;           // which ratePerKm()? decided at RUNTIME
    }

    public final double fare(double km, int waitingMinutes) {
        return fare(km) + waitingMinutes * WAITING_CHARGE_PER_MIN;
    }

    public final double fare(Location from, Location to) {
        return fare(from.distanceTo(to));
    }
}
```
- `fare` is `final`: the **formula** is the same for everyone. Only the **numbers** (`baseFare`, `ratePerKm`) vary. This is the Template Method pattern again (Building Blocks §5).
- `ratePerKm` is `abstract`, so a new vehicle type that forgets it doesn't compile.
- `baseFare` has a default, so a subclass overrides it only if it's different.

### Implement: the subclasses (final versions)
Add the overrides to the classes from §3:
```java
public class Bike extends Vehicle {
    public Bike(String regNumber, String driverName) {
        super(regNumber, driverName, 1);
    }

    @Override
    public double ratePerKm() { return 8; }

    @Override
    public double baseFare() { return 20; }
}
```
```java
public class Auto extends Vehicle {
    public Auto(String regNumber, String driverName) {
        super(regNumber, driverName, 3);
    }

    @Override
    public double ratePerKm() { return 12; }            // baseFare() inherited from Vehicle: 30
}
```
```java
public class Car extends Vehicle {
    private final String model;

    public Car(String regNumber, String driverName, String model) {
        super(regNumber, driverName, 4);
        this.model = model;
    }

    public String getModel() { return model; }

    @Override
    public String describe() {
        return super.describe() + " " + model;
    }

    @Override
    public double ratePerKm() { return 15; }

    @Override
    public double baseFare() { return 50; }
}
```
```java
public class LuxuryCar extends Car {
    public LuxuryCar(String regNumber, String driverName, String model) {
        super(regNumber, driverName, model);
    }

    @Override
    public String describe() {
        return super.describe() + " [luxury]";
    }

    @Override
    public double ratePerKm() {
        return super.ratePerKm() * 2;                   // twice a normal car; baseFare() comes from Car
    }
}
```

### Runtime polymorphism: how `luxury.fare(10)` finds the right code
```java
Vehicle luxury = new LuxuryCar("KA01EX4444", "Arjun", "Mercedes E");
luxury.fare(10);    // 350.0
```
```
luxury.fare(10)                  declared type: Vehicle     actual object: LuxuryCar
 └─ Vehicle.fare(10)             final, so there is only one version
     ├─ baseFare()               LuxuryCar has one? no → Car has one? yes → 50
     └─ ratePerKm()              LuxuryCar has one? yes → super.ratePerKm() → Car → 15 × 2 = 30
     = 50 + 30 × 10 = 350.0
```
The JVM starts at the **actual object's class** and walks **up** the hierarchy until it finds the method. This is called **dynamic dispatch** (or late binding).

Two types are involved in every call, and they have different jobs:
- The **reference type** (`Vehicle`) decides which methods you are **allowed to call**. The compiler checks this.
- The **object type** (`LuxuryCar`) decides **which code runs**. The JVM decides this.
```java
Vehicle v = new Car("KA01EX3333", "John", "Swift");
v.fare(10);         // ✅ Vehicle declares fare(); Car's ratePerKm() runs → 200.0
// v.getModel();    // ❌ compile error: cannot find symbol. Vehicle has no getModel()
```

### Fix `Ride`: final version
The `instanceof` chain is gone. `Ride` asks the vehicle for the fare and the payment method for the money. It doesn't know which class answers either question.
```java
public class Ride {
    private static int nextId = 1;

    private final String id;
    private final String riderName;
    private final Location pickup;
    private final Location drop;

    private RideStatus status = RideStatus.REQUESTED;
    private Vehicle vehicle;                            // null until a driver accepts
    private double fare;                                // 0 until the ride is paid

    public Ride(String riderName, Location pickup, Location drop) {
        this.id = "R" + nextId++;
        this.riderName = riderName;
        this.pickup = pickup;
        this.drop = drop;
    }

    public String getId()         { return id; }
    public RideStatus getStatus() { return status; }
    public double getFare()       { return fare; }

    public void accept(Vehicle vehicle) {
        requireStatus(RideStatus.REQUESTED, "accept");
        this.vehicle = vehicle;
        status = RideStatus.ACCEPTED;
    }

    public void start() {
        requireStatus(RideStatus.ACCEPTED, "start");
        status = RideStatus.STARTED;
    }

    public boolean complete(PaymentMethod payment) {
        requireStatus(RideStatus.STARTED, "complete");
        double amount = vehicle.fare(pickup, drop);     // polymorphism: Bike, Car, LuxuryCar ...
        if (!payment.pay(id, amount)) {                 // abstraction: wallet, cash, card ...
            return false;                               // stays STARTED, so the rider can retry
        }
        fare = amount;
        status = RideStatus.COMPLETED;                  // invariant: COMPLETED always means paid
        return true;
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
        String by = (vehicle == null) ? "no vehicle" : vehicle.getClass().getSimpleName();
        return id + " " + riderName + ": " + pickup + " -> " + drop + " by " + by + ", " + status + ", fare " + fare;
    }
}
```
A new vehicle type is now **one new class**, and `Ride` never changes. That's the Open/Closed Principle (the "O" in SOLID) in action.

### Compile-time polymorphism: overloading
`Vehicle` has three methods named `fare`. The compiler picks one from the arguments:
```java
car.fare(10);              // fare(double)            → 200.0
car.fare(10, 5);           // fare(double, int)       → 200 + 5 × 2 = 210.0
car.fare(home, office);    // fare(Location, Location) → 10 km → 200.0
```
**Rules**
- Overloads must differ in their **parameter list**: the number, types or order of parameters.
- A different **return type alone is not enough**. `double fare(double km)` and `int fare(double km)` together give *"method fare(double) is already defined in class Vehicle"*, because the compiler couldn't tell which one `car.fare(10);` means.
- Access modifiers and `throws` clauses don't matter for overloading.
- **How the compiler chooses**, in order: an exact match → **widening** (`int` → `long` → `double`) → **boxing** (`int` → `Integer`) → **varargs**. `car.fare(10)` passes an `int`, which widens to `double`.

### Overriding rules
| Rule | Example | Compiler message if you break it |
|---|---|---|
| Same name and same parameters | `ratePerKm()` | (Different parameters make it an **overload**, not an override. `@Override` catches this.) |
| Return type: the same, or a **subtype** (covariant return) | parent returns `Object`, child returns `String` ✅ | *"return type int is not compatible with double"* |
| Access: the same or **wider** | `public` stays `public` | *"attempting to assign weaker access privileges; was public"* |
| Checked exceptions: the same, narrower, or none | | *"overridden method does not throw Exception"* |
| `final` methods can't be overridden | `fare()` | *"overridden method is final"* |
| `static` methods are **hidden**, not overridden | see the traps below | |
| `private` methods aren't inherited, so can't be overridden | `CardPayment.tokenise()` | |

**Always write `@Override`.** Suppose `Bike` misspells the method:
```java
public double basefare() { return 20; }    // lowercase f: a brand-new method, NOT an override
```
It compiles, and every bike quietly charges the default base fare of 30. With `@Override`, the compiler stops you: *"method does not override or implement a method from a supertype"*.

### Upcasting and downcasting
```java
Vehicle v = new Car("KA01EX3333", "John", "Swift");   // UPCAST: automatic, always safe
Car c = (Car) v;                                       // DOWNCAST: explicit, checked at runtime
Bike b = (Bike) v;                                     // compiles, but throws ClassCastException:
                                                       // class pillars.Car cannot be cast to class pillars.Bike
```
Check before you downcast. Since Java 16, `instanceof` can test and cast in one step (**pattern matching**):
```java
for (Vehicle v : fleet) {
    if (v instanceof Car c) {                          // only cars have a model
        System.out.println(c.getRegNumber() + " is a " + c.getModel());
    }
}
```
> Using `instanceof` to reach **extra data** that only some types have is fine. Using an `instanceof` chain to choose **behaviour** (like the old `calculateFare`) is a design smell: move the behaviour into an overridden method instead.

### Polymorphism works through interfaces too
`PaymentMethod` from §2 is runtime polymorphism as well:
```java
if (!ride.complete(wallet)) {      // WalletPayment.pay() runs ... and declines
    ride.complete(card);           // CardPayment.pay() runs: same call, different object
}
```
Runtime polymorphism works whenever a reference of a parent type (a class **or** an interface) points to a child object.

### What is NOT polymorphic (classic traps)
All of these have been compiled and run, so the outputs are real.

**1. Fields are not polymorphic. The reference type decides.**
```java
class Parent { String label = "parent"; String getLabel() { return label; } }
class Child extends Parent { String label = "child"; @Override String getLabel() { return label; } }

Parent p = new Child();
p.label;          // "parent": fields use the REFERENCE type (the child's field only HIDES the parent's)
p.getLabel();     // "child":  methods use the OBJECT type
```

**2. Static methods are hidden, not overridden.**
```java
class Parent { static String kind() { return "Parent.kind"; } }
class Child extends Parent { static String kind() { return "Child.kind"; } }

Parent p = new Child();
p.kind();         // "Parent.kind": static calls are fixed at compile time by the reference type
```

**3. Overloads are chosen by the declared type, not the object.**
```java
static String who(Vehicle v) { return "some vehicle"; }
static String who(Car c)     { return "a car"; }

Vehicle v = new Car("KA01EX3333", "John", "Swift");
who(v);           // "some vehicle": the compiler only knows v is a Vehicle
who((Car) v);     // "a car"
```

**4. Calling an overridable method from a constructor.**
```java
abstract class Vehicle {
    Vehicle() { System.out.println("rate = " + ratePerKm()); }   // ⚠️ calls the CHILD's method
    abstract double ratePerKm();
}
class ElectricBike extends Vehicle {
    private final double rate;
    ElectricBike(double rate) { super(); this.rate = rate; }
    double ratePerKm() { return rate; }
}

new ElectricBike(6);     // prints "rate = 0.0", not 6.0
```
`Vehicle`'s constructor runs **before** `ElectricBike` has set `rate` (see the constructor order in §3), but dynamic dispatch already sends the call to `ElectricBike.ratePerKm()`. **Rule:** a constructor should only call `private` or `final` methods.

### Interview gotchas
- **Overloading vs overriding?** Same name with different parameters, picked by the compiler, vs the same signature in a subclass, picked by the JVM at runtime.
- **Can you override a `static` method?** No. A static method with the same signature in the child **hides** the parent's.
- **Can you override a `private` or `final` method?** No.
- **Can you overload `main`?** Yes, but the JVM only starts `public static void main(String[])`.
- **What is a covariant return type?** An overriding method may return a **subtype** of the parent's return type.
- **Is polymorphism possible without inheritance?** Runtime polymorphism needs a parent type, either a class or an interface. Overloading needs neither.

---

## 5. Putting It Together: `RideApp.java`

```java
import java.util.List;

public class RideApp {
    public static void main(String[] args) {
        Location home    = new Location("Home", 0, 0);
        Location office  = new Location("Office", 6, 8);
        Location mall    = new Location("Mall", 9, 12);
        Location airport = new Location("Airport", 21, 28);

        // 3. Inheritance: four vehicle types, one shared parent
        Vehicle bike   = new Bike("KA01EX1111", "Ravi");
        Vehicle auto   = new Auto("KA01EX2222", "Meena");
        Vehicle car    = new Car("KA01EX3333", "John", "Swift");
        Vehicle luxury = new LuxuryCar("KA01EX4444", "Arjun", "Mercedes E");
        List<Vehicle> fleet = List.of(bike, auto, car, luxury);

        // 4. Runtime polymorphism: one call, four different answers
        System.out.println("--- Fleet: fare for 10 km ---");
        for (Vehicle v : fleet) {
            System.out.println(v.describe() + " -> " + v.fare(10));
        }

        // 4. Compile-time polymorphism: the overloads of fare()
        System.out.println("--- Overloads on the Car ---");
        System.out.println("fare(10)             = " + car.fare(10));
        System.out.println("fare(10, 5 min wait) = " + car.fare(10, 5));
        System.out.println("fare(home, office)   = " + car.fare(home, office));

        // 4. Downcasting safely: only a Car has a model
        System.out.println("--- Cars only ---");
        for (Vehicle v : fleet) {
            if (v instanceof Car c) {                    // pattern matching (Java 16+)
                System.out.println(c.getRegNumber() + " is a " + c.getModel());
            }
        }

        // 1 + 2 + 4. A day of rides for Asha
        Wallet ashaWallet = new Wallet(300);
        PaymentMethod wallet = new WalletPayment(ashaWallet);
        PaymentMethod card   = new CardPayment("4111222233334444");
        RideHistory history  = new RideHistory();

        System.out.println("--- Ride 1: bike, paid by wallet ---");
        Ride r1 = new Ride("Asha", home, office);
        r1.accept(bike);
        r1.start();
        r1.complete(wallet);
        history.add(r1);

        System.out.println("--- Ride 2: car, paid by wallet ---");
        Ride r2 = new Ride("Asha", office, mall);
        r2.accept(car);
        r2.start();
        r2.complete(wallet);
        history.add(r2);

        System.out.println("--- Ride 3: luxury, wallet fails, card works ---");
        Ride r3 = new Ride("Asha", mall, airport);
        r3.accept(luxury);
        r3.start();
        if (!r3.complete(wallet)) {
            r3.complete(card);                           // same call, different object
        }
        history.add(r3);

        System.out.println("--- Ride 4: cancelled, then misused ---");
        Ride r4 = new Ride("Asha", airport, home);
        r4.accept(auto);
        r4.cancel();
        try {
            r4.start();
        } catch (IllegalStateException e) {
            System.out.println("Blocked: " + e.getMessage());
        }

        System.out.println("--- Ride 5: cash ---");
        Ride r5 = new Ride("Ravi", office, home);
        r5.accept(auto);
        r5.start();
        r5.complete(new CashPayment());

        // 1. Encapsulation: the objects protect themselves
        System.out.println("--- Encapsulation ---");
        try {
            ashaWallet.debit(-500);
        } catch (IllegalArgumentException e) {
            System.out.println("Blocked: " + e.getMessage());
        }
        try {
            history.getRides().clear();
        } catch (UnsupportedOperationException e) {
            System.out.println("Blocked: history is read-only");
        }

        System.out.println("--- Asha's history ---");
        for (Ride ride : history.getRides()) {
            System.out.println(ride);
        }
        System.out.println("Total spent: " + history.totalSpent());
        System.out.println(r4);
    }
}
```

**Expected output** (compare it with your implementation):
```
--- Fleet: fare for 10 km ---
Bike KA01EX1111 (Ravi, 1-seater) -> 100.0
Auto KA01EX2222 (Meena, 3-seater) -> 150.0
Car KA01EX3333 (John, 4-seater) Swift -> 200.0
LuxuryCar KA01EX4444 (Arjun, 4-seater) Mercedes E [luxury] -> 350.0
--- Overloads on the Car ---
fare(10)             = 200.0
fare(10, 5 min wait) = 210.0
fare(home, office)   = 200.0
--- Cars only ---
KA01EX3333 is a Swift
KA01EX4444 is a Mercedes E
--- Ride 1: bike, paid by wallet ---
  WALLET paid 100.0 for R1 (balance 200.0)
--- Ride 2: car, paid by wallet ---
  WALLET paid 125.0 for R2 (balance 75.0)
--- Ride 3: luxury, wallet fails, card works ---
  WALLET declined 650.0 for R3 (balance 75.0)
  CARD **** 4444 charged 650.0 for R3 (TXN5001)
--- Ride 4: cancelled, then misused ---
Blocked: Cannot start ride R4 when it is CANCELLED
--- Ride 5: cash ---
  CASH: driver collects 150.0 for R5
--- Encapsulation ---
Blocked: Debit must be positive
Blocked: history is read-only
--- Asha's history ---
R1 Asha: Home -> Office by Bike, COMPLETED, fare 100.0
R2 Asha: Office -> Mall by Car, COMPLETED, fare 125.0
R3 Asha: Mall -> Airport by LuxuryCar, COMPLETED, fare 650.0
Total spent: 875.0
R4 Asha: Airport -> Home by Auto, CANCELLED, fare 0.0
```
Check the fares by hand: Ride 2 is a car over 5 km, so 50 + 15 × 5 = 125. Ride 3 is a luxury car over 20 km, so 50 + 30 × 20 = 650.

### Practice tasks (try them without looking)
1. **Polymorphism:** add `ElectricCar extends Car` with a rate of 12 per km. Which existing classes do you have to change? (None. Only `RideApp`, to create one.)
2. **Abstraction:** add `UpiPayment(String upiId)` that rejects ids without an `@`. Does `Ride` change?
3. **`@Override`:** in `Bike`, rename `baseFare` to `basefare` and remove `@Override`. What does a 10 km bike ride cost now? Put `@Override` back and read the compiler error.
4. **Encapsulation:** add a `REFUNDED` status that can only be reached from `COMPLETED`, through a `refund(Wallet)` method that puts the fare back. Which class holds all the new rules?
5. **Inheritance trap:** rewrite `RideHistory` as `extends ArrayList<Ride>` and sneak a cancelled ride in with `addAll`. Then switch back to composition.
6. **Immutability:** turn `Location` into a `record`. What changes for callers, and what happens to the expected output? (Hint: a record's `toString()` looks like `Location[name=Home, x=0.0, y=0.0]`, so override it.)
7. **Overload trap:** write `who(Vehicle)` and `who(Car)`, call them with a `Vehicle` variable that holds a `Car`, and predict the output before you run it.

---

## 6. How the Pillars Work Together

One line of `RideApp`, `r3.complete(card)`, uses all four:
| Pillar | What it does in `r3.complete(card)` | Without it |
|---|---|---|
| **Encapsulation** | `Ride` checks the status is `STARTED`, and sets `fare` and `COMPLETED` together, only after payment succeeds | Any code could mark an unpaid ride as completed |
| **Abstraction** | `Ride` calls `payment.pay(..)` and never sees tokens or gateways | `Ride` would contain the bank-call code |
| **Inheritance** | `LuxuryCar` gets `fare()` from `Vehicle` and `baseFare()` from `Car` | Every vehicle class copies the fare formula |
| **Polymorphism** | `vehicle.fare(..)` runs `LuxuryCar`'s rate; `payment.pay(..)` runs `CardPayment`'s code | An `instanceof` chain in `Ride` that breaks with every new type |

**Interview one-liner:**
> *"**Encapsulation** keeps an object's data valid by hiding it behind methods that enforce the rules. **Abstraction** hides how something works behind a simple interface. **Inheritance** lets related classes share code through an IS-A relationship. **Polymorphism** lets one call behave differently depending on the actual object. In a ride app: the wallet guards its balance, `PaymentMethod` hides the bank calls, `Car` and `Bike` extend `Vehicle`, and `vehicle.fare()` gives each vehicle's own price."*

---

## 7. Rapid-Fire Interview Q&A

**Encapsulation**
- *Definition?* Bundling data with the methods that use it, and hiding the data so the object always stays valid.
- *Encapsulation vs data hiding?* Data hiding (`private`) is the tool; encapsulation (keeping invariants) is the goal.
- *Do getters and setters give encapsulation?* Not on their own. A setter with no checks is a public field with extra typing. Prefer methods named after actions (`debit`, `accept`).
- *How do you make a class immutable?* `final` class, `private final` fields, no setters, defensive copies of mutable fields. Or use a `record`.
- *Is `private` per object or per class?* Per class. One `Wallet` can read another `Wallet`'s `private` fields.

**Abstraction**
- *Definition?* Showing what an object does and hiding how it does it.
- *How is it achieved in Java?* Interfaces, abstract classes, and well-named public methods with private helpers.
- *Abstraction vs encapsulation?* Abstraction hides complexity (design, outside view). Encapsulation hides data (implementation, inside view).
- *What is a leaky abstraction?* An interface that exposes implementation details (`getCardNumber()` on every payment method).

**Inheritance**
- *Definition?* A class reusing and extending another class's fields and methods: IS-A.
- *Types supported by Java?* Single, multilevel and hierarchical for classes. Multiple only through interfaces.
- *Why no multiple inheritance of classes?* The diamond problem: two parents with the same method or state.
- *What isn't inherited?* Constructors, and access to `private` members.
- *Composition vs inheritance?* HAS-A vs IS-A. Prefer composition unless the IS-A is real and the child can stand in for the parent everywhere (Liskov).
- *What does `final` do here?* A `final` class can't be extended; a `final` method can't be overridden.

**Polymorphism**
- *Definition?* One interface, many forms: the same call behaves differently depending on the object.
- *Two types?* Compile-time (overloading) and runtime (overriding / dynamic dispatch).
- *Overloading vs overriding?* Different parameters, chosen by the compiler vs the same signature in a subclass, chosen by the JVM.
- *Can return type alone overload a method?* No.
- *Are fields polymorphic?* No. Fields use the reference type; methods use the object type.
- *Can `static`, `private` or `final` methods be overridden?* No. Static methods are hidden instead.
- *Reference type vs object type?* The reference type decides what you can call; the object type decides which code runs.
- *Why avoid calling overridable methods in a constructor?* The child's version runs before the child's fields are set.

### Where this leads next
- **Class relations** (the next topic, `relations`): association, aggregation and **composition**, which you met with `RideHistory`.
- **SOLID principles**: you've already seen three of them. Open/Closed (adding a vehicle or payment type without editing `Ride`), Liskov Substitution (the IS-A test), and Dependency Inversion (`Ride` depends on the `PaymentMethod` interface, not on `CardPayment`).
