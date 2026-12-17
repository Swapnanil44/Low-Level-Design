# 3. Composition: "A owns B, and B dies with A"

[← 2. Aggregation](02-aggregation.md) · [Overview](../README.md) · **Next:** [4. Dependency →](04-dependency.md)

---

## Concept
- **Composition** is the strongest kind of whole and part. The whole **owns** its parts:
  - the whole **creates** its parts;
  - a part belongs to **exactly one** whole and is never shared;
  - a part has no meaning, and no life, outside its whole.
- In UML it's a solid line with a **filled diamond ◆ at the whole**. The multiplicity at the whole's end is always `1` (or `0..1`).
- In Java there is **no keyword** for composition and no `delete`. It's a design you enforce with encapsulation: the whole creates the parts inside itself, never accepts them from outside, and never hands out a way to change them.
- **App analogy:** a house and its rooms. Knock down the house and the rooms go with it; you can't move the kitchen into the neighbour's house. An order and its lines work the same way: "3 x Butter Naan" from Asha's order means nothing in Kabir's order.

## The problem
From the end of [lesson 2](02-aggregation.md): the caller built the lines and handed them to the order, so the caller could still change them after the order was placed, and two orders could share them. Every one of those bugs has the same cause: **someone outside the order still held its parts.**

---

## Step 1: `MenuItem.java`, an immutable value
```java
public final class MenuItem {
    private final String name;
    private final double price;

    public MenuItem(String name, double price) {
        if (price <= 0) throw new IllegalArgumentException("Price must be positive");
        this.name = name;
        this.price = price;
    }

    public String getName()  { return name; }
    public double getPrice() { return price; }

    @Override
    public String toString() {
        return name + " " + price;
    }
}
```
This follows the immutable-class recipe from [Pillars §1](../../pillars/docs/01-encapsulation.md). A `MenuItem` is **not** part of any order: the same Paneer Tikka appears in hundreds of orders. A line only *points to* it, which is a plain association.

## Step 2: `OrderLine.java`, the part
```java
public final class OrderLine {
    private final MenuItem item;            // association: the line refers to a menu item it doesn't own
    private final int quantity;

    OrderLine(MenuItem item, int quantity) {    // package-private: meant to be created only by Order
        this.item = item;
        this.quantity = quantity;
    }

    public MenuItem getItem() { return item; }
    public int getQuantity()  { return quantity; }
    public double total()     { return item.getPrice() * quantity; }

    @Override
    public String toString() {
        return quantity + " x " + item.getName();
    }
}
```
- **Immutable** (`final` class, `final` fields, no setters): a line can be read by anyone and changed by no one. Gone is `setQuantity(50)`.
- **Package-private constructor**: code outside the `relations` package can't create a line at all. It gets *"OrderLine(MenuItem,int) is not public in OrderLine; cannot be accessed from outside package"*.

## Step 3: `Order.java` (v2)
Add these to v1 from [lesson 1](01-association.md). Everything else stays the same.
```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {
    // ... nextId, id, customer, restaurant, partner, status: as in v1 ...
    private final List<OrderLine> lines = new ArrayList<>();   // composition: created and owned here

    // ... constructor and getters: as in v1 ...

    public List<OrderLine> getLines() {
        return Collections.unmodifiableList(lines);            // read-only view; the lines themselves are immutable
    }

    public void addItem(MenuItem item, int quantity) {         // the caller passes INGREDIENTS, never a line
        requireStatus(OrderStatus.OPEN, "add items to");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        lines.add(new OrderLine(item, quantity));              // the WHOLE creates the PART
    }

    public double subtotal() {
        double sum = 0;
        for (OrderLine line : lines) {
            sum += line.total();
        }
        return sum;
    }

    public void place() {                                      // CHANGED: an empty order can't be placed
        requireStatus(OrderStatus.OPEN, "place");
        if (lines.isEmpty()) {
            throw new IllegalStateException("Cannot place " + id + ": it has no items");
        }
        status = OrderStatus.PLACED;
    }

    // ... assign, markDelivered, requireStatus, toString: as in v1 ...
}
```
The constructor no longer takes a list. There is no `setLines`, and no way to hand the order a line someone else made.

---

## UML
```mermaid
classDiagram
    direction LR
    class Order {
        -String id
        -OrderStatus status
        +addItem(MenuItem item, int quantity) void
        +getLines() List~OrderLine~
        +subtotal() double
        +place() void
    }
    class OrderLine {
        -int quantity
        ~OrderLine(MenuItem item, int quantity)
        +total() double
    }
    class MenuItem {
        -String name
        -double price
        +getPrice() double
    }
    Order "1" *-- "*" OrderLine : lines
    OrderLine "*" --> "1" MenuItem : item
```
- The **filled diamond** sits on `Order`, the whole.
- `1` next to `Order`: each line belongs to exactly **one** order. Compare aggregation's `*` there, where a restaurant could be in many lists.
- `*` next to `OrderLine`: an order has any number of lines (none while `OPEN`, at least one once placed).
- `OrderLine → MenuItem` is a **plain association**, not composition. Many lines, across many orders, point at the same menu item.
- `~OrderLine(..)` is the package-private constructor (`~` = package-private).

---

