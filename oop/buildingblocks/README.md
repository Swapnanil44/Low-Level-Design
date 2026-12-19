# Building Blocks of OOP in Java

## The scenario: a small bank

You'll build a small banking system one step at a time. Each section starts with a **problem** in the current code, and the concept from that section fixes it. That way you learn *why* each concept exists, not only its syntax.

Every section has its own file in [`docs/`](docs/). Read them in order: each one ends with the problem the next one fixes.

| # | Concept | Problem it solves in the bank | What you build |
|---|---------|-------------------------------|----------------|
| 1 | [Class & Object](docs/01-class-and-object.md) | We need a blueprint for "an account" and many real accounts | `Account` (v1) |
| 2 | [Constructors](docs/02-constructors.md) | Accounts get created half-filled (`null` owner, no number) | `Customer`, `Account` (v2) |
| 3 | [Access Modifiers](docs/03-access-modifiers.md) | Anyone can write `account.balance = -999999` | `Account` (v3), encapsulated |
| 4 | [Interface](docs/04-interface.md) | The bank must alert customers by SMS *or* email, and more channels later | `Notifier`, `SmsNotifier`, `EmailNotifier` |
| 5 | [Abstract Class](docs/05-abstract-class.md) | Savings and Current accounts share 90% of their code but have different withdraw rules | `Account` (final), `SavingsAccount`, `CurrentAccount` |
| 6 | [Interface vs Abstract Class](docs/06-interface-vs-abstract-class.md) | Savings accounts *and* Fixed Deposits both earn interest, but an FD is not an account | `InterestBearing`, `FixedDeposit` |
| 7 | [Putting it together](docs/07-putting-it-together.md) | Run the whole bank | `BankApp` |
| 8 | [Rapid-fire interview Q&A](docs/08-interview-qa.md) | Last-minute revision | — |

### Final file layout
Every file in this topic starts with `package buildingblocks.code;`. The **source root** is `oop/`, so the package name is the same as the folder path (`buildingblocks/code/` → `buildingblocks.code`).
```
oop/
└── buildingblocks/
    ├── README.md             start here: scenario, lesson list, how to run
    ├── docs/                 one file per section
    │   ├── 01-class-and-object.md
    │   ├── 02-constructors.md
    │   ├── 03-access-modifiers.md
    │   ├── 04-interface.md
    │   ├── 05-abstract-class.md
    │   ├── 06-interface-vs-abstract-class.md
    │   ├── 07-putting-it-together.md
    │   └── 08-interview-qa.md
    │
    └── code/
        ├── BankApp.java          main()                       §7 (use it to test every stage)
        ├── Customer.java         class, constructor           §2
        ├── Account.java          evolves: v1 §1 → v2 §2 → v3 §3 → abstract §5
        ├── Notifier.java         interface                    §4
        ├── SmsNotifier.java      implements Notifier          §4
        ├── EmailNotifier.java    implements Notifier          §4
        ├── SavingsAccount.java   extends Account              §5 (+ InterestBearing in §6)
        ├── CurrentAccount.java   extends Account              §5
        ├── InterestBearing.java  interface                    §6
        ├── FixedDeposit.java     implements InterestBearing   §6
        └── access/               optional package experiment  §3
```

### Compile & run (from inside `oop/`, not `oop/buildingblocks/`)
```bash
javac -d out buildingblocks/code/*.java && java -cp out buildingblocks.code.BankApp
```
- `-d out` puts the `.class` files in `oop/out/` instead of next to your sources.
- `java` needs the **fully qualified** class name, `buildingblocks.code.BankApp`, because `BankApp` is in a package. It loads it from `out/buildingblocks/code/BankApp.class`.
- The code snippets in the lessons leave out the `package buildingblocks.code;` line to keep them short. Your real files need it.
