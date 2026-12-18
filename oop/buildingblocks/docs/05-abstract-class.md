# 5. Abstract Class

[← 4. Interface](04-interface.md) · [Overview](../README.md) · **Next:** [6. Interface vs Abstract Class →](06-interface-vs-abstract-class.md)

---

## Concept
An **abstract class** is a **partly built class**. It holds the **shared state and code** of a family, and declares `abstract` methods (no body) that each subclass **must** fill in.

- It models **IS-A**: a `SavingsAccount` **is an** `Account`.
- It **can't be instantiated**, because a plain "account" doesn't exist at a bank. Every real account is *some kind* of account.
- **Unlike an interface**, it can have instance fields, constructors, `private`/`protected` members and `final` methods.
- A class can `extends` **only one** class.

## Rules
- Even **one** abstract method means the class must be declared `abstract`.
- An abstract class may have **zero** abstract methods. It still can't be instantiated.
- A concrete subclass must implement **all** abstract methods, or be `abstract` itself.
- An abstract method can't be `private` (can't be overridden), `static` (not polymorphic) or `final` (can't be overridden).

## Implement: `Account.java` (final version, now abstract)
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
Notice how the access modifiers from [§3](03-access-modifiers.md) are used:
- constructors are `protected`, because only subclasses should call them;
- `canWithdraw` is `protected`, because subclasses implement it and outsiders don't need it;
- `record` is `private`, an internal helper;
- `withdraw` is `public final`, so anyone can call it but no subclass can change the steps.

## Implement: `SavingsAccount.java`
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

## Implement: `CurrentAccount.java`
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

## Interview gotchas
- **If it can't be instantiated, why does it have a constructor?** To initialise the *shared* fields (`accountNumber`, `balance`, ...). It runs through `super(...)` every time a subclass object is created.
- **`new Account(...) { ... }` compiles. Isn't that instantiating it?** No. It creates an **anonymous subclass** and instantiates that.
- **Can a subclass override `withdraw`?** No, it is `final` (try it: *"cannot override withdraw(double) ... overridden method is final"*).
- **Can an abstract class implement an interface without implementing its methods?** Yes. The first concrete subclass must implement them.
- `abstract final class` is a compile error, because the two keywords contradict each other.

---

**Next:** [6. Interface vs Abstract Class →](06-interface-vs-abstract-class.md)
