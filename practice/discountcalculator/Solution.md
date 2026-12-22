# Design a Discount Calculator: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
Each discount answers the same three questions: **What is the new price? What label identifies this policy? How should the change be described?** The answers depend on the concrete discount, but callers should not need to inspect its type.

This is where **polymorphism** helps. The engine can store every policy through one shared `Discount` type and send the same messages to each object. The concrete object decides which calculation and label to use.

One policy also has a **rule-specific boundary**: a Flat discount must never produce a negative price. That clamp belongs inside `FlatDiscount`, where neither the engine nor any other caller can forget it.

## One contract, three policies
| Discount | Configuration | New price | Label |
|---|---|---|---|
| Percentage | A percentage | `price * (1 - percent / 100)` | `20% off` |
| Flat | A fixed amount | `max(0, price - amount)` | `$15.00 off` |
| Buy One Get One Free | None | `price / 2` | `Buy 1 Get 1 Free` |

**Configuration belongs to each policy instance.** A 20% off policy and a 10% off policy can coexist in the same engine, so the percentage cannot be a setting on `PricingEngine`. The same reasoning applies to Flat discount amounts.

```mermaid
classDiagram
    class Discount {
        <<abstract>>
        +apply(double price)* double
        +label()* String
        +describe(double price) String
    }
    class PercentageDiscount {
        -int percent
        +apply(double price) double
        +label() String
    }
    class FlatDiscount {
        -double amount
        +apply(double price) double
        +label() String
    }
    class BuyOneGetOneFree {
        +apply(double price) double
        +label() String
    }
    class PricingEngine {
        -List~Discount~ discounts
        +addPercentage(int percent) int
        +addFlat(double amount) int
        +addBuyOneGetOne() int
        +priceAfter(int index, double price) double
        +label(int index) String
        +describe(int index, double price) String
        +discountCount() int
    }
    Discount <|-- PercentageDiscount
    Discount <|-- FlatDiscount
    Discount <|-- BuyOneGetOneFree
    PricingEngine o-- "*" Discount : discounts
```

An **abstract class** (rather than an interface) fits here because `describe` is real shared behaviour, not just a method signature.

## Designing the policies
- **Start with `Discount`.** It declares `apply` and `label` as `abstract` because both results depend on the policy. It implements `describe` **once** by calling those two polymorphic methods, so a new policy reuses the description format as soon as it supplies its own calculation and label.
- **The concrete policies stay focused:**
  - `PercentageDiscount` stores `percent` and scales the original price.
  - `FlatDiscount` stores `amount`, subtracts it, and clamps the result at zero with `Math.max`.
  - `BuyOneGetOneFree` has no configuration and halves the price.
- **The engine only delegates.** The provided `PricingEngine` holds a single collection of `Discount` objects. Its `add` methods create concrete policies, while `priceAfter`, `label` and `describe` go through the shared type. There is **no type switch** in the engine and **no parallel collection** of configuration values.
- **Derived, not duplicated.** Each `add` method returns the new collection index, and `discountCount` reads the collection size directly. A separate counter would duplicate state and could drift out of sync.

**Watch the integer division.** `percent` is an `int`, so `percent / 100` is `0` for every value below 100 and the discount would silently do nothing. Writing `percent / 100.0` makes it floating-point division. Keep the stated operation order, `price * (1 - percent / 100.0)`, so every implementation rounds the same way.

**Display precision is not calculation precision.** `describe` and the Flat label show two decimal places, but `apply` returns the unrounded price. `String.format` follows the machine's locale, so both calls pass `Locale.US` to keep the decimal separator a `.`.

> Compare with [Design Subscription Plans](../subscriptionplans/Solution.md): there the base class held state shared by every tier (customer and tier name). Here every piece of state is policy-specific, so `Discount` holds none and each subclass keeps only its own setting.

## Code
[`code/PricingEngine.java`](code/PricingEngine.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
abstract class Discount {
    public abstract double apply(double price);

    public abstract String label();

    public String describe(double price) {
        return String.format(java.util.Locale.US,
            "%s: $%.2f -> $%.2f", label(), price, apply(price));
    }
}

class PercentageDiscount extends Discount {
    private final int percent;

    PercentageDiscount(int percent) {
        this.percent = percent;
    }

    @Override
    public double apply(double price) {
        return price * (1 - percent / 100.0);
    }

    @Override
    public String label() {
        return percent + "% off";
    }
}

class FlatDiscount extends Discount {
    private final double amount;

    FlatDiscount(double amount) {
        this.amount = amount;
    }

    @Override
    public double apply(double price) {
        return Math.max(0.0, price - amount);
    }

    @Override
    public String label() {
        return String.format(java.util.Locale.US, "$%.2f off", amount);
    }
}

class BuyOneGetOneFree extends Discount {
    @Override
    public double apply(double price) {
        return price / 2;
    }

    @Override
    public String label() {
        return "Buy 1 Get 1 Free";
    }
}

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
```

## Test it
[`code/PricingEngineTest.java`](code/PricingEngineTest.java) replays both examples and covers:
- each policy's calculation, including the `int` division trap, 0% and 100%, and the Flat clamp at and below zero
- labels and descriptions: rounding, large values and a German locale
- two discounts of the same kind keeping their own settings
- a brand-new discount that must get `describe` for free
- the design rules from the grading criteria

```bash
practice/test.sh discountcalculator
```
