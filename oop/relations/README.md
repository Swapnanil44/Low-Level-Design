# Class Relations in Java

## The scenario: a small food-delivery app

You'll build a small food-delivery app (customers, restaurants, orders and delivery partners) one step at a time. As in the earlier topics, each lesson starts with a **problem** in the current code, and the relation from that lesson fixes it. That way you learn *why* each relation exists, not only what its arrow looks like.

[Building Blocks](../buildingblocks/README.md) taught the **tools** and [The Four Pillars](../pillars/README.md) taught what a **single class** should do. This topic is about how classes **connect to each other**: which object knows which, who owns whom, and how to draw it all as a **UML class diagram**.

This time every relation has **its own file**. Read them in order: each one ends with a problem that the next one fixes.

| # | Lesson | In one line | Problem it solves in the app | What you build |
|---|--------|-------------|------------------------------|----------------|
| 1 | [Association](docs/01-association.md) | A **knows** B | An order stores the partner as the text `"Ravi"`, so nobody can tell Ravi is already busy | `OrderStatus`, `Customer`, `Restaurant`, `DeliveryPartner`, `Order` (v1) |
| 2 | [Aggregation](docs/02-aggregation.md) | A **has** B, and B lives on its own | Each curated list keeps its own copy of "Pizza Hub", so closing the restaurant doesn't show up everywhere | `CuratedList` |
| 3 | [Composition](docs/03-composition.md) | A **owns** B, and B dies with A | A caller can change an order's items after it was placed, or share them with another order | `MenuItem`, `OrderLine`, `Order` (v2) |
| 4 | [Dependency](docs/04-dependency.md) | A **uses** B for a moment | `Order` keeps a field for every helper it touches only once | `Coupon` (class), `BillPrinter`, `Order` (final) |
| 5 | [Realization](docs/05-realization.md) | A **implements** interface B | There are two kinds of coupon, and `Order` shouldn't care which one it gets | `Coupon` (interface), `FlatCoupon`, `PercentCoupon` |
| 6 | [Putting it together](docs/06-putting-it-together.md) | | Run a full evening of orders, then choose the right relation for new code | `FoodApp`, full class diagram, practice tasks |
| 7 | [Rapid-fire interview Q&A](docs/07-interview-qa.md) | | Last-minute revision | — |

---

## Two families of relations

**Between objects** (one object refers to, or uses, another at runtime). From weakest to strongest:
```
 weakest ───────────────────────────────────────────────────────────────▶ strongest

 Dependency          Association         Aggregation          Composition
 "uses"              "knows"             "has"                "owns"
 parameter, local    a field             a field; the part    a field; the part is
 variable, return    pointing at         comes from outside,  created inside, never
 type, static call   another object      can be shared and    shared, and its life
                                         outlives the whole   ends with the whole
```
Aggregation and composition are **special kinds of association**: associations that also mean "whole and part".

**Between types** (one class or interface is built on another, at compile time):
- **Generalization**: `class Car extends Vehicle`. This is inheritance, covered in [Pillars §3](../pillars/docs/03-inheritance.md).
- **Realization**: `class FlatCoupon implements Coupon`, covered in [lesson 5](docs/05-realization.md).

---

## UML class diagrams: a 5-minute primer

### Why bother?
A UML class diagram is how engineers sketch a design on a whiteboard before writing code. In a low-level-design interview you are often expected to draw one. Every lesson here shows the Java code **and** its diagram, so you learn to go both ways.

### A class box
```
┌────────────────────────────────────────────┐
│                   Order                    │  1. name   (<<interface>> or <<enumeration>> above it if needed)
├────────────────────────────────────────────┤
│ - id : String                              │  2. attributes:  visibility name : type
│ - status : OrderStatus                     │
├────────────────────────────────────────────┤
│ + place() : void                           │  3. operations:  visibility name(params) : return type
│ + assign(partner : DeliveryPartner) : void │
└────────────────────────────────────────────┘
```
| Symbol | Meaning | Java |
|---|---|---|
| `+` | public | `public` |
| `-` | private | `private` |
| `#` | protected | `protected` |
| `~` | package-private | no modifier |
| <u>underlined</u> (Mermaid: `$` at the end) | static | `static` |
| *italic* (Mermaid: `*` at the end) | abstract | `abstract` |
| `<<interface>>` above the name | an interface | `interface` |

Strict UML writes `name : Type`. The Mermaid diagrams in these notes write `Type name`, which reads more like Java. Both are fine on a whiteboard.

**A field that points to another class of your design is drawn as a line, not listed in the box.** `Order` has a `customer` field, but you see it as the line from `Order` to `Customer`. Fields of simple types (`String`, `int`, `double`, enums) stay in the box.

