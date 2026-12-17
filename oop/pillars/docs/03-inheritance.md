# 3. Inheritance

[← 2. Abstraction](02-abstraction.md) · [Overview](../README.md) · **Next:** [4. Polymorphism →](04-polymorphism.md)

---

## Concept
- **Inheritance** lets a class **reuse** the fields and methods of another class and **add to** them: `class Car extends Vehicle`.
- The parent is called the **superclass** (or base class). The child is the **subclass** (or derived class).
- It models **IS-A**: a `Car` **is a** `Vehicle`.
- It gives you two things:
  1. **Code reuse:** `regNumber`, `driverName`, `seats` and `describe()` are written once, in `Vehicle`.
  2. **A common type:** `Ride.accept(Vehicle v)` works for every kind of vehicle, including ones written next year. This is what makes polymorphism ([§4](04-polymorphism.md)) possible.
- **The IS-A test:** "X is a Y" must be true **always**, not just sometimes. A `Car` is a `Vehicle` ✅. A `Driver` is a `Vehicle` ❌: a driver **has** a vehicle.

## Implement: `Vehicle.java` (v1)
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
- It is `abstract` because a plain "vehicle" can't be booked. Every real one is a bike, an auto or a car. (An abstract class with **zero** abstract methods is legal, as [Building Blocks §5](../../buildingblocks/docs/05-abstract-class.md) showed. [§4](04-polymorphism.md) adds one.)
- `getClass().getSimpleName()` returns the name of the **real object's** class, so the same line prints `Bike` or `Car`. That's polymorphism already peeking through.

## Implement: the subclasses (v1)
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

## Try it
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

## What happens when you write `new LuxuryCar(...)`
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

## What a subclass inherits
| Member of the parent | Inherited? | Notes |
|---|---|---|
| `public` / `protected` fields and methods | ✅ | `car.getDriverName()` |
| default (package-private) members | ✅ only in the same package | |
| `private` fields | The field **exists** in the object, but the subclass **can't use it by name** | `Car` can't write `regNumber`; it calls `getRegNumber()` |
| `private` methods | ❌ | Invisible, so they can't be overridden either |
| Constructors | ❌ | The child calls them with `super(...)` |
| `static` members | Reachable through the child, but they still belong to the parent | Static methods are *hidden*, not overridden ([§4](04-polymorphism.md)) |
| `final` methods | ✅ | Can be called, can't be overridden |

## Types of inheritance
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
Java avoids the question by allowing only **one** parent class. Interfaces are allowed many times, because they carry **no state**, and if two `default` methods clash the compiler makes you choose ([Building Blocks §4](../../buildingblocks/docs/04-interface.md)).

## Every class inherits from `Object`
A class with no `extends` silently `extends Object`. That's why every object has `toString()`, `equals()`, `hashCode()` and `getClass()`. `Ride` overrides `toString()`, and `Vehicle.describe()` uses `getClass()`.

## `final` stops inheritance
- A `final` **class** can't be extended: `String`, and our `Location`. Writing `class FakeLocation extends Location` gives *"cannot inherit from final Location"*.
- A `final` **method** can't be overridden: `Vehicle.fare()` in [§4](04-polymorphism.md).
- Use it when a subclass could break your rules (immutability, security) or when an algorithm must not change.

## ⚠️ The inheritance trap: use it for IS-A, not for "I want those methods"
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
Now there are only three doors, and all of them are guarded. (Composition is a full topic of its own: see [Class Relations](../../relations/docs/03-composition.md), the next topic.)

**Use inheritance only when all of these are true:**
1. The IS-A relationship is real and permanent.
2. The child can be used **anywhere** the parent is expected, with no surprises. This is the **Liskov Substitution Principle**, the "L" in SOLID. If a subclass has to throw `UnsupportedOperationException` for a parent method, it isn't really a kind of that parent.
3. The parent was designed to be extended, or you control it.

Otherwise, **prefer composition over inheritance**.

## Interview gotchas
- **Are private fields inherited?** They are part of the child object in memory, but the child can't access them by name. It uses the parent's getters or `protected` methods.
- **Are constructors inherited?** No. The child calls them with `super(...)`.
- **Why must `super(...)` be the first line?** The parent's part of the object has to be ready before the child's code can use it.
- **Does Java support multiple inheritance?** Of classes, no (the diamond problem). Of types, yes, through interfaces.
- **IS-A vs HAS-A?** `Car extends Vehicle` (inheritance) vs `RideHistory` holding a `List<Ride>` (composition).

## ❌ Next problem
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

**Next:** [4. Polymorphism →](04-polymorphism.md)
