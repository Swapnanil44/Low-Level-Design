package courseregistry.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design Course Registry. Run from anywhere:  practice/test.sh courseregistry */
public class CourseRegistryTest {
    public static void main(String[] args) {
        System.out.println("Design Course Registry");

        section("Examples from the problem");
        test("Example 1: assign links a course to an instructor, readable from both sides", () -> {
            CourseRegistry registry = new CourseRegistry();
            eq(true, registry.addInstructor("Ada"));
            eq(true, registry.addCourse("LLD"));
            eq(true, registry.assign("LLD", "Ada"));
            eq("Ada", registry.instructorOf("LLD"));
            eq(List.of("LLD"), courses(registry, "Ada"));
        });
        test("Example 2: an unassigned course is valid, and a missing instructor is refused", () -> {
            CourseRegistry registry = new CourseRegistry();
            eq(true, registry.addCourse("DSA"));
            eq("NONE", registry.instructorOf("DSA"));
            eq(false, registry.assign("DSA", "Ghost"));
            eq(1, registry.courseCount());
        });

        section("Instructor and Course on their own");
        test("Instructor stores its name", () -> eq("Ada", new Instructor("Ada").name()));
        test("a new Course has its title and no instructor", () -> {
            Course course = new Course("LLD");
            eq("LLD", course.title());
            isTrue(course.instructor() == null, "a new course should have no instructor (null)");
        });
        test("setInstructor links to the very same Instructor object, not a copy", () -> {
            Instructor ada = new Instructor("Ada");
            Course course = new Course("LLD");
            course.setInstructor(ada);
            isTrue(course.instructor() == ada, "instructor() should return the same object that was set");
        });
        test("setInstructor replaces the link, and null clears it", () -> {
            Instructor ada = new Instructor("Ada");
            Instructor alan = new Instructor("Alan");
            Course course = new Course("LLD");
            course.setInstructor(ada);
            course.setInstructor(alan);
            isTrue(course.instructor() == alan, "the second instructor should replace the first");
            course.setInstructor(null);
            isTrue(course.instructor() == null, "setting null should leave the course unassigned");
            eq("LLD", course.title());
            eq("Alan", alan.name());
        });
        test("many courses can share one instructor", () -> {
            Instructor ada = new Instructor("Ada");
            Course lld = new Course("LLD");
            Course dsa = new Course("DSA");
            lld.setInstructor(ada);
            dsa.setInstructor(ada);
            isTrue(lld.instructor() == dsa.instructor(), "both courses should point at the same instructor");
        });

        section("Adding");
        test("a new registry is empty", () -> {
            CourseRegistry registry = new CourseRegistry();
            eq(0, registry.courseCount());
            eq("NONE", registry.instructorOf("LLD"));
            eq(List.of(), courses(registry, "Ada"));
        });
        test("an instructor with no courses is valid, and isn't counted as a course", () -> {
            CourseRegistry registry = new CourseRegistry();
            eq(true, registry.addInstructor("Ada"));
            eq(List.of(), courses(registry, "Ada"));
            eq(0, registry.courseCount());
        });
        test("duplicates are refused", () -> {
            CourseRegistry registry = new CourseRegistry();
            eq(true, registry.addInstructor("Ada"));
            eq(false, registry.addInstructor("Ada"));
            eq(true, registry.addCourse("LLD"));
            eq(false, registry.addCourse("LLD"));
            eq(1, registry.courseCount());
        });
        test("a refused duplicate doesn't disturb the existing assignment", () -> {
            CourseRegistry registry = registry(List.of("Ada"), List.of("LLD"));
            registry.assign("LLD", "Ada");
            eq(false, registry.addCourse("LLD"));
            eq(false, registry.addInstructor("Ada"));
            eq("Ada", registry.instructorOf("LLD"));
            eq(List.of("LLD"), courses(registry, "Ada"));
        });
        test("an instructor and a course may share the same text", () -> {
            CourseRegistry registry = new CourseRegistry();
            eq(true, registry.addInstructor("Ada"));
            eq(true, registry.addCourse("Ada"));
            eq("NONE", registry.instructorOf("Ada"));
            eq(true, registry.assign("Ada", "Ada"));
            eq(List.of("Ada"), courses(registry, "Ada"));
        });

        section("Assigning");
        test("a missing course, a missing instructor, or both: false", () -> {
            CourseRegistry registry = registry(List.of("Ada"), List.of("LLD"));
            eq(false, registry.assign("Ghost", "Ada"));
            eq(false, registry.assign("LLD", "Ghost"));
            eq(false, registry.assign("Ghost", "Ghost"));
        });
        test("a failed assign creates nothing", () -> {
            CourseRegistry registry = registry(List.of("Ada"), List.of("LLD"));
            registry.assign("New course", "Ada");
            registry.assign("LLD", "New instructor");
            eq(1, registry.courseCount());
            eq(true, registry.addCourse("New course"));
            eq(true, registry.addInstructor("New instructor"));
        });
        test("a failed assign keeps the previous instructor", () -> {
            CourseRegistry registry = registry(List.of("Ada"), List.of("LLD"));
            registry.assign("LLD", "Ada");
            eq(false, registry.assign("LLD", "Ghost"));
            eq("Ada", registry.instructorOf("LLD"));
        });
        test("reassigning replaces the instructor, seen from both sides", () -> {
            CourseRegistry registry = registry(List.of("Ada", "Alan"), List.of("LLD"));
            registry.assign("LLD", "Ada");
            eq(true, registry.assign("LLD", "Alan"));
            eq("Alan", registry.instructorOf("LLD"));
            eq(List.of(), courses(registry, "Ada"));
            eq(List.of("LLD"), courses(registry, "Alan"));
        });
        test("the former instructor survives and keeps their other courses", () -> {
            CourseRegistry registry = registry(List.of("Ada", "Alan"), List.of("LLD", "DSA"));
            registry.assign("LLD", "Ada");
            registry.assign("DSA", "Ada");
            registry.assign("LLD", "Alan");
            eq(List.of("DSA"), courses(registry, "Ada"));
            eq(false, registry.addInstructor("Ada"));
            eq(true, registry.assign("LLD", "Ada"));
            eq(List.of("LLD", "DSA"), courses(registry, "Ada"));
        });
        test("assigning the same instructor twice doesn't list the course twice", () -> {
            CourseRegistry registry = registry(List.of("Ada"), List.of("LLD"));
            eq(true, registry.assign("LLD", "Ada"));
            eq(true, registry.assign("LLD", "Ada"));
            eq(List.of("LLD"), courses(registry, "Ada"));
        });

        section("Querying");
        test("coursesOf follows the order courses were added (not assigned, not alphabetical)", () -> {
            CourseRegistry registry = registry(List.of("Ada"), List.of("Networks", "Algorithms", "Databases"));
            registry.assign("Databases", "Ada");
            registry.assign("Algorithms", "Ada");
            registry.assign("Networks", "Ada");
            eq(List.of("Networks", "Algorithms", "Databases"), courses(registry, "Ada"));
        });
        test("coursesOf skips unassigned courses and other instructors' courses", () -> {
            CourseRegistry registry = registry(List.of("Ada", "Alan"), List.of("A", "B", "C", "D"));
            registry.assign("A", "Ada");
            registry.assign("B", "Alan");
            registry.assign("D", "Ada");
            eq(List.of("A", "D"), courses(registry, "Ada"));
            eq(List.of("B"), courses(registry, "Alan"));
            eq("NONE", registry.instructorOf("C"));
        });
        test("unknown names: coursesOf gives an empty array, instructorOf gives NONE", () -> {
            CourseRegistry registry = registry(List.of("Ada"), List.of("LLD"));
            eq(0, registry.coursesOf("Ghost").length);
            eq("NONE", registry.instructorOf("Ghost"));
        });
        test("two registries are independent", () -> {
            CourseRegistry a = registry(List.of("Ada"), List.of("LLD"));
            CourseRegistry b = registry(List.of("Ada"), List.of("LLD"));
            a.assign("LLD", "Ada");
            eq("NONE", b.instructorOf("LLD"));
            eq(List.of(), courses(b, "Ada"));
        });

        section("Design (from the grading criteria)");
        test("Course holds one private Instructor reference", () -> {
            List<Field> links = instanceFields(Course.class, Instructor.class);
            eq(1, links.size());
            isTrue(isPrivate(links.get(0)), "Course's Instructor field should be private");
        });
        test("Course stores only its title as text (no copied instructor name)", () -> {
            eq(1, instanceFields(Course.class, String.class).size());
            eq(2, instanceFieldNames(Course.class).size());
        });
        test("Instructor stores only its name: the link lives in one place, on Course", () -> {
            eq(1, instanceFields(Instructor.class, String.class).size());
            eq(1, instanceFieldNames(Instructor.class).size());
        });
        test("Instructor and Course are separate types", () -> {
            isTrue(!Instructor.class.isAssignableFrom(Course.class) && !Course.class.isAssignableFrom(Instructor.class),
                    "neither class should extend the other");
        });
        test("each is created without the other: Instructor(String) and Course(String)", () -> {
            onlyConstructor(Instructor.class, String.class);
            onlyConstructor(Course.class, String.class);
        });
        test("all fields are private", () -> {
            List<String> open = new ArrayList<>();
            for (Class<?> c : List.of(Instructor.class, Course.class)) {
                for (Field f : nonPrivateFields(c)) open.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(open.isEmpty(), "found non-private fields " + open);
        });
        test("CourseRegistry is unchanged: it holds only its two lists", () -> {
            Set<String> fields = new TreeSet<>();
            for (Field f : CourseRegistry.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(f.getGenericType().getTypeName().replaceAll("[\\w.]*\\.", "") + " " + f.getName());
            }
            eq(new TreeSet<>(List.of("List<Instructor> instructors", "List<Course> courses")), fields);
        });
        test("CourseRegistry is unchanged: only its six operations and two lookups", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : CourseRegistry.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("addCourse", "addInstructor", "assign", "courseCount", "coursesOf",
                    "findCourse", "findInstructor", "instructorOf")), methods);
        });
        test("no shared mutable static state", () -> {
            List<String> statics = new ArrayList<>();
            for (Class<?> c : List.of(Instructor.class, Course.class, CourseRegistry.class)) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                CourseRegistry registry = registry(List.of("Ada"), List.of("LLD"));
                registry.addCourse("LLD");
                registry.assign("LLD", "Ada");
                registry.assign("LLD", "Ghost");
                registry.instructorOf("LLD");
                registry.coursesOf("Ada");
                registry.courseCount();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    /** A registry holding these instructors and courses, with nothing assigned yet. */
    private static CourseRegistry registry(List<String> instructors, List<String> courses) {
        CourseRegistry registry = new CourseRegistry();
        for (String name : instructors) registry.addInstructor(name);
        for (String title : courses) registry.addCourse(title);
        return registry;
    }

    /** coursesOf as a List, so it can be compared and printed. */
    private static List<String> courses(CourseRegistry registry, String instructorName) {
        return List.of(registry.coursesOf(instructorName));
    }

    /** Names of the class's own instance (non-static) fields. */
    private static List<String> instanceFieldNames(Class<?> c) {
        List<String> names = new ArrayList<>();
        for (Field f : c.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) names.add(f.getName());
        }
        return names;
    }
}
