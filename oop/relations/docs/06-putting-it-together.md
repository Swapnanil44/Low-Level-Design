# 6. Putting It Together: `FoodApp.java`

[← 5. Realization](05-realization.md) · [Overview](../README.md) · **Next:** [7. Rapid-fire Q&A →](07-interview-qa.md)

---

## The full class diagram
Every class, field and method from lessons 1 to 5. Practise reading it: for each line, say the relation, the multiplicity and the Java field or parameter behind it.
```mermaid
classDiagram
    class Customer {
        -String name
        -String phone
        +getName() String
        +getPhone() String
        +changePhone(String newPhone) void
    }
    class Restaurant {
        -String name
        -boolean open
        +getName() String
        +isOpen() boolean
        +open() void
        +close() void
    }
    class DeliveryPartner {
        -String name
        +getName() String
        +getCurrentOrder() Order
        +isFree() boolean
        ~link(Order order) void
        ~unlink() void
    }
    class OrderStatus {
        <<enumeration>>
        OPEN
        PLACED
        OUT_FOR_DELIVERY
        DELIVERED
    }
    class Order {
        -int nextId$
        -String id
        -OrderStatus status
        -double discount
        +addItem(MenuItem item, int quantity) void
        +getLines() List~OrderLine~
        +subtotal() double
        +total() double
        +place() void
        +place(Coupon coupon) void
        +assign(DeliveryPartner partner) void
        +markDelivered() void
        -requireStatus(OrderStatus expected, String action) void
    }
    class OrderLine {
        -int quantity
        ~OrderLine(MenuItem item, int quantity)
        +total() double
    }
    class MenuItem {
        -String name
        -double price
        +getName() String
        +getPrice() double
    }
    class CuratedList {
        -String title
        +add(Restaurant restaurant) void
        +remove(Restaurant restaurant) void
        +getRestaurants() List~Restaurant~
        +openNow() List~Restaurant~
    }
    class Coupon {
        <<interface>>
        +code() String
        +discountOn(double subtotal) double
    }
    class FlatCoupon {
        -String code
        -double amount
        -double minOrder
    }
    class PercentCoupon {
        -String code
        -double percent
        -double maxDiscount
    }
    class BillPrinter {
        +print(Order order) String
    }

    Order "*" --> "1" Customer : customer
    Order "*" --> "1" Restaurant : restaurant
    Order "0..1" -- "0..1" DeliveryPartner : partner / currentOrder
    Order "1" *-- "*" OrderLine : lines
    OrderLine "*" --> "1" MenuItem : item
    CuratedList "*" o-- "*" Restaurant : restaurants
    Order ..> Coupon : place(coupon)
    BillPrinter ..> Order : print(order)
    Coupon <|.. FlatCoupon
    Coupon <|.. PercentCoupon
```
`nextId$` is static (`$` = underlined in UML). `OrderStatus` has no line to `Order` because, like `String`, an enum is a simple value type: it stays inside the `Order` box as `-OrderStatus status`. Getters that are obvious are left out of `Order` to keep the box readable; that's normal on a whiteboard too.

---

