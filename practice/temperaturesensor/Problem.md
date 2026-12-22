# Design a Temperature Sensor

**Difficulty:** Easy · **Topics:** encapsulation, validation, defensive copies

Design a `TemperatureSensor` class that records whole-number temperature readings while **protecting its internal history**. The sensor accepts only values within its supported range and provides simple statistics over the readings it has accepted.

## Implement the `TemperatureSensor` class
| Member | Behaviour |
|---|---|
| `TemperatureSensor()` | Creates a sensor with no readings. |
| `boolean addReading(int value)` | Records `value` and returns `true` when it is between **-50 and 150, inclusive**. An out-of-range value is rejected: the method returns `false` and leaves the stored readings unchanged. |
| `int getReadingCount()` | Returns the number of accepted readings. |
| `double getAverage()` | Returns the arithmetic mean of the accepted readings. If the sensor is empty, returns `0`. |
| `int[] getReadings()` | Returns the accepted readings in insertion order. It must return a **new** collection or array, so changing the result can't modify the sensor's internal data. |

**Keep the readings encapsulated.** Callers must be able to add values only through `addReading`, so the sensor can never store an out-of-range temperature.

## Examples

### Example 1
```
Input:
operations = ["TemperatureSensor","addReading","addReading","addReading","getReadingCount","getAverage"]
args       = [[],[20],[30],[25],[],[]]

Output:
[null,true,true,true,3,25.0]
```
**Explanation:** All three values are within the supported range, so the sensor stores them. Their arithmetic mean is (20 + 30 + 25) / 3 = 25.0.

### Example 2
```
Input:
operations = ["TemperatureSensor","addReading","addReading","addReading","getReadingCount","getReadings"]
args       = [[],[-51],[151],[100],[],[]]

Output:
[null,false,false,true,1,[100]]
```
**Explanation:** The sensor rejects -51 and 151 because they fall outside the inclusive range [-50, 150]. Only 100 is stored, so the count is 1 and the readings are [100].

## Constraints
- `-1000 <= value <= 1000`
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Encapsulation** | The readings collection is `private` and `getReadings` hands back a copy, so a caller can't mutate the sensor's own data through the returned value. | The internal collection is exposed directly, or a public field or setter lets a caller bypass the range check. |
| **Validation placement** | The -50 to 150 inclusive range is enforced inside `addReading`, so the sensor can't hold an out-of-range value however it is called. | The check is missing, the bounds are exclusive, or a rejected reading still changes the count. |
| **Structure and naming** | One cohesive class with descriptive names, an empty-collection average that is handled deliberately, and no dead code. | There are unused fields, it prints to stdout, or it has logic unrelated to a sensor. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
class TemperatureSensor {
    // Add private storage for accepted readings.
    // getReadings must return a copy, not this internal collection.

    public TemperatureSensor() {
    }

    public boolean addReading(int value) {

    }

    public int getReadingCount() {

    }

    public double getAverage() {

    }

    public int[] getReadings() {

    }
}

/**
 * Your TemperatureSensor object will be instantiated and called as such:
 * TemperatureSensor obj = new TemperatureSensor();
 * boolean param_1 = obj.addReading(value);
 * int param_2 = obj.getReadingCount();
 * double param_3 = obj.getAverage();
 * int[] param_4 = obj.getReadings();
 */
```

---
## Check your answer
Put your code in [`code/TemperatureSensor.java`](code/TemperatureSensor.java). Keep its first lines, `package temperaturesensor.code;` and the `java.util` imports that the judge adds for you. Then run:
```bash
practice/test.sh temperaturesensor
```
Try it yourself first, then compare with the [solution](Solution.md).
