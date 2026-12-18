# 2. Aggregation: "A has B, and B lives on its own"

[← 1. Association](01-association.md) · [Overview](../README.md) · **Next:** [3. Composition →](03-composition.md)

---

## Concept
- **Aggregation** is an association that also means **whole and part**, where the part **has a life of its own**:
  - the part is created **outside** the whole and handed to it;
  - the same part may belong to **several** wholes at once;
  - when the whole goes away, the part **carries on**.
- In UML it's a solid line with a **hollow diamond ◇ at the whole**.
- In Java it's a field (usually a collection) filled with objects passed **in** through the constructor or an `add` method. The whole never calls `new` on its parts.
- **App analogy:** a playlist and its songs. Deleting a playlist doesn't delete the songs from your library, and one song can sit in many playlists. Our curated lists work the same way: "Late-night eats" contains Pizza Hub, and so does "Budget meals".

**Three questions to spot aggregation**
1. Is one object a **collection or group** of the others (a whole with parts)?
2. Can the part **exist without** this whole?
3. Can the part be **shared** by, or moved between, several wholes?

Yes, yes, and usually yes: aggregation.

## Start naive: what goes wrong
The problem from the end of [lesson 1](01-association.md): each list made its own restaurants.
```java
public void add(String restaurantName) {
    restaurants.add(new Restaurant(restaurantName));     // a NEW Pizza Hub per list
}
```
1. `pizzaHub.close()` changes the real restaurant, but the lists hold copies that still say "open".
2. Three objects claim to be Pizza Hub, and `==` says they are all different.
3. The list *creates* restaurants, as if it owned them. A list of favourites doesn't own the restaurants in it.

The list should **hold references to the real restaurants**, given to it from outside.

---

## Implement: `CuratedList.java`
```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CuratedList {
    private final String title;
    private final List<Restaurant> restaurants = new ArrayList<>();   // aggregation: parts come from outside

    public CuratedList(String title) {
        this.title = title;
    }

    public void add(Restaurant restaurant) {           // takes an EXISTING restaurant; never calls new Restaurant
        if (!restaurants.contains(restaurant)) {
            restaurants.add(restaurant);
        }
    }

    public void remove(Restaurant restaurant) {        // takes it off THIS list; the restaurant lives on
        restaurants.remove(restaurant);
    }

    public List<Restaurant> getRestaurants() {
        return Collections.unmodifiableList(restaurants);
    }

    public List<Restaurant> openNow() {
        List<Restaurant> open = new ArrayList<>();
        for (Restaurant r : restaurants) {
            if (r.isOpen()) {
                open.add(r);
            }
        }
        return open;
    }

    @Override
    public String toString() {
        return title + ": " + restaurants;
    }
}
```
| Member | Choice | Reason |
|---|---|---|
| `add(Restaurant)` | takes an object, not a name | The part is made elsewhere and **shared**, not copied |
| `remove(Restaurant)` | only removes it from the list | Leaving a whole doesn't end the part's life |
| `contains` check | no duplicates | `Restaurant` doesn't override `equals`, so this compares **identity**: "is this the same object?" |
| `getRestaurants()` | read-only view | The list protects **which** restaurants it holds ([Pillars §1](../../pillars/docs/01-encapsulation.md)). The restaurants themselves stay shared on purpose. |

---

## UML
```mermaid
classDiagram
    direction LR
    class CuratedList {
        -String title
        +add(Restaurant restaurant) void
        +remove(Restaurant restaurant) void
        +getRestaurants() List~Restaurant~
        +openNow() List~Restaurant~
    }
    class Restaurant {
        -String name
        -boolean open
        +isOpen() boolean
        +close() void
    }
    CuratedList "*" o-- "*" Restaurant : restaurants
```
- The **hollow diamond** sits on `CuratedList`, the whole.
- `*` next to `Restaurant`: a list holds any number of restaurants.
- `*` next to `CuratedList`: one restaurant can appear in **any number of lists**. This many-at-the-whole-end is something composition never allows (see [lesson 3](03-composition.md)).

### What it looks like in memory
```
 lateNight ──▶ CuratedList "Late-night eats"          CuratedList "Budget meals" ◀── budget
                 restaurants                            restaurants
                   ├──▶ Spice Route                       ├──▶ Dosa Corner
                   └─────────────────▶ Pizza Hub ◀────────┘
                                       ONE object, in two lists
```

---

