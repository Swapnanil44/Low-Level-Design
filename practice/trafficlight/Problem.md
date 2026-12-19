# Design Traffic Light Controller

**Difficulty:** Easy · **Topics:** enums, object state, single source of truth

Design the `Color` model used by a `TrafficLight` controller. The controller displays one colour at a time and moves through the same repeating cycle: **red, green, yellow**, then back to red.

The `TrafficLight` class is **provided**. Complete the missing `Color` enum so the controller has everything it needs to behave as follows:

| Member | Behaviour |
|---|---|
| `TrafficLight(String startColor)` | Starts on `RED`, `GREEN` or `YELLOW`, matching the input **without regard to case**. An unrecognised value defaults to `RED`. |
| `String getColor()` | Returns the current colour's name. |
| `int getDuration()` | Returns the current colour's duration: `RED` lasts 30 seconds, `GREEN` lasts 25, and `YELLOW` lasts 5. |
| `String next()` | Advances once through the cycle and returns the new colour's name. |
| `String describe()` | Returns the current colour and duration in the exact format `"<COLOR> (<duration>s)"`, such as `"RED (30s)"`. |

Each colour should know both **how long it lasts** and **which colour follows it**:

```
RED (30s) -> GREEN (25s) -> YELLOW (5s) -> RED (30s)
```

Read the supplied controller carefully to see the exact methods expected from `Color`. **Do not duplicate the cycle rules inside the controller.**

## Examples

### Example 1
```
Input:
operations = ["TrafficLight","getColor","getDuration","next","getColor","getDuration"]
args       = [["RED"],[],[],[],[],[]]

Output:
[null,"RED",30,"GREEN","GREEN",25]
```
**Explanation:** The light starts red for 30 seconds. Advancing moves it to green, which shows for 25.

### Example 2
```
Input:
operations = ["TrafficLight","next","next","next","describe"]
args       = [["RED"],[],[],[],[]]

Output:
[null,"GREEN","YELLOW","RED","RED (30s)"]
```
**Explanation:** Red to green to yellow and back to red completes one full cycle.

## Constraints
- `startColor` consists of English letters.
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Enum modelling** | The three colours are a fixed set (an enum) and each colour's duration is owned by that set, as a field on the enum member or as a single table or method keyed by the colour. | There are parallel string and integer arrays, loose colour strings with the durations kept elsewhere, or `getDuration` on the controller works the value out itself instead of asking the colour. |
| **Cycle containment** | The successor of each colour is defined once, alongside the colour set, so `TrafficLight.next` only moves to whatever the current colour reports as its successor and returns it. | The cycle order is spelled out inside `TrafficLight.next` itself, or the same ordering is written out in more than one place. |
| **Structure and naming** | An unrecognised starting colour is handled deliberately, names are descriptive, and there's no dead code. | It prints to stdout, or the durations appear as bare numbers in more than one place. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Implement enum Color above TrafficLight.
// Required constants: RED, GREEN, YELLOW.
// Required methods:
// - int duration()
// - Color next()
// TrafficLight is complete; do not modify it.

class TrafficLight {
    private Color current;

    public TrafficLight(String startColor) {
        Color parsed = Color.RED;
        for (Color color : Color.values()) {
            if (color.name().equalsIgnoreCase(startColor)) {
                parsed = color;
                break;
            }
        }
        this.current = parsed;
    }

    public String getColor() {
        return current.name();
    }

    public int getDuration() {
        return current.duration();
    }

    public String next() {
        current = current.next();
        return current.name();
    }

    public String describe() {
        return current.name() + " (" + current.duration() + "s)";
    }
}
```

---
## Check your answer
Put your code in [`code/TrafficLight.java`](code/TrafficLight.java) (keep its `package trafficlight.code;` line, and write `enum Color` above `TrafficLight` in the same file), then run:
```bash
practice/test.sh trafficlight
```
Try it yourself first, then compare with the [solution](Solution.md).
