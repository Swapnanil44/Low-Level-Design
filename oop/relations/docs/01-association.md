# 1. Association: "A knows B"

[← Overview](../README.md) · **Next:** [2. Aggregation →](02-aggregation.md)

---

## Concept
- An **association** is a lasting link between two classes: one object **holds a reference** to another, so it can reach it whenever it needs to.
- In Java it's a **field whose type is another class** of your design: `private Customer customer;`.
- Neither side owns the other. Each object was created on its own and carries on on its own. When an order is delivered, Asha and Ravi don't disappear.
- **App analogy:** the order screen says *"Ravi is delivering your food"* and has a **Call** button. The order *knows* its delivery partner. It doesn't *own* Ravi.
- Three things describe an association:
  - **navigability**: who can reach whom (one way or both ways);
  - **multiplicity**: how many objects at each end (`1`, `0..1`, `*`);
  - a **name** or **role**: what the link means ("placed by", "delivering").

## Start naive: what goes wrong
```java
public class Order {
    private String customerName;
    private String customerPhone;      // a COPY, taken when the order was created
    private String partnerName;        // just text: "Ravi"
}
```
1. Asha changes her phone number while her food is on the way. The order still has the old copy, so Ravi calls a dead number.
2. `partnerName = "Ravi"` can be written on two orders at once. `"Ravi"` is only text: there's no Ravi **object** you could ask "are you busy?".
3. Two partners are both called Ravi. Which one has the food?

Copying data out of an object gives you a snapshot that goes stale and can't *do* anything. Keep a **reference to the object** instead.

---

## Step 1: `OrderStatus.java`
```java
public enum OrderStatus {
    OPEN, PLACED, OUT_FOR_DELIVERY, DELIVERED
}
```
The allowed steps, as a **UML state diagram** (the same idea as `RideStatus` in [Pillars §1](../../pillars/docs/01-encapsulation.md)):
```mermaid
stateDiagram-v2
    direction LR
    [*] --> OPEN : new Order(..)
    OPEN --> PLACED : place()
    PLACED --> OUT_FOR_DELIVERY : assign(partner)
    OUT_FOR_DELIVERY --> DELIVERED : markDelivered()
    DELIVERED --> [*]
```
`OPEN` means the customer is still choosing items. Items arrive in [lesson 3](03-composition.md). Until then an order is placed empty.

## Step 2: the classes at the ends of the links
`Customer.java`
```java
public class Customer {
    private final String name;
    private String phone;                   // can change: that's why orders keep the Customer, not a copy

    public Customer(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public String getName()  { return name; }
    public String getPhone() { return phone; }

    public void changePhone(String newPhone) {
        this.phone = newPhone;
    }

    @Override
    public String toString() {
        return name;
    }
}
```
`Restaurant.java`
```java
public class Restaurant {
    private final String name;
    private boolean open = true;

    public Restaurant(String name) {
        this.name = name;
    }

    public String getName() { return name; }
    public boolean isOpen() { return open; }
    public void open()      { open = true; }
    public void close()     { open = false; }

    @Override
    public String toString() {
        return open ? name : name + " (closed)";
    }
}
```
`DeliveryPartner.java`: this one knows its order back, so the link goes **both ways**.
```java
public class DeliveryPartner {
    private final String name;
    private Order currentOrder;             // 0..1: null while the partner is free

    public DeliveryPartner(String name) {
        this.name = name;
    }

    public String getName()        { return name; }
    public Order getCurrentOrder() { return currentOrder; }
    public boolean isFree()        { return currentOrder == null; }

    // package-private: only Order calls these, so both ends of the link change together
    void link(Order order) { currentOrder = order; }
    void unlink()          { currentOrder = null; }

    @Override
    public String toString() {
        return isFree() ? name + " (free)" : name + " (delivering " + currentOrder.getId() + ")";
    }
}
```

