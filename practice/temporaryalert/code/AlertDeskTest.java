package temporaryalert.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Preview a Temporary Alert. Run from anywhere:  practice/test.sh temporaryalert */
public class AlertDeskTest {
    public static void main(String[] args) {
        System.out.println("Preview a Temporary Alert");

        section("Examples from the problem");
        test("Example 1: a successful preview updates the count and last severity", () -> {
            AlertDesk desk = new AlertDesk();
            eq("INFO:Disk ready", desk.preview("Disk ready", "info"));
            eq(1, desk.previewCount());
            eq("info", desk.lastSeverity());
        });
        test("Example 2: an unsupported severity is INVALID and changes nothing", () -> {
            AlertDesk desk = new AlertDesk();
            eq("INVALID", desk.preview("Disk hot", "urgent"));
            eq(0, desk.previewCount());
            eq("NONE", desk.lastSeverity());
        });

        section("Alert and AlertFormatter on their own");
        test("Alert stores the message and severity as given", () -> {
            Alert alert = new Alert("Disk ready", "info");
            eq("Disk ready", alert.message());
            eq("info", alert.severity());
        });
        test("format gives <SEVERITY>:<message>", () -> {
            eq("INFO:Disk ready", new AlertFormatter().format(new Alert("Disk ready", "info")));
            eq("WARNING:Disk full", new AlertFormatter().format(new Alert("Disk full", "warning")));
            eq("CRITICAL:Disk dead", new AlertFormatter().format(new Alert("Disk dead", "critical")));
        });
        test("one formatter can format several alerts, remembering none of them", () -> {
            AlertFormatter formatter = new AlertFormatter();
            Alert first = new Alert("one", "info");
            Alert second = new Alert("two", "critical");
            eq("INFO:one", formatter.format(first));
            eq("CRITICAL:two", formatter.format(second));
            eq("INFO:one", formatter.format(first));
        });
        test("formatting doesn't change the alert", () -> {
            Alert alert = new Alert("Disk ready", "info");
            new AlertFormatter().format(alert);
            eq("Disk ready", alert.message());
            eq("info", alert.severity());
        });
        test("same label on a machine with a Turkish locale (INFO, not \u0130NFO)", () -> {
            Locale original = Locale.getDefault();
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            try {
                eq("INFO:disk ready", new AlertFormatter().format(new Alert("disk ready", "info")));
                eq("CRITICAL:disk", new AlertFormatter().format(new Alert("disk", "critical")));
            } finally {
                Locale.setDefault(original);
            }
        });

        section("Previewing");
        test("a new desk: count 0, last severity NONE", () -> {
            AlertDesk desk = new AlertDesk();
            eq(0, desk.previewCount());
            eq("NONE", desk.lastSeverity());
        });
        test("the message is kept exactly: case, spaces, colons", () -> {
            AlertDesk desk = new AlertDesk();
            eq("WARNING:CPU at 90%: Check Fan", desk.preview("CPU at 90%: Check Fan", "warning"));
            eq("INFO:  padded  ", desk.preview("  padded  ", "info"));
            eq("INFO: ", desk.preview(" ", "info"));
        });
        test("the longest message (100 characters) isn't cut", () -> {
            String message = "x".repeat(100);
            eq("CRITICAL:" + message, new AlertDesk().preview(message, "critical"));
        });
        test("lastSeverity is the latest one, in lowercase", () -> {
            AlertDesk desk = new AlertDesk();
            for (String severity : List.of("info", "critical", "warning")) {
                desk.preview("m", severity);
                eq(severity, desk.lastSeverity());
            }
            eq(3, desk.previewCount());
        });
        test("the same preview twice counts twice", () -> {
            AlertDesk desk = new AlertDesk();
            eq(desk.preview("m", "info"), desk.preview("m", "info"));
            eq(2, desk.previewCount());
        });

        section("Invalid requests change no state");
        test("an empty message is INVALID, even with a supported severity", () -> {
            AlertDesk desk = new AlertDesk();
            eq("INVALID", desk.preview("", "info"));
            eq("INVALID", desk.preview("", "urgent"));
            eq(0, desk.previewCount());
            eq("NONE", desk.lastSeverity());
        });
        test("severities must match exactly: no uppercase, spaces, or empty", () -> {
            AlertDesk desk = new AlertDesk();
            for (String severity : List.of("INFO", "Info", " info", "info ", "warn", "")) {
                eq("INVALID", desk.preview("m", severity));
            }
            eq(0, desk.previewCount());
        });
        test("after a success, an invalid request keeps the count and last severity", () -> {
            AlertDesk desk = new AlertDesk();
            desk.preview("m", "warning");
            desk.preview("", "critical");
            desk.preview("m", "urgent");
            eq(1, desk.previewCount());
            eq("warning", desk.lastSeverity());
        });
        test("two desks are independent", () -> {
            AlertDesk a = new AlertDesk();
            AlertDesk b = new AlertDesk();
            a.preview("m", "critical");
            eq(0, b.previewCount());
            eq("NONE", b.lastSeverity());
        });

        section("Design (from the grading criteria)");
        test("AlertFormatter has no fields at all, not even static ones", () -> eq(List.of(), fields(AlertFormatter.class)));
        test("AlertFormatter exposes exactly format(Alert), returning a String", () -> {
            eq(Set.of("format"), exposedMethods(AlertFormatter.class));
            for (Method m : AlertFormatter.class.getDeclaredMethods()) {
                if (!m.getName().equals("format")) continue;
                eq(List.of(Alert.class), List.of(m.getParameterTypes()));
                eq(String.class, m.getReturnType());
            }
        });
        test("AlertFormatter is created without an alert: AlertFormatter()", () -> onlyConstructor(AlertFormatter.class));
        test("Alert is built from its two values: Alert(String, String)", () -> onlyConstructor(Alert.class, String.class, String.class));
        test("Alert holds only its message and severity, private and final", () -> {
            eq(2, instanceFields(Alert.class, String.class).size());
            eq(2, fields(Alert.class).size());
            for (Field f : instanceFields(Alert.class, String.class)) {
                isTrue(isPrivate(f) && Modifier.isFinal(f.getModifiers()), "Alert." + f.getName() + " should be private final");
            }
        });
        test("Alert exposes exactly message() and severity()", () ->
                eq(Set.of("message", "severity"), exposedMethods(Alert.class)));
        test("AlertDesk is unchanged: it keeps only the count and last severity", () ->
                eq(List.of("String last", "int count"), fields(AlertDesk.class)));
        test("AlertDesk is unchanged: only its three operations and one check", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : AlertDesk.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("lastSeverity", "preview", "previewCount", "supported")), methods);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                AlertDesk desk = new AlertDesk();
                desk.preview("m", "info");
                desk.preview("", "info");
                desk.preview("m", "urgent");
                desk.previewCount();
                desk.lastSeverity();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    /** Every field declared on the class, static ones too, as sorted "Type name" texts. */
    private static List<String> fields(Class<?> c) {
        List<String> result = new ArrayList<>();
        for (Field f : c.getDeclaredFields()) {
            if (!f.isSynthetic()) result.add(f.getType().getSimpleName() + " " + f.getName());
        }
        result.sort(null);
        return result;
    }

    /** Names of the class's non-private methods. The Object methods are ignored, so Alert may also be a record. */
    private static Set<String> exposedMethods(Class<?> c) {
        Set<String> names = new TreeSet<>();
        for (Method m : c.getDeclaredMethods()) {
            if (!Modifier.isPrivate(m.getModifiers()) && !m.isSynthetic()) names.add(m.getName());
        }
        names.removeAll(Set.of("toString", "equals", "hashCode"));
        return names;
    }
}
