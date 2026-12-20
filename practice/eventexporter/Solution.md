# Design an Event Exporter: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
The exporter has two separate responsibilities: **keep a valid list of event names** and **route export requests to the requested format**. CSV, Summary and JSON produce different strings, but they all follow the same rule: an empty event list cannot be rendered.

That shared rule should not be copied into three format classes. If each class performs its own check, the next format can accidentally forget it. Instead, the abstraction should **own the fixed workflow** and allow concrete exporters to fill in only the formatting step.

There is also a deliberate **order to the decisions**. The exporter first resolves the format name. An unknown name returns `UNSUPPORTED` immediately. Only a recognised format reaches the shared empty-list validation and can return `INVALID`.

## Shared workflow, pluggable formatting
`ExportFormat` uses a **template method**: `render` defines the stable sequence, while `format` represents the step that varies.

```mermaid
classDiagram
    class ExportFormat {
        <<abstract>>
        +render(List~String~ events) String
        #format(List~String~ events)* String
    }
    class CsvFormat {
        #format(List~String~ events) String
    }
    class SummaryFormat {
        #format(List~String~ events) String
    }
    class JsonFormat {
        #format(List~String~ events) String
    }
    class EventExporter {
        -List~String~ events
        -Map~String, ExportFormat~ formats
        +EventExporter()
        +addEvent(String name) boolean
        +exportAs(String format) String
        +eventCount() int
    }
    ExportFormat <|-- CsvFormat
    ExportFormat <|-- SummaryFormat
    ExportFormat <|-- JsonFormat
    EventExporter o-- "3" ExportFormat : formats
```

`render` first checks whether any events exist. If the list is empty, it returns `INVALID`; otherwise, it calls the deferred `format` operation. **Concrete formats cannot accidentally skip the check** because callers enter through `render`, and `render` is `final`, so no subclass can override it.

The outer `EventExporter` performs the format lookup before calling `render`, which makes the result precedence unambiguous:

| Situation | Result |
|---|---|
| Format name is not recognised | `UNSUPPORTED` |
| Format is recognised, but no events exist | `INVALID` |
| `csv` with events | Names joined by commas |
| `summary` with events | Count followed by pipe-separated names |
| `json` with events | Compact JSON array of names |

```mermaid
flowchart LR
    A["exportAs(format)"] --> B{"format registered?"}
    B -- no --> U["UNSUPPORTED"]
    B -- yes --> C["render(events)"]
    C --> D{"any events?"}
    D -- no --> I["INVALID"]
    D -- yes --> F["format(events)"]
```

## Designing the exporters
The design has one abstraction, three concrete formats, and the public exporter that coordinates them.

- **`ExportFormat` implements the public `render` method** and declares the format-specific operation as abstract. The deferred method is `protected` so callers cannot bypass `render` and its validation.
- **Each concrete format implements one small transformation:**
  - `CsvFormat` joins names with `,`.
  - `SummaryFormat` prefixes the number of events and joins names with ` | `.
  - `JsonFormat` surrounds each name with double quotes and returns a compact array such as `["signup","login"]`.
- **`EventExporter` stores both the events and a lookup** from format names to `ExportFormat` objects. Its constructor registers `csv`, `summary` and `json`. `exportAs` performs one lookup, returns `UNSUPPORTED` if it fails, and otherwise calls the selected object's `render` method.
- **The lookup is an important part of the abstraction.** A `switch` would require another branch whenever a format is added. With a map, `exportAs` stays unchanged; registering a new object is enough.
- **`addEvent` validates before appending**, so a rejected empty name cannot affect the collection or its count. `eventCount` derives its answer from the collection size rather than maintaining a second counter that could drift out of sync.

## Code
[`code/EventExporter.java`](code/EventExporter.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
abstract class ExportFormat {
    public final String render(List<String> events) {
        if (events.isEmpty()) {
            return "INVALID";
        }
        return format(events);
    }
    protected abstract String format(List<String> events);
}

class CsvFormat extends ExportFormat {
    @Override
    protected String format(List<String> events) {
        return String.join(",", events);
    }
}

class SummaryFormat extends ExportFormat {
    @Override
    protected String format(List<String> events) {
        return events.size() + " events: " + String.join(" | ", events);
    }
}

class JsonFormat extends ExportFormat {
    @Override
    protected String format(List<String> events) {
        StringBuilder output = new StringBuilder("[");
        for (int i = 0; i < events.size(); i++) {
            if (i > 0) {
                output.append(',');
            }
            output.append('"').append(events.get(i)).append('"');
        }
        return output.append(']').toString();
    }
}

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
```

## Test it
[`code/EventExporterTest.java`](code/EventExporterTest.java) replays both examples, each format on its own (one event, many, duplicates), the `UNSUPPORTED` versus `INVALID` precedence, a brand-new format that must get the empty check for free, and the design rules from the grading criteria:
```bash
practice/test.sh eventexporter
```
