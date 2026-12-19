# Design a Temperature Sensor: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
The sensor has one job: maintain a **trustworthy history of valid readings**. That leads to two important boundaries.

1. **Every value must pass through `addReading`.** The method accepts values from -50 through 150, including both endpoints, and rejects everything else before it reaches the collection. If the collection is `private` and there is no setter for it, the class can guarantee that every stored reading is valid.
2. **Callers may inspect the history without gaining control of it.** `getReadings` returns the same values in the same order, but the returned array must be independent of the one held by the sensor. Clearing or sorting the result must have no effect on later calls.

The count and average are **derived** from the accepted readings. They don't need their own fields, which keeps the stored state small and avoids values that could drift out of sync.

## Protecting the sensor's history
Three methods sit at the sensor's boundaries, and each one protects a different invariant:

| Method | Responsibility | Edge-case behaviour |
|---|---|---|
| `addReading` | Store only values in [-50, 150] | Returns `false` and changes nothing for an invalid value |
| `getAverage` | Calculate the mean of accepted readings | Returns `0` when there are no readings |
| `getReadings` | Reveal the history without exposing internal storage | Returns a defensive copy |

The range check deserves special attention because **both boundaries are valid**. A condition such as `value < MIN_TEMP || value > MAX_TEMP` rejects only values beyond the limits. Using `<=` or `>=` would wrongly reject -50 and 150 themselves.

```mermaid
flowchart LR
    A["addReading(value)"] --> B{"Within -50 to 150?"}
    B -- no --> C["Return false<br/>leave state unchanged"]
    B -- yes --> D[("Private readings")]
    D -- defensive copy --> E["getReadings()<br/>returns a snapshot"]
```

## Class diagram
```mermaid
classDiagram
    class TemperatureSensor {
        -int MIN_TEMP$ = -50
        -int MAX_TEMP$ = 150
        -List~Integer~ readings
        +TemperatureSensor()
        +addReading(int value) boolean
        +getReadingCount() int
        +getAverage() double
        +getReadings() int[]
    }
```

## Designing the class
- **One private collection, named bounds.** Store the readings in one `private` list and define the supported range as the constants `MIN_TEMP` and `MAX_TEMP`. They make the range check self-explanatory and keep the numbers from being repeated around the class.
- **Guard, then mutate.** `addReading` checks the range first and returns `false` immediately when the value is invalid. Only the success path appends to the list. Because `getReadingCount` reads the list's size directly, a rejected value can't accidentally affect the count.
- **Handle the empty average explicitly.** Returning `0` is part of this class's contract, so `getAverage` checks for an empty sensor before dividing, instead of relying on whatever divide-by-zero does (in Java, `0.0 / 0` is `NaN`).
- **Divide in floating point.** For a non-empty sensor, sum the readings and divide by the count using `double` arithmetic. Integer division would truncate: `65 / 4` is `16`, not `16.25`. A `double` accumulator avoids that.
- **Return a defensive copy.** `getReadings` builds a new `int[]`, so the caller receives a snapshot, not a reference to the private list. (Other languages: C# uses `ToArray`, C++ returns the vector by value, Go copies into a fresh slice, Python creates a new list, and TypeScript spreads into a new array.)

With these choices the class has a **single source of truth**, the accepted readings, and every public method either protects that collection or derives information from it.

## Code
[`code/TemperatureSensor.java`](code/TemperatureSensor.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
class TemperatureSensor {
    private static final int MIN_TEMP = -50;
    private static final int MAX_TEMP = 150;

    private final List<Integer> readings = new ArrayList<>();

    public TemperatureSensor() {
    }

    public boolean addReading(int value) {
        if (value < MIN_TEMP || value > MAX_TEMP) {
            return false;
        }
        readings.add(value);
        return true;
    }

    public int getReadingCount() {
        return readings.size();
    }

    public double getAverage() {
        if (readings.isEmpty()) {
            return 0.0;
        }
        double sum = 0;
        for (int reading : readings) {
            sum += reading;
        }
        return sum / readings.size();
    }

    public int[] getReadings() {
        int[] copy = new int[readings.size()];
        for (int i = 0; i < readings.size(); i++) {
            copy[i] = readings.get(i);
        }
        return copy;
    }
}
```

## Test it
[`code/TemperatureSensorTest.java`](code/TemperatureSensorTest.java) replays both examples, the range boundaries (-50 and 150 accepted, -51 and 151 rejected), the empty and non-integer averages, the defensive copy, and the design rules from the grading criteria:
```bash
practice/test.sh temperaturesensor
```
