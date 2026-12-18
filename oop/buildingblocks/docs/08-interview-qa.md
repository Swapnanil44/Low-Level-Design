# 8. Rapid-Fire Interview Q&A

[← 7. Putting it together](07-putting-it-together.md) · [Overview](../README.md)

---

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

## How these blocks map to the 4 pillars of OOP (likely your next topic)
| Pillar | Where it appears in the bank |
|---|---|
| **Encapsulation** | `private balance` + validated `deposit`/`withdraw`; read-only `getStatement()` |
| **Abstraction** | `Notifier` and `InterestBearing` interfaces; abstract `Account` hides how each rule works |
| **Inheritance** | `SavingsAccount` / `CurrentAccount extends Account` reuse the shared code |
| **Polymorphism** | `account.withdraw(..)`, `notifier.send(..)` and `earner.calculateInterest(..)` choose behaviour at runtime |

---

[← Back to the overview](../README.md)