## Step 3: `Order.java` (v1)
```java
public class Order {
    private static int nextId = 101;

    private final String id;
    private final Customer customer;            // association: one way, exactly 1
    private final Restaurant restaurant;        // association: one way, exactly 1
    private DeliveryPartner partner;            // association: both ways, 0..1
    private OrderStatus status = OrderStatus.OPEN;

    public Order(Customer customer, Restaurant restaurant) {
        if (!restaurant.isOpen()) {             // the link is useful: the order can ASK the restaurant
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

    public void place() {
        requireStatus(OrderStatus.OPEN, "place");
        status = OrderStatus.PLACED;
    }

    public void assign(DeliveryPartner partner) {
        requireStatus(OrderStatus.PLACED, "assign");
        if (!partner.isFree()) {
            throw new IllegalStateException(partner.getName() + " is busy with " + partner.getCurrentOrder().getId());
        }
        this.partner = partner;                 // BOTH ends of the link change
        partner.link(this);                     // in ONE method
        status = OrderStatus.OUT_FOR_DELIVERY;
    }

    public void markDelivered() {
        requireStatus(OrderStatus.OUT_FOR_DELIVERY, "deliver");
        partner.unlink();                       // Ravi is free again; the order still remembers who delivered it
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

---

## UML
```mermaid
classDiagram
    direction LR
    class Customer {
        -String name
        -String phone
        +getPhone() String
        +changePhone(String newPhone) void
    }
    class Restaurant {
        -String name
        -boolean open
        +isOpen() boolean
        +close() void
    }
    class Order {
        -String id
        -OrderStatus status
        +place() void
        +assign(DeliveryPartner partner) void
        +markDelivered() void
    }
    class DeliveryPartner {
        -String name
        +isFree() boolean
        ~link(Order order) void
        ~unlink() void
    }
    Order "*" --> "1" Customer : customer
    Order "*" --> "1" Restaurant : restaurant
    Order "0..1" -- "0..1" DeliveryPartner : partner / currentOrder
```
Notice that the `customer`, `restaurant`, `partner` and `currentOrder` fields are **not in the boxes**. In UML a reference to another class is drawn as a **line**, and the label names the field.

| Line | Read it as | In Java |
|---|---|---|
| `Order "*" --> "1" Customer` | Each order has exactly **1** customer; a customer may have **any number** of orders. The arrow: only `Order` can reach the other side. | `private final Customer customer;` in `Order`. Nothing about orders in `Customer`. |
| `Order "*" --> "1" Restaurant` | Same shape: each order comes from exactly 1 restaurant. | `private final Restaurant restaurant;` |
| `Order "0..1" -- "0..1" DeliveryPartner` | **No arrowheads**: both sides know each other. An order has no partner until one is assigned; a partner carries at most one order at a time. | `partner` in `Order` **and** `currentOrder` in `DeliveryPartner` |

How multiplicity turns into Java:
| Multiplicity | Java | Here |
|---|---|---|
| `1` | a field set in the constructor, usually `final`, never `null` | `customer`, `restaurant` |
| `0..1` | a field that may be `null` | `partner`, `currentOrder` |
| `*` | a collection: `List<..>`, `Set<..>` | none yet (lesson 2 has one) |

---

## Try it
```java
Customer asha = new Customer("Asha", "98450-11111");
Restaurant spiceRoute = new Restaurant("Spice Route");
DeliveryPartner ravi = new DeliveryPartner("Ravi");

Order o1 = new Order(asha, spiceRoute);
Order o2 = new Order(asha, spiceRoute);
o1.place();
o2.place();

o1.assign(ravi);
System.out.println(ravi);                     // Ravi (delivering O101)
// o2.assign(ravi);                           // IllegalStateException: Ravi is busy with O101

asha.changePhone("98450-99999");
System.out.println(ravi.getCurrentOrder().getCustomer().getPhone());   // 98450-99999: always the current number

o1.markDelivered();
System.out.println(ravi);                     // Ravi (free)
System.out.println(o1);                       // O101 Asha from Spice Route: DELIVERED by Ravi
o2.assign(ravi);                              // works now
// o1.assign(ravi);                           // IllegalStateException: Cannot assign O101 when it is DELIVERED