## Try it
```java
Customer asha  = new Customer("Asha", "98450-11111");
Customer kabir = new Customer("Kabir", "98450-22222");
Restaurant spiceRoute = new Restaurant("Spice Route");
MenuItem paneer = new MenuItem("Paneer Tikka", 220);
MenuItem naan   = new MenuItem("Butter Naan", 40);

Order o1 = new Order(asha, spiceRoute);
o1.addItem(paneer, 1);
o1.addItem(naan, 3);
System.out.println(o1.getLines() + " = " + o1.subtotal());   // [1 x Paneer Tikka, 3 x Butter Naan] = 340.0
o1.place();

// o1.addItem(naan, 1);                  // IllegalStateException: Cannot add items to O101 when it is PLACED
// o1.getLines().clear();                // UnsupportedOperationException
// new Order(kabir, spiceRoute).place(); // IllegalStateException: Cannot place O102: it has no items
// new MenuItem("Free water", 0);        // IllegalArgumentException: Price must be positive
```
Each bug from lesson 2 is now impossible:
| Bug | Why it can't happen now |
|---|---|
| Changing the order through the caller's list | The order never stores a list it was given. Its list is created inside it. |
| `paneerLine.setQuantity(50)` | `OrderLine` is immutable. |
| Two orders sharing lines | Only `addItem` creates lines, and it adds each new line to one order. |
| `o1.getLines().clear()` | The getter returns a read-only view. |

---

## The four rules of composition in Java
1. **The whole creates its parts.** Callers pass the ingredients (`addItem(item, quantity)`), never a finished part.
2. **The whole never keeps an object or a collection it was given.** If it must accept one, it copies it.
3. **The whole never hands out a way to change its parts.** Return read-only views and make the parts immutable, or return copies.
4. **Nothing else creates or keeps the parts.** Hide the part's constructor (package-private here, `private` in the stricter version below).

### "Dies with the whole" in a garbage-collected language
Java has no `delete`. When nothing refers to `o1` any more, the garbage collector reclaims the order, and its lines with it, because nothing else was holding them. A caller *can* still hold a line it got from `getLines()`, and that line will stay in memory. That's harmless: the line is immutable, so the caller can only read it. Composition in Java means **the whole controls the part's life**: it decides when parts are created, and no one else can own, reuse or change them.

### The strictest version: a nested class
If even classes in the same package shouldn't create lines, put the part *inside* the whole:
```java
public class Order {
    public static final class Line {
        private final MenuItem item;
        private final int quantity;

        private Line(MenuItem item, int quantity) {   // private: only Order's code can call it
            this.item = item;
            this.quantity = quantity;
        }
        // getters, total() ...
    }

    private final List<Line> lines = new ArrayList<>();

    public void addItem(MenuItem item, int quantity) {
        lines.add(new Line(item, quantity));          // legal: Order can reach its nested class's private members
    }
}
```
These notes use a separate `OrderLine.java` because it's easier to read and draw. The nested version is worth mentioning in an interview.

---

## Aggregation vs composition
| | Aggregation ◇ | Composition ◆ |
|---|---|---|
| Who creates the part | someone else; it's passed in | the whole |
| Shared between wholes? | may be | never |
| Part's life | independent of the whole | controlled by the whole |
| Multiplicity at the whole's end | any (`*` is common) | `1` or `0..1` |
| Java shape | `add(Restaurant r)` stores `r` | `addItem(item, qty)` does `new OrderLine(..)` |
| In this app | `CuratedList ◇ Restaurant` | `Order ◆ OrderLine` |
| Classic examples | Team–Player, Playlist–Song, Department–Professor | House–Room, Order–OrderLine, Book–Chapter |

**One test question:** *"If the whole is deleted, should the parts be deleted too?"* Yes → composition. No → aggregation.

**It depends on the domain.** Is `Car ◆ Engine` composition? For a car owner, yes. For a scrapyard that sells used engines, the engine outlives the car, so it's aggregation. Say which world you're modelling.

## Interview gotchas
- **"Prefer composition over inheritance": the same composition?** Not quite. That rule ([Pillars §3](../../pillars/docs/03-inheritance.md)) means "HAS-A in general": hold an object in a field instead of extending its class. UML composition (◆) is the strictest form of HAS-A.
- **`private final List<OrderLine> lines = new ArrayList<>()`: is `Order ◆ ArrayList` composition too?** Technically yes, but diagrams leave out JDK classes. Draw the relation to the *element* type: `Order ◆ OrderLine`.
- **Can a composed part be referred to from outside?** It can be *read* (if it's immutable or a copy), but never owned or changed by anyone else.
- **What does composition look like in a database?** A foreign key with `ON DELETE CASCADE`: delete the order row and its order-line rows go too.

---

## ❌ Next problem
Orders now need **coupons** and a printed **bill**. The first attempt gives `Order` a field for every new thing it touches:
```java
public class Coupon {                                       // FLAT50: 50 off orders of 300 or more
    // code, amount, minOrder, discountOn(subtotal) ...
}

public class Order {
    // ... everything from v2 ...
    private Coupon coupon;                                  // needed for one calculation, kept forever
    private final BillPrinter printer = new BillPrinter();  // every order carries its own printer

    public double total() {
        return subtotal() - coupon.discountOn(subtotal());  // NullPointerException for orders without a coupon
    }

    public String bill() {
        return printer.print(this);
    }
}
```
- Orders placed **without** a coupon crash in `total()`.
- The discount is worked out again **every time** from the stored coupon. Real coupons get edited and expire. Change FLAT50 next week and last week's bills change too.
- Printing isn't the order's job. A PDF bill or an emailed bill would each mean editing `Order` again.
- The class diagram now claims that every order is linked to a printer for its whole life, which isn't true.

**Next:** [4. Dependency →](04-dependency.md)
