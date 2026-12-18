# 1. Association: "A knows B"

[← Overview](../README.md) · **Next:** [2. Aggregation →](02-aggregation.md)

---

## Concept

### What is an association?
An **association** means **one object knows about another object and can reach it whenever it needs to.**

Think about a food order in a delivery app. While your food is on the way, the order needs to:
- call **you** if the rider can't find your building,
- check with the **restaurant** whether it's open,
- tell you **which rider** is bringing your food.

So the order has to *know* three other things: a customer, a restaurant and a delivery partner. That "knows" is an association.

In one line: **A knows B** = A keeps B around so it can talk to B later.

### How you write it in Java
You give the class a **field whose type is another class you wrote**:
```java
public class Order {
    private Customer customer;          // the order knows its customer
    private Restaurant restaurant;      // ... and its restaurant
    private DeliveryPartner partner;    // ... and who is delivering it
}
```
Three things to notice:
- **The field points at the real object.** `customer` is not a copy of Asha's details. It leads to the actual `Customer` object for Asha. Whatever Asha's object says *right now* is what the order sees.
- **The order didn't create Asha.** Asha's object already existed (she signed up long ago). It was **handed in** to the order, usually through the constructor or a method like `assign(partner)`.
- **Not every field is an association.** `private String id;` or `private int quantity;` are just plain values, called **attributes**. A field is an association only when its type is **one of your own classes**, like `Customer` or `Restaurant`.

### One class, many objects
When we say "`Order` is associated with `Customer`", we're describing the rule at the **class** level: *every order has a customer.*

At runtime, that rule turns into many actual connections between **objects**:
- order `O101` → Asha
- order `O102` → Asha
- order `O103` → Vikram

Each of these single connections is called a **link**. The association is the rule, and the links are the real connections that follow it, just as a class is the blueprint and objects are the real things built from it.

### What makes it "just" an association
An association is the **loosest** kind of lasting relationship. The two objects know each other, and that's all. Four things are true:

1. **Nobody owns anybody.** An order *knows* a customer, but a customer is not a *part* of an order. You'd say "the order **knows** Asha", never "the order is **made of** Asha".
2. **Each object lives its own life.** Asha existed before her order, and she'll still be there after it's delivered. Ravi joined the app on his own, and he goes on to the next delivery when this one ends. Deleting an order doesn't delete Asha or Ravi.
3. **The same object can be known by many.** All of Asha's orders point at the **same** Asha object. There is only one Asha, not one copy per order.
4. **It lasts.** The link stays for as long as the field holds the object. Compare that with a method that only *receives* an object as a parameter, uses it once and forgets it. That short-lived "uses" is a different relationship, called a **dependency** ([lesson 4](04-dependency.md)).

> **Coming up next:** sometimes one object *is* a part of another, like a restaurant in a curated list or an item in an order. Those are stronger, special kinds of association: **aggregation** ([lesson 2](02-aggregation.md)) and **composition** ([lesson 3](03-composition.md)). Plain association, this lesson, has no "part of" meaning at all.

### Three questions that describe any association
Whenever you see two connected classes, ask these three questions.

**1. What does the link mean?** (its **name** or **role**)
Give the connection a meaning in plain words: "an order is **placed by** a customer", "an order is **delivered by** a partner". The word for the other side usually becomes the **field name**: the order calls its rider `partner`, and the rider calls the order `currentOrder`.

**2. Who can reach whom?** (**navigability**)
- **One way:** an order can find its customer (`order.getCustomer()`), but the `Customer` class has no field listing its orders. So a customer can't find its orders.
- **Both ways:** an order knows its rider, **and** the rider knows the order he's carrying. Each class has a field pointing at the other.

The simple rule: **a class can reach another only if it has a field for it.**

**3. How many on each side?** (**multiplicity**)
| You write | It means | Example |
|---|---|---|
| `1` | exactly one | an order has exactly one customer |
| `0..1` | none or one | an order has no rider until one is assigned |
| `*` | any number, even zero | a customer can have any number of orders |
| `1..*` | at least one | a restaurant must have at least one dish on its menu |

