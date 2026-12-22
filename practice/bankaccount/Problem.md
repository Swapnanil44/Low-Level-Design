# Design Bank Account

**Difficulty:** Easy · **Topics:** encapsulation, invariants, guard clauses

Design a `BankAccount` class that tracks a single account balance and **enforces its own deposit and withdrawal rules**.

## Implement the `BankAccount` class
| Member | Behaviour |
|---|---|
| `BankAccount(String accountNumber, String ownerName)` | Creates an account with the given number and owner. The balance starts at **0**. |
| `boolean deposit(double amount)` | Adds `amount` to the balance and returns `true`. If `amount` is not greater than zero, changes nothing and returns `false`. |
| `boolean withdraw(double amount)` | Subtracts `amount` from the balance and returns `true`. If `amount` is not greater than zero, or the balance is smaller than `amount`, changes nothing and returns `false`. |
| `double getBalance()` | Returns the current balance. |
| `String getSummary()` | Returns the account as `"<ownerName> (<accountNumber>) \| Balance: $<balance>"`, with the balance formatted to **exactly two decimal places** and **no thousand separators**. |

For example, an account owned by John Doe with number ACC-123 and a balance of 500 gives `"John Doe (ACC-123) | Balance: $500.00"`.

**The balance must not be reachable or assignable from outside the class.** Every rule above has to be enforced by the object itself.

## Examples

### Example 1
```
Input:
operations = ["BankAccount","deposit","getBalance","withdraw","getBalance","withdraw","getSummary"]
args       = [["ACC-123","John Doe"],[1000],[],[500],[],[1000],[]]

Output:
[null,true,1000.0,true,500.0,false,"John Doe (ACC-123) | Balance: $500.00"]
```
**Explanation:**
```java
BankAccount account = new BankAccount("ACC-123", "John Doe"); // balance is 0
account.deposit(1000);  // returns true, balance is 1000
account.getBalance();   // returns 1000.0
account.withdraw(500);  // returns true, balance is 500
account.getBalance();   // returns 500.0
account.withdraw(1000); // returns false, 1000 is more than the balance, nothing changes
account.getSummary();   // returns "John Doe (ACC-123) | Balance: $500.00"
```

### Example 2
```
Input:
operations = ["BankAccount","deposit","deposit","withdraw","getBalance"]
args       = [["ACC-999","Ada Lovelace"],[-50],[0],[10],[]]

Output:
[null,false,false,false,0.0]
```
**Explanation:** A negative deposit, a zero deposit, and a withdrawal from an empty account are all rejected, so the balance stays at 0.

## Constraints
- `1 <= accountNumber.length <= 20`
- `1 <= ownerName.length <= 50`
- `-10^6 <= amount <= 10^6`
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Encapsulation** | `accountNumber`, `ownerName` and `balance` are all `private`, and there is no setter that lets a caller assign the balance directly. | There is public or package-visible mutable state, or a `setBalance` method that bypasses the deposit and withdraw rules. |
| **Rule placement** | The amount validation lives inside `deposit` and `withdraw`, so the object protects its own balance. | The checks are missing, duplicated across methods in a way that could drift, or clearly written to satisfy specific test values rather than the stated rule. |
| **Structure and naming** | A single cohesive class with descriptive names and no dead code. | There are unused fields, stray debug printing, or logic unrelated to a bank account. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
class BankAccount {

    public BankAccount(String accountNumber, String ownerName) {

    }

    public boolean deposit(double amount) {

    }

    public boolean withdraw(double amount) {

    }

    public double getBalance() {

    }

    public String getSummary() {

    }
}

/**
 * Your BankAccount object will be instantiated and called as such:
 * BankAccount obj = new BankAccount(accountNumber, ownerName);
 * boolean param_1 = obj.deposit(amount);
 * boolean param_2 = obj.withdraw(amount);
 * double param_3 = obj.getBalance();
 * String param_4 = obj.getSummary();
 */
```

---
## Check your answer
Put your code in [`code/BankAccount.java`](code/BankAccount.java) (keep its `package bankaccount.code;` line), then run:
```bash
practice/test.sh bankaccount
```
Try it yourself first, then compare with the [solution](Solution.md).
