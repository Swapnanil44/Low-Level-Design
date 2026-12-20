# Design a Shopping Cart

**Difficulty:** Medium · **Topics:** encapsulation, state transitions, guard clauses, derived state

Design a `ShoppingCart` class that manages items, a single promotional discount, and checkout. The cart begins **open for changes**. Once checkout succeeds, it becomes a record of the order and must **reject any further attempt** to add items or apply a discount.

## Implement the `ShoppingCart` class
| Member | Behaviour |
|---|---|
| `ShoppingCart()` | Creates an empty cart that has not been checked out. |
| `boolean addItem(String name, double price)` | Adds an item and returns `true`. If the cart has already been checked out, leaves the cart unchanged and returns `false`. |
| `boolean applyDiscount(String code)` | Applies a **10%** discount and returns `true`, but only when the code is `"SAVE10"`, no discount has been applied before, **and** the cart is still open. If any condition fails, returns `false` without changing the cart. The discount may be applied even when the cart is empty. |
| `double getTotal()` | Returns the sum of all item prices, multiplied by **0.9** when the discount is active. Store the original item prices and apply the discount while calculating the total. This ensures that items added after the code was accepted receive the discount too. |
| `boolean checkout()` | Checks out a **non-empty, open** cart and returns `true`. If the cart is empty or has already been checked out, returns `false` without changing anything. |
| `boolean isCheckedOut()` | Returns whether checkout has succeeded. |

Keep the item collection, discount state, and checkout state **encapsulated**. Callers must not be able to modify any of them directly or bypass the rules above.

## Examples

### Example 1
```
Input:
operations = ["ShoppingCart","addItem","addItem","getTotal","applyDiscount","getTotal"]
args       = [[],["Laptop",1000],["Mouse",30],[],["SAVE10"],[]]

Output:
[null,true,true,1030.0,true,927.0]
```
**Explanation:** The laptop and mouse bring the subtotal to 1030.0. The valid `SAVE10` code is then accepted, so `getTotal()` applies a 10% discount and returns 927.0.

### Example 2
```
Input:
operations = ["ShoppingCart","addItem","checkout","addItem","getTotal","isCheckedOut"]
args       = [[],["Book",20],[],["Pen",5],[],[]]

Output:
[null,true,true,false,20.0,true]
```
**Explanation:** Because the cart contains a book, checkout succeeds. The cart is now closed to changes, so adding the pen returns `false` and the total remains 20.0.

## Constraints
- `1 <= name.length <= 40`
- `0 <= price <= 10^5`
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Encapsulation** | The items collection, the discount state and the checked-out flag are all private, with no method that lets a caller set them directly. | The item collection itself is exposed, or a setter bypasses the add, discount or checkout rules. |
| **State transitions** | Checkout is a one-way door that every other operation respects, and each rejected operation leaves the cart exactly as it was. | A refused `addItem` or `applyDiscount` still mutates state, the discount can be applied twice, or checkout succeeds on an empty cart. |
| **Structure and naming** | One cohesive class where the total is derived from the stored items rather than tracked in a separate field that can drift. | There are unused fields, it prints to stdout, or the total is hard-coded. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
class ShoppingCart {
    // Add private state for the items, discount, and checkout status.
    // Do not expose the mutable item collection.

    public ShoppingCart() {
    }

    public boolean addItem(String name, double price) {

    }

    public boolean applyDiscount(String code) {

    }

    public double getTotal() {

    }

    public boolean checkout() {

    }

    public boolean isCheckedOut() {

    }
}

/**
 * Your ShoppingCart object will be instantiated and called as such:
 * ShoppingCart obj = new ShoppingCart();
 * boolean param_1 = obj.addItem(name, price);
 * boolean param_2 = obj.applyDiscount(code);
 * double param_3 = obj.getTotal();
 * boolean param_4 = obj.checkout();
 * boolean param_5 = obj.isCheckedOut();
 */
```

---
## Check your answer
Put your code in [`code/ShoppingCart.java`](code/ShoppingCart.java). Keep its first lines, `package shoppingcart.code;` and the `java.util` imports that the judge adds for you. Then run:
```bash
practice/test.sh shoppingcart
```
Try it yourself first, then compare with the [solution](Solution.md).
