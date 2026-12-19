# 3. Access Modifiers

[← 2. Constructors](02-constructors.md) · [Overview](../README.md) · **Next:** [4. Interface →](04-interface.md)

---

## Concept
Access modifiers decide **who can see or use** a class member. They are how you get **encapsulation**: hide the data, and expose only safe operations that enforce the rules.

**Bank analogy:** you can't walk into the vault and edit your balance. You go to the counter (`deposit` / `withdraw`), and the teller checks the rules first.

| Modifier | Same class | Same package | Subclass in another package | Everywhere |
|---|:---:|:---:|:---:|:---:|
| `private` | ✅ | ❌ | ❌ | ❌ |
| *(default / package-private)* | ✅ | ✅ | ❌ | ❌ |
| `protected` | ✅ | ✅ | ✅ (through inheritance only) | ❌ |
| `public` | ✅ | ✅ | ✅ | ✅ |

From narrowest to widest: **private < default < protected < public**.

## Rules
- A **top-level class** can only be `public` or default. `private` and `protected` are allowed only on *nested* classes.
- **One `public` class per file**, and the file name must match it.
- When **overriding**, you can keep or **widen** visibility, never narrow it (`protected` → `public` is OK; `public` → `private` is a compile error).
- Interface methods are implicitly `public`, so the methods that implement them must be `public` too.
- The usual design is **private fields, public methods**, plus `final` for anything that must never change.

## Implement: `Account.java` (v3, encapsulated)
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

## Why each choice was made
| Member | Modifier | Reason |
|---|---|---|
| `balance` | `private`, no setter | It may only change through `deposit` / `withdraw`, which validate |
| `accountNumber`, `owner` | `private final` | Readable, but fixed for life |
| `getStatement()` | returns `unmodifiableList` | Returning `statement` directly would let callers do `getStatement().add("DEPOSIT 1000000")`. A `private` field is only private if you don't hand out a mutable reference to it. |
| `nextNumber` | `private static` | Outside code must not reset the counter |

> Money note: `double` keeps the examples simple. Real banking code uses `BigDecimal` (or `long` paise), because `0.1 + 0.2 != 0.3` in floating point.

## Optional experiment: see `default` vs `protected` for yourself
These two only differ **across packages**, so build this small standalone set in two sub-packages of `buildingblocks.code`.

> **Rule: the package name must match the folder path, counted from the source root.**
> Here the source root is `oop/`. So `oop/buildingblocks/code/access/bank/Branch.java` must declare `package buildingblocks.code.access.bank;`, not `package access.bank;` or `package bank;`. VS Code reports a mismatch as *"The declared package ... does not match the expected package ..."*.
> The same rule is why the JVM can find classes: `buildingblocks.code.access.bank.Branch` is loaded from `out/buildingblocks/code/access/bank/Branch.class`.
>
> Note that `buildingblocks.code.access.bank` is a **completely separate package** from `buildingblocks.code`. Java has no "sub-package" access, so the dots only organize folders and give no extra visibility.

`oop/buildingblocks/code/access/bank/Branch.java`
```java
package buildingblocks.code.access.bank;

public class Branch {
    public    String ifsc       = "OOPB0001234"; // everyone
    protected double cashLimit  = 500000;        // same package + subclasses
              int    staffCount = 12;            // (default) same package only
    private   String vaultCode  = "7391";        // this class only
}
```

`oop/buildingblocks/code/access/bank/Auditor.java` (same package, not a subclass)
```java
package buildingblocks.code.access.bank;

public class Auditor {
    void audit(Branch b) {
        System.out.println(b.ifsc);              // OK public
        System.out.println(b.cashLimit);         // OK protected (same package)
        System.out.println(b.staffCount);        // OK default  (same package)
        // System.out.println(b.vaultCode);      // ERROR private
    }
}
```

`oop/buildingblocks/code/access/outside/Visitor.java` (different package, not a subclass)
```java
package buildingblocks.code.access.outside;

import buildingblocks.code.access.bank.Branch;

public class Visitor {
    void look(Branch b) {
        System.out.println(b.ifsc);              // OK public
        // System.out.println(b.cashLimit);      // ERROR protected
        // System.out.println(b.staffCount);     // ERROR default
        // System.out.println(b.vaultCode);      // ERROR private
    }
}
```

`oop/buildingblocks/code/access/outside/MiniBranch.java` (different package, **is** a subclass)
```java
package buildingblocks.code.access.outside;

import buildingblocks.code.access.bank.Branch;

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
# from inside oop/ (the source root), NOT from oop/buildingblocks/code/access
javac -d out buildingblocks/code/access/bank/*.java buildingblocks/code/access/outside/*.java   # compiles
# Uncomment any "ERROR" line, compile again and read the message.
```
> `other.cashLimit` is the classic trap. In another package, a subclass reaches `protected` members **only through its own inheritance** (`this`, or a reference of the subclass type), not through any `Branch` reference.

## ❌ Next problem
The bank now wants to **alert the customer** on every transaction: SMS for some customers, email for others, and maybe WhatsApp next year. Putting `if (channel.equals("SMS")) ... else if ...` inside `Account` means editing `Account` for every new channel.

---

**Next:** [4. Interface →](04-interface.md)
