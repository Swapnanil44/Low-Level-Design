# Design Step Tracker

**Difficulty:** Easy · **Topics:** derived state, single source of truth, boundary conditions

Design a `StepTracker` class that records a person's progress toward a **daily walking goal**. The tracker keeps a running step total as walks are added and reports that progress in several useful forms.

## Implement the `StepTracker` class
| Member | Behaviour |
|---|---|
| `StepTracker(int goal)` | Creates a tracker with the given daily goal and a step total of **0**. |
| `int addSteps(int count)` | Adds `count` to the running total and returns the updated total. If `count` is less than 1, leaves the total unchanged and returns its current value. |
| `int steps()` | Returns the total number of steps recorded so far. |
| `int goal()` | Returns the daily goal. |
| `int remaining()` | Returns the number of steps still needed. Once the goal is reached or exceeded, returns **0** rather than a negative number. |
| `boolean goalReached()` | Returns `true` when the step total is **greater than or equal to** the goal. Reaching the goal exactly counts as success. |
| `int percentComplete()` | Returns progress as a whole-number percentage, **rounded down** and **capped at 100**. |
| `String summary()` | Returns `"<steps> of <goal> steps, goal reached"` after reaching the goal. Before then, returns `"<steps> of <goal> steps, <remaining> to go"`. |

Calls accumulate on the same tracker. If two walks add 3000 and 2500 steps, the total becomes 5500. **Extra steps are not discarded** after the goal is reached: the total may exceed the goal, even though `remaining()` stays at 0 and `percentComplete()` stays at 100.

## Examples

### Example 1
```
Input:
operations = ["StepTracker","addSteps","steps","remaining","percentComplete","goalReached","summary"]
args       = [[10000],[4000],[],[],[],[],[]]

Output:
[null,4000,4000,6000,40,false,"4000 of 10000 steps, 6000 to go"]
```
**Explanation:** 4000 steps against a 10000 goal leaves 6000 to walk and puts the tracker at 40 percent, none of which is stored separately.

### Example 2
```
Input:
operations = ["StepTracker","addSteps","addSteps","remaining","percentComplete","goalReached","summary"]
args       = [[5000],[3000],[2500],[],[],[],[]]

Output:
[null,3000,5500,0,100,true,"5500 of 5000 steps, goal reached"]
```
**Explanation:** Two walks total 5500 against a 5000 goal. The remaining count stops at zero rather than going negative, and the percentage stops at 100.

## Constraints
- `1 <= goal <= 100000`
- `-100 <= count <= 50000`
- At most 100 calls in total are made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Stored versus worked out** | Only the goal and the running step count are fields, and remaining, percentage and goal status are computed from them when asked. | Any of the three is kept as its own field updated alongside the step count, which is a second copy of the same information. |
| **Boundaries** | The remaining count stops at zero once the goal is passed, the percentage stops at 100, and hitting the goal exactly counts as reaching it. | (heavily) `remaining` goes negative, or a strict comparison means an exact hit is not counted. |
| **Structure and naming** | A count below 1 adds nothing, and `summary` uses the same methods the other queries use, so the sentence and the numbers always agree. | `summary` recalculates them separately, or it prints to stdout. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Implement class StepTracker

class StepTracker {
    public StepTracker(int goal) {

    }

    public int addSteps(int count) {

    }

    public int steps() {

    }

    public int goal() {

    }

    public int remaining() {

    }

    public boolean goalReached() {

    }

    public int percentComplete() {

    }

    public String summary() {

    }

}

/**
 * Your StepTracker object will be instantiated and called as such:
 * StepTracker obj = new StepTracker(goal);
 * int param_1 = obj.addSteps(count);
 * int param_2 = obj.steps();
 * int param_3 = obj.goal();
 * int param_4 = obj.remaining();
 * boolean param_5 = obj.goalReached();
 * int param_6 = obj.percentComplete();
 * String param_7 = obj.summary();
 */
```

---
## Check your answer
Put your code in [`code/StepTracker.java`](code/StepTracker.java) (keep its `package steptracker.code;` line), then run:
```bash
practice/test.sh steptracker
```
Try it yourself first, then compare with the [solution](Solution.md).
