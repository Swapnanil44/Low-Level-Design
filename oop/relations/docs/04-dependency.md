# 4. Dependency: "A uses B for a moment"

[← 3. Composition](03-composition.md) · [Overview](../README.md) · **Next:** [5. Realization →](05-realization.md)

---

## Concept
- A **dependency** means A **uses** B for a moment: B appears in one of A's method signatures or method bodies, but A **doesn't keep it in a field**.
- It's the **weakest** relation, but it still matters: if B changes (a method is renamed, a parameter is added), A may stop compiling. The arrow shows **who breaks when the other changes**.
- In UML it's a **dashed** line with an open arrowhead, from the user to the thing used: `A - - - -> B`.
- **App analogy:** you use a cab to get to the airport. You don't own it and you don't keep it afterwards. An order uses a coupon at checkout, and the bill printer reads an order while printing it. Neither keeps the other.

**The rule this lesson is about:**
> Keep a field only for what the object must **remember**. If it needs something only **during one call**, take it as a **parameter**.

## The problem
From the end of [lesson 3](03-composition.md): `Order` stored a `Coupon` it needed once, and built a `BillPrinter` it shouldn't know about. The result was a crash for orders without a coupon, bills that change when a coupon changes, and printing code inside `Order`.

The fix has two parts:
1. `Order` **uses** the coupon once, when the order is placed, and keeps only the **result** (the discount), not the coupon.
2. Printing moves to `BillPrinter`, which **uses** an order when asked to print it. `Order` doesn't know `BillPrinter` exists.

---

## Step 1: `Coupon.java` (a class, for now)
```java
public class Coupon {
    private final String code;
    private final double amount;
    private final double minOrder;

    public Coupon(String code, double amount, double minOrder) {
        this.code = code;
        this.amount = amount;
        this.minOrder = minOrder;
    }

    public String code() { return code; }

    public double discountOn(double subtotal) {        // 0 when the order is too small
        return subtotal >= minOrder ? amount : 0;
    }
}
```
[Lesson 5](05-realization.md) turns this into an interface.

## Step 2: `Order.java` (final version)
New since v2: the `discount` field, `getDiscount()`, `total()` and `place(Coupon)`.
```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {
    private static int nextId = 101;

    private final String id;
    private final Customer customer;                          // association
    private final Restaurant restaurant;                      // association
    private final List<OrderLine> lines = new ArrayList<>();  // composition
    private DeliveryPartner partner;                          // association, both ways
    private OrderStatus status = OrderStatus.OPEN;
    private double discount;                                  // the RESULT of using a coupon, not the coupon

    public Order(Customer customer, Restaurant restaurant) {
        if (!restaurant.isOpen()) {
            throw new IllegalStateException(restaurant.getName() + " is closed");
        }
        this.id = "O" + nextId++;
        this.customer = customer;
        this.restaurant = restaurant;
    }

    public String getId()               { return id; }
    public Customer getCustomer()       { return customer; }
    public Restaurant getRestaurant()   { return restaurant; }
    public DeliveryPartner getPartner() { return partner; }
    public OrderStatus getStatus()      { return status; }
    public double getDiscount()         { return discount; }

    public List<OrderLine> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public void addItem(MenuItem item, int quantity) {
        requireStatus(OrderStatus.OPEN, "add items to");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        lines.add(new OrderLine(item, quantity));
    }

    public double subtotal() {
        double sum = 0;
        for (OrderLine line : lines) {
            sum += line.total();
        }
        return sum;
    }

    public double total() {
        return subtotal() - discount;                         // no coupon? discount is 0, nothing to crash
    }

    public void place() {
        requireStatus(OrderStatus.OPEN, "place");
        if (lines.isEmpty()) {
            throw new IllegalStateException("Cannot place " + id + ": it has no items");
        }
        status = OrderStatus.PLACED;
    }

    public void place(Coupon coupon) {                        // DEPENDENCY: the coupon is a parameter ...
        place();
        discount = coupon.discountOn(subtotal());             // ... used once, and only the number is kept
    }

    public void assign(DeliveryPartner partner) {
        requireStatus(OrderStatus.PLACED, "assign");
        if (!partner.isFree()) {
            throw new IllegalStateException(partner.getName() + " is busy with " + partner.getCurrentOrder().getId());
        }
        this.partner = partner;
        partner.link(this);
        status = OrderStatus.OUT_FOR_DELIVERY;
    }

    public void markDelivered() {
        requireStatus(OrderStatus.OUT_FOR_DELIVERY, "deliver");
        partner.unlink();
        status = OrderStatus.DELIVERED;
    }

    private void requireStatus(OrderStatus expected, String action) {
        if (status != expected) {
            throw new IllegalStateException("Cannot " + action + " " + id + " when it is " + status);
        }
    }

    @Override
    public String toString() {
        String by = (partner == null) ? "" : " by " + partner.getName();
        return id + " " + customer + " from " + restaurant.getName() + ": " + status + by;
    }
}
```
- `place()` and `place(Coupon)` are **overloads** ([Pillars §4](../../pillars/docs/04-polymorphism.md)). An order without a coupon simply calls `place()`.
- The discount is fixed **once**, when the order is placed. If FLAT50 is changed next week, this order's bill doesn't change.

