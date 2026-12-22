package testkit;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * A tiny, dependency-free test helper shared by every practice problem.
 *
 * <pre>
 * Check.test("accelerate adds", () -> Check.eq(35, car.accelerate(15)));
 * Check.done();   // prints the summary, exits 1 if anything failed
 * </pre>
 */
public final class Check {
    private static int passed = 0;
    private static int failed = 0;

    private Check() {}

    // ---- running checks ----

    /** Prints a section heading to group related checks. */
    public static void section(String title) {
        System.out.println();
        System.out.println(title);
    }

    /** Runs one check. Any exception counts as a failure, and the next check still runs. */
    public static void test(String name, Runnable body) {
        try {
            body.run();
            passed++;
            System.out.println("  PASS  " + name);
        } catch (Throwable t) {
            failed++;
            String reason = (t instanceof AssertionError)
                    ? t.getMessage()
                    : t.getClass().getSimpleName() + (t.getMessage() == null ? "" : ": " + t.getMessage());
            System.out.println("  FAIL  " + name);
            System.out.println("        " + reason);
        }
    }

    /** Prints the summary and exits with 1 if any check failed. Call it last. */
    public static void done() {
        System.out.println();
        System.out.println((failed == 0 ? "ALL PASSED  " : "FAILED  ") + passed + "/" + (passed + failed) + " checks passed");
        System.exit(failed == 0 ? 0 : 1);
    }

    // ---- assertions ----

    public static void eq(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected " + show(expected) + " but got " + show(actual));
        }
    }

    /** For doubles: passes when actual is within 1e-9 of expected, so equivalent formulas that round differently still pass. */
    public static void near(double expected, double actual) {
        if (Double.isNaN(actual) || Math.abs(expected - actual) > 1e-9) {
            throw new AssertionError("expected " + expected + " but got " + actual);
        }
    }

    public static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static String show(Object o) {
        return (o instanceof String) ? "\"" + o + "\"" : String.valueOf(o);
    }

    // ---- design checks (reflection) ----

    /** Instance (non-static) fields of the given type, whatever their names. */
    public static List<Field> instanceFields(Class<?> c, Class<?> type) {
        List<Field> result = new ArrayList<>();
        for (Field f : c.getDeclaredFields()) {
            if (f.getType() == type && !Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) {
                result.add(f);
            }
        }
        return result;
    }

    /** Static fields of the class that are not final: shared, mutable state. */
    public static List<Field> mutableStaticFields(Class<?> c) {
        List<Field> result = new ArrayList<>();
        for (Field f : c.getDeclaredFields()) {
            int m = f.getModifiers();
            if (Modifier.isStatic(m) && !Modifier.isFinal(m) && !f.isSynthetic()) {
                result.add(f);
            }
        }
        return result;
    }

    /** Fields of the class that are not private: state callers could reach directly. */
    public static List<Field> nonPrivateFields(Class<?> c) {
        List<Field> result = new ArrayList<>();
        for (Field f : c.getDeclaredFields()) {
            if (!Modifier.isPrivate(f.getModifiers()) && !f.isSynthetic()) {
                result.add(f);
            }
        }
        return result;
    }

    public static boolean isPrivate(Field f) {
        return Modifier.isPrivate(f.getModifiers());
    }

    /** Fails unless the class has exactly one constructor with exactly these parameter types. */
    public static void onlyConstructor(Class<?> c, Class<?>... params) {
        Constructor<?>[] all = c.getDeclaredConstructors();
        List<String> found = new ArrayList<>();
        for (Constructor<?> k : all) {
            found.add(c.getSimpleName() + signature(k.getParameterTypes()));
        }
        isTrue(all.length == 1 && Arrays.equals(all[0].getParameterTypes(), params),
                "expected only " + c.getSimpleName() + signature(params) + " but found " + found);
    }

    /** Names of public methods declared on the class whose names start with the prefix. */
    public static List<String> publicMethodsStartingWith(Class<?> c, String prefix) {
        List<String> result = new ArrayList<>();
        for (Method m : c.getDeclaredMethods()) {
            if (Modifier.isPublic(m.getModifiers()) && m.getName().startsWith(prefix)) {
                result.add(m.getName());
            }
        }
        return result;
    }

    private static String signature(Class<?>[] params) {
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < params.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(params[i].getSimpleName());
        }
        return sb.append(")").toString();
    }

    // ---- output capture ----

    /** Runs the code and returns everything it printed to System.out. */
    public static String captureStdout(Runnable body) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true));
        try {
            body.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }
}
