# Design Bank Account: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
At first glance, a bank account seems to need only two lines of logic: add money for a deposit and subtract it for a withdrawal. The real design work is deciding **when those changes are allowed**.

A `BankAccount` holds two kinds of data. The **account number** and **owner name** identify the account, so they are fixed when the object is created. The **balance** is the account's changing state. It starts at zero and may change only through `deposit` and `withdraw`.

That leads to the key rule for the class:

> The balance must never become negative, and an invalid request must not change it.

The account itself is responsible for protecting that rule. Callers can *ask* to deposit or withdraw, but they can't assign a balance directly. `getBalance` and `getSummary` are read-only views of the current state.

## Designing safe state changes
Each operation has a clear success condition. If that condition isn't met, the method returns `false` and leaves the account untouched.

| Operation | Succeeds when | On success | On failure |
|---|---|---|---|
| `deposit(amount)` | `amount > 0` | Add `amount` and return `true` | Return `false`; balance unchanged |
| `withdraw(amount)` | `amount > 0` and `amount <= balance` | Subtract `amount` and return `true` | Return `false`; balance unchanged |

Suppose the current balance is $80. A deposit of -10 is rejected, so the balance stays at $80. A withdrawal of $100 is also rejected, because the account can't cover it. A withdrawal of **exactly** $80, however, is valid and leaves the account at zero.

`withdraw` expresses those rules as two guard clauses before it touches the balance:

```mermaid
flowchart TD
    A[Receive withdrawal request] --> B{amount <= 0?}
    B -- yes --> R[Return false<br/>Keep balance unchanged]
    B -- no --> C{amount > balance?}
    C -- yes --> R
    C -- no --> D[Subtract amount<br/>Return true]
```

The boundary conditions are worth checking explicitly. **Zero is not a valid amount**, which is why the first guard uses `amount <= 0`. **Withdrawing the full balance is valid**, so the insufficient-funds check must be `amount > balance`, not `amount >= balance`.

## Class diagram
```mermaid
classDiagram
    class BankAccount {
        -String accountNumber
        -String ownerName
        -double balance
        +BankAccount(String accountNumber, String ownerName)
        +deposit(double amount) boolean
        +withdraw(double amount) boolean
        +getBalance() double
        +getSummary() String
    }
```

## Writing the class
- **Constructor:** stores the account's identity and sets `balance` to zero. The identity fields are `final`, because they never change after construction. The balance stays `private` with **no setter**; otherwise a caller could bypass every rule in `deposit` and `withdraw`.
- **Validate first, update second.** Both state-changing methods follow the same rhythm. A guard clause handles an invalid request immediately. If execution reaches the update, the operation is known to be safe, so the method changes the balance and returns `true`. This order also guarantees that every failed call has no side effects.
- **The queries don't change the object.** `getBalance` returns the current value, and `getSummary` builds a fresh description each time it is called, so the displayed amount never goes stale.
- **Format the summary carefully.** The balance always needs two decimal places, a period as the decimal separator, and no thousands separators. `String.format` uses the machine's default locale, so the code passes `Locale.US` explicitly: on a German machine `%.2f` would otherwise print `500,00`. A balance of one million must appear as `$1000000.00`, not `$1,000,000.00` or `$1000000,00`.

> Money note: `double` matches the problem's signatures and keeps the example simple. Real banking code uses `BigDecimal` (or a `long` count of cents), because `0.1 + 0.2 != 0.3` in floating point.

## Code
[`code/BankAccount.java`](code/BankAccount.java) (the `package bankaccount.code;` line is left out here, as in the judge's form)
```java
class BankAccount {
    private final String accountNumber;
    private final String ownerName;
    private double balance;

    public BankAccount(String accountNumber, String ownerName) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = 0;
    }

    public boolean deposit(double amount) {
        if (amount <= 0) {
            return false;
        }
        balance += amount;
        return true;
    }

    public boolean withdraw(double amount) {
        if (amount <= 0 || balance < amount) {
            return false;
        }
        balance -= amount;
        return true;
    }

    public double getBalance() {
        return balance;
    }

    public String getSummary() {
        return String.format(java.util.Locale.US,
            "%s (%s) | Balance: $%.2f", ownerName, accountNumber, balance);
    }
}
```

## Test it
[`code/BankAccountTest.java`](code/BankAccountTest.java) replays both examples, the boundary cases (zero and negative amounts, withdrawing the exact balance or one cent more), summary formatting (including on a machine with a German locale), and the design rules from the grading criteria:
```bash
practice/test.sh bankaccount
```
