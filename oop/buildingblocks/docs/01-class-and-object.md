# 1. Class & Object

[Overview](../README.md) · **Next:** [2. Constructors →](02-constructors.md)

---

## Concept
- A **class** is a **blueprint**. It defines the **state** (fields) and **behaviour** (methods) that something has.
- An **object** is a **real instance** of that blueprint, created at runtime with `new`. Every object has **its own copy** of the fields.
- **Bank analogy:** "Account" is the *form* the bank designed (account number, owner, balance, deposit, withdraw). Asha's account and Ravi's account are two filled-in forms: separate **objects** made from one **class**.

## Implement: `Account.java` (v1, deliberately naive)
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

## What happens in memory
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

## `this`, `static`, default values
- **`this`** = the current object. It tells a field apart from a parameter (`this.balance = balance`), calls another constructor (`this(...)`), or passes the object along.
- **`static`** = belongs to the **class**, with one shared copy, not one per object. Used in [§2](02-constructors.md) for the account-number counter.

  | | Instance member | `static` member |
  |---|---|---|
  | One copy per | object | class |
  | Called via | `account.getBalance()` | `Customer.getTotalCustomers()` |
  | Can use `this` / instance fields? | yes | **no**, because there may be no object |

- **Default values:** fields get `0`, `0.0`, `false` or `null`. **Local variables get none**, so reading one before assigning it is a compile error.

## ❌ Problems left in v1
```java
Account a3 = new Account();
a3.printDetails();      // null | null | balance 0.0   <- an account with no number and no owner
a1.balance = -999999;   // nothing stops this
a1.withdraw(50000);     // overdrawn, no check
```
Problem 1 is fixed by **constructors** ([§2](02-constructors.md)). Problems 2 and 3 are fixed by **access modifiers** ([§3](03-access-modifiers.md)).

---

**Next:** [2. Constructors →](02-constructors.md)
