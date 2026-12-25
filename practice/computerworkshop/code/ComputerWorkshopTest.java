package computerworkshop.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design Computer Workshop. Run from anywhere:  practice/test.sh computerworkshop */
public class ComputerWorkshopTest {
    private static final List<Class<?>> PARTS = List.of(Cpu.class, Ram.class, Disk.class);

    public static void main(String[] args) {
        System.out.println("Design Computer Workshop");

        section("Examples from the problem");
        test("Example 1: a computer creates its CPU, RAM and default disk", () -> {
            ComputerWorkshop workshop = new ComputerWorkshop();
            eq(0, workshop.build("i7", 8, 16));
            eq(1, workshop.computerCount());
            eq(3, workshop.partCount());
            eq("CPU: i7 (8 cores) | RAM: 16 GB | Disk: 512 GB", workshop.describe(0));
        });
        test("Example 2: scrapping a computer takes its three parts with it", () -> {
            ComputerWorkshop workshop = new ComputerWorkshop();
            eq(0, workshop.build("i5", 4, 8));
            eq(1, workshop.build("i9", 16, 64));
            eq(6, workshop.partCount());
            eq(true, workshop.scrap(0));
            eq(3, workshop.partCount());
            eq(1, workshop.computerCount());
        });

        section("Parts and Computer on their own");
        test("Cpu describes its model and cores", () -> {
            eq("CPU: i7 (8 cores)", new Cpu("i7", 8).describe());
            eq("CPU: Ryzen 9 (16 cores)", new Cpu("Ryzen 9", 16).describe());
        });
        test("one core still reads \"1 cores\", as the format says", () -> eq("CPU: i1 (1 cores)", new Cpu("i1", 1).describe()));
        test("Ram and Disk describe their own size", () -> {
            eq("RAM: 16 GB", new Ram(16).describe());
            eq("Disk: 512 GB", new Disk(512).describe());
            eq("Disk: 1024 GB", new Disk(1024).describe());
        });
        test("Computer joins the three descriptions, always with a 512 GB disk", () -> {
            eq("CPU: i5 (4 cores) | RAM: 8 GB | Disk: 512 GB", new Computer("i5", 4, 8).describe());
            eq("CPU: M (128 cores) | RAM: 1024 GB | Disk: 512 GB", new Computer("M", 128, 1024).describe());
        });

        section("Building");
        test("a new workshop is empty", () -> {
            ComputerWorkshop workshop = new ComputerWorkshop();
            eq(0, workshop.computerCount());
            eq(0, workshop.partCount());
            eq("SCRAPPED", workshop.describe(0));
            eq(false, workshop.scrap(0));
        });
        test("ids follow build order from 0, and each keeps its own specs", () -> {
            ComputerWorkshop workshop = new ComputerWorkshop();
            eq(0, workshop.build("a", 1, 1));
            eq(1, workshop.build("b", 2, 2));
            eq(2, workshop.build("c", 3, 3));
            eq("CPU: a (1 cores) | RAM: 1 GB | Disk: 512 GB", workshop.describe(0));
            eq("CPU: b (2 cores) | RAM: 2 GB | Disk: 512 GB", workshop.describe(1));
            eq("CPU: c (3 cores) | RAM: 3 GB | Disk: 512 GB", workshop.describe(2));
        });
        test("identical specs still make two computers with six parts", () -> {
            ComputerWorkshop workshop = new ComputerWorkshop();
            eq(0, workshop.build("i7", 8, 16));
            eq(1, workshop.build("i7", 8, 16));
            eq(2, workshop.computerCount());
            eq(6, workshop.partCount());
            workshop.scrap(0);
            eq("CPU: i7 (8 cores) | RAM: 16 GB | Disk: 512 GB", workshop.describe(1));
        });

        section("Scrapping: the parts die with the computer");
        test("a scrapped computer is SCRAPPED, and the others are untouched", () -> {
            ComputerWorkshop workshop = workshop(3);
            eq(true, workshop.scrap(1));
            eq("SCRAPPED", workshop.describe(1));
            eq("CPU: cpu0 (1 cores) | RAM: 8 GB | Disk: 512 GB", workshop.describe(0));
            eq("CPU: cpu2 (3 cores) | RAM: 8 GB | Disk: 512 GB", workshop.describe(2));
        });
        test("scrapping twice, or an id never built: false, nothing changes", () -> {
            ComputerWorkshop workshop = workshop(2);
            eq(true, workshop.scrap(0));
            for (int id : new int[] {0, 2, 99, -1, Integer.MAX_VALUE, Integer.MIN_VALUE}) {
                eq(false, workshop.scrap(id));
                eq("SCRAPPED", workshop.describe(id));
            }
            eq(1, workshop.computerCount());
            eq(3, workshop.partCount());
        });
        test("ids are never reused, even when the last or every computer is scrapped", () -> {
            ComputerWorkshop workshop = workshop(2);
            workshop.scrap(1);
            eq(2, workshop.build("new", 4, 8));
            eq("SCRAPPED", workshop.describe(1));
            workshop.scrap(0);
            workshop.scrap(2);
            eq(0, workshop.computerCount());
            eq(0, workshop.partCount());
            eq(3, workshop.build("newer", 4, 8));
        });
        test("partCount is always three times computerCount", () -> {
            ComputerWorkshop workshop = new ComputerWorkshop();
            for (int i = 0; i < 12; i++) {
                workshop.build("cpu", 2, 4);
                if (i % 3 == 2) workshop.scrap(i - 1);
                eq(3 * workshop.computerCount(), workshop.partCount());
            }
            eq(8, workshop.computerCount());
        });
        test("two workshops are independent", () -> {
            ComputerWorkshop a = workshop(2);
            ComputerWorkshop b = new ComputerWorkshop();
            eq(0, b.build("b", 1, 1));
            a.scrap(0);
            eq(1, b.computerCount());
            eq("CPU: b (1 cores) | RAM: 1 GB | Disk: 512 GB", b.describe(0));
        });

        section("Design (from the grading criteria)");
        test("Computer is built from specs, not parts: Computer(String, int, int)", () ->
                onlyConstructor(Computer.class, String.class, int.class, int.class));
        test("Computer holds one Cpu, one Ram and one Disk, private and final, and nothing else", () -> {
            for (Class<?> part : PARTS) {
                List<Field> fields = instanceFields(Computer.class, part);
                eq(1, fields.size());
                isTrue(isPrivate(fields.get(0)) && Modifier.isFinal(fields.get(0).getModifiers()),
                        "Computer's " + part.getSimpleName() + " should be private final");
            }
            eq(3, ownFields(Computer.class).size());
        });
        test("every computer has its own three part objects, never shared", () -> {
            Computer a = new Computer("i7", 8, 16);
            Computer b = new Computer("i7", 8, 16);
            for (Class<?> part : PARTS) {
                isTrue(partOf(a, part) != null, "Computer should create its " + part.getSimpleName());
                isTrue(partOf(a, part) != partOf(b, part), "two computers share one " + part.getSimpleName());
            }
        });
        test("no way to supply, replace or retrieve a part from outside", () -> {
            for (Class<?> c : List.of(Computer.class, ComputerWorkshop.class)) {
                for (Method m : c.getDeclaredMethods()) {
                    if (Modifier.isPrivate(m.getModifiers()) || m.isSynthetic()) continue;
                    String where = c.getSimpleName() + "." + m.getName();
                    isTrue(!PARTS.contains(m.getReturnType()), where + " should not return a part");
                    for (Class<?> p : m.getParameterTypes()) {
                        isTrue(!PARTS.contains(p), where + " should not accept a part");
                    }
                }
            }
        });
        test("each part stores only its own values: Cpu(String, int), Ram(int), Disk(int)", () -> {
            onlyConstructor(Cpu.class, String.class, int.class);
            onlyConstructor(Ram.class, int.class);
            onlyConstructor(Disk.class, int.class);
            eq(1, instanceFields(Cpu.class, String.class).size());
            eq(1, instanceFields(Cpu.class, int.class).size());
            eq(2, ownFields(Cpu.class).size());
            for (Class<?> c : List.of(Ram.class, Disk.class)) {
                eq(1, instanceFields(c, int.class).size());
                eq(1, ownFields(c).size());
            }
        });
        test("the parts' fields are private", () -> {
            List<String> open = new ArrayList<>();
            for (Class<?> c : PARTS) {
                for (Field f : nonPrivateFields(c)) open.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(open.isEmpty(), "found non-private fields " + open);
        });
        test("ComputerWorkshop is unchanged: no part counter, only computers and the next id", () -> {
            Set<String> fields = new TreeSet<>();
            for (Field f : ComputerWorkshop.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(f.getGenericType().getTypeName().replaceAll("[\\w.]*\\.", "") + " " + f.getName());
            }
            eq(new TreeSet<>(List.of("Map<Integer, Computer> computers", "int nextId", "int PARTS_PER_COMPUTER")), fields);
        });
        test("ComputerWorkshop is unchanged: only its five operations", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : ComputerWorkshop.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("build", "computerCount", "describe", "partCount", "scrap")), methods);
        });
        test("no shared mutable static state", () -> {
            List<String> statics = new ArrayList<>();
            for (Class<?> c : List.of(Cpu.class, Ram.class, Disk.class, Computer.class, ComputerWorkshop.class)) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                ComputerWorkshop workshop = workshop(2);
                workshop.describe(0);
                workshop.describe(9);
                workshop.scrap(0);
                workshop.scrap(0);
                workshop.computerCount();
                workshop.partCount();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    /** A workshop with this many computers: cpu0 with 1 core, cpu1 with 2 cores, and so on, all with 8 GB. */
    private static ComputerWorkshop workshop(int computers) {
        ComputerWorkshop workshop = new ComputerWorkshop();
        for (int i = 0; i < computers; i++) workshop.build("cpu" + i, i + 1, 8);
        return workshop;
    }

    /** The part of this type held by the computer, read by reflection because Computer never hands it out. */
    private static Object partOf(Computer computer, Class<?> part) {
        List<Field> fields = instanceFields(Computer.class, part);
        isTrue(fields.size() == 1, "Computer should have one " + part.getSimpleName() + " field");
        try {
            fields.get(0).setAccessible(true);
            return fields.get(0).get(computer);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The class's own instance (non-static) fields. */
    private static List<Field> ownFields(Class<?> c) {
        List<Field> result = new ArrayList<>();
        for (Field f : c.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) result.add(f);
        }
        return result;
    }
}
