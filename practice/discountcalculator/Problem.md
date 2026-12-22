# Design a Discount Calculator

**Difficulty:** Medium · **Topics:** polymorphism, abstract classes, inheritance, shared behaviour on the base class

Design a discount calculator that supports three policies: **Percentage**, **Flat** and **Buy One Get One Free**. Every discount can calculate a new price, provide a label and describe its effect. **The calculation and label vary by policy**, while the description format stays the same.

The provided `PricingEngine` class supports these operations:

| Member | Behaviour |
|---|---|
| `PricingEngine()` | Creates an engine holding no discounts. |
| `int addPercentage(int percent)` | Adds a discount taking `percent` off, and returns the index it was stored at. Its label is `"<percent>% off"`. |
| `int addFlat(double amount)` | Adds a discount taking a fixed amount off, and returns the index. Its label is `"$<amount> off"`, with the amount to two decimals. |
| `int addBuyOneGetOne()` | Adds a discount halving the price, and returns the index. Its label is `"Buy 1 Get 1 Free"`. |
| `double priceAfter(int index, double price)` | Returns the price after the discount at `index` is applied (rules below). |
| `String label(int index)` | Returns the label of the discount at `index`. |
| `String describe(int index, double price)` | Returns `"<label>: $<price> -> $<newPrice>"`, both amounts to **two decimals** and with **no thousand separators**. |
| `int discountCount()` | Returns how many discounts are stored. |

Pricing rules:

| Discount | New price |
|---|---|
| Percentage | `price * (1 - percent / 100)` |
| Flat | `price - amount`, and **never less than 0** |
| Buy One Get One Free | `price / 2` |

Discounts are stored in insertion order starting at index 0, and the same kind can be added more than once with different settings. Adding a fourth kind of discount later must not require changing `describe`, `priceAfter` or `discountCount`.

**Your task** is to implement the abstract `Discount` base class and the concrete `PercentageDiscount`, `FlatDiscount` and `BuyOneGetOneFree` subclasses. Do not modify the provided `PricingEngine` class. Keep the shared `describe` behaviour on the base class, and place each calculation and label inside the corresponding subclass.

## Examples

### Example 1
```
Input:
operations = ["PricingEngine","addPercentage","addFlat","describe","describe","priceAfter"]
args       = [[],[20],[15],[0,100],[1,100],[0,100]]

Output:
[null,0,1,"20% off: $100.00 -> $80.00","$15.00 off: $100.00 -> $85.00",80.0]
```
**Explanation:** The 20% discount is stored at index 0 and changes 100 to 80. The flat discount is stored at index 1 and subtracts 15, leaving 85. Each policy supplies its own label and calculation while reusing the same description format.

### Example 2
```
Input:
operations = ["PricingEngine","addBuyOneGetOne","priceAfter","describe","discountCount"]
args       = [[],[],[0,79.98],[0,79.98],[]]

Output:
[null,0,39.99,"Buy 1 Get 1 Free: $79.98 -> $39.99",1]
```
**Explanation:** Buy One Get One Free halves the price, so 79.98 becomes 39.99. It is the only discount stored in the engine, so the count is 1.

## Constraints
- `0 <= percent <= 100`
- `0 <= amount <= 10^4`
- `0 <= price <= 10^4`
- `index` always refers to a discount that has been added.
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Polymorphic pricing** | A shared discount type declares the price calculation and each kind implements it, so `priceAfter` and `describe` delegate without knowing which kind they hold. | (heavily) The engine stores a discount-kind tag and branches on it to work out the new price. |
| **Shared behaviour placement** | The `describe` sentence is written once on the shared type and reused by every discount, calling the calculation and the label rather than repeating either. | The sentence is duplicated per discount, assembled inside the engine, or adding a fourth kind would mean editing existing `describe` logic. |
| **Structure and naming** | Each discount holds its own configuration so two of the same kind can coexist, the flat discount cannot drive a price below zero, and names are descriptive with no dead code. | A discount's setting is stored on the engine, the clamp is missing or applied by the caller, or it prints to stdout. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Define an abstract Discount class that declares apply() and label(),
// and implements describe() once.
//
// Implement PercentageDiscount, FlatDiscount, and BuyOneGetOneFree
// as subclasses. PricingEngine is provided. Do not modify it.

class PricingEngine {
    private final List<Discount> discounts = new ArrayList<>();

    public PricingEngine() {
    }

    public int addPercentage(int percent) {
        discounts.add(new PercentageDiscount(percent));
        return discounts.size() - 1;
    }

    public int addFlat(double amount) {
        discounts.add(new FlatDiscount(amount));
        return discounts.size() - 1;
    }

    public int addBuyOneGetOne() {
        discounts.add(new BuyOneGetOneFree());
        return discounts.size() - 1;
    }

    public double priceAfter(int index, double price) {
        return discounts.get(index).apply(price);
    }

    public String label(int index) {
        return discounts.get(index).label();
    }

    public String describe(int index, double price) {
        return discounts.get(index).describe(price);
    }

    public int discountCount() {
        return discounts.size();
    }
}

/**
 * Your PricingEngine object will be instantiated and called as such:
 * PricingEngine obj = new PricingEngine();
 * int param_1 = obj.addPercentage(percent);
 * int param_2 = obj.addFlat(amount);
 * int param_3 = obj.addBuyOneGetOne();
 * double param_4 = obj.priceAfter(index, price);
 * String param_5 = obj.label(index);
 * String param_6 = obj.describe(index, price);
 * int param_7 = obj.discountCount();
 */
```

---
## Check your answer
Put your code in [`code/PricingEngine.java`](code/PricingEngine.java). Keep its first lines, `package discountcalculator.code;` and the `java.util` imports that the judge adds for you, and write `Discount` and its three subclasses above `PricingEngine` in the same file. Then run:
```bash
practice/test.sh discountcalculator
```
Try it yourself first, then compare with the [solution](Solution.md).
