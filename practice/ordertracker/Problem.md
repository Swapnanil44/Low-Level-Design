# Design Order Tracker

**Difficulty:** Medium · **Topics:** enums, state machines, single source of truth

Design the `OrderStatus` model used by an `OrderTracker` class. An order begins as `PLACED` and moves through a **controlled workflow**. Some statuses have more than one possible next step, while completed or cancelled orders cannot move at all.

The valid transitions are:

```
PLACED  -> PACKED   or  PLACED -> CANCELLED
PACKED  -> SHIPPED  or  PACKED -> CANCELLED
SHIPPED -> DELIVERED
DELIVERED and CANCELLED have no outgoing transitions
```

The `OrderTracker` class is **provided**. Complete the missing `OrderStatus` enum (or the closest enum-like type in your language) so the tracker behaves as follows:

| Member | Behaviour |
|---|---|
| `OrderTracker()` | Creates an order in the `PLACED` status with a step count of **0**. |
| `String status()` | Returns the current status name. |
| `boolean advanceTo(String target)` | Moves to `target` and returns `true` only when the name is recognised **and** the transition is allowed from the current status. Otherwise, returns `false` without changing the status or step count. Status names are **case-sensitive**. |
| `String[] allowedNext()` | Returns the statuses directly reachable from the current one, **preserving the order shown above**. |
| `boolean isTerminal()` | Returns `true` when the current status has no valid next status. |
| `int stepCount()` | Returns the number of successful transitions. Rejected attempts do not count. |

Keep the transition rules with the status model rather than duplicating them inside the tracker. Adding another status later may extend `OrderStatus`, but it **should not require rewriting** `advanceTo`, `allowedNext` or `isTerminal`.

Read the supplied tracker carefully to see the exact members and methods expected from `OrderStatus` in your language.

## Examples

### Example 1
```
Input:
operations = ["OrderTracker","status","allowedNext","advanceTo","status","stepCount"]
args       = [[],[],[],["PACKED"],[],[]]

Output:
[null,"PLACED",["PACKED","CANCELLED"],true,"PACKED",1]
```
**Explanation:** A new order is `PLACED`, from which it can be packed or cancelled. Moving to `PACKED` is allowed and counts as one step.

### Example 2
```
Input:
operations = ["OrderTracker","advanceTo","status","advanceTo","isTerminal","stepCount"]
args       = [[],["SHIPPED"],[],["CANCELLED"],[],[]]

Output:
[null,false,"PLACED",true,true,1]
```
**Explanation:** An order cannot jump straight from `PLACED` to `SHIPPED`, so the move is refused and the status is unchanged. Cancelling from `PLACED` is allowed, and a cancelled order can go nowhere else.

## Constraints
- `target` consists of uppercase English letters.
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Enum modelling** | The five statuses are a closed set of values (an enum, or the closest equivalent the language offers) and the moves allowed out of each status are declared once alongside that set. | There are loose status strings compared throughout, or the transition table is spelled out inside the tracker. |
| **Rules derived from one table** | `advanceTo`, `allowedNext` and `isTerminal` all read the same declaration of allowed moves, so a terminal status is simply one with nowhere to go. | Terminal statuses are listed separately from the transition table, or the allowed moves are written out more than once. |
| **Structure and naming** | A refused move leaves the status and the step count untouched, an unrecognised status name is handled deliberately, and names are descriptive with no dead code. | A rejected move still counts as a step, or it prints to stdout. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Implement enum OrderStatus above OrderTracker.
// Required constants: PLACED, PACKED, SHIPPED, DELIVERED, CANCELLED.
// Required methods:
// - List<OrderStatus> allowedNext()
// - boolean canAdvanceTo(OrderStatus target)
// - boolean isTerminal()
// - static OrderStatus fromName(String name)
// OrderTracker is complete; do not modify it.

class OrderTracker {
    private OrderStatus current = OrderStatus.PLACED;
    private int steps = 0;

    public OrderTracker() {
    }

    public String status() {
        return current.name();
    }

    public boolean advanceTo(String target) {
        OrderStatus next = OrderStatus.fromName(target);
        if (next == null || !current.canAdvanceTo(next)) {
            return false;
        }
        current = next;
        steps++;
        return true;
    }

    public String[] allowedNext() {
        List<OrderStatus> next = current.allowedNext();
        String[] out = new String[next.size()];
        for (int i = 0; i < next.size(); i++) {
            out[i] = next.get(i).name();
        }
        return out;
    }

    public boolean isTerminal() {
        return current.isTerminal();
    }

    public int stepCount() {
        return steps;
    }
}
```

---
## Check your answer
Put your code in [`code/OrderTracker.java`](code/OrderTracker.java). Keep its first lines, `package ordertracker.code;` and the `java.util` imports that the judge adds for you, and write `enum OrderStatus` above `OrderTracker` in the same file. Then run:
```bash
practice/test.sh ordertracker
```
Try it yourself first, then compare with the [solution](Solution.md).
