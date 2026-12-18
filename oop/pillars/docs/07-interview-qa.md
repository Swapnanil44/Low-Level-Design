# 7. Rapid-Fire Interview Q&A

[← 6. How the pillars connect](06-how-the-pillars-connect.md) · [Overview](../README.md)

---

**Encapsulation**
- *Definition?* Bundling data with the methods that use it, and hiding the data so the object always stays valid.
- *Encapsulation vs data hiding?* Data hiding (`private`) is the tool; encapsulation (keeping invariants) is the goal.
- *Do getters and setters give encapsulation?* Not on their own. A setter with no checks is a public field with extra typing. Prefer methods named after actions (`debit`, `accept`).
- *How do you make a class immutable?* `final` class, `private final` fields, no setters, defensive copies of mutable fields. Or use a `record`.
- *Is `private` per object or per class?* Per class. One `Wallet` can read another `Wallet`'s `private` fields.

**Abstraction**
- *Definition?* Showing what an object does and hiding how it does it.
- *How is it achieved in Java?* Interfaces, abstract classes, and well-named public methods with private helpers.
- *Abstraction vs encapsulation?* Abstraction hides complexity (design, outside view). Encapsulation hides data (implementation, inside view).
- *What is a leaky abstraction?* An interface that exposes implementation details (`getCardNumber()` on every payment method).

**Inheritance**
- *Definition?* A class reusing and extending another class's fields and methods: IS-A.
- *Types supported by Java?* Single, multilevel and hierarchical for classes. Multiple only through interfaces.
- *Why no multiple inheritance of classes?* The diamond problem: two parents with the same method or state.
- *What isn't inherited?* Constructors, and access to `private` members.
- *Composition vs inheritance?* HAS-A vs IS-A. Prefer composition unless the IS-A is real and the child can stand in for the parent everywhere (Liskov).
- *What does `final` do here?* A `final` class can't be extended; a `final` method can't be overridden.

**Polymorphism**
- *Definition?* One interface, many forms: the same call behaves differently depending on the object.
- *Two types?* Compile-time (overloading) and runtime (overriding / dynamic dispatch).
- *Overloading vs overriding?* Different parameters, chosen by the compiler vs the same signature in a subclass, chosen by the JVM.
- *Can return type alone overload a method?* No.
- *Are fields polymorphic?* No. Fields use the reference type; methods use the object type.
- *Can `static`, `private` or `final` methods be overridden?* No. Static methods are hidden instead.
- *Reference type vs object type?* The reference type decides what you can call; the object type decides which code runs.
- *Why avoid calling overridable methods in a constructor?* The child's version runs before the child's fields are set.

## Where this leads next
- **[Class relations](../../relations/README.md)** (the next topic): association, aggregation and **composition**, which you met with `RideHistory`.
- **SOLID principles**: you've already seen three of them. Open/Closed (adding a vehicle or payment type without editing `Ride`), Liskov Substitution (the IS-A test), and Dependency Inversion (`Ride` depends on the `PaymentMethod` interface, not on `CardPayment`).

---

[← Back to the overview](../README.md)
