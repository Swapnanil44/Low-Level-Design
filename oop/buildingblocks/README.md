# Building Blocks of OOP in Java

## The scenario: a small bank

You'll build a small banking system one step at a time. Each section starts with a **problem** in the current code, and the concept from that section fixes it. That way you learn *why* each concept exists, not only its syntax.

| # | Concept | Problem it solves in the bank | What you build |
|---|---------|-------------------------------|----------------|
| 1 | Class & Object | We need a blueprint for "an account" and many real accounts | `Account` (v1) |
| 2 | Constructors | Accounts get created half-filled (`null` owner, no number) | `Customer`, `Account` (v2) |
| 3 | Access Modifiers | Anyone can write `account.balance = -999999` | `Account` (v3), encapsulated |
| 4 | Interface | The bank must alert customers by SMS *or* email, and more channels later | `Notifier`, `SmsNotifier`, `EmailNotifier` |
| 5 | Abstract Class | Savings and Current accounts share 90% of their code but have different withdraw rules | `Account` (final), `SavingsAccount`, `CurrentAccount` |
| 6 | Interface vs Abstract Class | Savings accounts *and* Fixed Deposits both earn interest, but an FD is not an account | `InterestBearing`, `FixedDeposit` |
| 7 | Putting it together | Run the whole bank | `BankApp` |
| 8 | Rapid-fire interview Q&A | Last-minute revision | — |

### Final file layout
Every file in this topic starts with `package buildingblocks;`. The **source root** is `oop/`, so the package name is the same as the folder name.
```
oop/
└── buildingblocks/
    ├── README.md             these notes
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
javac -d out buildingblocks/*.java && java -cp out buildingblocks.BankApp
```
- `-d out` puts the `.class` files in `oop/out/` instead of next to your sources.
- `java` needs the **fully qualified** class name, `buildingblocks.BankApp`, because `BankApp` is in a package. It loads it from `out/buildingblocks/BankApp.class`.
- The code snippets below leave out the `package buildingblocks;` line to keep them short. Your real files need it.

---

## 1. Class & Object

### Concept
- A **class** is a **blueprint**. It defines the **state** (fields) and **behaviour** (methods) that something has.
- An **object** is a **real instance** of that blueprint, created at runtime with `new`. Every object has **its own copy** of the fields.
- **Bank analogy:** "Account" is the *form* the bank designed (account number, owner, balance, deposit, withdraw). Asha's account and Ravi's account are two filled-in forms: separate **objects** made from one **class**.

### Implement: `Account.java` (v1, deliberately naive)
```java
public class Account {
    String accountNumber;
    String ownerName;
    double balance;

    void deposit(double amount) {
        balance += amount;
    }

    void withdraw(double amount) {
        balance -= amount;
    }

    void printDetails() {
        System.out.println(accountNumber + " | " + ownerName + " | balance " + balance);
    }
}
```

Try it in `BankApp.main`:
```java
Account a1 = new Account();          // object 1
a1.accountNumber = "ACC1001";
a1.ownerName = "Asha";
a1.deposit(5000);

Account a2 = new Account();          // object 2: its own separate fields
a2.accountNumber = "ACC1002";
a2.ownerName = "Ravi";
a2.deposit(2000);

Account sameAsA1 = a1;               // copies the REFERENCE, not the object
sameAsA1.withdraw(1000);

a1.printDetails();                   // ACC1001 | Asha | balance 4000.0   <- changed via sameAsA1!
a2.printDetails();                   // ACC1002 | Ravi | balance 2000.0   <- untouched
System.out.println(a1 == sameAsA1);  // true: same object
```

### What happens in memory
```
   STACK (references)              HEAP (objects)
 ┌────────────┐            ┌────────────────────────────┐
 │ a1        ─┼──────┬────▶│ Account                    │
 ├────────────┤      │     │  accountNumber = "ACC1001" │
 │ sameAsA1  ─┼──────┘     │  ownerName     = "Asha"    │
 ├────────────┤            │  balance       = 4000.0    │
 │ a2        ─┼──┐         └────────────────────────────┘
 └────────────┘  │         ┌────────────────────────────┐
                 └────────▶│ Account                    │
                           │  accountNumber = "ACC1002" │
                           │  ownerName     = "Ravi"    │
                           │  balance       = 2000.0    │
                           └────────────────────────────┘
```
- A variable like `a1` is a **reference** that holds the object's address. The object itself lives on the **heap**.
- `sameAsA1 = a1` creates **no new object**. It is a second name for the same account.
- `==` asks "same object?" and `.equals()` asks "same content?" (only if the class overrides it).
- When no reference points to an object any more, it becomes eligible for **garbage collection**.

### `this`, `static`, default values
- **`this`** = the current object. It tells a field apart from a parameter (`this.balance = balance`), calls another constructor (`this(...)`), or passes the object along.
- **`static`** = belongs to the **class**, with one shared copy, not one per object. Used in §2 for the account-number counter.

  | | Instance member | `static` member |
  |---|---|---|
  | One copy per | object | class |
  | Called via | `account.getBalance()` | `Customer.getTotalCustomers()` |
  | Can use `this` / instance fields? | yes | **no**, because there may be no object |

- **Default values:** fields get `0`, `0.0`, `false` or `null`. **Local variables get none**, so reading one before assigning it is a compile error.

### ❌ Problems left in v1
```java
Account a3 = new Account();
a3.printDetails();      // null | null | balance 0.0   <- an account with no number and no owner
a1.balance = -999999;   // nothing stops this
a1.withdraw(50000);     // overdrawn, no check
```
Problem 1 is fixed by **constructors** (§2). Problems 2 and 3 are fixed by **access modifiers** (§3).

---

