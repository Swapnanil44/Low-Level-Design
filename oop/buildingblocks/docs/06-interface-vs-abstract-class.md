# 6. Interface vs Abstract Class: using both together

[← 5. Abstract Class](05-abstract-class.md) · [Overview](../README.md) · **Next:** [7. Putting it together →](07-putting-it-together.md)

---

## The final requirement
The bank wants to show **yearly interest** for everything that earns it:
- a **SavingsAccount** earns 4% (and it *is an* Account)
- a **FixedDeposit** earns 7.5%, but it is **not** an Account: no withdrawals, no statement, no overdraft

"Earns interest" is a **capability** that cuts across unrelated classes. That makes it an **interface**, not something to put in `Account`. (`CurrentAccount` doesn't earn interest, so it shouldn't inherit it.)

## Implement: `InterestBearing.java`
```java
public interface InterestBearing {
    double getPrincipal();
    double getAnnualRate();                          // 0.04 means 4%

    default double calculateInterest(int years) {    // simple interest, shared by all implementers
        return getPrincipal() * getAnnualRate() * years;
    }
}
```

## Update `SavingsAccount`: extend a class and implement an interface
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

## Implement: `FixedDeposit.java`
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

## The whole design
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

## Comparison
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

**Next:** [7. Putting it together →](07-putting-it-together.md)
