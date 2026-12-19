# The Four Pillars of OOP in Java

## The scenario: a small ride-booking app

You'll build a small ride-booking app (think of a city taxi app) one step at a time. Each section starts with a **problem** in the current code, and the pillar from that section fixes it. That way you learn *why* each pillar exists, not only its definition.

Every section has its own file in [`docs/`](docs/). Read them in order: each one ends with the problem the next one fixes.

This topic builds on [Building Blocks](../buildingblocks/README.md). There you learned the **tools**: classes, constructors, access modifiers, interfaces and abstract classes. Here you learn the four **ideas** those tools exist for.

| # | Pillar | Problem it solves in the app | What you build |
|---|--------|------------------------------|----------------|
| 1 | [Encapsulation](docs/01-encapsulation.md) | Anyone can set a wallet to `-500` or mark a ride `COMPLETED` before a driver even accepted it | `RideStatus`, `Wallet`, `Location`, `Ride` (v1) |
| 2 | [Abstraction](docs/02-abstraction.md) | `Ride` has to know how card payments talk to a bank | `PaymentMethod`, `WalletPayment`, `CashPayment`, `CardPayment` |
| 3 | [Inheritance](docs/03-inheritance.md) | `Bike`, `Auto` and `Car` copy-paste the same fields and methods | `Vehicle`, `Bike`, `Auto`, `Car`, `LuxuryCar`, `RideHistory` |
| 4 | [Polymorphism](docs/04-polymorphism.md) | Fare rules per vehicle turn into a fragile `if (vehicle instanceof ...)` chain | `Vehicle` (final), `Ride` (final) |
| 5 | [Putting it together](docs/05-putting-it-together.md) | Run a full day of rides | `RideApp` |
| 6 | [How the pillars connect](docs/06-how-the-pillars-connect.md) | One line of code that uses all four | — |
| 7 | [Rapid-fire interview Q&A](docs/07-interview-qa.md) | Last-minute revision | — |

### Final file layout
Every file in this topic starts with `package pillars.code;`. The **source root** is `oop/`, so the package name is the same as the folder path (`pillars/code/` → `pillars.code`).
```
oop/
└── pillars/
    ├── README.md            start here: scenario, lesson list, how to run
    ├── docs/                one file per section
    │   ├── 01-encapsulation.md
    │   ├── 02-abstraction.md
    │   ├── 03-inheritance.md
    │   ├── 04-polymorphism.md
    │   ├── 05-putting-it-together.md
    │   ├── 06-how-the-pillars-connect.md
    │   └── 07-interview-qa.md
    │
    └── code/
        ├── RideApp.java        main()                        §5 (use it to test every stage)
        ├── RideStatus.java     enum                          §1
        ├── Wallet.java         encapsulation                 §1
        ├── Location.java       immutable class               §1
        ├── Ride.java           evolves: v1 §1 → final §4
        ├── PaymentMethod.java  interface (abstraction)       §2
        ├── WalletPayment.java  implements PaymentMethod      §2
        ├── CashPayment.java    implements PaymentMethod      §2
        ├── CardPayment.java    implements PaymentMethod      §2
        ├── Vehicle.java        evolves: v1 §3 → final §4
        ├── Bike.java           extends Vehicle               §3 → §4
        ├── Auto.java           extends Vehicle               §3 → §4
        ├── Car.java            extends Vehicle               §3 → §4
        ├── LuxuryCar.java      extends Car (multilevel)      §3 → §4
        └── RideHistory.java    composition over inheritance  §3
```

### Compile & run (from inside `oop/`, not `oop/pillars/`)
```bash
javac -d out pillars/code/*.java && java -cp out pillars.code.RideApp
```
- The code snippets in the lessons leave out the `package pillars.code;` line to keep them short. Your real files need it.
- Until [§4](docs/04-polymorphism.md), `RideApp` can only use the classes you've written so far. Keep it small and grow it with each section.

### The city map used in every example
To keep the maths simple, places sit on a grid measured in km, and distance is a straight line:
```
 y (km north)
 28 ┤                                   ● Airport (21, 28)
    │
 12 ┤              ● Mall (9, 12)
  8 ┤          ● Office (6, 8)
  0 ●──────────────────────────────────────────▶ x (km east)
   Home (0, 0)

 Home → Office = 10 km     Office → Mall = 5 km     Mall → Airport = 20 km
```
