# Design Traffic Light Controller: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
A traffic light has **one piece of changing state**: the colour showing right now. The set of valid colours, their durations and their order never change while the program is running.

This is exactly the kind of domain an **enum** models well. Instead of passing loose strings such as `"RED"` around the program, we define three named values. Each value carries the facts that belong to it: its **duration** and its **successor**.

The responsibilities then separate naturally:
- `Color` describes the **fixed rules** of a colour.
- `TrafficLight` stores the **current** `Color` and moves from one value to the next.

The controller changes state, but it doesn't need to know the cycle by heart.

## Modelling one complete cycle
The entire domain fits into three rows:

| Colour | Duration | `next()` returns |
|---|---|---|
| `RED` | 30s | `GREEN` |
| `GREEN` | 25s | `YELLOW` |
| `YELLOW` | 5s | `RED` |

Each row is self-contained. Once the current colour is known, both its duration and its successor are determined without consulting the controller.

```mermaid
stateDiagram-v2
    [*] --> RED: start on RED, or anything unrecognised
    [*] --> GREEN: start on GREEN
    [*] --> YELLOW: start on YELLOW
    RED --> GREEN: next()
    GREEN --> YELLOW: next()
    YELLOW --> RED: next()
```

Starting with `"green"` shows the case-insensitive parsing: the controller begins on `GREEN`, reports 25, then advances to `YELLOW`. Starting with an unknown value such as `"PURPLE"` falls back to `RED`.

The transition from `YELLOW` to `RED` closes the loop. There is no terminal state and no special reset operation; repeated calls to `next()` simply continue around the cycle.

## Class diagram
```mermaid
classDiagram
    class Color {
        <<enumeration>>
        RED
        GREEN
        YELLOW
        -int duration
        ~duration() int
        ~next() Color
    }
    class TrafficLight {
        -Color current
        +TrafficLight(String startColor)
        +getColor() String
        +getDuration() int
        +next() String
        +describe() String
    }
    TrafficLight --> "1" Color : current
```

## Writing the colour model
- **Start with three named values:** `RED`, `GREEN` and `YELLOW`. A fixed set prevents invalid internal states: after construction, the controller always holds a real colour, not an arbitrary string that must be checked again and again.
- **Give each value its duration and successor.** In Java an enum constant can hold fields and methods directly, so the duration is a constructor argument (`RED(30)`) stored in a `private final` field. Other languages use a small method or a lookup table keyed by the enum value. Either is fine as long as there is **one authoritative definition** for each fact.

  | Language | Natural representation |
  |---|---|
  | Java | Enum constants with a duration field and methods |
  | Python | Enum members whose values hold the durations |
  | C++, Go, C# | Enum values with helper methods or tables keyed by colour |
  | TypeScript | A string enum with typed `Record` lookups |
- **Define the cycle in one place too.** A colour's successor comes from the colour model, so the controller's `next` updates its field with a single operation. If `TrafficLight.next` had its own chain of colour checks, the cycle knowledge would have leaked into the controller and could drift away from the enum.
- **The provided constructor handles the only untrusted string.** It compares the input with the known colour names without regard to case and uses `RED` when nothing matches. After construction, the rest of the class works entirely with valid `Color` values.

With that model in place, the controller stays small: `getColor` reads the name, `getDuration` asks for the duration, `next` follows the successor, and `describe` combines the current values. **The controller coordinates the light; the enum owns the rules.**

## Code
[`code/TrafficLight.java`](code/TrafficLight.java) (the `package trafficlight.code;` line is left out here, as in the judge's form)
```java
enum Color {
    RED(30), GREEN(25), YELLOW(5);

    private final int duration;

    Color(int duration) {
        this.duration = duration;
    }

    int duration() {
        return duration;
    }

    Color next() {
        switch (this) {
            case RED: return GREEN;
            case GREEN: return YELLOW;
            default: return RED;
        }
    }
}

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

## Test it
[`code/TrafficLightTest.java`](code/TrafficLightTest.java) replays both examples, every starting colour (including mixed case and unknown values), full and repeated cycles, each `Color`'s duration and successor on its own, and the design rules from the grading criteria:
```bash
practice/test.sh trafficlight
```
