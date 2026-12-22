# Design an Event Exporter

**Difficulty:** Medium · **Topics:** abstract classes, template method, polymorphism, open/closed

Design an `EventExporter` that records analytics events and renders them in different output formats. Every supported format must follow **the same validation step** before applying its own formatting rules.

The provided `EventExporter` class supports these operations:

| Member | Behaviour |
|---|---|
| `EventExporter()` | Creates an exporter holding no events. |
| `boolean addEvent(String name)` | Records an event and returns `true`. If `name` is empty, records nothing and returns `false`. |
| `String exportAs(String format)` | Returns the recorded events rendered in `format` (see below). |
| `int eventCount()` | Returns how many events have been recorded. |

`exportAs` supports these formats:

| Format | Output for `signup`, `login` |
|---|---|
| `"csv"` | names joined with commas: `signup,login` |
| `"summary"` | the count, then names separated by pipes: `2 events: signup \| login` |
| `"json"` | a compact JSON array of names: `["signup","login"]` |

- An **unknown** format returns `"UNSUPPORTED"`, even when no events have been recorded.
- A **supported** format returns `"INVALID"` when there are no events to export.

Adding another format later **must not require repeating the empty-event validation** or modifying the decision logic inside `exportAs`.

Your task is to implement the `ExportFormat` abstraction and the concrete `CsvFormat`, `SummaryFormat` and `JsonFormat` classes. Do not modify the provided `EventExporter`. **Put the shared validation in the abstraction** so every registered format follows it automatically.

## Examples

### Example 1
```
Input:
operations = ["EventExporter","addEvent","addEvent","addEvent","exportAs","exportAs","exportAs"]
args       = [[],["signup"],["login"],["purchase"],["csv"],["summary"],["json"]]

Output:
[null,true,true,true,"signup,login,purchase","3 events: signup | login | purchase","[\"signup\",\"login\",\"purchase\"]"]
```
**Explanation:** The same three events are passed through three format implementations. CSV joins the names, Summary adds a count, and JSON produces a compact array. Each exporter preserves insertion order.

### Example 2
```
Input:
operations = ["EventExporter","addEvent","exportAs","eventCount"]
args       = [[],[""],["json"],[]]

Output:
[null,false,"INVALID",0]
```
**Explanation:** The empty name is rejected, leaving the exporter with no events. Because `json` is supported but has nothing to render, the shared validation returns `INVALID`.

## Constraints
- `0 <= name.length <= 40`
- A non-empty `name` consists only of lowercase English letters.
- `format` is a lowercase word.
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Abstraction** | There is an exporter abstraction declaring the format-specific step, with CSV, Summary and JSON as separate implementations. | (heavily) `exportAs` contains an `if` or `switch` over the format string that also performs formatting inline. |
| **Shared step placement** | The emptiness check runs once, in shared code that every format goes through, so no format can produce output from no events. | The check is duplicated per format, or can be bypassed by adding a new one. |
| **Structure and naming** | Names are descriptive, the `INVALID` and `UNSUPPORTED` responses are handled deliberately rather than as fallthrough, and there's no dead code. | It prints to stdout, or format strings are compared in more than one place. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Define an abstract ExportFormat class. Its public render(events)
// method must handle empty input once, then call a protected abstract
// format(events) method for the format-specific work.
//
// Implement CsvFormat, SummaryFormat, and JsonFormat.
// EventExporter is provided. Do not modify it.

class EventExporter {
    private final List<String> events = new ArrayList<>();
    private final Map<String, ExportFormat> formats = new HashMap<>();

    public EventExporter() {
        formats.put("csv", new CsvFormat());
        formats.put("summary", new SummaryFormat());
        formats.put("json", new JsonFormat());
    }

    public boolean addEvent(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        events.add(name);
        return true;
    }

    public String exportAs(String format) {
        ExportFormat exporter = formats.get(format);
        if (exporter == null) {
            return "UNSUPPORTED";
        }
        return exporter.render(events);
    }

    public int eventCount() {
        return events.size();
    }
}

/**
 * Your EventExporter object will be instantiated and called as such:
 * EventExporter obj = new EventExporter();
 * boolean param_1 = obj.addEvent(name);
 * String param_2 = obj.exportAs(format);
 * int param_3 = obj.eventCount();
 */
```

---
## Check your answer
Put your code in [`code/EventExporter.java`](code/EventExporter.java). Keep its first lines, `package eventexporter.code;` and the `java.util` imports that the judge adds for you, and write `ExportFormat` and its three subclasses above `EventExporter` in the same file. Then run:
```bash
practice/test.sh eventexporter
```
Try it yourself first, then compare with the [solution](Solution.md).
