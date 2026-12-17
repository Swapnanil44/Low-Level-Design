# 7. Putting It Together: `BankApp.java`

[← 6. Interface vs Abstract Class](06-interface-vs-abstract-class.md) · [Overview](../README.md) · **Next:** [8. Rapid-fire Q&A →](08-interview-qa.md)

---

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

## Practice tasks (try them without looking)
1. **Interface:** add `WhatsAppNotifier`. Confirm that `Account` needs **no change**.
2. **Abstract class:** add `StudentAccount` (zero minimum balance, max 5000 per withdrawal). Which methods are you *forced* to write?
3. **`final`:** try overriding `withdraw` in `CurrentAccount` and read the compiler error.
4. **Abstract + interface:** make `CurrentAccount` implement `InterestBearing` at 0%. Is that good design? (No: it's a capability it doesn't have.)
5. **Constructors:** add a constructor `SavingsAccount(Customer, Notifier)` that opens with `MIN_BALANCE` using `this(...)`.
6. **Encapsulation:** change `getStatement()` to `return statement;` and show how outside code can now fake a deposit.
7. **Default-method conflict:** create `Auditable` and `Reportable` interfaces that both have `default String describe()`. Make `FixedDeposit` implement both and see what Java forces you to do. (Fix: override `describe()` and call `Auditable.super.describe()`.)

---

**Next:** [8. Rapid-fire Q&A →](08-interview-qa.md)
