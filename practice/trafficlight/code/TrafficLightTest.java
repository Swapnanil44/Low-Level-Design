package trafficlight.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design Traffic Light Controller. Run from anywhere:  practice/test.sh trafficlight */
public class TrafficLightTest {
    public static void main(String[] args) {
        System.out.println("Design Traffic Light Controller");

        section("Examples from the problem");
        test("Example 1: start RED, advance to GREEN", () -> {
            TrafficLight light = new TrafficLight("RED");
            eq("RED", light.getColor());
            eq(30, light.getDuration());
            eq("GREEN", light.next());
            eq("GREEN", light.getColor());
            eq(25, light.getDuration());
        });
        test("Example 2: one full cycle back to RED", () -> {
            TrafficLight light = new TrafficLight("RED");
            eq("GREEN", light.next());
            eq("YELLOW", light.next());
            eq("RED", light.next());
            eq("RED (30s)", light.describe());
        });

        section("The Color enum on its own");
        test("durations: RED 30, GREEN 25, YELLOW 5", () -> {
            eq(30, Color.RED.duration());
            eq(25, Color.GREEN.duration());
            eq(5, Color.YELLOW.duration());
        });
        test("successors: RED -> GREEN -> YELLOW -> RED", () -> {
            eq(Color.GREEN, Color.RED.next());
            eq(Color.YELLOW, Color.GREEN.next());
            eq(Color.RED, Color.YELLOW.next());
        });

        section("Starting colour");
        test("starts on each colour by name", () -> {
            eq("RED", new TrafficLight("RED").getColor());
            eq("GREEN", new TrafficLight("GREEN").getColor());
            eq("YELLOW", new TrafficLight("YELLOW").getColor());
        });
        test("matching ignores case (\"green\", \"yElLoW\")", () -> {
            TrafficLight green = new TrafficLight("green");
            eq("GREEN", green.getColor());
            eq(25, green.getDuration());
            eq("YELLOW", green.next());
            eq("YELLOW", new TrafficLight("yElLoW").getColor());
        });
        test("an unrecognised colour (\"PURPLE\") starts on RED", () -> {
            TrafficLight light = new TrafficLight("PURPLE");
            eq("RED", light.getColor());
            eq("RED (30s)", light.describe());
            eq("GREEN", light.next());
        });

        section("Behaviour");
        test("describe shows each colour with its duration", () -> {
            TrafficLight light = new TrafficLight("RED");
            eq("RED (30s)", light.describe());
            light.next();
            eq("GREEN (25s)", light.describe());
            light.next();
            eq("YELLOW (5s)", light.describe());
        });
        test("starting on YELLOW wraps straight back to RED", () -> {
            TrafficLight light = new TrafficLight("YELLOW");
            eq(5, light.getDuration());
            eq("RED", light.next());
            eq(30, light.getDuration());
        });
        test("the cycle keeps going: 7 steps from RED land on GREEN", () -> {
            TrafficLight light = new TrafficLight("RED");
            String last = null;
            for (int i = 0; i < 7; i++) {
                last = light.next();
            }
            eq("GREEN", last);
            eq("GREEN (25s)", light.describe());
        });
        test("getColor, getDuration and describe don't advance the light", () -> {
            TrafficLight light = new TrafficLight("GREEN");
            light.getColor();
            light.getDuration();
            light.describe();
            eq("GREEN", light.getColor());
            eq("YELLOW", light.next());
        });
        test("two lights advance independently", () -> {
            TrafficLight a = new TrafficLight("RED");
            TrafficLight b = new TrafficLight("RED");
            a.next();
            a.next();
            eq("YELLOW", a.getColor());
            eq("RED", b.getColor());
        });

        section("Design (from the grading criteria)");
        test("Color is an enum with exactly RED, GREEN and YELLOW", () -> {
            isTrue(Color.class.isEnum(), "Color should be an enum");
            Set<String> names = new TreeSet<>();
            for (Color c : Color.values()) {
                names.add(c.name());
            }
            eq(new TreeSet<>(List.of("GREEN", "RED", "YELLOW")), names);
        });
        test("Color's own data is fixed: its instance fields are private final", () -> {
            for (Field f : Color.class.getDeclaredFields()) {
                int m = f.getModifiers();
                if (Modifier.isStatic(m) || f.isSynthetic()) continue;
                isTrue(Modifier.isPrivate(m) && Modifier.isFinal(m),
                        "field '" + f.getName() + "' should be private final, so no one can change a colour's rules");
            }
        });
        test("no shared mutable static state in Color or TrafficLight", () -> {
            List<String> statics = new ArrayList<>();
            for (Field f : mutableStaticFields(Color.class)) statics.add("Color." + f.getName());
            for (Field f : mutableStaticFields(TrafficLight.class)) statics.add("TrafficLight." + f.getName());
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("TrafficLight is unchanged: one private Color field and no other state", () -> {
            List<String> fields = new ArrayList<>();
            for (Field f : TrafficLight.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(f.getType().getSimpleName() + " " + f.getName());
            }
            isTrue(fields.size() == 1 && fields.get(0).startsWith("Color "),
                    "expected only 'Color current' but found " + fields);
            isTrue(isPrivate(TrafficLight.class.getDeclaredFields()[0]), "the Color field should be private");
        });
        test("TrafficLight is unchanged: only its four public methods", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : TrafficLight.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(Arrays.asList("describe", "getColor", "getDuration", "next")), methods);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                TrafficLight light = new TrafficLight("purple");
                light.getColor();
                light.getDuration();
                light.describe();
                light.next();
                for (Color c : Color.values()) {
                    c.duration();
                    c.next();
                }
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }
}