## Step 3: `BillPrinter.java`
```java
public class BillPrinter {
    public String print(Order order) {                      // dependency on Order: a parameter
        StringBuilder bill = new StringBuilder();           // dependency on StringBuilder: a local variable
        bill.append("Bill ").append(order.getId())
            .append(" | ").append(order.getCustomer().getName())
            .append(" | ").append(order.getRestaurant().getName()).append('\n');
        for (OrderLine line : order.getLines()) {           // dependency on OrderLine: a loop variable
            bill.append(String.format("  %-18s %7.1f%n", line, line.total()));
        }
        if (order.getDiscount() > 0) {
            bill.append(String.format("  %-18s %7.1f%n", "Discount", -order.getDiscount()));
        }
        bill.append(String.format("  %-18s %7.1f", "Total", order.total()));
        return bill.toString();
    }
}
```
`BillPrinter` has **no fields at all**. It meets an order, reads it, and lets go. A `PdfBillPrinter` or `EmailBill` later is a new class, and `Order` never changes.

---

## UML
```mermaid
classDiagram
    direction LR
    class BillPrinter {
        +print(Order order) String
    }
    class Order {
        -double discount
        +place() void
        +place(Coupon coupon) void
        +subtotal() double
        +total() double
    }
    class Coupon {
        -String code
        -double amount
        -double minOrder
        +code() String
        +discountOn(double subtotal) double
    }
    BillPrinter ..> Order : print(order)
    Order ..> Coupon : place(coupon)
```
- Both arrows are **dashed**: nothing here is stored in a field.
- The arrows point **from the user to the thing used**. If `Coupon.discountOn` is renamed, `Order` breaks. If `Order.total` is renamed, `BillPrinter` breaks. Nothing points back, so `Coupon` and `Order` never break because of the classes that use them.
- `BillPrinter` also uses `OrderLine`, `StringBuilder` and `String`. Diagrams show only the dependencies that matter for the design, and never JDK classes.

---

## Try it
```java
Customer asha  = new Customer("Asha", "98450-11111");
Customer kabir = new Customer("Kabir", "98450-22222");
Restaurant spiceRoute = new Restaurant("Spice Route");
MenuItem paneer = new MenuItem("Paneer Tikka", 220);
MenuItem naan   = new MenuItem("Butter Naan", 40);
Coupon flat50 = new Coupon("FLAT50", 50, 300);
BillPrinter printer = new BillPrinter();

Order o1 = new Order(asha, spiceRoute);
o1.addItem(paneer, 1);
o1.addItem(naan, 3);
o1.place(flat50);                         // 340 >= 300, so 50 off
System.out.println(printer.print(o1));

Order o2 = new Order(kabir, spiceRoute);
o2.addItem(naan, 2);
o2.place(flat50);                         // 80 < 300, so no discount
System.out.println(printer.print(o2));
```
Output:
```
Bill O101 | Asha | Spice Route
  1 x Paneer Tikka     220.0
  3 x Butter Naan      120.0
  Discount             -50.0
  Total                290.0
Bill O102 | Kabir | Spice Route
  2 x Butter Naan       80.0
  Total                 80.0
```