## `FoodApp.java`
```java
public class FoodApp {
    public static void main(String[] args) {
        Customer asha  = new Customer("Asha", "98450-11111");
        Customer kabir = new Customer("Kabir", "98450-22222");

        Restaurant spiceRoute = new Restaurant("Spice Route");
        Restaurant pizzaHub   = new Restaurant("Pizza Hub");
        Restaurant dosaCorner = new Restaurant("Dosa Corner");

        MenuItem paneer  = new MenuItem("Paneer Tikka", 220);
        MenuItem naan    = new MenuItem("Butter Naan", 40);
        MenuItem biryani = new MenuItem("Veg Biryani", 180);

        DeliveryPartner ravi  = new DeliveryPartner("Ravi");
        DeliveryPartner meena = new DeliveryPartner("Meena");

        Coupon flat50 = new FlatCoupon("FLAT50", 50, 300);
        Coupon save20 = new PercentCoupon("SAVE20", 20, 100);
        BillPrinter printer = new BillPrinter();

        // 2. Aggregation: two lists share the same Restaurant objects
        System.out.println("--- Aggregation: curated lists ---");
        CuratedList lateNight = new CuratedList("Late-night eats");
        lateNight.add(pizzaHub);
        lateNight.add(spiceRoute);
        CuratedList budget = new CuratedList("Budget meals");
        budget.add(pizzaHub);
        budget.add(dosaCorner);
        pizzaHub.close();                                   // one change ...
        System.out.println(lateNight);                      // ... seen through both lists
        System.out.println(budget);
        System.out.println("Open late: " + lateNight.openNow());

        // 3. Composition (lines) + 4. dependency (coupon, printer) + 5. realization (two kinds of coupon)
        System.out.println("--- Order 1: Asha, FLAT50 ---");
        Order o1 = new Order(asha, spiceRoute);
        o1.addItem(paneer, 1);
        o1.addItem(naan, 3);
        o1.place(flat50);
        System.out.println(printer.print(o1));

        System.out.println("--- Order 2: Kabir, SAVE20 ---");
        Order o2 = new Order(kabir, spiceRoute);
        o2.addItem(biryani, 2);
        o2.place(save20);
        System.out.println(printer.print(o2));

        // 1. Association: Order <-> DeliveryPartner (both ways), Order -> Customer (one way)
        System.out.println("--- Association: delivery ---");
        o1.assign(ravi);
        System.out.println(ravi);
        try {
            o2.assign(ravi);
        } catch (IllegalStateException e) {
            System.out.println("Blocked: " + e.getMessage());
        }
        o2.assign(meena);
        asha.changePhone("98450-99999");
        System.out.println("Ravi calls " + ravi.getCurrentOrder().getCustomer().getPhone());
        o1.markDelivered();
        System.out.println(ravi);
        System.out.println(meena);
        System.out.println(o1);
        System.out.println(o2);

        System.out.println("--- The rules hold ---");
        try {
            new Order(asha, pizzaHub);                      // association: the order asks the restaurant
        } catch (IllegalStateException e) {
            System.out.println("Blocked: " + e.getMessage());
        }
        try {
            o1.addItem(biryani, 1);                         // composition: only an OPEN order takes items
        } catch (IllegalStateException e) {
            System.out.println("Blocked: " + e.getMessage());
        }
        try {
            o1.getLines().clear();                          // composition: the parts can't be touched
        } catch (UnsupportedOperationException e) {
            System.out.println("Blocked: order lines are read-only");
        }
    }
}
```

**Expected output** (compare it with your implementation):
```
--- Aggregation: curated lists ---
Late-night eats: [Pizza Hub (closed), Spice Route]
Budget meals: [Pizza Hub (closed), Dosa Corner]
Open late: [Spice Route]
--- Order 1: Asha, FLAT50 ---
Bill O101 | Asha | Spice Route
  1 x Paneer Tikka     220.0
  3 x Butter Naan      120.0
  Discount             -50.0
  Total                290.0
--- Order 2: Kabir, SAVE20 ---
Bill O102 | Kabir | Spice Route
  2 x Veg Biryani      360.0
  Discount             -72.0
  Total                288.0
--- Association: delivery ---
Ravi (delivering O101)
Blocked: Ravi is busy with O101
Ravi calls 98450-99999
Ravi (free)
Meena (delivering O102)
O101 Asha from Spice Route: DELIVERED by Ravi
O102 Kabir from Spice Route: OUT_FOR_DELIVERY by Meena
--- The rules hold ---
Blocked: Pizza Hub is closed
Blocked: Cannot add items to O101 when it is DELIVERED
Blocked: order lines are read-only
```
Check the bills by hand: order 1 is 220 + 3 × 40 = 340, which reaches FLAT50's minimum of 300, so 340 − 50 = 290. Order 2 is 2 × 180 = 360, and 20% of 360 is 72 (under the cap of 100), so 360 − 72 = 288.

---

## Where each relation shows up in `FoodApp`
| Relation | Line in `FoodApp` | What happens |
|---|---|---|
| **Association** | `ravi.getCurrentOrder().getCustomer().getPhone()` | Walks two links (partner → order → customer) and gets the **current** phone number |
| **Association** (both ways) | `o2.assign(ravi)` → *Blocked* | Ravi knows his order, so `assign` can ask `isFree()` |
| **Aggregation** | `pizzaHub.close()` | One shared object, so both lists show it closed |
| **Composition** | `o1.getLines().clear()` → *Blocked* | Only the order changes its lines, and only while `OPEN` |
| **Dependency** | `printer.print(o1)`, `o1.place(flat50)` | Used during the call, not stored |
| **Realization** | `place(flat50)` and `place(save20)` | `Order` calls the same `discountOn`; each coupon class runs its own rule |

