# Preview a Temporary Alert: Solution

← Back to the [problem](Problem.md)

## Why this is a dependency
`AlertFormatter` needs an `Alert` to complete `format`, but the relationship lasts **only for that call**. Nothing is stored in a field, so this is a **dependency**, the weakest class relation.

| Relationship | How it appears in the code | How long it lasts |
|---|---|---|
| `AlertFormatter` uses `Alert` | method parameter | one `format` call |
| `AlertDesk` uses `Alert` | local variable | one `preview` call |
| `AlertDesk` uses `AlertFormatter` | local variable | one `preview` call |

```mermaid
classDiagram
    class Alert {
        -String message
        -String severity
        +message() String
        +severity() String
    }
    class AlertFormatter {
        +format(Alert alert) String
    }
    class AlertDesk {
        -int count
        -String last
        +preview(String message, String severity) String
        +previewCount() int
        +lastSeverity() String
    }
    AlertFormatter ..> Alert : method parameter
    AlertDesk ..> Alert : local variable
    AlertDesk ..> AlertFormatter : local variable
```

All three arrows are **dashed**, because no class keeps another in a field. The count and last severity are **results owned by the desk**. They are not collaborator references.

## Writing the classes
- **`Alert` only carries data.** It stores the message and severity in `final` fields and exposes them through `message()` and `severity()`.
- **`AlertFormatter` has no fields.** Everything it needs arrives through the `alert` parameter, so there is nothing to remember between calls and nothing that can go stale.
- **The desk validates first.** The provided `preview` checks the primitive inputs before creating anything, so an invalid request never needs an alert or a formatter.
- **Keep the result, not the collaborators.** For a successful request, the desk creates a local `Alert` and `AlertFormatter`, passes the alert into `format`, and keeps only the resulting count and severity string.

**Uppercase without surprises.** Plain `toUpperCase()` follows the machine's locale: on a Turkish machine `"info"` becomes `"İNFO"`, with a dotted capital İ. `Locale.ROOT` gives the same label everywhere.

> This is the same shape as `BillPrinter` and `Order` in [Relations §4](../../oop/relations/docs/04-dependency.md): the formatter meets an alert, reads it, and lets go. Compare with [Design Course Registry](../courseregistry/Solution.md), where a course **keeps** its instructor in a field. That makes it an association.

## Code
[`code/AlertDesk.java`](code/AlertDesk.java) (the `package temporaryalert.code;` line is left out here, as in the judge's form)
```java
class Alert {
    private final String message;
    private final String severity;

    Alert(String message, String severity) {
        this.message = message;
        this.severity = severity;
    }

    String message() {
        return message;
    }

    String severity() {
        return severity;
    }
}

class AlertFormatter {
    String format(Alert alert) {
        return alert.severity().toUpperCase(java.util.Locale.ROOT) + ":" + alert.message();
    }
}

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

## Test it
[`code/AlertDeskTest.java`](code/AlertDeskTest.java) replays both examples and covers:
- `Alert` and `AlertFormatter` on their own, including one formatter used for several alerts
- each supported severity, and unsupported ones (wrong case, extra spaces, empty)
- messages kept exactly as given
- invalid requests leaving the count and last severity unchanged
- the uppercase label on a machine with a Turkish locale
- the design rules from the grading criteria

```bash
practice/test.sh temporaryalert
```
