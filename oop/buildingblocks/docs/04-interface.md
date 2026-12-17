# 4. Interface

[← 3. Access Modifiers](03-access-modifiers.md) · [Overview](../README.md) · **Next:** [5. Abstract Class →](05-abstract-class.md)

---

## Concept
An **interface** is a **contract**. It says **what** something can do, never **how**. Classes that `implements` it promise to provide the methods.

- It models a **CAN-DO** capability: "can send a notification", "can earn interest".
- `Account` will depend on the **interface** `Notifier`, not on `SmsNotifier`. That is **loose coupling**: adding `WhatsAppNotifier` later needs **zero changes** to `Account` (the Open/Closed Principle).
- A class can implement **many** interfaces, which gives multiple inheritance of *type* without the diamond problem of *state*.

## What an interface can contain
| Member | Implicit modifiers | Since | Who calls it, and how |
|---|---|---|---|
| Constants | `public static final` | always | Anyone: `Notifier.BANK_NAME` |
| Abstract methods | `public abstract` | always | Anyone, on an object: `sms.send(..)` |
| `default` methods (with a body) | `public` | Java 8 | Anyone, on an object: `sms.sendAlert(..)` |
| `static` methods | `public` | Java 8 | Anyone, on the **interface name** only: `Notifier.silent()` |
| `private` methods | `private` | Java 9 | Only code **inside the interface** |
| Instance fields / constructors | ❌ not allowed | — | — |

### First, what "implicit modifiers" means
Inside an interface, the compiler **adds keywords for you**. You write the short form on the left, and Java treats it exactly like the long form on the right:

```java
// What you WRITE inside an interface          // What the compiler READS
String BANK_NAME = "OOP Bank";                  public static final String BANK_NAME = "OOP Bank";
void send(Customer to, String message);         public abstract void send(Customer to, String message);
default void sendAlert(...) { ... }             public default void sendAlert(...) { ... }
static Notifier silent() { ... }                public static Notifier silent() { ... }
```
Writing the long form is legal but redundant, so most developers use the short form. Interviewers like to ask what the hidden keywords are.

### And what "Since" means
It is the Java version that first allowed that member.
- **Before Java 8**, an interface could hold only **constants + abstract methods**, a pure contract with no code at all.
- **Java 8** added `default` and `static` methods, so interfaces can now carry some code.
- **Java 9** added `private` methods, helpers to keep that code tidy.

## Implement: `Notifier.java` (one example of every member)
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

## Each member explained

### 1. Constants: `public static final`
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

### 2. Abstract methods: `public abstract`
```java
void send(Customer to, String message);    // just a signature and a semicolon, no { body }
```
- **`abstract`**: the interface only says *"every Notifier can send"*. It doesn't say *how*. Each implementing class **must** write the body, or the class doesn't compile.
- **`public`**: the contract is meant to be called by anyone, such as `Account`.
- The catch: because the interface method is `public`, the class's version **must also be `public`**. Leaving out `public` makes it package-private, which is *narrower*, and Java never allows narrowing visibility when overriding ([§3](03-access-modifiers.md)):
  ```java
  class SmsNotifier implements Notifier {
      void send(Customer to, String message) { ... }
      // ❌ cannot implement send(Customer,String) in Notifier
      //    attempting to assign weaker access privileges; was public
  }
  ```

### 3. `default` methods: a method **with a body** (Java 8)
```java
default void sendAlert(Customer to, String message) {
    send(to, tag("ALERT", message));
}
```
- Every implementing class **gets this method automatically**. `SmsNotifier` never writes `sendAlert`, yet `sms.sendAlert(..)` works.
- A default method can call the **abstract** methods (`send`). At runtime, the real object's `send` runs, so SMS alerts go by SMS and email alerts go by email.
- A class **may override** it if it wants different behaviour, and can still reuse the original through `Notifier.super`. (This is an optional variation. [§7](07-putting-it-together.md)'s expected output assumes you did **not** add it.)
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

### 4. `static` methods: belong to the **interface**, not to objects (Java 8)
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

### 5. `private` methods: helpers hidden inside the interface (Java 9)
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

### 6. Instance fields and constructors: never allowed
- An interface describes **behaviour (what you can do)**, not **state (what you have)**. It has nowhere to store a per-object value like `balance`. Any variable you declare silently becomes a constant (point 1).
- **No constructor**, because a constructor initialises an object's state, and an interface has no state and is never instantiated:
  ```java
  new Notifier();          // ❌ Notifier is abstract; cannot be instantiated
  ```
  (A lambda like `(to, msg) -> {..}` or `new SmsNotifier()` creates an object of an **implementing class**, not of the interface itself.)
- This is the **biggest difference from an abstract class**, which *can* have fields like `balance` and a constructor ([§5](05-abstract-class.md), [§6](06-interface-vs-abstract-class.md)).

## See every member in action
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

## Implement: `SmsNotifier.java` and `EmailNotifier.java`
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

## Plug it into `Account`
Change `Account` v3 like this (the complete version is in [§5](05-abstract-class.md)):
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

## Functional interface + lambda
`Notifier` has **exactly one abstract method** (default and static methods don't count), so it is a **functional interface**, and a lambda can implement it without writing a class:
```java
Notifier console = (to, message) -> System.out.println("  APP to " + to.getName() + ": " + message);
```
Mark such interfaces with `@FunctionalInterface` to make the compiler enforce the single abstract method. Familiar JDK examples are `Runnable`, `Comparator` and `Predicate`.

## Interview gotchas
- **Two interfaces declare the same `default` method?** The class **must** override it, and can pick one with `A.super.method()`.
- **Why were default methods added?** So old interfaces (`List`, `Collection`) could gain new methods like `forEach` and `stream` without breaking every existing implementation.
- **Are `static` interface methods inherited?** No. Always call them as `Notifier.silent()`.
- **Marker interface:** an interface with no methods (`Serializable`, `Cloneable`) that just tags a class.
- An interface can `extend` **several** interfaces: `interface A extends B, C {}`.

## ❌ Next problem
The bank launches two products:
- **Savings account:** must keep a **minimum balance of 1000**.
- **Current account** (for businesses): may go negative up to an **overdraft limit**.

Both still need an account number, an owner, a balance, deposit, a statement and notifications. Copy-pasting `Account` twice duplicates everything, and a `String type` with `if/else` inside `withdraw` breaks again with the next product.

---

**Next:** [5. Abstract Class →](05-abstract-class.md)