### The six lines
| Relation | Means | Java | Line | Head | Draw it | Mermaid |
|---|---|---|---|---|---|---|
| Dependency | A **uses** B briefly | parameter, local variable, return type | dashed | open arrow at B | `A - - - -> B` | `A ..> B` |
| Association | A **knows** B | field of type B | solid | open arrow at B (none if both ways) | `A ───────> B` | `A --> B` |
| Aggregation | A **has** B; B lives on its own | field, B passed in from outside | solid | hollow diamond at A | `A ◇─────── B` | `A o-- B` |
| Composition | A **owns** B; B dies with A | field, B created inside A | solid | filled diamond at A | `A ◆─────── B` | `A *-- B` |
| Generalization | A **is a** B | `A extends B` | solid | hollow triangle at B | `A ───────▷ B` | `B <\|-- A` |
| Realization | A **implements** B | `A implements B` | dashed | hollow triangle at B | `A - - - -▷ B` | `B <\|.. A` |

Memory aids:
- **Dashed means weaker** than the solid line with the same head: dependency is weaker than association, realization (just a contract) is weaker than generalization (real inherited code).
- **The diamond sits on the whole**, the triangle on the parent, and the arrowhead on the thing being used or known.

The same six lines, drawn with classes from this app (and `Vehicle` from Pillars):
```mermaid
classDiagram
    direction LR
    BillPrinter ..> Order : dependency
    Order --> Customer : association
    CuratedList o-- Restaurant : aggregation
    Order *-- OrderLine : composition
    Vehicle <|-- Car : generalization
    Coupon <|.. FlatCoupon : realization
```

### Multiplicity: "how many?"
Written at each end of a line. It says how many objects at **that** end are linked to **one** object at the other end.

| Notation | Means | In this app |
|---|---|---|
| `1` | exactly one | every `Order` has exactly 1 `Customer` |
| `0..1` | zero or one (optional) | an `Order` has no `DeliveryPartner` until one is assigned |
| `*` (or `0..*`) | any number, maybe none | a `Customer` can have any number of orders |
| `1..*` | at least one | a placed order has at least one line |

`Order "*" --> "1" Customer` reads both ways: *each order has exactly **1** customer; each customer has **any number** (`*`) of orders.*

In Java: `1` is usually a `final` field set in the constructor, `0..1` is a field that may be `null`, and `*` is a collection such as `List<Order>`.

### Navigability: "who can reach whom?"
An arrowhead on an association shows which side holds the reference. `Order --> Customer`: an order can find its customer, but a customer doesn't keep a list of orders. A line with **no** arrowheads means both sides know each other (`Order -- DeliveryPartner`).

---

## The app at a glance
This is where the seven lessons end up. Don't worry about the details yet: lesson 6 has the full diagram with every field and method.
```mermaid
classDiagram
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
    class Coupon {
        <<interface>>
    }
```

---

## Final file layout
Every Java file in this topic starts with `package relations.code;`. The **source root** is `oop/`, so the package name is the same as the folder path (`relations/code/` → `relations.code`).
```
oop/
└── relations/
    ├── README.md                 this overview + the UML primer (start here)
    ├── docs/                     one file per lesson
    │   ├── 01-association.md
    │   ├── 02-aggregation.md
    │   ├── 03-composition.md
    │   ├── 04-dependency.md
    │   ├── 05-realization.md
    │   ├── 06-putting-it-together.md
    │   └── 07-interview-qa.md
    │
    └── code/
        ├── FoodApp.java          main()                            lesson 6 (use it to test every stage)
        ├── OrderStatus.java      enum                              lesson 1
        ├── Customer.java         association (one way)             lesson 1
        ├── Restaurant.java       association + aggregation target  lesson 1
        ├── DeliveryPartner.java  association (two way)             lesson 1
        ├── Order.java            evolves: v1 lesson 1 → v2 lesson 3 → final lesson 4
        ├── CuratedList.java      aggregation                       lesson 2
        ├── MenuItem.java         immutable value                   lesson 3
        ├── OrderLine.java        composition (the part)            lesson 3
        ├── BillPrinter.java      dependency                        lesson 4
        ├── Coupon.java           evolves: class lesson 4 → interface lesson 5
        ├── FlatCoupon.java       realization                       lesson 5
        └── PercentCoupon.java    realization                       lesson 5
```

### Compile & run (from inside `oop/`, not `oop/relations/`)
```bash
javac -d out relations/code/*.java && java -cp out relations.code.FoodApp
```
- The code snippets leave out the `package relations.code;` line to keep them short. Your real files need it.
- Until lesson 6, `FoodApp` can only use the classes you've written so far. Keep it small and grow it with each lesson.
- Every output shown in these notes comes from compiling and running the code.

### Viewing the diagrams
The diagrams are written in [Mermaid](https://mermaid.js.org/syntax/classDiagram.html). GitHub draws them automatically. In VS Code, install the **Markdown Preview Mermaid Support** extension, then open the Markdown preview (`Ctrl+Shift+V`).

---

## Where this leads next
- **SOLID principles.** Dependency and realization together give you the **Dependency Inversion Principle**, already visible in lesson 5: `Order` depends on the `Coupon` interface, never on `FlatCoupon`.
- **Design patterns.** Most patterns are just a particular arrangement of these six lines. Once you can read the diagrams, the patterns are much easier to learn.
