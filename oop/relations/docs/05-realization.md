# 5. Realization: "A implements interface B"

[← 4. Dependency](04-dependency.md) · [Overview](../README.md) · **Next:** [6. Putting it together →](06-putting-it-together.md)

---

## Concept
- **Realization** means a class **implements** (realizes) the contract an interface declares. The interface says **what**; the class says **how**.
- In Java it's `implements`: `class FlatCoupon implements Coupon`.
- In UML it's a **dashed** line with a **hollow triangle** pointing at the interface, and the interface is marked `<<interface>>`.
- It's a relation between **types**, not objects. No object holds another; the class simply promises to have the interface's methods, and the compiler checks the promise.
- **App analogy:** "Coupon" is the rule printed on the box: *give me a subtotal and I'll tell you your discount.* FLAT50 and SAVE20 each keep that promise in their own way. The checkout doesn't need to know which one you used.

You met the Java side in [Building Blocks §4](../../buildingblocks/docs/04-interface.md) and used it for `PaymentMethod` in [Pillars §2](../../pillars/docs/02-abstraction.md). This lesson is about the **relation** and how to draw it.

## The problem
From the end of [lesson 4](04-dependency.md): putting two kinds of coupon in one class needed a `type` field, a `limit` with two meanings and an `if` chain that grows with every new kind.

**Fix:** turn `Coupon` into an **interface**, and give each kind of coupon its own class that realizes it.

---

## Step 1: `Coupon.java` becomes an interface
```java
public interface Coupon {
    String code();
    double discountOn(double subtotal);       // 0 when the coupon doesn't apply
}
```
## Step 2: `FlatCoupon.java`
This is lesson 4's `Coupon` class, renamed, plus `implements Coupon` and two `@Override`s:
```java
public class FlatCoupon implements Coupon {
    private final String code;
    private final double amount;
    private final double minOrder;

    public FlatCoupon(String code, double amount, double minOrder) {
        this.code = code;
        this.amount = amount;
        this.minOrder = minOrder;
    }

    @Override
    public String code() { return code; }

    @Override
    public double discountOn(double subtotal) {
        return subtotal >= minOrder ? amount : 0;
    }
}
```
## Step 3: `PercentCoupon.java`
```java
public class PercentCoupon implements Coupon {
    private final String code;
    private final double percent;
    private final double maxDiscount;

    public PercentCoupon(String code, double percent, double maxDiscount) {
        if (percent <= 0 || percent > 100) throw new IllegalArgumentException("Percent must be 1 to 100");
        this.code = code;
        this.percent = percent;
        this.maxDiscount = maxDiscount;
    }

    @Override
    public String code() { return code; }

    @Override
    public double discountOn(double subtotal) {
        return Math.min(subtotal * percent / 100, maxDiscount);
    }
}
```
Each class now has fields that mean exactly one thing: `minOrder` in one, `maxDiscount` in the other.

## Step 4: change `Order`... not at all
`Order.place(Coupon coupon)` from lesson 4 already calls only `coupon.discountOn(..)`. That method is on the interface, so **`Order` compiles unchanged** and now works with both kinds of coupon, and with any kind written later. This is why lesson 4 gave `Coupon` the method names it did.

---

## UML
```mermaid
classDiagram
    class Coupon {
        <<interface>>
        +code() String
        +discountOn(double subtotal) double
    }
    class FlatCoupon {
        -String code
        -double amount
        -double minOrder
        +code() String
        +discountOn(double subtotal) double
    }
    class PercentCoupon {
        -String code
        -double percent
        -double maxDiscount
        +code() String
        +discountOn(double subtotal) double
    }
    class Order {
        -double discount
        +place(Coupon coupon) void
    }
    Coupon <|.. FlatCoupon
    Coupon <|.. PercentCoupon
    Order ..> Coupon : place(coupon)
```
- Both **dashed triangles** point at `Coupon`: `FlatCoupon` and `PercentCoupon` realize it.
- `Order`'s dependency arrow points at the **interface**, never at `FlatCoupon` or `PercentCoupon`. `Order` doesn't know either class exists.
- Read the picture as one sentence: *Order uses a Coupon, and FlatCoupon and PercentCoupon are two kinds of Coupon.*

