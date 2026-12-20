# Design a Shopping Cart: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
A shopping cart is more than a collection of prices. It has a **lifecycle**, and each operation is valid only in certain states.

An open cart can accept items and, **at most once**, the `SAVE10` discount. A checked-out cart can still answer questions such as `getTotal()` and `isCheckedOut()`, but its contents and discount can no longer change. Checkout itself succeeds only when the cart is open and contains at least one item.

Three pieces of private state are enough to model those rules:
- the **items** currently in the cart;
- whether the **discount** has been applied;
- whether **checkout** has succeeded.

**The important word is private.** If callers could replace the item collection or set either flag directly, they could create states the public API is designed to prevent: for example, an empty cart marked as checked out, or a discount applied twice.

## Checkout is a one-way door
```mermaid
stateDiagram-v2
    [*] --> Open: new ShoppingCart()
    Open --> Open: addItem, applyDiscount
    Open --> Open: checkout() on an empty cart returns false
    Open --> CheckedOut: checkout() with items returns true
    CheckedOut --> CheckedOut: every call that would change the cart returns false
```

The state transition is deliberately one-way. Once the cart reaches **Checked Out**, no public operation can reopen it. A behaviour table makes the rules for each state explicit:

| Operation | Open cart | Checked-out cart |
|---|---|---|
| `addItem` | Accepted | Refused |
| `applyDiscount` | Accepted only for the first valid `SAVE10` code | Refused |
| `checkout` | Accepted only when the cart is not empty | Refused |
| `getTotal` | Returns the current total | Returns the final total |
| `isCheckedOut` | `false` | `true` |

**Every rejected command must leave the object exactly as it was.** This is especially important for `applyDiscount`, which can fail because the code is invalid, a discount is already active, or checkout has already happened. Check all failure conditions before changing the flag.

Notice that an empty cart may accept the discount, even though it cannot yet be checked out. If an item is added later, the discount applies when the total is calculated.

## Class diagram
```mermaid
classDiagram
    class ShoppingCart {
        -String VALID_CODE$
        -double DISCOUNT_RATE$
        -List~Item~ items
        -boolean discountApplied
        -boolean checkedOut
        +ShoppingCart()
        +addItem(String name, double price) boolean
        +applyDiscount(String code) boolean
        +getTotal() double
        +checkout() boolean
        +isCheckedOut() boolean
    }
    class Item {
        -String name
        -double price
        ~Item(String name, double price)
    }
    ShoppingCart *-- "*" Item : items
```

## Designing the class
- **Keep each item's name and price together** in one object (here a private nested `Item` class). Parallel collections, one for names and another for prices, can drift out of sync and make the cart harder to reason about.
- **The command methods follow a simple pattern: guard first, mutate second.**
  - `addItem` checks `checkedOut` before appending the new item.
  - `applyDiscount` verifies all three requirements before setting `discountApplied`.
  - `checkout` verifies that the cart is open and non-empty before setting `checkedOut`.

  Returning early on a failed guard makes the "no change on failure" rule easy to see and preserve.
- **`getTotal` derives its answer from the items** rather than reading a separately stored total. A total field would duplicate information and could become stale whenever an item is added. Summing the stored prices on demand gives the items a single source of truth.
- **The discount stays separate from the item prices.** When `SAVE10` is accepted, set a flag; do not rewrite every stored price. Then `getTotal` can calculate the subtotal and multiply it by 0.9 when that flag is active. This works whether the code is applied before or after items are added, and it preserves every item's original price.
- **The code and the rate are named constants** (`VALID_CODE`, `DISCOUNT_RATE`), so neither appears as a bare literal in the methods.

Together, these choices keep the class internally consistent: **callers express intent through methods, the methods enforce the rules, and the private state cannot be pushed into an invalid combination from the outside.**

## Code
[`code/ShoppingCart.java`](code/ShoppingCart.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
class ShoppingCart {
    private static final String VALID_CODE = "SAVE10";
    private static final double DISCOUNT_RATE = 0.10;

    private static class Item {
        private final String name;
        private final double price;

        Item(String name, double price) {
            this.name = name;
            this.price = price;
        }
    }

    private final List<Item> items = new ArrayList<>();
    private boolean discountApplied = false;
    private boolean checkedOut = false;

    public ShoppingCart() {
    }

    public boolean addItem(String name, double price) {
        if (checkedOut) {
            return false;
        }
        items.add(new Item(name, price));
        return true;
    }

    public boolean applyDiscount(String code) {
        if (checkedOut || discountApplied || !VALID_CODE.equals(code)) {
            return false;
        }
        discountApplied = true;
        return true;
    }

    public double getTotal() {
        double sum = 0;
        for (Item item : items) {
            sum += item.price;
        }
        return discountApplied ? sum * (1 - DISCOUNT_RATE) : sum;
    }

    public boolean checkout() {
        if (checkedOut || items.isEmpty()) {
            return false;
        }
        checkedOut = true;
        return true;
    }

    public boolean isCheckedOut() {
        return checkedOut;
    }
}
```

## Test it
[`code/ShoppingCartTest.java`](code/ShoppingCartTest.java) replays both examples, every refused operation (wrong code, second discount, empty checkout, anything after checkout), the discount applied before items are added, free items, the largest totals the constraints allow, and the design rules from the grading criteria:
```bash
practice/test.sh shoppingcart
```