spiceRoute.close();
// new Order(asha, spiceRoute);               // IllegalStateException: Spice Route is closed
```
All three problems from the start are gone:
1. `ravi.getCurrentOrder().getCustomer().getPhone()` walks the links (partner → order → customer) and reads the **current** number. Nothing was copied, so nothing went stale.
2. Ravi is an object that knows his order, so `assign` can ask `isFree()`.
3. Two partners called Ravi are two different objects. The order points at exactly one of them.

---

## One way or both ways?
**Prefer one way.** `Order → Customer` is enough for this app: an order needs its customer's phone, but nothing yet needs a customer's list of orders. Every extra direction is one more field to keep correct.

**Go both ways only when both sides must answer questions.** The order must say *who is delivering me?*, and the partner must say *am I free?*. So `Order ↔ DeliveryPartner` is two-way.

### ⚠️ The two-way trap: ends that disagree
Suppose each side had a public setter:
```java
order.setPartner(ravi);           // one end updated ...
                                  // ... and the caller forgot ravi.setCurrentOrder(order)
ravi.isFree();                    // true! Ravi gets a second order while carrying the first
```
Two fields that must agree are two chances to forget one. The fix is the same rule as `Ride.accept` in [Pillars §1](../../pillars/docs/01-encapsulation.md): **change both ends in one method.**
- `Order.assign` is the only way in. It sets `this.partner` **and** calls `partner.link(this)`.
- `link` and `unlink` are **package-private**, so code in other packages can't change one end on its own. (Code in the same package, such as `FoodApp`, still could. In a bigger project, `Order` and `DeliveryPartner` would sit in their own package.)

The rule this keeps true: **while an order is `OUT_FOR_DELIVERY`, `order.getPartner() == p` exactly when `p.getCurrentOrder() == order`.** After delivery, Ravi's side of the link ends (he's free), and the order keeps `partner` as a record of who delivered it.

### ⚠️ The other two-way trap: endless `toString`
If `Order.toString()` printed the whole partner, and `DeliveryPartner.toString()` printed its whole current order, each would call the other forever and end in a `StackOverflowError`. That's why `DeliveryPartner` prints only `currentOrder.getId()`, and `Order` prints only `partner.getName()`. The same trap waits in `equals` and `hashCode` on two-way links.

---

## More shapes of association
| Shape | Example | Java |
|---|---|---|
| One-to-one | `Order` ↔ `DeliveryPartner` (at a time) | a field on each side |
| One-to-many | a `Customer` with a list of saved addresses | `List<Address>` in `Customer` |
| Many-to-many | customers and their favourite restaurants | `List<Restaurant> favourites` in `Customer` (and, if two-way, `List<Customer> fans` in `Restaurant`) |
| Reflexive (a class linked to itself) | a customer who was **referred by** another customer | `private Customer referredBy;` in `Customer` |

**Association class.** Look at what `Order` really is: a link between **one customer** and **one restaurant** that carries data of its own (status, and soon items and a discount). UML calls a class like this an *association class*. Whenever a many-to-many link needs its own data ("when", "how much"), turn the link into a class.

---

## Interview gotchas
- **Association vs dependency?** A **field** vs a parameter or local variable. Association lasts as long as the field holds the reference; dependency lasts one method call. See [lesson 4](04-dependency.md).
- **Association vs aggregation and composition?** Plain association has no *whole and part* meaning. An order is not "made of" a customer. See [lesson 2](02-aggregation.md) and [lesson 3](03-composition.md).
- **Is every field an association?** No. Fields of simple value types (`String`, `int`, `double`, enums) are **attributes** and stay inside the class box. Fields that point to your own classes are associations, drawn as lines.
- **What do the arrowheads mean?** Navigability: which side can reach the other. No arrowheads usually means both ways.
- **How do you keep a two-way link correct?** Pick one class as the only entry point (`Order.assign`), change both ends inside it, and hide the other side's setter (package-private `link`).

---

## ❌ Next problem
The app wants **curated lists** on its home screen, such as "Late-night eats" and "Budget meals". Pizza Hub belongs in both. The first attempt lets each list create its own restaurants:
```java
public class CuratedList {
    private final List<Restaurant> restaurants = new ArrayList<>();

    public void add(String restaurantName) {
        restaurants.add(new Restaurant(restaurantName));   // each list makes its OWN Pizza Hub
    }
}
```
```java
lateNight.add("Pizza Hub");
budget.add("Pizza Hub");
pizzaHub.close();          // closes the REAL Pizza Hub, the one orders use ...
                           // ... but both lists hold their own copies, which still say "open"
```
Now there are three Pizza Hubs, and the home screen offers a closed restaurant twice. The lists should **point at** the real restaurant, not make new ones.

**Next:** [2. Aggregation →](02-aggregation.md)