## Try it
```java
Restaurant spiceRoute = new Restaurant("Spice Route");
Restaurant pizzaHub   = new Restaurant("Pizza Hub");
Restaurant dosaCorner = new Restaurant("Dosa Corner");

CuratedList lateNight = new CuratedList("Late-night eats");
lateNight.add(pizzaHub);
lateNight.add(spiceRoute);
lateNight.add(pizzaHub);                     // ignored: already on the list

CuratedList budget = new CuratedList("Budget meals");
budget.add(pizzaHub);
budget.add(dosaCorner);

pizzaHub.close();                            // ONE change ...
System.out.println(lateNight);               // Late-night eats: [Pizza Hub (closed), Spice Route]
System.out.println(budget);                  // Budget meals: [Pizza Hub (closed), Dosa Corner]   ... seen everywhere
System.out.println(lateNight.openNow());     // [Spice Route]
System.out.println(lateNight.getRestaurants().get(0) == budget.getRestaurants().get(0));   // true: the same object

lateNight.remove(pizzaHub);                  // off THIS list only
System.out.println(lateNight);               // Late-night eats: [Spice Route]
System.out.println(budget);                  // Budget meals: [Pizza Hub (closed), Dosa Corner]

budget = null;                               // the list is gone; all three restaurants are still there,
                                             // and orders can still be placed with them
// budget.getRestaurants().add(spiceRoute);  // (before the line above) UnsupportedOperationException: read-only view
```

---

## Aggregation vs plain association
In the code they look **the same**: a field holding references to objects made elsewhere. The difference is only in **meaning**:
- `Order → Customer` is association: an order isn't a *group* of customers.
- `CuratedList ◇ Restaurant` is aggregation: the list *is* a group of restaurants.

UML itself defines aggregation loosely, and some well-known authors (Martin Fowler, for one) recommend not using the hollow diamond at all. Interviewers still ask about it. A safe answer: *"Aggregation is a whole-part association where the part can exist on its own and can be shared. It's shown with a hollow diamond on the whole. In Java it looks like an ordinary reference field. The difference from plain association is meaning, not syntax."*

## Classic examples
| Whole ◇ | Part | Why the part lives on |
|---|---|---|
| `CuratedList` | `Restaurant` | Restaurants exist before and after any list |
| `Playlist` | `Song` | Deleting a playlist doesn't delete songs |
| `Team` | `Player` | A player can move to another team |
| `Department` | `Professor` | Closing a department doesn't end the professor's career |
| `DeliveryZone` | `DeliveryPartner` | A partner can move from the North zone to the South zone |

## Interview gotchas
- **Does deleting the whole delete the parts?** No. That's the defining property of aggregation.
- **Can a part be in two wholes?** In aggregation, yes. In composition, never.
- **Who creates the part?** In aggregation, someone **outside** the whole. If the whole creates the parts itself, you are probably looking at composition.
- **How is it different in Java code from association?** It isn't. The diamond records intent ("this is a group of those"), and the multiplicity records sharing.
- **Why return an unmodifiable list if the restaurants are shared anyway?** Two different things are being protected. The *membership* of the list belongs to the list. The *restaurants* belong to the app and are meant to be shared.

---

## ❌ Next problem
Orders need **items**: "1 x Paneer Tikka, 3 x Butter Naan". The first attempt treats items the way `CuratedList` treats restaurants: the caller builds them and hands them in.
```java
public class OrderLine {
    private MenuItem item;
    private int quantity;
    public OrderLine(MenuItem item, int quantity) { this.item = item; this.quantity = quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}

public class Order {
    private final List<OrderLine> lines;
    public Order(Customer customer, Restaurant restaurant, List<OrderLine> lines) {
        this.lines = lines;                                // keeps the CALLER's list
    }
    public List<OrderLine> getLines() { return lines; }   // hands out the REAL list
}
```
```java
List<OrderLine> cart = new ArrayList<>();
OrderLine paneerLine = new OrderLine(paneer, 1);
cart.add(paneerLine);
Order o1 = new Order(asha, spiceRoute, cart);
o1.place();

cart.add(new OrderLine(naan, 10));               // 1. o1 changes AFTER it was placed
paneerLine.setQuantity(50);                      // 2. ... and again, through a line the caller kept
Order o2 = new Order(kabir, spiceRoute, cart);   // 3. two orders share the same lines
o1.getLines().clear();                           // 4. emptying o1 empties o2 too
```
Asha ordered one paneer tikka, and the kitchen now sees fifty. Sharing was exactly right for restaurants, and exactly wrong here: a line of Asha's order means nothing outside Asha's order.

**Next:** [3. Composition →](03-composition.md)
