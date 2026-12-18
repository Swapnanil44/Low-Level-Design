# Designing UML Diagrams, From the Basics

UML (the **Unified Modeling Language**) is a standard way to draw software designs. In low-level design (LLD) it's the shared language of the whiteboard: before anyone writes code, the design is sketched as boxes and lines that every engineer reads the same way.

This guide starts from zero and ends with designing a small system from its requirements. It uses one example throughout: a **parking lot**, one of the most common LLD interview problems.

| # | Section | You'll learn |
|---|---------|--------------|
| 1 | [What UML is, and which parts matter for LLD](#1-what-uml-is-and-which-parts-matter-for-lld) | The 14 diagram types, and the 4 you'll actually use |
| 2 | [Class diagrams: the notation](#2-class-diagrams-the-notation) | Class boxes, visibility, the six relationship lines, multiplicity |
| 3 | [Designing a class diagram, step by step](#3-designing-a-class-diagram-step-by-step) | Turning requirements into classes, methods and relationships |
| 4 | [From the diagram to Java](#4-from-the-diagram-to-java) | How each part of a diagram becomes code |
| 5 | [Sequence diagrams](#5-sequence-diagrams) | Showing *how* objects work together in one scenario |
| 6 | [State diagrams](#6-state-diagrams) | Showing the life of one object |
| 7 | [Use case and activity diagrams](#7-use-case-and-activity-diagrams) | Who uses the system, and step-by-step flows |
| 8 | [Common mistakes](#8-common-mistakes) | What reviewers and interviewers catch |
| 9 | [Designing in an interview](#9-designing-in-an-interview) | The order to draw things in, with the time you have |
| 10 | [Tools and cheat sheet](#10-tools-and-cheat-sheet) | Mermaid, PlantUML, draw.io, and a one-screen summary |

> **Viewing the diagrams:** they are written in [Mermaid](https://mermaid.js.org/), which GitHub draws automatically. In VS Code, install the **Markdown Preview Mermaid Support** extension and open the preview (`Ctrl+Shift+V`).

---

## 1. What UML is, and which parts matter for LLD

A **diagram is a model**: a simplified picture of a system that shows the parts that matter for one question and leaves out the rest. A class diagram answers *"what are the pieces and how are they connected?"*. A sequence diagram answers *"what happens, in order, when a driver parks a car?"*. No single diagram shows everything, and none needs to.

UML 2.5 defines **14 diagram types** in two families:

| Family | Shows | Diagram types |
|---|---|---|
| **Structure** | what the system **is**: its parts and how they connect (doesn't change over time) | **Class**, Object, Package, Component, Composite structure, Deployment, Profile |
| **Behaviour** | what the system **does**: actions, messages and changes over time | **Sequence**, **State machine**, **Use case**, **Activity**, Communication, Interaction overview, Timing |

For LLD you need only a few:

| Diagram | Question it answers | How often in LLD |
|---|---|---|
| **Class diagram** | What classes exist, what they hold and do, and how they relate | Always. This is the core of LLD. |
| **Sequence diagram** | Which objects call which methods, in what order, for one scenario | Very often, for the 1 or 2 most important flows |
| **State diagram** | Which states one object moves through, and what moves it | When an object has a lifecycle (order, ticket, booking) |
| **Use case diagram** | Who uses the system and for what | Sometimes, to agree on scope at the start |
| **Activity diagram** | A step-by-step flow with decisions | Sometimes, for a tricky algorithm or process |

**UML is a language, not a law.** On a whiteboard, clarity beats strict notation. Use the standard symbols so others can read your diagram, and leave out detail that doesn't help.

---

## 2. Class diagrams: the notation

### 2.1 The class box
A class is a box with up to three compartments:
```
┌─────────────────────────────────────────┐
│               ParkingSpot               │   1. name
├─────────────────────────────────────────┤
│ - id : String                           │   2. attributes (fields)
│ - type : SpotType                       │      visibility name : type
├─────────────────────────────────────────┤
│ + canFit(vehicle : Vehicle) : boolean   │   3. operations (methods)
│ + occupy(vehicle : Vehicle) : void      │      visibility name(params) : return type
│ + vacate() : void                       │
└─────────────────────────────────────────┘
```
Only the name is required. Early in a design you often draw name-only boxes and fill in the compartments later.

The same class in Mermaid (which writes the type first, like Java):
```mermaid
classDiagram
    class ParkingSpot {
        -String id
        -SpotType type
        +canFit(Vehicle vehicle) boolean
        +occupy(Vehicle vehicle) void
        +vacate() void
    }
```

### 2.2 Visibility and other markers
| Symbol | Meaning | Java |
|---|---|---|
| `+` | public | `public` |
| `-` | private | `private` |
| `#` | protected | `protected` |
| `~` | package-private | no modifier |
| <u>underlined</u> (Mermaid: `$` after the member) | static | `static` |
| *italic* (Mermaid: `*` after the member) | abstract | `abstract` |

### 2.3 Special kinds of class
A **stereotype** in `<<double angle brackets>>` above the name says what kind of type it is:
```mermaid
classDiagram
    class PricingStrategy {
        <<interface>>
        +fee(Ticket ticket, LocalDateTime exitTime) double
    }
    class Vehicle {
        <<abstract>>
        -String plate
        +spotType()* SpotType
    }
    class SpotType {
        <<enumeration>>
        BIKE
        COMPACT
        LARGE
    }
```
- `<<interface>>`: only a contract.
- `<<abstract>>` (or the class name in *italics*): can't be created with `new`. Abstract methods are in italics, written `*` in Mermaid.
- `<<enumeration>>`: lists the fixed values in the attributes compartment.

### 2.4 The six relationship lines
These lines are the heart of a class diagram. Each line has two features: **solid or dashed**, and the **shape at the end**.

| Relationship | Means | In Java | Line | End shape | Draw it | Mermaid |
|---|---|---|---|---|---|---|
| **Dependency** | A *uses* B briefly | B is a parameter, local variable or return type | dashed | open arrow at B | `A - - - -> B` | `A ..> B` |
| **Association** | A *knows* B | A has a field of type B | solid | open arrow at B (none if both ways) | `A ───────> B` | `A --> B` |
| **Aggregation** | A *has* B, and B lives on its own | field; B is created elsewhere and can be shared | solid | hollow diamond at A | `A ◇─────── B` | `A o-- B` |
| **Composition** | A *owns* B, and B dies with A | field; A creates B and never shares it | solid | filled diamond at A | `A ◆─────── B` | `A *-- B` |
| **Generalization** | A *is a* B | `A extends B` | solid | hollow triangle at B | `A ───────▷ B` | `B <\|-- A` |
| **Realization** | A *implements* B | `A implements B` | dashed | hollow triangle at B | `A - - - -▷ B` | `B <\|.. A` |

```mermaid
classDiagram
    direction LR
    HourlyPricing ..> Ticket : dependency
    Ticket --> Vehicle : association
    Floor *-- ParkingSpot : composition
    Vehicle <|-- Car : generalization
    PricingStrategy <|.. HourlyPricing : realization
```
(Aggregation, the hollow diamond, appears in section 3.)

How to remember them:
- **Dashed is weaker** than solid with the same end: a dependency is weaker than an association, and realization (a promise) is weaker than generalization (real inherited code).
- **The diamond goes on the whole**, the triangle on the parent, and the arrowhead on the class being used or known.
- From weakest to strongest link between objects: **dependency → association → aggregation → composition**.

Every one of these is explained in depth, with runnable code, in [Class Relations](oop/relations/README.md).

### 2.5 Multiplicity
Numbers at the ends of a line say **how many** objects take part. Each number describes the end it's written next to.

| Notation | Means | Example |
|---|---|---|
| `1` | exactly one | a ticket is for exactly 1 vehicle |
| `0..1` | none or one | a spot holds 0 or 1 vehicle |
| `*` or `0..*` | any number | a lot has any number of active tickets |
| `1..*` | at least one | a floor has at least one spot |
| `2..4` | a range | a car has 2 to 4 doors |

Read a line in both directions: `Floor "1" *-- "1..*" ParkingSpot` means *each floor has one or more spots, and each spot is on exactly one floor.*

### 2.6 Navigability
An arrowhead on an association shows **which side holds the reference**. `Ticket --> Vehicle` means a ticket knows its vehicle, but a vehicle doesn't know its tickets. A line with no arrowheads means both sides know each other. Prefer one direction: each extra direction is another field to keep correct.

### 2.7 Attribute or line?
A field whose type is **another class in your diagram** is drawn as a **line**, labelled with the field name, and **not** listed in the box. Fields of simple types (`String`, `int`, `double`, dates, enums) stay in the box. Showing the same field both ways is a common mistake (see [section 8](#8-common-mistakes)).

---

## 3. Designing a class diagram, step by step

Knowing the symbols is half the job. The other half is deciding **which classes to draw**. This is a repeatable process.

### Step 1: Write down the requirements
Clarify the scope before drawing anything. For our parking lot:
1. The lot has several **floors**. Each floor has **parking spots** of three **types**: bike, compact and large.
2. A **vehicle** (bike, car or truck) needs a spot of its own type: bike → bike spot, car → compact spot, truck → large spot.
3. At entry, the driver gets a **ticket** for a free spot that fits. If none is free, entry is refused.
4. At exit, the driver **pays a fee** based on time parked and spot type, and the spot becomes free.
5. Pricing rules will change (hourly now, a flat weekend price later).

Also decide what is **out of scope**: here, no reservations, no payment details, no display boards.

### Step 2: Find candidate classes (the nouns)
Underline every **noun** in the requirements, then sort them:

| Noun | Decision | Why |
|---|---|---|
| parking lot | **class** `ParkingLot` | The system's entry point |
| floor | **class** `Floor` | Holds spots and finds free ones |
| parking spot | **class** `ParkingSpot` | Has state (free or taken) and rules (what fits) |
| spot type | **enum** `SpotType` | A fixed set of values |
| vehicle | **abstract class** `Vehicle` | Never just "a vehicle"; always a bike, car or truck |
| bike, car, truck | **subclasses** of `Vehicle` | Each is a kind of vehicle |
| ticket | **class** `Ticket` | Has data of its own (entry time, spot) |
| fee | **method result**, not a class | Just a number worked out at exit |
| pricing rule | **interface** `PricingStrategy` | Requirement 5 says it will vary |
| time parked, entry time | **attribute** of `Ticket` | A simple value |
| driver | **actor**, not a class | Uses the system from outside (see [section 7](#7-use-case-and-activity-diagrams)) |

Rules of thumb:
- A noun with **its own data and behaviour** is a class.
- A noun that is **just a value** (a time, an amount, a name) is an attribute.
- A noun with a **fixed set of values** is an enum.
- A noun that **varies** ("pricing will change") is an interface with several implementations.
- People outside the system are **actors**, not classes (unless the system must store data about them).

### Step 3: Find responsibilities (the verbs)
Each **verb** becomes a method. Put it on the class that **has the data it needs**:

| Verb | Method | Owner, and why |
|---|---|---|
| park a vehicle | `park(Vehicle) : Ticket` | `ParkingLot`: the entry point |
| find a free spot | `findFreeSpot(Vehicle) : ParkingSpot` | `Floor`: it holds the spots |
| check whether a vehicle fits | `canFit(Vehicle) : boolean` | `ParkingSpot`: it knows its type and whether it's taken |
| which spot type a vehicle needs | `spotType() : SpotType` | `Vehicle`, abstract: each subclass answers differently |
| work out the fee | `fee(Ticket, LocalDateTime) : double` | `PricingStrategy`: the rule that varies |
| leave and pay | `unpark(Ticket) : double` | `ParkingLot`: the exit point |
| free a spot | `vacate()` | `ParkingSpot` |

If one class collects most of the verbs, it's turning into a **god class**. Push each behaviour to the class that owns the data.

### Step 4: Connect the classes
For each pair of classes that work together, pick the relationship by asking these questions in order:
```mermaid
flowchart TD
    Q1{"Does A extend or implement B?"}
    Q1 -- "extends" --> G["Generalization"]
    Q1 -- "implements" --> R["Realization"]
    Q1 -- "No" --> Q2{"Does A keep B in a field?"}
    Q2 -- "No, only uses it in a method" --> D["Dependency"]
    Q2 -- "Yes" --> Q3{"Is B a part of A?"}
    Q3 -- "No" --> A["Association"]
    Q3 -- "Yes" --> Q4{"Does A create B, never share it,<br/>and B ends when A ends?"}
    Q4 -- "No" --> AG["Aggregation"]
    Q4 -- "Yes" --> C["Composition"]
```
Applied to the parking lot:

| Pair | Relationship | Reasoning |
|---|---|---|
| `ParkingLot` – `Floor` | composition ◆ | The lot creates its floors; a floor isn't shared and doesn't exist without the lot |
| `Floor` – `ParkingSpot` | composition ◆ | Same: spots are built into one floor |
| `ParkingSpot` – `Vehicle` | association | A spot knows the vehicle parked in it; the vehicle comes and goes on its own |
| `Ticket` – `Vehicle`, `Ticket` – `ParkingSpot` | association | A ticket refers to them; it doesn't own either |
| `ParkingLot` – `Ticket` | association | The lot keeps the active tickets, but the driver carries them away |
| `ParkingLot` – `PricingStrategy` | association | The lot keeps a pricing rule in a field (it's handed one, so it can be swapped) |
| `HourlyPricing` – `PricingStrategy` | realization | `HourlyPricing implements PricingStrategy` |
| `HourlyPricing` – `Ticket` | dependency | It only reads a ticket passed to `fee(..)` |
| `Bike`, `Car`, `Truck` – `Vehicle` | generalization | Each *is a* vehicle |

The skeleton so far, with names only:
```mermaid
classDiagram
    ParkingLot *-- Floor
    Floor *-- ParkingSpot
    ParkingSpot --> Vehicle
    Ticket --> Vehicle
    Ticket --> ParkingSpot
    ParkingLot --> Ticket
    ParkingLot --> PricingStrategy
    PricingStrategy <|.. HourlyPricing
    HourlyPricing ..> Ticket
    Vehicle <|-- Bike
    Vehicle <|-- Car
    Vehicle <|-- Truck
```
**Aggregation, for contrast.** If the lot had a `MonthlyPass` listing the vehicles allowed to park free, that would be `MonthlyPass o-- Vehicle`: the pass groups vehicles that exist on their own, and one car could appear on several passes.

### Step 5: Add multiplicities
Go round every line and ask *"how many at this end, for one at the other end?"*:
- a lot has `1..*` floors; a floor belongs to `1` lot;
- a floor has `1..*` spots; a spot is on `1` floor;
- a spot holds `0..1` vehicle; a vehicle is in `0..1` spot;
- a ticket is for `1` vehicle and `1` spot; a lot has `*` active tickets.

### Step 6: Find what varies, and hide it behind an interface or an abstract class
Look for words like *"different kinds of"*, *"will change"*, *"more types later"*:
- *"pricing rules will change"* → `PricingStrategy` interface. `ParkingLot` depends only on the interface, so a `WeekendFlatPricing` is one new class and nothing else changes. (This is the **Strategy** pattern.)
- *"bike, car or truck"* → abstract `Vehicle` with an abstract `spotType()`. Adding an electric car is one new class, not a new `if` branch.

### Step 7: Add attributes, method signatures and enums
The finished class diagram:
```mermaid
classDiagram
    class ParkingLot {
        -String name
        +park(Vehicle vehicle) Ticket
        +unpark(Ticket ticket) double
    }
    class Floor {
        -int number
        +findFreeSpot(Vehicle vehicle) ParkingSpot
    }
    class ParkingSpot {
        -String id
        -SpotType type
        +canFit(Vehicle vehicle) boolean
        +occupy(Vehicle vehicle) void
        +vacate() void
    }
    class SpotType {
        <<enumeration>>
        BIKE
        COMPACT
        LARGE
    }
    class Vehicle {
        <<abstract>>
        -String plate
        +getPlate() String
        +spotType()* SpotType
    }
    class Bike {
        +spotType() SpotType
    }
    class Car {
        +spotType() SpotType
    }
    class Truck {
        +spotType() SpotType
    }
    class Ticket {
        -String id
        -LocalDateTime entryTime
    }
    class PricingStrategy {
        <<interface>>
        +fee(Ticket ticket, LocalDateTime exitTime) double
    }
    class HourlyPricing {
        -double ratePerHour
        +fee(Ticket ticket, LocalDateTime exitTime) double
    }

    ParkingLot "1" *-- "1..*" Floor : floors
    Floor "1" *-- "1..*" ParkingSpot : spots
    ParkingSpot "0..1" --> "0..1" Vehicle : parkedVehicle
    Ticket "*" --> "1" Vehicle : vehicle
    Ticket "*" --> "1" ParkingSpot : spot
    ParkingLot "1" --> "*" Ticket : activeTickets
    ParkingLot --> "1" PricingStrategy : pricing
    PricingStrategy <|.. HourlyPricing
    HourlyPricing ..> Ticket : fee(ticket)
    Vehicle <|-- Bike
    Vehicle <|-- Car
    Vehicle <|-- Truck
```
`SpotType` has no line of its own: like `String`, an enum is a simple value, so it appears as `-SpotType type` inside `ParkingSpot`.

### Step 8: Review the diagram
Walk through it with a checklist before calling it done:
- [ ] **Every requirement has a home.** Trace each one: "refuse entry when full" → `ParkingLot.park` gets no spot from any floor.
- [ ] **Each class has one clear job**, and no class does everything.
- [ ] **Behaviour sits with the data.** `canFit` is on `ParkingSpot`, not on `ParkingLot` reading the spot's fields.
- [ ] **Every line has a type, the right end shape and multiplicities.**
- [ ] **Inheritance is real IS-A** that will always hold, not just a way to reuse code.
- [ ] **Things that vary are behind an interface or an abstract class.**
- [ ] **Nothing is shown twice** (a field in the box *and* as a line).
- [ ] **No JDK plumbing** such as `ArrayList` or `HashMap` drawn as classes.

---

## 4. From the diagram to Java

Every part of the diagram has a direct Java form:

| Diagram | Java |
|---|---|
| class box | `class ParkingSpot { ... }` |
| `<<interface>>`, `<<abstract>>`, `<<enumeration>>` | `interface`, `abstract class`, `enum` |
| `- id : String` | `private String id;` |
| `+ canFit(vehicle : Vehicle) : boolean` | `public boolean canFit(Vehicle vehicle)` |
| association `"0..1"` | a field that may be `null` |
| association `"1"` | a field set in the constructor (often `final`) |
| association `"*"` | a collection field, such as `List<Ticket>` |
| composition ◆ | a field whose objects are created **inside** the class |
| aggregation ◇ | a field filled with objects passed **in** |
| dependency | a parameter, local variable or return type |
| generalization ▷ | `extends` |
| realization ▷ (dashed) | `implements` |

Three classes from the diagram, written out:
```java
public enum SpotType { BIKE, COMPACT, LARGE }

public abstract class Vehicle {                     // <<abstract>>
    private final String plate;                     // - plate : String

    protected Vehicle(String plate) { this.plate = plate; }

    public String getPlate() { return plate; }
    public abstract SpotType spotType();            // + spotType() : SpotType   (italic = abstract)
}

public class Car extends Vehicle {                  // Vehicle <|-- Car
    public Car(String plate) { super(plate); }

    @Override
    public SpotType spotType() { return SpotType.COMPACT; }
}

public class ParkingSpot {
    private final String id;                        // - id : String
    private final SpotType type;                    // - type : SpotType   (an enum: stays in the box)
    private Vehicle parkedVehicle;                  // the line  ParkingSpot "0..1" --> "0..1" Vehicle : parkedVehicle

    public ParkingSpot(String id, SpotType type) {
        this.id = id;
        this.type = type;
    }

    public boolean canFit(Vehicle vehicle) {
        return parkedVehicle == null && vehicle.spotType() == type;
    }

    public void occupy(Vehicle vehicle) {
        if (!canFit(vehicle)) {
            throw new IllegalStateException(id + " can't take " + vehicle.getPlate());
        }
        parkedVehicle = vehicle;
    }

    public void vacate() { parkedVehicle = null; }
}
```
The opposite direction works too. Reading existing code and drawing its class diagram (**reverse engineering**) is a good way to understand an unfamiliar codebase.

---

## 5. Sequence diagrams

A class diagram shows what **can** talk to what. A sequence diagram shows what **does** happen, message by message, in **one scenario**.

### 5.1 The parts
| Part | Looks like | Means |
|---|---|---|
| **Lifeline** | a box at the top with a dashed line going down | One object (or actor) over time. Time flows **downwards**. |
| **Synchronous message** | solid line, filled arrowhead | A normal method call: the caller waits for it to finish |
| **Return** | dashed line, open arrowhead | The value coming back (often left out when obvious) |
| **Asynchronous message** | solid line, open arrowhead | Fire and forget: the caller doesn't wait (events, queues) |
| **Activation bar** | a thin rectangle on a lifeline | The object is busy running a method |
| **Combined fragment** | a labelled box around some messages | `alt` (if / else), `opt` (if), `loop`, `par` (in parallel), `break` |

### 5.2 Example: a driver parks a car
```mermaid
sequenceDiagram
    actor Driver
    participant Lot as ParkingLot
    participant Floor as Floor
    participant Spot as ParkingSpot
    participant Ticket as Ticket

    Driver->>+Lot: park(car)
    loop each floor, until a spot is found
        Lot->>+Floor: findFreeSpot(car)
        Floor->>Spot: canFit(car)
        Spot-->>Floor: true / false
        Floor-->>-Lot: spot or null
    end
    alt a spot was found
        Lot->>Spot: occupy(car)
        Lot->>Ticket: new Ticket(car, spot, now)
        Lot-->>Driver: ticket
    else the lot is full
        Lot-->>Driver: LotFullException
    end
    deactivate Lot
```
How to draw one:
1. Pick **one** scenario ("park a car", not "everything the lot does").
2. Put the **actor** who starts it on the left, then the objects in the order they're first called.
3. Draw the first message from the actor, then follow the calls the code would make, top to bottom.
4. Wrap repeated or conditional parts in `loop`, `alt` or `opt`.
5. Check it against the class diagram: every message must be a method that exists on the receiver's class, and every caller must be able to reach the receiver (through a field, a parameter or a return value). A missing method or link here means the class diagram needs fixing.

---

## 6. State diagrams

A state diagram shows the **life of one object**: the states it can be in, and which events move it from one to another. Draw one whenever an object has a status field.

### 6.1 The parts
| Part | Looks like | Means |
|---|---|---|
| Initial state | filled circle ● | Where the object's life starts |
| State | rounded box | A situation the object can be in (`ACTIVE`, `PAID`) |
| Transition | arrow labelled `event [guard] / action` | The **event** that triggers it, an optional **guard** condition that must be true, and an optional **action** that runs |
| Final state | circle in a ring ◉ | The end of the object's life |

### 6.2 Example: a parking ticket
```mermaid
stateDiagram-v2
    [*] --> ACTIVE : issued at entry
    ACTIVE --> PAID : pay(fee)
    PAID --> CLOSED : exit gate scanned [within 15 min of paying]
    PAID --> ACTIVE : exit gate scanned [more than 15 min after paying] / charge the extra time
    ACTIVE --> LOST : reportLost() / charge the full-day fee
    LOST --> CLOSED : fee paid
    CLOSED --> [*]
```
Reading it gives you code directly: a `TicketStatus` enum with four values, one method per event, and a check in each method that the current state allows it (`pay()` is only allowed when `ACTIVE`). Any transition missing from the diagram is a move the code must **refuse**. [Pillars §1](oop/pillars/docs/01-encapsulation.md) builds exactly this for a ride.

---

## 7. Use case and activity diagrams

### 7.1 Use case diagram: who does what
Drawn at the very start, to agree on **scope**: who uses the system (**actors**) and what they can do with it (**use cases**).
```
                ┌──────────────── Parking Lot system ────────────────┐
                │                                                    │
     O          │        ( Take a ticket )                           │
    /|\ ────────┼─────── ( Pay at exit ) ─ ─ «include» ─ ─▶ ( Compute fee )
    / \         │        ( Report a lost ticket ) ─ ─ «extend» ─ ─ ▶ ( Pay at exit )
   Driver       │                                                    │
                │                                                    │
     O          │        ( Add a floor )                             │
    /|\ ────────┼─────── ( Change pricing )                          │
    / \         │                                                    │
   Admin        └────────────────────────────────────────────────────┘
```
- **Actor** (stick figure): a person or outside system, **outside** the boundary box.
- **Use case** (oval): one goal the actor achieves, written as a verb phrase.
- **«include»**: the included use case **always** happens as part of the other (paying always computes the fee).
- **«extend»**: optional extra behaviour that **sometimes** happens (a lost ticket adds steps to paying).

Mermaid has no use case diagram, so draw it by hand, in draw.io or in PlantUML. Each use case often becomes one public method, and each actor's use cases tell you which entry points the system needs.

### 7.2 Activity diagram: a flow with decisions
Like a flowchart: actions, decisions, and (in full UML) parallel branches.
```mermaid
flowchart TD
    start((start)) --> scan[Scan ticket at exit]
    scan --> paid{Already paid?}
    paid -- "yes" --> grace{Within 15 min of paying?}
    grace -- "yes" --> open[Open gate]
    grace -- "no" --> extra[Charge extra time]
    paid -- "no" --> fee[Compute fee] --> pay[Take payment]
    extra --> pay
    pay --> open
    open --> free[Free the spot] --> done(((end)))
```
| Part | Looks like |
|---|---|
| Start / end | filled circle / circle in a ring |
| Action | rounded box |
| Decision / merge | diamond |
| Fork / join (parallel steps) | a thick bar |

Use one when the **steps** are the hard part (a refund policy, a matching algorithm). If the hard part is *which object does what*, use a sequence diagram instead.

---

## 8. Common mistakes

| Mistake | Why it's wrong | Fix |
|---|---|---|
| A field listed in the box **and** drawn as a line | The same thing shown twice; readers wonder if there are two | References to your classes → lines. Simple values → in the box. |
| Diamond on the wrong end | `ParkingSpot ◆── Floor` says the spot owns the floor | The diamond always goes on the **whole** |
| Inheritance for roles or for reuse | `Driver extends Vehicle`, or `Admin extends Driver` when a person can switch roles | Use IS-A only when it is always true. Otherwise use association or composition. |
| Every noun becomes a class | `Fee`, `Hour` and `EntryTime` boxes with nothing in them | Values are attributes; computed numbers are method results |
| A god class | `ParkingLot` finds spots, prices tickets and frees spots itself | Move each behaviour to the class that owns the data |
| Two-way arrows everywhere | Each extra direction is a field to keep in sync | Default to one way; add the other only when the code needs it |
| No multiplicities | "Does a floor have one spot or many?" stays unanswered | Write a number at both ends of every association |
| Drawing JDK classes | `ParkingLot ◆── ArrayList` hides the real relationship | Draw `ParkingLot ◆── Floor` with multiplicity `1..*` |
| Every getter and setter listed | Noise that hides the real behaviour | Show the methods that matter for the design |
| One diagram for everything | Unreadable, and still incomplete | One class diagram for structure, plus one sequence diagram per important flow |

---

## 9. Designing in an interview

A typical LLD round is 45 to 60 minutes. A good order to work in:

| # | Step | What you produce | Time |
|---|---|---|---|
| 1 | **Clarify requirements** | A short list of must-haves and what's out of scope. Ask questions: how many floors? which vehicle types? how is the price worked out? | 5 min |
| 2 | **Actors and use cases** | A few lines, or a quick use case diagram | 2–3 min |
| 3 | **Core classes** | Name-only boxes from the nouns (section 3, step 2) | 5 min |
| 4 | **Relationships and multiplicity** | The lines between the boxes | 5–10 min |
| 5 | **Key attributes and methods** | Fill in only the boxes that matter | 5–10 min |
| 6 | **One sequence diagram** | The main flow ("park a car") | 5 min |
| 7 | **Extensibility** | Point at the interfaces: "a new pricing rule is one new class" | 2–3 min |
| 8 | **Code the core** | The 2 or 3 central classes, if asked | the rest |

Talk while you draw: say why you chose composition over aggregation, or an interface over an `if` chain. The reasoning counts as much as the boxes.

---

## 10. Tools and cheat sheet

### Tools
| Tool | Good for |
|---|---|
| **Mermaid** | Diagrams written as text inside Markdown; GitHub draws them. Used in this repo. |
| **PlantUML** | Text-based, with fuller UML support (use case diagrams, stricter notation) |
| **draw.io** (diagrams.net) | Free drag-and-drop editor, with a VS Code extension |
| **Pen and paper / whiteboard** | Interviews and first drafts. Practise drawing by hand. |

Mermaid syntax used in this guide:
```
classDiagram                          sequenceDiagram                stateDiagram-v2
  class A {                             actor User                     [*] --> S1
    <<interface>>                       participant B as Name          S1 --> S2 : event [guard] / action
    -Type field                         A->>B: call()                  S2 --> [*]
    +method(Type p) Return              B-->>A: result
    +abstractOne()*                     A-)B: async event
    +staticOne()$                       loop / alt / opt ... end
  }
  A "1" *-- "*" B : label
```

### One-screen summary
```
 CLASS BOX       name | - private  + public  # protected  ~ package | static underlined, abstract italic

 RELATIONS       A - - - -> B   dependency       uses B in a method (parameter, local)
                 A ───────> B   association      has a field of type B
                 A ◇─────── B   aggregation      whole A, part B lives on its own
                 A ◆─────── B   composition      whole A creates and owns part B
                 A ───────▷ B   generalization   A extends B
                 A - - - -▷ B   realization      A implements B

 MULTIPLICITY    1   0..1   *   1..*      (written at the end it counts)

 PROCESS         requirements → nouns (classes) → verbs (methods) → relationships
                 → multiplicity → what varies (interfaces) → details → review

 OTHER DIAGRAMS  sequence: one scenario, messages over time
                 state: one object's lifecycle
                 use case: actors and goals (scope)
                 activity: steps and decisions
```

### Where to go next in this repo
- [Class Relations](oop/relations/README.md): each of the six relationships in depth, with a runnable Java app and a diagram for every step.
- [OOP in Java](oop/README.md): the object-oriented basics that every class diagram is built from.
