# Design Subscription Plans: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
This problem has a natural **IS-A** relationship: Free, Pro and Enterprise are all subscription plans. They share a customer, a tier name and the ability to produce an invoice line. **What varies is the pricing rule** used to calculate the monthly cost.

That split tells us what belongs at each level of the hierarchy. The base `Plan` class owns the **information and behaviour common to every tier**. Each subclass owns **only the extra data its pricing formula needs**:

- `FreePlan` needs no additional fields.
- `ProPlan` stores a seat count.
- `EnterprisePlan` stores a seat count and a discount percentage.

Keeping those fields in their own subclasses stops unrelated plans from carrying meaningless state. It also lets the provided `Subscriptions` coordinator store every tier through one base type and delegate without inspecting tier labels.

## Shared contract, specialised pricing
| Tier | Extra inputs | Monthly cost | Worked example |
|---|---|---|---|
| Free | None | 0 | 0.00 |
| Pro | Seats | 12 per seat | 5 seats gives 60.00 |
| Enterprise | Seats and discount percentage | 20 per seat, less the discount | 5 seats at 10% gives 90.00 |

```mermaid
classDiagram
    class Plan {
        <<abstract>>
        -String customer
        -String tier
        #Plan(String customer, String tier)
        +monthlyCost()* double
        +invoiceLine() String
    }
    class FreePlan {
        +monthlyCost() double
    }
    class ProPlan {
        -double PRICE_PER_SEAT$ = 12
        -int seats
        +monthlyCost() double
    }
    class EnterprisePlan {
        -double PRICE_PER_SEAT$ = 20
        -int seats
        -double discountPercent
        +monthlyCost() double
    }
    class Subscriptions {
        -List~Plan~ plans
        +addFree(String customer) int
        +addPro(String customer, int seats) int
        +addEnterprise(String customer, int seats, double discountPercent) int
        +monthlyCost(int index) double
        +invoiceLine(int index) String
        +totalMonthly() double
        +planCount() int
    }
    Plan <|-- FreePlan
    Plan <|-- ProPlan
    Plan <|-- EnterprisePlan
    Subscriptions o-- "*" Plan : plans
```

`Plan` stores the customer and tier label, declares `monthlyCost`, and implements the shared `invoiceLine` behaviour. The call to `monthlyCost()` inside that method is **polymorphic**, so the invoice automatically uses the pricing rule of the concrete plan.

## Designing the hierarchy
- **Start with `Plan`.** Its constructor receives the customer and tier label. `monthlyCost` stays `abstract` because there is no universal pricing formula. `invoiceLine` is concrete shared behaviour: it formats the common fields and calls the subclass's `monthlyCost`.
- **The subclasses stay small and focused:**
  - `FreePlan` passes `Free` to the base constructor and always returns 0.
  - `ProPlan` stores `seats` and multiplies it by the named per-seat price of 12.
  - `EnterprisePlan` stores `seats` and `discountPercent`, then applies the discount to its 20-per-seat base price.
- **The Enterprise formula** is `basePrice * (1 - discountPercent / 100)`. It handles the full allowed range on its own: a 0% discount leaves the base price unchanged, while 100% reduces it to zero.
- **Don't move `seats` into `Plan`** just because two subclasses use it. A field belongs on a base class only when it is meaningful to *every* subtype. Otherwise the base class becomes a container for optional or irrelevant state (a Free plan has no seats to count).
- **The coordinator only delegates.** The provided `Subscriptions` class stores a single list of `Plan` objects. Its `add` methods create concrete tiers, while `monthlyCost`, `invoiceLine` and `totalMonthly` go through the base type. Adding another tier needs a new subclass and an `add` method, but **no new branch** in the existing billing logic.

**Display precision is not calculation precision.** Invoice lines show two decimal places, whereas `totalMonthly` sums the original numeric costs. Round only when producing display text. `String.format` follows the machine's locale, so `invoiceLine` passes `Locale.US` to keep the decimal separator a `.`.

> This is the same shape as [Design Payment Methods](../paymentmethods/Solution.md), with one difference worth noticing: there every subclass needed the same state (the amount), so it lived on the base class. Here the tiers need *different* state, so each subclass adds its own fields.

## Code
[`code/Subscriptions.java`](code/Subscriptions.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
abstract class Plan {
    private final String customer;
    private final String tier;

    protected Plan(String customer, String tier) {
        this.customer = customer;
        this.tier = tier;
    }

    public abstract double monthlyCost();

    public String invoiceLine() {
        return String.format(java.util.Locale.US,
            "%s (%s): $%.2f", customer, tier, monthlyCost());
    }
}

class FreePlan extends Plan {
    FreePlan(String customer) {
        super(customer, "Free");
    }

    @Override
    public double monthlyCost() {
        return 0.0;
    }
}

class ProPlan extends Plan {
    private static final double PRICE_PER_SEAT = 12;
    private final int seats;

    ProPlan(String customer, int seats) {
        super(customer, "Pro");
        this.seats = seats;
    }

    @Override
    public double monthlyCost() {
        return PRICE_PER_SEAT * seats;
    }
}

class EnterprisePlan extends Plan {
    private static final double PRICE_PER_SEAT = 20;
    private final int seats;
    private final double discountPercent;

    EnterprisePlan(String customer, int seats, double discountPercent) {
        super(customer, "Enterprise");
        this.seats = seats;
        this.discountPercent = discountPercent;
    }

    @Override
    public double monthlyCost() {
        return PRICE_PER_SEAT * seats * (1 - discountPercent / 100);
    }
}

class Subscriptions {
    private final List<Plan> plans = new ArrayList<>();

    public Subscriptions() {
    }

    public int addFree(String customer) {
        plans.add(new FreePlan(customer));
        return plans.size() - 1;
    }

    public int addPro(String customer, int seats) {
        plans.add(new ProPlan(customer, seats));
        return plans.size() - 1;
    }

    public int addEnterprise(String customer, int seats, double discountPercent) {
        plans.add(new EnterprisePlan(customer, seats, discountPercent));
        return plans.size() - 1;
    }

    public double monthlyCost(int index) {
        return plans.get(index).monthlyCost();
    }

    public String invoiceLine(int index) {
        return plans.get(index).invoiceLine();
    }

    public double totalMonthly() {
        double sum = 0;
        for (Plan plan : plans) {
            sum += plan.monthlyCost();
        }
        return sum;
    }

    public int planCount() {
        return plans.size();
    }
}
```

## Test it
[`code/SubscriptionsTest.java`](code/SubscriptionsTest.java) replays both examples, each tier's pricing on its own (including 0 seats and 0% and 100% discounts), invoice lines (rounding, large values, a German locale), full-precision totals, a brand-new tier that must get `invoiceLine` for free, and the design rules from the grading criteria:
```bash
practice/test.sh subscriptionplans
```
