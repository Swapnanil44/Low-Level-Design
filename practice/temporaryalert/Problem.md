# Preview a Temporary Alert

**Difficulty:** Easy · **Topics:** dependency, method parameters, temporary locals, stateless classes

An alert desk creates **one alert** and hands it to a **formatter** for a preview. The formatter uses that alert during **one method call** and never stores it.

The provided `AlertDesk` class supports these operations:

| Member | Behaviour |
|---|---|
| `AlertDesk()` | Creates a desk with no previews yet. |
| `String preview(String message, String severity)` | Accepts the severities `"info"`, `"warning"` and `"critical"`. A non-empty message with a supported severity returns `"<SEVERITY>:<message>"`, with the severity label in **uppercase**. An empty message or unsupported severity returns `"INVALID"` and **changes no state**. |
| `int previewCount()` | Returns the number of **successful** previews. |
| `String lastSeverity()` | Returns the latest successful **lowercase** severity, or `"NONE"` initially. |

**Your task** is to implement two supporting classes. Do not modify the provided `AlertDesk` class.

- `Alert` stores the message and severity.
- A **fieldless** `AlertFormatter` builds the output in `format(Alert alert)`.

`AlertDesk` may retain only the count and last-severity string. It must not retain an `Alert` or `AlertFormatter`.

## Examples

### Example 1
```
Input:
operations = ["AlertDesk","preview","previewCount","lastSeverity"]
args       = [[],["Disk ready","info"],[],[]]

Output:
[null,"INFO:Disk ready",1,"info"]
```
**Explanation:** The alert exists for one call, the formatter consumes it, and the desk retains only the count and severity string.

### Example 2
```
Input:
operations = ["AlertDesk","preview","previewCount","lastSeverity"]
args       = [[],["Disk hot","urgent"],[],[]]

Output:
[null,"INVALID",0,"NONE"]
```
**Explanation:** Validation fails before an alert or formatter is needed.

## Constraints
- `0 <= message.length <= 100`
- `0 <= severity.length <= 20`
- Inputs contain ASCII characters.
- At most 100 calls are made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Method-parameter dependency** | `AlertFormatter.format` receives an `Alert` parameter and `AlertFormatter` has no fields. | (heavily) The formatter stores an alert, or `AlertDesk` absorbs the formatter responsibility. |
| **Temporary locals** | `Alert` and the fieldless `AlertFormatter` expose exactly the constructor and methods used by the provided desk, and the formatter retains no alert. | The APIs are incompatible, or there are collaborator fields. |
| **Exact behavior** | `AlertFormatter` returns the exact uppercase label and message required by the provided desk. | It prints to stdout or adds unrelated state. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Implement Alert with a constructor plus message() and severity().

// Implement a fieldless AlertFormatter with format(Alert alert).

// AlertDesk is provided. Do not modify it.
class AlertDesk {
    private int count;
    private String last = "NONE";

    public AlertDesk() {
    }

    private boolean supported(String severity) {
        return severity.equals("info")
            || severity.equals("warning")
            || severity.equals("critical");
    }

    public String preview(String message, String severity) {
        if (message.isEmpty() || !supported(severity)) {
            return "INVALID";
        }
        Alert alert = new Alert(message, severity);
        AlertFormatter formatter = new AlertFormatter();
        String result = formatter.format(alert);
        count++;
        last = severity;
        return result;
    }

    public int previewCount() {
        return count;
    }

    public String lastSeverity() {
        return last;
    }
}
```

---
## Check your answer
Put your code in [`code/AlertDesk.java`](code/AlertDesk.java) (keep its `package temporaryalert.code;` line), with `Alert` and `AlertFormatter` above `AlertDesk` in the same file. Then run:
```bash
practice/test.sh temporaryalert
```
Try it yourself first, then compare with the [solution](Solution.md).
