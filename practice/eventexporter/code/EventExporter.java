package eventexporter.code;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