## 2. Constructors

### Concept
A **constructor** runs automatically when `new` creates an object. Its job is to put the object into a **valid starting state**, so a half-built account can't exist.

> Why did `new Account()` work in v1 even though we wrote no constructor? Because the compiler added a **default no-arg constructor**. It only does that when you write **none**.

### Rules
1. Same name as the class.
2. **No return type**, not even `void`. Writing `void Account() {}` makes it an ordinary **method**, not a constructor. This is a classic trick question.
3. If you write **any** constructor, the compiler's default one disappears, so `new Account()` stops compiling.
4. `this(...)` (call another constructor of this class) or `super(...)` (call the parent's) must be the **first statement**, and you can only have one of them.
5. Constructors are **not inherited**, but a subclass always calls a parent constructor. If you don't write `super(...)`, the compiler inserts `super()`.
6. They can be `public / protected / default / private`, but **not** `static`, `final` or `abstract`.

### Implement: `Customer.java`
```java
public class Customer {
    private static int totalCustomers = 0;    // one copy, shared by the class

    private final String name;
    private final String email;
    private final String phone;

    public Customer(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        totalCustomers++;                     // counts every Customer object created
    }

    public String getName()  { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    public static int getTotalCustomers() {
        return totalCustomers;
    }
}
```
(`private` and `final` are explained in §3. For now, read `private` as "only this class can touch it" and `final` as "set once".)

### Implement: `Account.java` (v2)
```java
public class Account {
    static int nextNumber = 1001;        // shared counter for ALL accounts

    String accountNumber;
    Customer owner;                      // an object can hold another object
    double balance;

    // Parameterized constructor: the "main" one
    Account(Customer owner, double openingBalance) {
        this.accountNumber = "ACC" + nextNumber++;   // auto-generated and unique
        this.owner = owner;
        this.balance = openingBalance;
    }

    // Overloaded constructor: zero-balance account
    Account(Customer owner) {
        this(owner, 0);                  // constructor chaining: must be the FIRST line
    }

    void deposit(double amount)  { balance += amount; }
    void withdraw(double amount) { balance -= amount; }

    void printDetails() {
        System.out.println(accountNumber + " | " + owner.getName() + " | balance " + balance);
    }
}
```
```java
Customer asha = new Customer("Asha", "asha@mail.com", "9876500001");
Account a1 = new Account(asha, 5000);   // ACC1001 | Asha | balance 5000.0
Account a2 = new Account(asha);         // ACC1002 | Asha | balance 0.0
// new Account();                       // compile error: no no-arg constructor any more
```

### Types of constructors
| Type | Bank example | Use |
|---|---|---|
| Default (compiler-generated) | v1 `Account` | Only when you wrote none |
| No-arg | `Account() { ... }` | Your own defaults |
| Parameterized | `Account(Customer, double)` | Force the required data at creation |
| Overloaded + chained | `Account(Customer)` → `this(owner, 0)` | Convenience, with the logic kept in **one** place |
| Copy | `Customer(Customer other)` | Clone state. **Don't** give `Account` one, because two accounts with the same number is a bug. It's a design decision, not automatic. |
| Private | `private RbiRules() {}` | Singleton / utility class: no outside `new` |

### Initialization order (asked surprisingly often)
1. `static` fields and `static {}` blocks run **once**, when the class is first loaded (`nextNumber = 1001`)
2. The parent constructor runs (`super(...)`)
3. Instance field initializers and `{}` blocks run
4. The rest of the constructor body runs

### ❌ Problem left in v2
Fields are still open: `a1.balance = -999999;` compiles, and `withdraw` happily overdraws.

---

## 3. Access Modifiers

### Concept
Access modifiers decide **who can see or use** a class member. They are how you get **encapsulation**: hide the data, and expose only safe operations that enforce the rules.

**Bank analogy:** you can't walk into the vault and edit your balance. You go to the counter (`deposit` / `withdraw`), and the teller checks the rules first.

| Modifier | Same class | Same package | Subclass in another package | Everywhere |
|---|:---:|:---:|:---:|:---:|
| `private` | ✅ | ❌ | ❌ | ❌ |
| *(default / package-private)* | ✅ | ✅ | ❌ | ❌ |
| `protected` | ✅ | ✅ | ✅ (through inheritance only) | ❌ |
| `public` | ✅ | ✅ | ✅ | ✅ |

From narrowest to widest: **private < default < protected < public**.

### Rules
- A **top-level class** can only be `public` or default. `private` and `protected` are allowed only on *nested* classes.
- **One `public` class per file**, and the file name must match it.
- When **overriding**, you can keep or **widen** visibility, never narrow it (`protected` → `public` is OK; `public` → `private` is a compile error).
- Interface methods are implicitly `public`, so the methods that implement them must be `public` too.
- The usual design is **private fields, public methods**, plus `final` for anything that must never change.

### Implement: `Account.java` (v3, encapsulated)
```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Account {
    private static int nextNumber = 1001;

    private final String accountNumber;                  // never changes after creation
    private final Customer owner;
    private final List<String> statement = new ArrayList<>();
    private double balance;                              // NO public setter

    public Account(Customer owner, double openingBalance) {
        if (openingBalance < 0) {
            throw new IllegalArgumentException("Opening balance cannot be negative");
        }
        this.accountNumber = "ACC" + nextNumber++;
        this.owner = owner;
        this.balance = openingBalance;
        statement.add("OPENED with " + openingBalance);
    }

    public Account(Customer owner) {
        this(owner, 0);
    }

    // READ access: getters
    public String getAccountNumber() { return accountNumber; }
    public Customer getOwner()       { return owner; }
    public double getBalance()       { return balance; }

    public List<String> getStatement() {
        return Collections.unmodifiableList(statement);  // a read-only view, not the real list
    }

    // WRITE access: only through operations that enforce the rules
    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit must be positive");
        balance += amount;
        statement.add("DEPOSIT " + amount);
    }

    public boolean withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal must be positive");
        if (amount > balance) {
            return false;                                // insufficient funds
        }
        balance -= amount;
        statement.add("WITHDRAW " + amount);
        return true;
    }
}
```
```java
Account a1 = new Account(asha, 5000);
a1.withdraw(50000);              // false: blocked
a1.withdraw(1000);               // true
a1.getBalance();                 // 4000.0
// a1.balance = -999999;         // compile error: balance has private access
```

### Why each choice was made
| Member | Modifier | Reason |
|---|---|---|
| `balance` | `private`, no setter | It may only change through `deposit` / `withdraw`, which validate |
| `accountNumber`, `owner` | `private final` | Readable, but fixed for life |
| `getStatement()` | returns `unmodifiableList` | Returning `statement` directly would let callers do `getStatement().add("DEPOSIT 1000000")`. A `private` field is only private if you don't hand out a mutable reference to it. |
| `nextNumber` | `private static` | Outside code must not reset the counter |

> Money note: `double` keeps the examples simple. Real banking code uses `BigDecimal` (or `long` paise), because `0.1 + 0.2 != 0.3` in floating point.

### Optional experiment: see `default` vs `protected` for yourself
These two only differ **across packages**, so build this small standalone set in two sub-packages of `buildingblocks`.

> **Rule: the package name must match the folder path, counted from the source root.**
> Here the source root is `oop/`. So `oop/buildingblocks/access/bank/Branch.java` must declare `package buildingblocks.access.bank;`, not `package access.bank;` or `package bank;`. VS Code reports a mismatch as *"The declared package ... does not match the expected package ..."*.
> The same rule is why the JVM can find classes: `buildingblocks.access.bank.Branch` is loaded from `out/buildingblocks/access/bank/Branch.class`.
>
> Note that `buildingblocks.access.bank` is a **completely separate package** from `buildingblocks`. Java has no "sub-package" access, so the dots only organize folders and give no extra visibility.

`oop/buildingblocks/access/bank/Branch.java`
```java
package buildingblocks.access.bank;

public class Branch {
    public    String ifsc       = "OOPB0001234"; // everyone
    protected double cashLimit  = 500000;        // same package + subclasses
              int    staffCount = 12;            // (default) same package only
    private   String vaultCode  = "7391";        // this class only
}
```

`oop/buildingblocks/access/bank/Auditor.java` (same package, not a subclass)
```java
package buildingblocks.access.bank;

public class Auditor {
    void audit(Branch b) {
        System.out.println(b.ifsc);              // OK public
        System.out.println(b.cashLimit);         // OK protected (same package)
        System.out.println(b.staffCount);        // OK default  (same package)
        // System.out.println(b.vaultCode);      // ERROR private
    }
}
```

`oop/buildingblocks/access/outside/Visitor.java` (different package, not a subclass)
```java
package buildingblocks.access.outside;

import buildingblocks.access.bank.Branch;

public class Visitor {
    void look(Branch b) {
        System.out.println(b.ifsc);              // OK public
        // System.out.println(b.cashLimit);      // ERROR protected
        // System.out.println(b.staffCount);     // ERROR default
        // System.out.println(b.vaultCode);      // ERROR private
    }
}
```

`oop/buildingblocks/access/outside/MiniBranch.java` (different package, **is** a subclass)
```java
package buildingblocks.access.outside;

import buildingblocks.access.bank.Branch;

public class MiniBranch extends Branch {
    void report(Branch other) {
        System.out.println(ifsc);                // OK public
        System.out.println(cashLimit);           // OK protected, through inheritance (this)
        // System.out.println(other.cashLimit);  // ERROR! not through a parent-type reference
        // System.out.println(staffCount);       // ERROR default
    }
}
```
```bash
# from inside oop/ (the source root), NOT from oop/buildingblocks/access
javac -d out buildingblocks/access/bank/*.java buildingblocks/access/outside/*.java   # compiles
# Uncomment any "ERROR" line, compile again and read the message.
```
> `other.cashLimit` is the classic trap. In another package, a subclass reaches `protected` members **only through its own inheritance** (`this`, or a reference of the subclass type), not through any `Branch` reference.

### ❌ Next problem
The bank now wants to **alert the customer** on every transaction: SMS for some customers, email for others, and maybe WhatsApp next year. Putting `if (channel.equals("SMS")) ... else if ...` inside `Account` means editing `Account` for every new channel.

---

## 4. Interface

### Concept
An **interface** is a **contract**. It says **what** something can do, never **how**. Classes that `implements` it promise to provide the methods.

- It models a **CAN-DO** capability: "can send a notification", "can earn interest".
- `Account` will depend on the **interface** `Notifier`, not on `SmsNotifier`. That is **loose coupling**: adding `WhatsAppNotifier` later needs **zero changes** to `Account` (the Open/Closed Principle).
- A class can implement **many** interfaces, which gives multiple inheritance of *type* without the diamond problem of *state*.

### What an interface can contain
| Member | Implicit modifiers | Since | Who calls it, and how |
|---|---|---|---|
| Constants | `public static final` | always | Anyone: `Notifier.BANK_NAME` |
| Abstract methods | `public abstract` | always | Anyone, on an object: `sms.send(..)` |
| `default` methods (with a body) | `public` | Java 8 | Anyone, on an object: `sms.sendAlert(..)` |
| `static` methods | `public` | Java 8 | Anyone, on the **interface name** only: `Notifier.silent()` |
| `private` methods | `private` | Java 9 | Only code **inside the interface** |
| Instance fields / constructors | ❌ not allowed | — | — |

#### First, what "implicit modifiers" means
Inside an interface, the compiler **adds keywords for you**. You write the short form on the left, and Java treats it exactly like the long form on the right:

```java
// What you WRITE inside an interface          // What the compiler READS
String BANK_NAME = "OOP Bank";                  public static final String BANK_NAME = "OOP Bank";
void send(Customer to, String message);         public abstract void send(Customer to, String message);
default void sendAlert(...) { ... }             public default void sendAlert(...) { ... }
static Notifier silent() { ... }                public static Notifier silent() { ... }
```
Writing the long form is legal but redundant, so most developers use the short form. Interviewers like to ask what the hidden keywords are.

#### And what "Since" means
It is the Java version that first allowed that member.
- **Before Java 8**, an interface could hold only **constants + abstract methods**, a pure contract with no code at all.
- **Java 8** added `default` and `static` methods, so interfaces can now carry some code.
- **Java 9** added `private` methods, helpers to keep that code tidy.

### Implement: `Notifier.java` (one example of every member)
```java
public interface Notifier {

    // 1. Constant: really  public static final String BANK_NAME = "OOP Bank";
    String BANK_NAME = "OOP Bank";

    // 2. Abstract method: really  public abstract void send(...);  no body
    void send(Customer to, String message);

    // 3. Default methods: have a body, every implementer gets them for free
    default void sendAlert(Customer to, String message) {
        send(to, tag("ALERT", message));
    }

    default void sendOtp(Customer to, int otp) {
        send(to, tag("OTP", "your one-time password is " + otp));
    }

    // 4. Static method: belongs to the interface itself, called as Notifier.silent()
    static Notifier silent() {
        return (to, message) -> { };             // a Notifier that does nothing
    }

    // 5. Private method: helper for the default methods, invisible outside this interface
    private String tag(String label, String message) {
        return label + "! " + message;
    }
}
```

### Each member explained

#### 1. Constants: `public static final`
```java
String BANK_NAME = "OOP Bank";
```
Each hidden keyword has a reason:
- **`static`**: you can never create a `Notifier` object, so there's no object to hold a per-object value. The variable can only belong to the interface itself.
- **`final`**: an interface has no constructor and no state, so nothing could set the value or keep track of changes to it. It must be a fixed value.
- **`public`**: it's part of the contract that everyone can read.

```java
Notifier.BANK_NAME                  // read it from anywhere using the interface name
BANK_NAME                           // inside SmsNotifier: inherited, so no prefix needed
Notifier.BANK_NAME = "Fake Bank";   // ❌ cannot assign a value to static final variable BANK_NAME
```
```java
interface Broken { int count; }     // ❌ "= expected": a constant must be given a value right away
```

#### 2. Abstract methods: `public abstract`
```java
void send(Customer to, String message);    // just a signature and a semicolon, no { body }
```
- **`abstract`**: the interface only says *"every Notifier can send"*. It doesn't say *how*. Each implementing class **must** write the body, or the class doesn't compile.
- **`public`**: the contract is meant to be called by anyone, such as `Account`.
- The catch: because the interface method is `public`, the class's version **must also be `public`**. Leaving out `public` makes it package-private, which is *narrower*, and Java never allows narrowing visibility when overriding (§3):
  ```java
  class SmsNotifier implements Notifier {
      void send(Customer to, String message) { ... }
      // ❌ cannot implement send(Customer,String) in Notifier
      //    attempting to assign weaker access privileges; was public
  }
  ```

#### 3. `default` methods: a method **with a body** (Java 8)
```java
default void sendAlert(Customer to, String message) {
    send(to, tag("ALERT", message));
}
```
- Every implementing class **gets this method automatically**. `SmsNotifier` never writes `sendAlert`, yet `sms.sendAlert(..)` works.
- A default method can call the **abstract** methods (`send`). At runtime, the real object's `send` runs, so SMS alerts go by SMS and email alerts go by email.
- A class **may override** it if it wants different behaviour, and can still reuse the original through `Notifier.super`. (This is an optional variation. §7's expected output assumes you did **not** add it.)
  ```java
  public class EmailNotifier implements Notifier {
      // ... send(..) as before ...

      @Override
      public void sendAlert(Customer to, String message) {
          Notifier.super.sendAlert(to, message.toUpperCase());   // reuse the interface's version
      }
  }
  ```
- **Why Java added them (a favourite interview question).** Imagine 50 classes in the codebase already implement `Notifier`, and the bank wants to add `sendOtp`:
  - If `sendOtp` is **abstract**, all 50 classes stop compiling until each one implements it.
  - If `sendOtp` is **default**, all 50 keep working and get `sendOtp` for free.

  This is exactly how Java 8 added `forEach()` and `stream()` to `List` / `Collection` without breaking every list class ever written.
- A default method **can't use instance fields**, because there aren't any. It can only work with its parameters, constants and other methods.
- **Conflict rule:** if a class implements two interfaces that both have a default method with the same signature, the compiler forces the class to override it and choose (`A.super.method()`). See practice task 7.

#### 4. `static` methods: belong to the **interface**, not to objects (Java 8)
```java
static Notifier silent() {
    return (to, message) -> { };
}
```
- You call it on the **interface name**: `Notifier.silent()`. This is the same idea as `Math.max()`.
- It is **not inherited** by implementing classes, unlike `default` methods:
  ```java
  Notifier.silent();       // ✅
  SmsNotifier.silent();    // ❌ cannot find symbol
  sms.silent();            // ❌ illegal static interface method call
  ```
- **Use:** utility or *factory* methods that belong with the interface. Before Java 8 these lived in a separate helper class. Real examples: `List.of(..)` and `Comparator.comparing(..)`.
- Because it's `static`, it has no `this` and **can't call** the abstract or default methods directly. There's no object to call them on.

#### 5. `private` methods: helpers hidden inside the interface (Java 9)
```java
private String tag(String label, String message) {
    return label + "! " + message;
}
```
- **Problem it solves:** `sendAlert` and `sendOtp` both need the "LABEL! message" formatting. Without a private method you would either copy the code into both, or make a `default` helper that every implementer and caller can see and call, even though it isn't part of the contract.
- A `private` method is visible **only inside the interface**. Implementing classes and callers can't see it:
  ```java
  sms.tag("ALERT", "hi");  // ❌ tag(String,String) has private access in Notifier
  ```
- `private static` helpers are also allowed, for use by `static` methods.

#### 6. Instance fields and constructors: never allowed
- An interface describes **behaviour (what you can do)**, not **state (what you have)**. It has nowhere to store a per-object value like `balance`. Any variable you declare silently becomes a constant (point 1).
- **No constructor**, because a constructor initialises an object's state, and an interface has no state and is never instantiated:
  ```java
  new Notifier();          // ❌ Notifier is abstract; cannot be instantiated
  ```
  (A lambda like `(to, msg) -> {..}` or `new SmsNotifier()` creates an object of an **implementing class**, not of the interface itself.)
- This is the **biggest difference from an abstract class**, which *can* have fields like `balance` and a constructor (§5, §6).

### See every member in action
```java
Customer asha = new Customer("Asha", "asha@mail.com", "9876500001");
Notifier sms = new SmsNotifier();
Notifier email = new EmailNotifier();     // assuming the optional sendAlert override from point 3

System.out.println(Notifier.BANK_NAME);   // 1. constant via the interface name
sms.send(asha, "Welcome!");               // 2. abstract method: SmsNotifier's body runs
sms.sendAlert(asha, "low balance");       // 3. default method, inherited as-is
email.sendAlert(asha, "low balance");     // 3. default method, overridden
sms.sendOtp(asha, 4821);                  // 3. default method that uses the private helper (5)
Notifier quiet = Notifier.silent();       // 4. static method via the interface name
quiet.send(asha, "nobody sees this");     //    prints nothing
```
```
OOP Bank
  SMS to 9876500001: [OOP Bank] Welcome!
  SMS to 9876500001: [OOP Bank] ALERT! low balance
  EMAIL to asha@mail.com: [OOP Bank] ALERT! LOW BALANCE
  SMS to 9876500001: [OOP Bank] OTP! your one-time password is 4821
```

**Memory trick:** *constants are fixed, abstract methods are required, default methods are free, static methods are called on the interface name, and private methods are hidden helpers.*

### Implement: `SmsNotifier.java` and `EmailNotifier.java`
```java
public class SmsNotifier implements Notifier {
    @Override
    public void send(Customer to, String message) {      // must be public
        System.out.println("  SMS to " + to.getPhone() + ": [" + BANK_NAME + "] " + message);
    }
}
```
```java
public class EmailNotifier implements Notifier {
    @Override
    public void send(Customer to, String message) {
        System.out.println("  EMAIL to " + to.getEmail() + ": [" + BANK_NAME + "] " + message);
    }
}
```
Both **inherit** `sendAlert()` and `sendOtp()` for free from the default methods, and neither can see `tag()`.

### Plug it into `Account`
Change `Account` v3 like this (the complete version is in §5):
```java
private final Notifier notifier;                 // depends on the INTERFACE

public Account(Customer owner, double openingBalance, Notifier notifier) {
    // ...
    this.notifier = notifier;                    // the caller decides: SMS, email, ...
}

// in deposit/withdraw, after updating the balance:
notifier.send(owner, "DEPOSIT " + amount + " on " + accountNumber + ", balance " + balance);
// when a withdrawal is refused:
notifier.sendAlert(owner, "withdrawal of " + amount + " declined on " + accountNumber);
```
```java
Notifier n = new SmsNotifier();      // reference type = interface, object = class
// Notifier x = new Notifier();      // compile error: an interface can't be instantiated
```

### Functional interface + lambda
`Notifier` has **exactly one abstract method** (default and static methods don't count), so it is a **functional interface**, and a lambda can implement it without writing a class:
```java
Notifier console = (to, message) -> System.out.println("  APP to " + to.getName() + ": " + message);
```
Mark such interfaces with `@FunctionalInterface` to make the compiler enforce the single abstract method. Familiar JDK examples are `Runnable`, `Comparator` and `Predicate`.

### Interview gotchas
- **Two interfaces declare the same `default` method?** The class **must** override it, and can pick one with `A.super.method()`.
- **Why were default methods added?** So old interfaces (`List`, `Collection`) could gain new methods like `forEach` and `stream` without breaking every existing implementation.
- **Are `static` interface methods inherited?** No. Always call them as `Notifier.silent()`.
- **Marker interface:** an interface with no methods (`Serializable`, `Cloneable`) that just tags a class.
- An interface can `extend` **several** interfaces: `interface A extends B, C {}`.

### ❌ Next problem
The bank launches two products:
- **Savings account:** must keep a **minimum balance of 1000**.
- **Current account** (for businesses): may go negative up to an **overdraft limit**.

Both still need an account number, an owner, a balance, deposit, a statement and notifications. Copy-pasting `Account` twice duplicates everything, and a `String type` with `if/else` inside `withdraw` breaks again with the next product.

---

## 5. Abstract Class

### Concept
An **abstract class** is a **partly built class**. It holds the **shared state and code** of a family, and declares `abstract` methods (no body) that each subclass **must** fill in.

- It models **IS-A**: a `SavingsAccount` **is an** `Account`.
- It **can't be instantiated**, because a plain "account" doesn't exist at a bank. Every real account is *some kind* of account.
- **Unlike an interface**, it can have instance fields, constructors, `private`/`protected` members and `final` methods.
- A class can `extends` **only one** class.

### Rules
- Even **one** abstract method means the class must be declared `abstract`.
- An abstract class may have **zero** abstract methods. It still can't be instantiated.
- A concrete subclass must implement **all** abstract methods, or be `abstract` itself.
- An abstract method can't be `private` (can't be overridden), `static` (not polymorphic) or `final` (can't be overridden).

### Implement: `Account.java` (final version, now abstract)
`withdraw` is a **Template Method**: the steps (validate → check rule → deduct → record → notify) are fixed and `final`. Only the **rule**, `canWithdraw`, differs per account type.

```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Account {
    private static int nextNumber = 1001;

    private final String accountNumber;
    private final Customer owner;
    private final Notifier notifier;
    private final List<String> statement = new ArrayList<>();
    private double balance;                          // private: only changed by deposit/withdraw

    protected Account(Customer owner, double openingBalance, Notifier notifier) {
        if (openingBalance < 0) {
            throw new IllegalArgumentException("Opening balance cannot be negative");
        }
        this.accountNumber = "ACC" + nextNumber++;
        this.owner = owner;
        this.notifier = notifier;
        this.balance = openingBalance;
        statement.add("OPENED with " + openingBalance);
    }

    protected Account(Customer owner, Notifier notifier) {
        this(owner, 0, notifier);                     // constructor chaining
    }

    // ---- shared, concrete behaviour (same for every account) ----
    public String getAccountNumber() { return accountNumber; }
    public Customer getOwner()       { return owner; }
    public double getBalance()       { return balance; }

    public List<String> getStatement() {
        return Collections.unmodifiableList(statement);   // read-only view
    }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit must be positive");
        balance += amount;
        record("DEPOSIT " + amount);
    }

    // Template method: the steps are fixed (final); only the RULE (canWithdraw) varies
    public final boolean withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal must be positive");
        if (!canWithdraw(amount)) {
            notifier.sendAlert(owner, "withdrawal of " + amount + " declined on " + accountNumber);
            return false;
        }
        balance -= amount;
        record("WITHDRAW " + amount);
        return true;
    }

    // ---- the parts each account type MUST define ----
    protected abstract boolean canWithdraw(double amount);
    public abstract String getType();

    private void record(String entry) {
        statement.add(entry);
        notifier.send(owner, entry + " on " + accountNumber + ", balance " + balance);
    }

    @Override
    public String toString() {
        return getType() + " " + accountNumber + " [" + owner.getName() + "] balance=" + balance;
    }
}
```
Notice how the access modifiers from §3 are used:
- constructors are `protected`, because only subclasses should call them;
- `canWithdraw` is `protected`, because subclasses implement it and outsiders don't need it;
- `record` is `private`, an internal helper;
- `withdraw` is `public final`, so anyone can call it but no subclass can change the steps.

### Implement: `SavingsAccount.java`
```java
public class SavingsAccount extends Account {
    public static final double MIN_BALANCE = 1000;

    private final double annualRate;                 // extra state only savings accounts have

    public SavingsAccount(Customer owner, double openingBalance, double annualRate, Notifier notifier) {
        super(owner, openingBalance, notifier);      // runs Account's constructor; must be first
        this.annualRate = annualRate;
    }

    @Override
    protected boolean canWithdraw(double amount) {
        return getBalance() - amount >= MIN_BALANCE;  // must keep the minimum balance
    }

    @Override
    public String getType() {
        return "Savings";
    }
}
```

### Implement: `CurrentAccount.java`
```java
public class CurrentAccount extends Account {
    private final double overdraftLimit;

    public CurrentAccount(Customer owner, double openingBalance, double overdraftLimit, Notifier notifier) {
        super(owner, openingBalance, notifier);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    protected boolean canWithdraw(double amount) {
        return getBalance() + overdraftLimit >= amount;   // may go negative, up to the limit
    }

    @Override
    public String getType() {
        return "Current";
    }
}
```

```java
Account s = new SavingsAccount(asha, 5000, 0.04, new SmsNotifier());
Account c = new CurrentAccount(ravi, 2000, 10000, new EmailNotifier());
s.withdraw(4500);    // false: would leave 500 < 1000
c.withdraw(9000);    // true: balance becomes -7000 (within overdraft)
// new Account(asha, 0, sms);   // compile error: Account is abstract; cannot be instantiated
```
The same call, `withdraw`, behaves differently depending on the real object. That is **runtime polymorphism**.

### Interview gotchas
- **If it can't be instantiated, why does it have a constructor?** To initialise the *shared* fields (`accountNumber`, `balance`, ...). It runs through `super(...)` every time a subclass object is created.
- **`new Account(...) { ... }` compiles. Isn't that instantiating it?** No. It creates an **anonymous subclass** and instantiates that.
- **Can a subclass override `withdraw`?** No, it is `final` (try it: *"cannot override withdraw(double) ... overridden method is final"*).
- **Can an abstract class implement an interface without implementing its methods?** Yes. The first concrete subclass must implement them.
- `abstract final class` is a compile error, because the two keywords contradict each other.

---

## 6. Interface vs Abstract Class: using both together

### The final requirement
The bank wants to show **yearly interest** for everything that earns it:
- a **SavingsAccount** earns 4% (and it *is an* Account)
- a **FixedDeposit** earns 7.5%, but it is **not** an Account: no withdrawals, no statement, no overdraft

"Earns interest" is a **capability** that cuts across unrelated classes. That makes it an **interface**, not something to put in `Account`. (`CurrentAccount` doesn't earn interest, so it shouldn't inherit it.)

### Implement: `InterestBearing.java`
```java
public interface InterestBearing {
    double getPrincipal();
    double getAnnualRate();                          // 0.04 means 4%

    default double calculateInterest(int years) {    // simple interest, shared by all implementers
        return getPrincipal() * getAnnualRate() * years;
    }
}
```

### Update `SavingsAccount`: extend a class and implement an interface
```java
public class SavingsAccount extends Account implements InterestBearing {   // extends first, then implements
    // ... everything from §5 stays ...

    @Override
    public double getPrincipal() {
        return getBalance();
    }

    @Override
    public double getAnnualRate() {
        return annualRate;
    }
}
```

### Implement: `FixedDeposit.java`
```java
public class FixedDeposit implements InterestBearing {     // NOT an Account
    private final Customer owner;
    private final double principal;
    private final double annualRate;
    private final int years;

    public FixedDeposit(Customer owner, double principal, double annualRate, int years) {
        this.owner = owner;
        this.principal = principal;
        this.annualRate = annualRate;
        this.years = years;
    }

    @Override
    public double getPrincipal() {
        return principal;
    }

    @Override
    public double getAnnualRate() {
        return annualRate;
    }

    public double maturityAmount() {
        return principal + calculateInterest(years);
    }
}
```
```java
List<InterestBearing> earners = List.of(ashaSavings, ashaFd);   // unrelated classes, one type
for (InterestBearing e : earners) {
    System.out.println(e.calculateInterest(1));
}
```

### The whole design
```
          «abstract class»                          «interface»
              Account  ──────────── has-a ───────────▶ Notifier
             ▲        ▲                                ▲        ▲
             │        │                                │        │
   SavingsAccount   CurrentAccount            SmsNotifier    EmailNotifier
          │
          │ implements
          ▼
     «interface»
   InterestBearing ◀───────── implements ───────── FixedDeposit  (not an Account!)
```

### Comparison
| | Interface | Abstract Class |
|---|---|---|
| Relationship | **CAN-DO** (`InterestBearing`, `Notifier`) | **IS-A** (`SavingsAccount` *is an* `Account`) |
| Keyword | `implements` | `extends` |
| How many per class | Many | **One** |
| Instance fields (state) | ❌ only `public static final` constants | ✅ `balance`, `statement`, ... |
| Constructors | ❌ | ✅ |
| Methods | abstract, `default`, `static`, `private` | abstract + concrete, any access level |
| `final` methods (fixed algorithm) | ❌ | ✅ `withdraw` |
| `protected` members | ❌ | ✅ |
| Use when | Unrelated classes share a **contract**; you want loose coupling / plug-ins | Related classes share **state and code**; you want to fix part of the behaviour |

**Interview one-liner:**
> *"An interface defines **what** a class can do, so unrelated classes can share a contract and a class can have many of them, like `InterestBearing` on both a savings account and a fixed deposit. An abstract class is a partial implementation for a **family** of related classes, sharing state and code, like `Account` holding the balance and the withdraw steps while Savings and Current only define their own rule."*

**Common follow-up: since Java 8 interfaces have default methods, are abstract classes still needed?** Yes. Interfaces still can't hold **instance state**, can't have **constructors**, and can't declare `protected` or `final` methods.

---

## 7. Putting It Together: `BankApp.java`

```java
import java.util.List;

public class BankApp {
    public static void main(String[] args) {
        // 1 & 2. Classes, objects, constructors
        Customer asha = new Customer("Asha", "asha@mail.com", "9876500001");
        Customer ravi = new Customer("Ravi", "ravi@mail.com", "9876500002");

        // 4. Interface: choose HOW each customer is notified
        Notifier sms = new SmsNotifier();
        Notifier email = new EmailNotifier();

        // 5. Abstract class: only concrete account types can be created
        SavingsAccount ashaSavings = new SavingsAccount(asha, 5000, 0.04, sms);
        CurrentAccount raviCurrent = new CurrentAccount(ravi, 2000, 10000, email);
        // new Account(asha, sms);   // compile error: Account is abstract

        System.out.println("--- Asha (Savings, min balance 1000) ---");
        ashaSavings.deposit(3000);         // 8000
        ashaSavings.withdraw(7500);        // declined: would leave 500
        ashaSavings.withdraw(2000);        // 6000

        System.out.println("--- Ravi (Current, overdraft 10000) ---");
        raviCurrent.withdraw(9000);        // allowed: -7000
        raviCurrent.withdraw(5000);        // declined: beyond overdraft

        // Polymorphism: one loop, each object uses its own getType()/rules
        System.out.println("--- All accounts ---");
        List<Account> accounts = List.of(ashaSavings, raviCurrent);
        for (Account account : accounts) {
            System.out.println(account);
        }

        // 6. Interface across unrelated classes: SavingsAccount and FixedDeposit both earn interest
        System.out.println("--- Interest for 1 year ---");
        FixedDeposit ashaFd = new FixedDeposit(asha, 100000, 0.075, 3);
        List<InterestBearing> earners = List.of(ashaSavings, ashaFd);
        for (InterestBearing earner : earners) {
            System.out.println(earner.getClass().getSimpleName() + ": " + earner.calculateInterest(1));
        }
        System.out.println("FD maturity after 3 years: " + ashaFd.maturityAmount());

        // 4. Lambda: Notifier has one abstract method, so a lambda can implement it
        System.out.println("--- Lambda notifier ---");
        Notifier console = (to, message) -> System.out.println("  APP to " + to.getName() + ": " + message);
        Account raviBusiness = new CurrentAccount(ravi, 0, 0, console);
        raviBusiness.deposit(500);

        Account quiet = new SavingsAccount(asha, 2000, 0.04, Notifier.silent());
        quiet.deposit(100);                 // prints nothing

        // 1. static members belong to the class, not an object
        System.out.println("--- Static ---");
        System.out.println("Customers: " + Customer.getTotalCustomers());

        // 3. Encapsulation in action
        System.out.println("--- Encapsulation ---");
        // ashaSavings.balance = 1_000_000;   // compile error: balance is private
        System.out.println("Statement: " + ashaSavings.getStatement());
        try {
            ashaSavings.getStatement().add("DEPOSIT 1000000");
        } catch (UnsupportedOperationException e) {
            System.out.println("Cannot tamper with the statement");
        }
    }
}
```

**Expected output** (compare it with your implementation):
```
--- Asha (Savings, min balance 1000) ---
  SMS to 9876500001: [OOP Bank] DEPOSIT 3000.0 on ACC1001, balance 8000.0
  SMS to 9876500001: [OOP Bank] ALERT! withdrawal of 7500.0 declined on ACC1001
  SMS to 9876500001: [OOP Bank] WITHDRAW 2000.0 on ACC1001, balance 6000.0
--- Ravi (Current, overdraft 10000) ---
  EMAIL to ravi@mail.com: [OOP Bank] WITHDRAW 9000.0 on ACC1002, balance -7000.0
  EMAIL to ravi@mail.com: [OOP Bank] ALERT! withdrawal of 5000.0 declined on ACC1002
--- All accounts ---
Savings ACC1001 [Asha] balance=6000.0
Current ACC1002 [Ravi] balance=-7000.0
--- Interest for 1 year ---
SavingsAccount: 240.0
FixedDeposit: 7500.0
FD maturity after 3 years: 122500.0
--- Lambda notifier ---
  APP to Ravi: DEPOSIT 500.0 on ACC1003, balance 500.0
--- Static ---
Customers: 2
--- Encapsulation ---
Statement: [OPENED with 5000.0, DEPOSIT 3000.0, WITHDRAW 2000.0]
Cannot tamper with the statement
```

### Practice tasks (try them without looking)
1. **Interface:** add `WhatsAppNotifier`. Confirm that `Account` needs **no change**.
2. **Abstract class:** add `StudentAccount` (zero minimum balance, max 5000 per withdrawal). Which methods are you *forced* to write?
3. **`final`:** try overriding `withdraw` in `CurrentAccount` and read the compiler error.
4. **Abstract + interface:** make `CurrentAccount` implement `InterestBearing` at 0%. Is that good design? (No: it's a capability it doesn't have.)
5. **Constructors:** add a constructor `SavingsAccount(Customer, Notifier)` that opens with `MIN_BALANCE` using `this(...)`.
6. **Encapsulation:** change `getStatement()` to `return statement;` and show how outside code can now fake a deposit.
7. **Default-method conflict:** create `Auditable` and `Reportable` interfaces that both have `default String describe()`. Make `FixedDeposit` implement both and see what Java forces you to do. (Fix: override `describe()` and call `Auditable.super.describe()`.)

---

## 8. Rapid-Fire Interview Q&A

**Class & Object**
- *Class vs object?* Blueprint vs runtime instance on the heap.
- *Ways to create an object?* `new`, reflection (`Constructor.newInstance()`), `clone()`, deserialization.
- *`==` vs `equals()`?* Same reference vs same content. If you override `equals`, you must also override `hashCode`.
- *Can a `static` method access instance fields?* Not directly. There is no `this`.

**Constructors**
- *When does Java give a default constructor?* Only when you wrote **no** constructor.
- *`this()` vs `super()`?* This class's constructor vs the parent's. Either must be the first line, and you can't have both.
- *Constructor vs method?* Same name as the class, no return type, called by `new`, not inherited.
- *Private constructor?* Singleton, factory methods, utility classes (`Math`).
- *Can a constructor be `final`, `static` or `abstract`?* No.

**Access Modifiers**
- *Default access?* Package-private: visible in the same package only.
- *`protected` from another package?* Only in subclasses, and only through inheritance.
- *Can you reduce visibility when overriding?* No, you can only keep or widen it.
- *Allowed modifiers for a top-level class?* `public` or default.
- *Encapsulation in one line?* Private state + public methods that enforce the rules (`balance` + `deposit`/`withdraw`).

**Interface**
- *Why interfaces?* Abstraction, loose coupling, multiple inheritance of type, pluggable behaviour (`Notifier`).
- *Interface variables?* Always `public static final`.
- *Default method diamond?* You must override it and pick one with `X.super.m()`.
- *Functional interface?* Exactly one abstract method, so it can be a lambda target.

**Abstract Class**
- *Constructor allowed?* Yes. *Instantiation allowed?* No.
- *Abstract class with no abstract methods?* Legal. It just blocks instantiation.
- *Abstract method + `private` / `static` / `final`?* All illegal.
- *Abstract class or interface?* IS-A with shared state/code → abstract class. CAN-DO capability across unrelated classes → interface.

### How these blocks map to the 4 pillars of OOP (likely your next topic)
| Pillar | Where it appears in the bank |
|---|---|
| **Encapsulation** | `private balance` + validated `deposit`/`withdraw`; read-only `getStatement()` |
| **Abstraction** | `Notifier` and `InterestBearing` interfaces; abstract `Account` hides how each rule works |
| **Inheritance** | `SavingsAccount` / `CurrentAccount extends Account` reuse the shared code |
| **Polymorphism** | `account.withdraw(..)`, `notifier.send(..)` and `earner.calculateInterest(..)` choose behaviour at runtime |
