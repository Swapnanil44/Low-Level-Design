# Design Step Tracker: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
A step tracker changes in **only one way**: new steps are added to the total. Everything it reports (steps remaining, percentage complete, goal status and the summary) is simply a **different view of that same progress**.

That means the object needs only **two fields**: the fixed daily goal and the running step total. Values such as `remaining` and `percentComplete` are calculated when requested, not stored separately.

This single-source-of-truth design prevents contradictions. If the tracker stored both `taken` and `remaining`, every call to `addSteps` would have to update both fields perfectly. Forget one assignment and the tracker could claim that 4000 steps have been taken while still saying that all 10000 remain.

## One state, several views
Suppose the goal is 10000 and the tracker has recorded 4000 steps. Every query can be answered from those two values:

| Method | How the answer is produced | Result |
|---|---|---|
| `steps()` | Read the running total | 4000 |
| `goal()` | Read the daily goal | 10000 |
| `remaining()` | 10000 - 4000 | 6000 |
| `goalReached()` | Is 4000 >= 10000? | `false` |
| `percentComplete()` | (4000 * 100) / 10000 | 40 |
| `summary()` | Combine the current values | `"4000 of 10000 steps, 6000 to go"` |

**Crossing the goal** changes how several views behave, but it doesn't stop the running total. With 12500 steps against a 10000 goal, `steps()` still returns 12500, while `remaining()` returns 0, `goalReached()` returns `true`, and `percentComplete()` returns 100.

**The exact-goal boundary matters too.** At 10000 steps the goal has already been reached, so the comparison must use `>=`. Requiring the total to be strictly greater would wrongly leave an exact hit unfinished.

## Class diagram
```mermaid
classDiagram
    class StepTracker {
        -int dailyGoal
        -int taken
        +StepTracker(int goal)
        +addSteps(int count) int
        +steps() int
        +goal() int
        +remaining() int
        +goalReached() boolean
        +percentComplete() int
        +summary() String
    }
```

## Writing the class
- **Constructor:** stores the goal and sets the running total to 0. The goal is `final`; the total stays mutable because each valid walk increases it.
- **`addSteps` begins with a guard clause.** A count below 1 is ignored, and the current total is returned unchanged. For a valid count, the method adds to the existing total, stores the result, and returns it.
- **The queries derive their answers from the two fields.** `remaining` calculates `goal - steps` and floors the result at zero. `goalReached` checks `steps >= goal`. Neither needs its own field.
- **`percentComplete` uses whole-number division**, which naturally rounds the percentage down (`taken * 100 / dailyGoal`: multiply first, or `4000 / 10000` would already be 0). The result is then capped at 100, so exceeding the goal never reports progress such as 125%.
- **`summary` reuses `goalReached` and `remaining`** instead of duplicating their conditions. That keeps the sentence consistent with the values returned by the rest of the class.

## Code
[`code/StepTracker.java`](code/StepTracker.java) (the `package steptracker.code;` line is left out here, as in the judge's form)
```java
class StepTracker {
    private final int dailyGoal;
    private int taken;

    public StepTracker(int goal) {
        this.dailyGoal = goal;
        this.taken = 0;
    }

    public int addSteps(int count) {
        if (count < 1) {
            return taken;
        }
        taken += count;
        return taken;
    }

    public int steps() {
        return taken;
    }

    public int goal() {
        return dailyGoal;
    }

    public int remaining() {
        int left = dailyGoal - taken;
        return left < 0 ? 0 : left;
    }

    public boolean goalReached() {
        return taken >= dailyGoal;
    }

    public int percentComplete() {
        int percent = taken * 100 / dailyGoal;
        return percent > 100 ? 100 : percent;
    }

    public String summary() {
        if (goalReached()) {
            return taken + " of " + dailyGoal + " steps, goal reached";
        }
        return taken + " of " + dailyGoal + " steps, " + remaining() + " to go";
    }
}
```

## Test it
[`code/StepTrackerTest.java`](code/StepTrackerTest.java) replays both examples, the boundaries (one step short, exactly on the goal, past it), rounding down, ignored counts, the largest totals the constraints allow, and the design rules from the grading criteria:
```bash
practice/test.sh steptracker
```