### Dependency + realization = Dependency Inversion
```
  Before (lesson 4)                         After (lesson 5)

  Order - - - -> Coupon (a class)           Order - - - -> «interface» Coupon
                                                                ▲        ▲
                                                                ┆        ┆
                                                         FlatCoupon   PercentCoupon
```
Before, the high-level class (`Order`) depended on a concrete, low-level class. After, **both** depend on an abstraction: `Order` uses it, and the coupons realize it. This is the **Dependency Inversion Principle**, the "D" in SOLID. In practice it means a new coupon is **one new class**, and `Order` never changes.

---

## Try it
```java
List<Coupon> coupons = List.of(
        new FlatCoupon("FLAT50", 50, 300),
        new PercentCoupon("SAVE20", 20, 100));

for (Coupon c : coupons) {                 // the loop only knows the interface
    System.out.println(c.code() + ": 200 -> " + c.discountOn(200)
            + ", 340 -> " + c.discountOn(340) + ", 800 -> " + c.discountOn(800));
}
```
```
FLAT50: 200 -> 0.0, 340 -> 50.0, 800 -> 50.0
SAVE20: 200 -> 40.0, 340 -> 68.0, 800 -> 100.0
```
FLAT50 gives nothing below 300. SAVE20 gives 20% but stops at 100 (20% of 800 would be 160). The same call runs different code depending on the object: realization is what makes this **polymorphism** ([Pillars §4](../../pillars/docs/04-polymorphism.md)) possible through an interface.

### The compiler checks the promise
```java
public class HalfCoupon implements Coupon {
    double discountOn(double subtotal) { return subtotal / 2; }    // forgot code(), and forgot public
}
```
```
error: HalfCoupon is not abstract and does not override abstract method code() in Coupon
error: discountOn(double) in HalfCoupon cannot implement discountOn(double) in Coupon
  attempting to assign weaker access privileges; was public
```
- A class that realizes an interface must implement **every** abstract method, or be declared `abstract` itself.
- Interface methods are implicitly `public`, so the implementing methods must be `public` too.

---

## Realization vs generalization
Both use a hollow triangle. The line tells them apart.
| | Generalization (inheritance) | Realization |
|---|---|---|
| Java | `class Car extends Vehicle` | `class FlatCoupon implements Coupon` |
| UML line | **solid**, hollow triangle | **dashed**, hollow triangle |
| What the child gets | fields **and** method code | a contract to fulfil (plus any `default` methods) |
| How many parents | one class | any number of interfaces |
| Meaning | IS-A, sharing real code | CAN-DO, keeping a promise |
| Mermaid | `Vehicle <\|-- Car` | `Coupon <\|.. FlatCoupon` |

Two cases that catch people out:
- **Extending an abstract class is generalization**, even if every method in it is abstract. `extends` → solid line.
- **An interface extending another interface is also generalization**: `interface List<E> extends Collection<E>` is a solid line. Realization is only class → interface.

## A class can realize several interfaces
```java
public class PercentCoupon implements Coupon, Comparable<PercentCoupon> {
    // ...
    @Override
    public int compareTo(PercentCoupon other) {
        return Double.compare(percent, other.percent);    // sort coupons by how generous they are
    }
}
```
```mermaid
classDiagram
    class Coupon {
        <<interface>>
    }
    class Comparable~T~ {
        <<interface>>
    }
    Coupon <|.. PercentCoupon
    Comparable <|.. PercentCoupon
```
The JDK does this everywhere: `ArrayList` realizes `List`, `RandomAccess`, `Cloneable` and `Serializable`; `String` realizes `CharSequence` and `Comparable<String>`, among others.

## Interview gotchas
- **Realization vs generalization?** `implements` (dashed) vs `extends` (solid). Both triangles are hollow and point at the parent type.
- **Interface or abstract class?** CAN-DO across unrelated classes → interface; IS-A family that shares state → abstract class. See [Building Blocks §6](../../buildingblocks/docs/06-interface-vs-abstract-class.md).
- **Can a lambda realize an interface?** Yes, if the interface has exactly **one** abstract method (a *functional interface*), such as `Comparator<Restaurant>`. `Coupon` has two, so it needs a class.
- **Realization and the "D" in SOLID?** High-level code depends on an interface (dependency); low-level classes implement it (realization). Neither depends on the other directly.
- **Is realization a relation between objects?** No, between **types**. At runtime there's just one `FlatCoupon` object, which also counts as a `Coupon`.

---

## ❌ Next step
You now have all five relations (and generalization from Pillars). Time to run a whole evening of orders through them, see the full class diagram in one place, and practise choosing the right relation for new code.

**Next:** [6. Putting it together →](06-putting-it-together.md)
