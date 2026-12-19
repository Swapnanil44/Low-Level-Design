package temperaturesensor.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design a Temperature Sensor. Run from anywhere:  practice/test.sh temperaturesensor */
public class TemperatureSensorTest {
    public static void main(String[] args) {
        System.out.println("Design a Temperature Sensor");

        section("Examples from the problem");
        test("Example 1: three valid readings average 25.0", () -> {
            TemperatureSensor sensor = new TemperatureSensor();
            eq(true, sensor.addReading(20));
            eq(true, sensor.addReading(30));
            eq(true, sensor.addReading(25));
            eq(3, sensor.getReadingCount());
            near(25.0, sensor.getAverage());
        });
        test("Example 2: -51 and 151 are rejected, 100 is kept", () -> {
            TemperatureSensor sensor = new TemperatureSensor();
            eq(false, sensor.addReading(-51));
            eq(false, sensor.addReading(151));
            eq(true, sensor.addReading(100));
            eq(1, sensor.getReadingCount());
            eq("[100]", Arrays.toString(sensor.getReadings()));
        });

        section("Range check");
        test("both boundaries are valid: -50 and 150 are accepted", () -> {
            TemperatureSensor sensor = new TemperatureSensor();
            eq(true, sensor.addReading(-50));
            eq(true, sensor.addReading(150));
            eq("[-50, 150]", Arrays.toString(sensor.getReadings()));
        });
        test("values just outside the range are rejected", () -> {
            TemperatureSensor sensor = new TemperatureSensor();
            eq(false, sensor.addReading(-51));
            eq(false, sensor.addReading(151));
            eq(false, sensor.addReading(-1000));
            eq(false, sensor.addReading(1000));
            eq(0, sensor.getReadingCount());
        });
        test("0 and negative values inside the range are accepted", () -> {
            TemperatureSensor sensor = new TemperatureSensor();
            eq(true, sensor.addReading(0));
            eq(true, sensor.addReading(-20));
            eq(2, sensor.getReadingCount());
        });
        test("a rejected reading changes neither the count, the readings nor the average", () -> {
            TemperatureSensor sensor = new TemperatureSensor();
            sensor.addReading(10);
            sensor.addReading(20);
            eq(false, sensor.addReading(500));
            eq(2, sensor.getReadingCount());
            eq("[10, 20]", Arrays.toString(sensor.getReadings()));
            near(15.0, sensor.getAverage());
        });

        section("Average");
        test("an empty sensor averages 0 (not NaN)", () -> {
            near(0.0, new TemperatureSensor().getAverage());
        });
        test("a sensor with only rejected readings averages 0", () -> {
            TemperatureSensor sensor = new TemperatureSensor();
            sensor.addReading(999);
            near(0.0, sensor.getAverage());
        });
        test("the average isn't truncated: 16, 16, 16, 17 gives 16.25", () -> {
            TemperatureSensor sensor = new TemperatureSensor();
            for (int v : new int[] {16, 16, 16, 17}) sensor.addReading(v);
            near(16.25, sensor.getAverage());
        });
        test("negative readings average correctly: -50 and 0 gives -25.0", () -> {
            TemperatureSensor sensor = new TemperatureSensor();
            sensor.addReading(-50);
            sensor.addReading(0);
            near(-25.0, sensor.getAverage());
        });
        test("the average follows new readings", () -> {
            TemperatureSensor sensor = new TemperatureSensor();
            sensor.addReading(10);
            near(10.0, sensor.getAverage());
            sensor.addReading(20);
            near(15.0, sensor.getAverage());
        });

        section("Readings and the defensive copy");
        test("readings come back in insertion order", () -> {
            TemperatureSensor sensor = new TemperatureSensor();
            for (int v : new int[] {30, -5, 100, 7}) sensor.addReading(v);
            eq("[30, -5, 100, 7]", Arrays.toString(sensor.getReadings()));
        });
        test("an empty sensor returns an empty array, not null", () -> {
            int[] readings = new TemperatureSensor().getReadings();
            isTrue(readings != null, "getReadings() returned null");
            eq(0, readings.length);
        });
        test("changing the returned array doesn't change the sensor", () -> {
            TemperatureSensor sensor = new TemperatureSensor();
            sensor.addReading(20);
            sensor.addReading(30);
            int[] first = sensor.getReadings();
            first[0] = 999;
            Arrays.fill(first, -1);
            eq("[20, 30]", Arrays.toString(sensor.getReadings()));
            near(25.0, sensor.getAverage());
        });
        test("each call returns a new array", () -> {
            TemperatureSensor sensor = new TemperatureSensor();
            sensor.addReading(5);
            isTrue(sensor.getReadings() != sensor.getReadings(), "getReadings() returned the same array twice");
        });
        test("two sensors keep their own readings", () -> {
            TemperatureSensor a = new TemperatureSensor();
            TemperatureSensor b = new TemperatureSensor();
            a.addReading(40);
            eq(1, a.getReadingCount());
            eq(0, b.getReadingCount());
        });

        section("Design (from the grading criteria)");
        test("the only constructor is TemperatureSensor()", () -> {
            onlyConstructor(TemperatureSensor.class);
        });
        test("every field is private: the readings can't be reached from outside", () -> {
            List<Field> open = nonPrivateFields(TemperatureSensor.class);
            isTrue(open.isEmpty(), "these fields are not private: " + names(open));
        });
        test("readings are added only through addReading: no public setters", () -> {
            List<String> setters = publicMethodsStartingWith(TemperatureSensor.class, "set");
            isTrue(setters.isEmpty(), "found public setters " + setters);
        });
        test("only the four API methods are visible: nothing else hands out the readings", () -> {
            Set<String> visible = new TreeSet<>();
            for (Method m : TemperatureSensor.class.getDeclaredMethods()) {
                if (!Modifier.isPrivate(m.getModifiers()) && !m.isSynthetic()) visible.add(m.getName());
            }
            eq(new TreeSet<>(List.of("addReading", "getAverage", "getReadingCount", "getReadings")), visible);
        });
        test("no shared mutable static state (constants must be final)", () -> {
            List<Field> statics = mutableStaticFields(TemperatureSensor.class);
            isTrue(statics.isEmpty(), "static fields are shared by every sensor: " + names(statics));
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                TemperatureSensor sensor = new TemperatureSensor();
                sensor.getAverage();
                sensor.addReading(20);
                sensor.addReading(400);
                sensor.getReadingCount();
                sensor.getAverage();
                sensor.getReadings();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    private static String names(List<Field> fields) {
        return fields.stream().map(Field::getName).toList().toString();
    }
}
