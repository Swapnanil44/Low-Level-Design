# Design Subscription Plans

**Difficulty:** Medium · **Topics:** inheritance, abstract classes, polymorphism, shared behaviour on the base class

Design a subscription billing model with three plan tiers: **Free**, **Pro** and **Enterprise**. Every plan belongs to a customer and can produce a monthly cost and an invoice line, but **each tier calculates its price differently**.

The provided `Subscriptions` class supports these operations:

| Member | Behaviour |
|---|---|
| `Subscriptions()` | Creates a billing service with no plans. |
| `int addFree(String customer)` | Adds a Free plan and returns the index it was stored at. |
| `int addPro(String customer, int seats)` | Adds a Pro plan and returns the index it was stored at. |
| `int addEnterprise(String customer, int seats, double discountPercent)` | Adds an Enterprise plan and returns the index it was stored at. |
| `double monthlyCost(int index)` | Returns the monthly cost of the plan at `index` (rules below). |
| `String invoiceLine(int index)` | Returns `"<customer> (<tier>): $<cost>"`, where the tier is `Free`, `Pro` or `Enterprise` and the cost displays **exactly two decimal places**. |
| `double totalMonthly()` | Returns the sum of every plan's **full-precision** monthly cost. |
| `int planCount()` | Returns how many plans are being billed. |

Pricing rules:

| Tier | Monthly cost |
|---|---|
| Free | 0 |
| Pro | 12 per seat |
| Enterprise | 20 per seat, before applying `discountPercent` |

Indices are assigned in insertion order starting at 0. Adding another tier later must not require changing the existing `invoiceLine` or `totalMonthly` logic.

**Your task** is to implement the abstract `Plan` base class and the concrete `FreePlan`, `ProPlan` and `EnterprisePlan` subclasses. Do not modify the provided `Subscriptions` class. Keep shared invoice behaviour on the base class, and tier-specific pricing inside the corresponding subclass.

## Examples

### Example 1
```
Input:
operations = ["Subscriptions","addFree","addPro","invoiceLine","invoiceLine","totalMonthly"]
args       = [[],["Acme"],["Globex",10],[0],[1],[]]

Output:
[null,0,1,"Acme (Free): $0.00","Globex (Pro): $120.00",120.0]
```
**Explanation:** Acme's Free plan is stored at index 0 and costs nothing. Globex's 10-seat Pro plan is stored at index 1 and costs 10 × 12 = 120. The total monthly charge is therefore 120.0.

### Example 2
```
Input:
operations = ["Subscriptions","addEnterprise","monthlyCost","planCount","totalMonthly"]
args       = [[],["Initech",50,10],[0],[],[]]

Output:
[null,0,900.0,1,900.0]
```
**Explanation:** The Enterprise base price is 50 × 20 = 1000. Applying a 10% discount leaves a monthly cost of 900.0.

## Constraints
- `1 <= customer.length <= 40`
- `0 <= seats <= 10000`
- `0 <= discountPercent <= 100`
- `index` always refers to a plan that has been added.
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Inheritance** | A base plan type holds the customer and declares the monthly cost calculation, with free, pro and enterprise subtypes supplying their own pricing. | (heavily) `Subscriptions` branches on a stored tier flag, or uses an `if`/`switch` over plan kind instead of delegating to the plan. |
| **Shared behaviour placement** | The invoice line is built once on the base type and every tier reuses it. | It is duplicated per tier, assembled inside `Subscriptions`, or adding a fourth tier would require editing existing invoice logic. |
| **Structure and naming** | `Subscriptions` stores plan objects rather than parallel arrays of customers, seats and tiers, and per-seat prices are named rather than repeated as bare numbers. | It prints to stdout, or tracks a total in a separate field that can drift from the stored plans. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Define an abstract Plan class that stores the customer and tier,
// declares monthlyCost(), and implements invoiceLine() once.
//
// Implement FreePlan, ProPlan, and EnterprisePlan as subclasses.
// Subscriptions is provided. Do not modify it.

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

/**
 * Your Subscriptions object will be instantiated and called as such:
 * Subscriptions obj = new Subscriptions();
 * int param_1 = obj.addFree(customer);
 * int param_2 = obj.addPro(customer, seats);
 * int param_3 = obj.addEnterprise(customer, seats, discountPercent);
 * double param_4 = obj.monthlyCost(index);
 * String param_5 = obj.invoiceLine(index);
 * double param_6 = obj.totalMonthly();
 * int param_7 = obj.planCount();
 */
```

---
## Check your answer
Put your code in [`code/Subscriptions.java`](code/Subscriptions.java). Keep its first lines, `package subscriptionplans.code;` and the `java.util` imports that the judge adds for you, and write `Plan` and its three subclasses above `Subscriptions` in the same file. Then run:
```bash
practice/test.sh subscriptionplans
```
Try it yourself first, then compare with the [solution](Solution.md).