Ask the question from **both** sides: "how many customers does one order have?" (**1**) and "how many orders can one customer have?" (**any number**). The [UML section](#uml) below shows how each answer turns into Java.

### App analogy
On the order screen you see *"Ravi is delivering your food"* and a **Call** button. When you tap it, the app calls Ravi's **current** number. That works because the order is linked to Ravi himself, not to a number someone wrote down when the order was created.

The order *knows* Ravi. It doesn't *own* him. When the food arrives, the order is finished, but Ravi carries on and picks up his next delivery.

## Start naive: what goes wrong
The first attempt at `Order` doesn't link to other objects at all. It **copies the values it needs** into its own fields, as plain text:
```java
public class Order {
    private final String customerName;
    private final String customerPhone;    // a COPY, taken when the order was created
    private String partnerName;            // just text: "Ravi"

    public Order(String customerName, String customerPhone) {
        this.customerName = customerName;
        this.customerPhone = customerPhone;
    }

    public void assign(String partnerName)  { this.partnerName = partnerName; }
    public String getCustomerPhone()        { return customerPhone; }
    public String getPartnerName()          { return partnerName; }
}
```
It compiles, and for a single, quick order it even works. Three problems show up as soon as the app is used for real.

### Problem 1: copies go stale
```java
Customer asha = new Customer("Asha", "98450-11111");
Order o1 = new Order(asha.getName(), asha.getPhone());   // the phone is COPIED here

asha.changePhone("98450-99999");                          // Asha updates her number in her profile
o1.getCustomerPhone();                                     // "98450-11111": the OLD number
```
Asha changes her phone number while her food is on the way. Her profile is updated, but the order still holds the copy it took when it was created, so Ravi calls a dead number.

**Why:** the phone number now lives in **two places** (the `Customer` and the `Order`), and nothing keeps them in sync. Changing one doesn't change the other. To fix it you'd have to find every order that ever copied Asha's phone and update each one, and the code has no way to find them. Every extra copy is another place to forget.

### Problem 2: text can't do anything, so rules can't be enforced
```java
Order o2 = new Order("Vikram", "98860-22222");
o1.assign("Ravi");
o2.assign("Ravi");             // also accepted: Ravi now "carries" two orders at once
```
The rule is *"a delivery partner carries one order at a time"*. To enforce it, `assign` needs to ask Ravi **"are you busy?"**. But `"Ravi"` is only text. A `String` has no `isFree()` method and no field that remembers which order Ravi is carrying, so the rule has nowhere to live. Nothing stops the same name being written onto any number of orders.

**Why:** a rule about Ravi needs **state** (which order he's carrying) and **behaviour** (`isFree()`). State and behaviour together are an **object**. A name in a `String` is only a label *about* Ravi, not Ravi himself.

### Problem 3: a name isn't an identity
```java
// two different people, both called Ravi
o1.assign("Ravi");
o1.getPartnerName().equals("Ravi");   // true ... but WHICH Ravi?
```
Two partners are both called Ravi. The order says `"Ravi"`. Which one has the food? Strings are compared by **value**: any two `"Ravi"`s are equal, so they can't tell two people apart.

**Why:** objects have **identity**. `new DeliveryPartner("Ravi")` called twice gives two **different** objects (`==` is `false`), even though their names are the same. A reference points at exactly one of them. A string only *describes* someone, and two people can share a description.

And because the order holds only a name, it can't go any further either: it can't reach Ravi's phone, his location, or anything else about him.

### The root cause: copying values vs. holding a reference

| | Copy the values (`String customerPhone`) | Hold a reference (`Customer customer`) |
|---|---|---|
| **Freshness** | a snapshot, frozen when the copy was taken | always the current state |
| **Where the data lives** | duplicated in every object that copied it | in **one** place: the single source of truth |
| **Behaviour** | none: text can't answer questions | can call methods: `isFree()`, `getPhone()`, `isOpen()` |
| **Identity** | compared by content, so two "Ravi"s are the same | compared by identity, so each Ravi is a different object |
| **Navigation** | dead end | can follow further links: `order → partner → current order → …` |

Copying data out of an object gives you a snapshot that goes stale and can't *do* anything. Keep a **reference to the object** instead. That reference is an association.

> **When a copy *is* right.** Sometimes you *want* a frozen value: a **historical record** that must not change later. The price Asha paid should stay what it was at checkout, even if the restaurant raises its prices tomorrow. Ask: *"If the source changes later, should this object see the change?"* If **yes**, keep a reference (association). If **no**, copy the value.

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
