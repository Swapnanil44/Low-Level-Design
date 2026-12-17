# 2. Constructors

[← 1. Class & Object](01-class-and-object.md) · [Overview](../README.md) · **Next:** [3. Access Modifiers →](03-access-modifiers.md)

---

## Concept
A **constructor** runs automatically when `new` creates an object. Its job is to put the object into a **valid starting state**, so a half-built account can't exist.

> Why did `new Account()` work in v1 even though we wrote no constructor? Because the compiler added a **default no-arg constructor**. It only does that when you write **none**.

## Rules
1. Same name as the class.
2. **No return type**, not even `void`. Writing `void Account() {}` makes it an ordinary **method**, not a constructor. This is a classic trick question.
3. If you write **any** constructor, the compiler's default one disappears, so `new Account()` stops compiling.
4. `this(...)` (call another constructor of this class) or `super(...)` (call the parent's) must be the **first statement**, and you can only have one of them.
5. Constructors are **not inherited**, but a subclass always calls a parent constructor. If you don't write `super(...)`, the compiler inserts `super()`.
6. They can be `public / protected / default / private`, but **not** `static`, `final` or `abstract`.

## Implement: `Customer.java`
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
(`private` and `final` are explained in [§3](03-access-modifiers.md). For now, read `private` as "only this class can touch it" and `final` as "set once".)

## Implement: `Account.java` (v2)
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

## Types of constructors
| Type | Bank example | Use |
|---|---|---|
| Default (compiler-generated) | v1 `Account` | Only when you wrote none |
| No-arg | `Account() { ... }` | Your own defaults |
| Parameterized | `Account(Customer, double)` | Force the required data at creation |
| Overloaded + chained | `Account(Customer)` → `this(owner, 0)` | Convenience, with the logic kept in **one** place |
| Copy | `Customer(Customer other)` | Clone state. **Don't** give `Account` one, because two accounts with the same number is a bug. It's a design decision, not automatic. |
| Private | `private RbiRules() {}` | Singleton / utility class: no outside `new` |

## Initialization order (asked surprisingly often)
1. `static` fields and `static {}` blocks run **once**, when the class is first loaded (`nextNumber = 1001`)
2. The parent constructor runs (`super(...)`)
3. Instance field initializers and `{}` blocks run
4. The rest of the constructor body runs

## ❌ Problem left in v2
Fields are still open: `a1.balance = -999999;` compiles, and `withdraw` happily overdraws.

---

**Next:** [3. Access Modifiers →](03-access-modifiers.md)
