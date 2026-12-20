package eventexporter.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design an Event Exporter. Run from anywhere:  practice/test.sh eventexporter */
public class EventExporterTest {
    private static final List<Class<? extends ExportFormat>> FORMATS =
            List.of(CsvFormat.class, SummaryFormat.class, JsonFormat.class);

    public static void main(String[] args) {
        System.out.println("Design an Event Exporter");

        section("Examples from the problem");
        test("Example 1: three events in csv, summary and json", () -> {
            EventExporter exporter = new EventExporter();
            eq(true, exporter.addEvent("signup"));
            eq(true, exporter.addEvent("login"));
            eq(true, exporter.addEvent("purchase"));
            eq("signup,login,purchase", exporter.exportAs("csv"));
            eq("3 events: signup | login | purchase", exporter.exportAs("summary"));
            eq("[\"signup\",\"login\",\"purchase\"]", exporter.exportAs("json"));
        });
        test("Example 2: an empty name is rejected, so json has nothing and gives INVALID", () -> {
            EventExporter exporter = new EventExporter();
            eq(false, exporter.addEvent(""));
            eq("INVALID", exporter.exportAs("json"));
            eq(0, exporter.eventCount());
        });

        section("Each format on its own");
        test("CsvFormat: commas, no spaces, no trailing comma", () -> {
            eq("signup,login", new CsvFormat().render(List.of("signup", "login")));
            eq("signup", new CsvFormat().render(List.of("signup")));
        });
        test("SummaryFormat: \"<count> events: \" then names joined by \" | \"", () -> {
            eq("2 events: signup | login", new SummaryFormat().render(List.of("signup", "login")));
            eq("1 events: signup", new SummaryFormat().render(List.of("signup")));
        });
        test("JsonFormat: a compact array of quoted names", () -> {
            eq("[\"signup\",\"login\"]", new JsonFormat().render(List.of("signup", "login")));
            eq("[\"signup\"]", new JsonFormat().render(List.of("signup")));
        });
        test("every format gives INVALID for no events", () -> {
            for (ExportFormat format : List.of(new CsvFormat(), new SummaryFormat(), new JsonFormat())) {
                eq("INVALID", format.render(List.of()));
            }
        });
        test("formats only read the list (they work on an unmodifiable one)", () -> {
            List<String> events = List.of("a", "b", "c");
            eq("a,b,c", new CsvFormat().render(events));
            eq("3 events: a | b | c", new SummaryFormat().render(events));
            eq("[\"a\",\"b\",\"c\"]", new JsonFormat().render(events));
        });

        section("The exporter");
        test("an unknown format is UNSUPPORTED, with or without events", () -> {
            EventExporter exporter = new EventExporter();
            eq("UNSUPPORTED", exporter.exportAs("xml"));
            exporter.addEvent("signup");
            eq("UNSUPPORTED", exporter.exportAs("xml"));
            eq("UNSUPPORTED", exporter.exportAs(""));
        });
        test("format names are matched exactly (\"CSV\" is not \"csv\")", () -> {
            EventExporter exporter = new EventExporter();
            exporter.addEvent("signup");
            eq("UNSUPPORTED", exporter.exportAs("CSV"));
            eq("signup", exporter.exportAs("csv"));
        });
        test("every supported format is INVALID on a new exporter", () -> {
            EventExporter exporter = new EventExporter();
            eq("INVALID", exporter.exportAs("csv"));
            eq("INVALID", exporter.exportAs("summary"));
            eq("INVALID", exporter.exportAs("json"));
        });
        test("one event in every format", () -> {
            EventExporter exporter = new EventExporter();
            exporter.addEvent("login");
            eq("login", exporter.exportAs("csv"));
            eq("1 events: login", exporter.exportAs("summary"));
            eq("[\"login\"]", exporter.exportAs("json"));
        });
        test("duplicate names are kept, in the order they were added", () -> {
            EventExporter exporter = new EventExporter();
            exporter.addEvent("click");
            exporter.addEvent("view");
            exporter.addEvent("click");
            eq(3, exporter.eventCount());
            eq("click,view,click", exporter.exportAs("csv"));
        });
        test("rejected names don't count: empty and null", () -> {
            EventExporter exporter = new EventExporter();
            eq(false, exporter.addEvent(""));
            eq(false, exporter.addEvent(null));
            eq(true, exporter.addEvent("signup"));
            eq(1, exporter.eventCount());
            eq("signup", exporter.exportAs("csv"));
        });
        test("exporting doesn't change the events, and can be repeated", () -> {
            EventExporter exporter = new EventExporter();
            exporter.addEvent("a");
            exporter.addEvent("b");
            exporter.exportAs("summary");
            exporter.exportAs("json");
            eq("a,b", exporter.exportAs("csv"));
            eq("a,b", exporter.exportAs("csv"));
            eq(2, exporter.eventCount());
        });
        test("two exporters are independent", () -> {
            EventExporter a = new EventExporter();
            EventExporter b = new EventExporter();
            a.addEvent("signup");
            eq("signup", a.exportAs("csv"));
            eq("INVALID", b.exportAs("csv"));
            eq(0, b.eventCount());
        });

        section("Design (from the grading criteria)");
        test("ExportFormat is an abstract class with a protected abstract format(List)", () -> {
            isTrue(Modifier.isAbstract(ExportFormat.class.getModifiers()) && !ExportFormat.class.isInterface(),
                    "ExportFormat should be an abstract class");
            Method format = declared("format");
            int m = format.getModifiers();
            isTrue(Modifier.isAbstract(m), "format(List) should be abstract");
            isTrue(Modifier.isProtected(m), "format(List) should be protected, so callers must go through render");
        });
        test("render(List) is public and final, so no format can skip the empty check", () -> {
            Method render = declared("render");
            int m = render.getModifiers();
            isTrue(Modifier.isPublic(m), "render(List) should be public");
            isTrue(Modifier.isFinal(m), "render(List) should be final, or a new format could override it and bypass the check");
        });
        test("a brand-new format gets the empty check for free", () -> {
            ExportFormat custom = new ExportFormat() {
                @Override
                protected String format(List<String> events) {
                    return "custom:" + events.size();
                }
            };
            eq("INVALID", custom.render(List.of()));
            eq("custom:2", custom.render(List.of("a", "b")));
        });
        test("Csv, Summary and Json each extend ExportFormat and only supply format", () -> {
            for (Class<?> c : FORMATS) {
                eq(ExportFormat.class, c.getSuperclass());
                isTrue(!Modifier.isAbstract(c.getModifiers()), c.getSimpleName() + " should be a concrete class");
                Set<String> methods = new TreeSet<>();
                for (Method m : c.getDeclaredMethods()) {
                    if (!m.isSynthetic()) methods.add(m.getName());
                }
                isTrue(methods.contains("format"), c.getSimpleName() + " should implement format");
                isTrue(!methods.contains("render"), c.getSimpleName() + " should not have its own render");
            }
        });
        test("the formats hold no state", () -> {
            List<String> found = new ArrayList<>();
            List<Class<?>> all = new ArrayList<>(FORMATS);
            all.add(ExportFormat.class);
            for (Class<?> c : all) {
                for (Field f : c.getDeclaredFields()) {
                    if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) found.add(c.getSimpleName() + "." + f.getName());
                }
            }
            isTrue(found.isEmpty(), "found " + found);
        });
        test("EventExporter is unchanged: a List of events and a Map of formats", () -> {
            List<String> fields = new ArrayList<>();
            for (Field f : EventExporter.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(f.getGenericType().getTypeName().replaceAll("[\\w.]*\\.", "") + " " + f.getName());
            }
            eq(new TreeSet<>(List.of("List<String> events", "Map<String, ExportFormat> formats")), new TreeSet<>(fields));
        });
        test("EventExporter is unchanged: only its three methods", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : EventExporter.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("addEvent", "eventCount", "exportAs")), methods);
        });
        test("no shared mutable static state", () -> {
            List<String> statics = new ArrayList<>();
            List<Class<?>> all = new ArrayList<>(FORMATS);
            all.add(ExportFormat.class);
            all.add(EventExporter.class);
            for (Class<?> c : all) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                EventExporter exporter = new EventExporter();
                exporter.exportAs("csv");
                exporter.exportAs("xml");
                exporter.addEvent("");
                exporter.addEvent("quiet");
                exporter.exportAs("csv");
                exporter.exportAs("summary");
                exporter.exportAs("json");
                exporter.eventCount();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    /** ExportFormat's own method name(List), or a failed check if it is missing. */
    private static Method declared(String name) {
        try {
            return ExportFormat.class.getDeclaredMethod(name, List.class);
        } catch (NoSuchMethodException e) {
            throw new AssertionError("ExportFormat should declare " + name + "(List<String> events)");
        }
    }
}
