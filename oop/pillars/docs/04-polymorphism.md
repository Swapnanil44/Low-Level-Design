# 4. Polymorphism

[← 3. Inheritance](03-inheritance.md) · [Overview](../README.md) · **Next:** [5. Putting it together →](05-putting-it-together.md)

---

## Concept
- **Polymorphism** ("many forms") means **one call, different behaviour**, depending on the object. `vehicle.fare(10)` returns 100, 150, 200 or 350 depending on which vehicle it is.
- **App analogy:** riders tap the same "Book" button. What they pay depends on the vehicle that turns up, not on the button.
- Java has two kinds:

| | Compile-time (static) polymorphism | Runtime (dynamic) polymorphism |
|---|---|---|
| Mechanism | **Overloading**: same name, different parameters | **Overriding**: a subclass replaces a parent method |
| Decided by | The **compiler**, using the declared types of the arguments | The **JVM**, using the actual object |
| Where | In one class (or one class plus inherited methods) | Between a parent and its children |
| In this app | `fare(km)`, `fare(km, waitingMinutes)`, `fare(from, to)` | `ratePerKm()` and `baseFare()` in `Bike`, `Auto`, `Car`, `LuxuryCar` |

## Implement: `Vehicle.java` (final version)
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
- `fare` is `final`: the **formula** is the same for everyone. Only the **numbers** (`baseFare`, `ratePerKm`) vary. This is the Template Method pattern again ([Building Blocks §5](../../buildingblocks/docs/05-abstract-class.md)).
- `ratePerKm` is `abstract`, so a new vehicle type that forgets it doesn't compile.
- `baseFare` has a default, so a subclass overrides it only if it's different.

## Implement: the subclasses (final versions)
Add the overrides to the classes from [§3](03-inheritance.md):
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

## Runtime polymorphism: how `luxury.fare(10)` finds the right code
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

## Fix `Ride`: final version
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

## Compile-time polymorphism: overloading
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

## Overriding rules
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

## Upcasting and downcasting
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

## Polymorphism works through interfaces too
`PaymentMethod` from [§2](02-abstraction.md) is runtime polymorphism as well:
```java
if (!ride.complete(wallet)) {      // WalletPayment.pay() runs ... and declines
    ride.complete(card);           // CardPayment.pay() runs: same call, different object
}
```
Runtime polymorphism works whenever a reference of a parent type (a class **or** an interface) points to a child object.

## What is NOT polymorphic (classic traps)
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
`Vehicle`'s constructor runs **before** `ElectricBike` has set `rate` (see the constructor order in [§3](03-inheritance.md)), but dynamic dispatch already sends the call to `ElectricBike.ratePerKm()`. **Rule:** a constructor should only call `private` or `final` methods.

## Interview gotchas
- **Overloading vs overriding?** Same name with different parameters, picked by the compiler, vs the same signature in a subclass, picked by the JVM at runtime.
- **Can you override a `static` method?** No. A static method with the same signature in the child **hides** the parent's.
- **Can you override a `private` or `final` method?** No.
- **Can you overload `main`?** Yes, but the JVM only starts `public static void main(String[])`.
- **What is a covariant return type?** An overriding method may return a **subtype** of the parent's return type.
- **Is polymorphism possible without inheritance?** Runtime polymorphism needs a parent type, either a class or an interface. Overloading needs neither.

---

**Next:** [5. Putting it together →](05-putting-it-together.md)
