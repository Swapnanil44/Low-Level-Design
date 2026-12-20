# Design Order Tracker: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
An order tracker is a small **state machine**. It has a fixed set of states, a fixed set of legal transitions, and one current state that changes as the order progresses.

The status rules are static, so they belong with `OrderStatus`. The tracker itself needs to remember only **two changing values**: the current status and how many transitions have succeeded.

This separation keeps the workflow easy to reason about:
- `OrderStatus` answers, "Where may I go from here?"
- `OrderTracker` answers, "Where am I now, and how many valid moves have I made?"

## Mapping the valid transitions
The complete workflow can be written as one transition table:

| Current status | Allowed next statuses | Terminal? |
|---|---|---|
| `PLACED` | `PACKED`, `CANCELLED` | no |
| `PACKED` | `SHIPPED`, `CANCELLED` | no |
| `SHIPPED` | `DELIVERED` | no |
| `DELIVERED` | nothing | yes |
| `CANCELLED` | nothing | yes |

**The terminal column is derived from the middle one.** A status is terminal precisely when its allowed-next list is empty. Keeping a separate list of terminal statuses would duplicate the same rule and create another place that could become outdated.

```mermaid
stateDiagram-v2
    [*] --> PLACED: new OrderTracker()
    PLACED --> PACKED: advanceTo("PACKED")
    PLACED --> CANCELLED: advanceTo("CANCELLED")
    PACKED --> SHIPPED: advanceTo("SHIPPED")
    PACKED --> CANCELLED: advanceTo("CANCELLED")
    SHIPPED --> DELIVERED: advanceTo("DELIVERED")
    DELIVERED --> [*]
    CANCELLED --> [*]
```

**Cancellation is what turns the workflow into a branching graph** rather than a simple sequence. It is legal from `PLACED` and `PACKED`, but not after shipping. This is why relying on enum order or blindly choosing "the next value" would be incorrect.

For example, a new order cannot jump directly from `PLACED` to `SHIPPED`. That attempt returns `false`, leaving both the status and step count unchanged. Moving to `PACKED` succeeds, increments the count to 1, and changes the next choices to `SHIPPED` and `CANCELLED`.

## Class diagram
```mermaid
classDiagram
    class OrderStatus {
        <<enumeration>>
        PLACED
        PACKED
        SHIPPED
        DELIVERED
        CANCELLED
        ~allowedNext() List~OrderStatus~
        ~canAdvanceTo(OrderStatus target) boolean
        ~isTerminal() boolean
        ~fromName(String name)$ OrderStatus
    }
    class OrderTracker {
        -OrderStatus current
        -int steps
        +OrderTracker()
        +status() String
        +advanceTo(String target) boolean
        +allowedNext() String[]
        +isTerminal() boolean
        +stepCount() int
    }
    OrderTracker --> "1" OrderStatus : current
```

## Writing the status model
- **Begin with five named values:** `PLACED`, `PACKED`, `SHIPPED`, `DELIVERED` and `CANCELLED`. A closed set prevents arbitrary strings from becoming internal states and gives the workflow a clear vocabulary.
- **Define each status's outgoing transitions in one place.** The same declaration powers three behaviours: `allowedNext` reports the list, `canAdvanceTo` checks whether a target belongs to it, and `isTerminal` checks whether it is empty. One transition table keeps all three answers consistent.
- **`advanceTo` has two reasons to refuse a request.** The target might not name any `OrderStatus` (`fromName` returns `null`), or it might be a real status that is not reachable from the current one. These checks are different (`"REFUNDED"` is unknown, while `"SHIPPED"` is known but illegal from `PLACED`), yet both failures must leave the tracker untouched.
- **Only after both checks pass** does the tracker replace its current status and increment the step count. Updating those two fields together ensures the counter always describes transitions that actually happened.
- **The remaining methods simply delegate to the status model.** `status` returns the current name, `allowedNext` converts the current transition list to names, and `isTerminal` asks whether that list is empty.

**The tracker coordinates the workflow; `OrderStatus` owns its rules.** Adding a new status, say `RETURNED` after `DELIVERED`, means adding one constant and one line to the table, with no change to the tracker.

## Code
[`code/OrderTracker.java`](code/OrderTracker.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
enum OrderStatus {
    PLACED, PACKED, SHIPPED, DELIVERED, CANCELLED;

    List<OrderStatus> allowedNext() {
        switch (this) {
            case PLACED: return Arrays.asList(PACKED, CANCELLED);
            case PACKED: return Arrays.asList(SHIPPED, CANCELLED);
            case SHIPPED: return Arrays.asList(DELIVERED);
            default: return new ArrayList<>();
        }
    }

    boolean canAdvanceTo(OrderStatus target) {
        return allowedNext().contains(target);
    }

    boolean isTerminal() {
        return allowedNext().isEmpty();
    }

    static OrderStatus fromName(String name) {
        for (OrderStatus status : values()) {
            if (status.name().equals(name)) {
                return status;
            }
        }
        return null;
    }
}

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

## Test it
[`code/OrderTrackerTest.java`](code/OrderTrackerTest.java) replays both examples, every legal path to a terminal status, illegal jumps, unknown and wrongly cased names, each `OrderStatus` on its own, and the design rules from the grading criteria:
```bash
practice/test.sh ordertracker
```