---

## How a dependency shows up in Java
Any mention of B inside A that **isn't a field** is a dependency:
| Form | Example in this app |
|---|---|
| Method parameter | `place(Coupon coupon)`, `print(Order order)` |
| Local variable | `StringBuilder bill = new StringBuilder();` in `BillPrinter` |
| Return type | `CuratedList.openNow()` returns a **new** `List<Restaurant>` that it doesn't keep |
| Static method call | `Math.min(..)` in lesson 5, `Collections.unmodifiableList(..)` in `Order` |
| Exception type | `throw new IllegalStateException(..)`, `catch (IllegalStateException e)` |

## Dependency vs association: the field test
| | Dependency | Association |
|---|---|---|
| Where B appears in A | parameter, local variable, return type, static call | a **field** |
| How long the link lasts | one method call | as long as the field holds the reference |
| UML | dashed `- - ->` | solid `───>` |
| In this app | `Order ..> Coupon`, `BillPrinter ..> Order` | `Order --> Customer` |

The same two classes can be linked either way. **It's a design choice.** The naive `Order` with `private Coupon coupon;` had an **association** with `Coupon`. Moving the coupon to a parameter made it a **dependency**. Weaker relations mean fewer things to keep correct, so choose the weakest one that does the job.

---

## ⚠️ Hidden dependencies
```java
public void place() {
    // ...
    new SmsSender().send(customer.getPhone(), "Order placed");    // hidden: not in the signature
    if (LocalTime.now().getHour() >= 23) { /* late-night fee */ }  // hidden: depends on the real clock
}
```
The signature says `place()` needs nothing, but it secretly depends on `SmsSender` and on the system clock:
- You can't test `place()` without sending a real SMS.
- You can't test the late-night fee at 2 pm.
- Nobody reading the signature knows about either.

**Fix:** pass what the method needs, as a parameter or through the constructor. This is called **dependency injection**. `place(Coupon coupon)` is honest: its signature says exactly what it uses. Better still, make the parameter an **interface**, so any implementation can be passed in. That's the next lesson.

## Interview gotchas
- **Dependency vs association?** Does A keep B in a field? No: dependency. Yes: association (or aggregation or composition).
- **Which way does the arrow point?** From the class that uses to the class that is used. Change the head end and the tail end may break.
- **Is a dependency on a concrete class bad?** It ties you to that class. Depending on an interface lets you swap implementations: see the Dependency Inversion Principle in [lesson 5](05-realization.md).
- **Should every dependency be drawn?** No. Draw the ones that explain the design. Nobody draws `..> String`.
- **What about cycles?** If A depends on B and B depends on A, neither can change without the other. Try to keep dependency arrows flowing one way.

---

## ❌ Next problem
Marketing launches a second kind of coupon: **SAVE20**, 20% off, but never more than 100. `Coupon` only knows flat discounts. The first attempt adds a type field:
```java
public class Coupon {
    private final String type;          // "FLAT" or "PERCENT"
    private final double value;         // the amount, or the percentage
    private final double limit;         // minimum order for FLAT, maximum discount for PERCENT

    public double discountOn(double subtotal) {
        if (type.equals("FLAT")) {
            return subtotal >= limit ? value : 0;
        } else if (type.equals("PERCENT")) {
            return Math.min(subtotal * value / 100, limit);
        }
        throw new IllegalStateException("Unknown coupon type " + type);
    }
}
```
- `limit` means two different things depending on `type`.
- A typo like `"PERCNT"` compiles and fails only at runtime.
- Every new kind of coupon (buy-one-get-one, free dessert) means editing this class again: the same `if`-chain smell as the fare rules in [Pillars §3](../../pillars/docs/03-inheritance.md).

`Order` shouldn't care what kind of coupon it gets. It only needs *"give me a subtotal, I'll tell you the discount"*.

**Next:** [5. Realization →](05-realization.md)