---

## How to choose the right relation
Ask these questions, in order, about class A and class B:
```mermaid
flowchart TD
    Q1{"Does A implement or extend B?"}
    Q1 -- "A implements interface B" --> R["Realization<br/>dashed line, hollow triangle"]
    Q1 -- "A extends B" --> G["Generalization<br/>solid line, hollow triangle"]
    Q1 -- "No" --> Q2{"Does A keep B in a field?"}
    Q2 -- "No, only uses it in a method" --> D["Dependency<br/>dashed arrow"]
    Q2 -- "Yes" --> Q3{"Is B a part of A?<br/>(A is a whole or group of Bs)"}
    Q3 -- "No" --> A["Association<br/>solid arrow"]
    Q3 -- "Yes" --> Q4{"Does A create B, and does B<br/>end with A, never shared?"}
    Q4 -- "No: B comes from outside,<br/>can be shared, outlives A" --> AG["Aggregation<br/>hollow diamond at A"]
    Q4 -- "Yes" --> C["Composition<br/>filled diamond at A"]
```

## All six side by side
| | Dependency | Association | Aggregation | Composition | Generalization | Realization |
|---|---|---|---|---|---|---|
| Meaning | uses | knows | has (shared) | owns | is a | can do |
| Java | parameter, local, return | field | field, part passed in | field, part created inside | `extends` | `implements` |
| Lasts | one call | while the field holds it | while the field holds it | the part's whole life | forever (compile time) | forever (compile time) |
| Between | objects | objects | objects | objects | types | types |
| UML line | dashed | solid | solid | solid | solid | dashed |
| UML end | open arrow | open arrow (or none) | ◇ at the whole | ◆ at the whole | ▷ at the parent | ▷ at the interface |
| Here | `BillPrinter ..> Order` | `Order --> Customer` | `CuratedList o-- Restaurant` | `Order *-- OrderLine` | `Car <\|-- LuxuryCar` (Pillars) | `Coupon <\|.. FlatCoupon` |

**Interview one-liner:**
> *"Dependency is 'uses for a moment': a parameter or a local variable. Association is 'knows': a field. Aggregation is a whole and part where the part lives on its own and can be shared, like a list of restaurants. Composition is a whole and part where the whole creates and owns the part, like an order and its lines. Realization is a class implementing an interface, and generalization is a class extending another. In UML: dashed arrow, solid arrow, hollow diamond, filled diamond, dashed triangle and solid triangle."*

---

## Practice tasks (try them without looking)
1. **Association, many-to-many:** give `Customer` a list of favourite restaurants. One way or two ways? Draw the line with both multiplicities.
2. **Two-way trap:** make `DeliveryPartner.link` `public`, then in `FoodApp` call `ravi.link(o2)` while he is delivering `o1`. Which rule from lesson 1 breaks? What does `o2.getPartner()` return, and what does `o1.markDelivered()` do to Ravi now?
3. **`toString` trap:** change `DeliveryPartner.toString()` to print the whole `currentOrder`, and `Order.toString()` to print the whole `partner`. Assign an order, print it, and read the stack trace.
4. **Aggregation:** add a `DeliveryZone` ("North", "South") that holds delivery partners. Move Ravi from North to South. Which zone has to let go of him, and who should make sure he isn't in both?
5. **Composition or aggregation?** Give `Restaurant` a menu that it creates itself: `MenuItem addDish(String name, double price)`. Draw `Restaurant` and `MenuItem`. Now remove a dish from the menu: what happens to old orders whose lines point to it?
6. **Dependency to realization:** add a `Notifier` interface with `SmsNotifier` and `PushNotifier`, and change `markDelivered()` to `markDelivered(Notifier notifier)` so the customer gets a message. Which arrows did you add to the diagram, and in which direction?
7. **Realization:** add `NoCoupon`, a coupon that always returns 0. Could `place()` now be written as `place(new NoCoupon())`? (This is the **Null Object** pattern.)
8. **Draw it from memory:** close these notes, draw the full class diagram on paper, then compare it with the one at the top of this page.

**Next:** [7. Rapid-fire Q&A →](07-interview-qa.md)
