# Design Course Registry: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
The registry manages **two independent kinds of object**. An `Instructor` does not need a course in order to exist, and a `Course` does not need an instructor. An unassigned course and an instructor with no courses are both **valid states**.

What connects them is an **optional teaching assignment**. The relationship can be created or replaced without creating or destroying either object. That independent lifetime is what makes this an **association** rather than ownership.

## Association without ownership
| Question | `Instructor` | `Course` |
|---|---|---|
| Created by | `addInstructor` | `addCourse` |
| Can exist without an assignment | Yes | Yes |
| Stored relationship | None | Optional `Instructor` reference |

**The relationship is stored once**, on `Course`, because each course has at most one instructor. `Instructor` does not need a second collection of courses that must be synchronized whenever an assignment changes.

`coursesOf` reads the association in the opposite direction by scanning courses and comparing their instructor reference with the requested instructor object. The relationship has **one source of truth**, so the two query directions cannot disagree.

```mermaid
classDiagram
    class Instructor {
        -String name
        +name() String
    }
    class Course {
        -String title
        -Instructor instructor
        +title() String
        +instructor() Instructor
        +setInstructor(Instructor instructor) void
    }
    class CourseRegistry {
        -List~Instructor~ instructors
        -List~Course~ courses
        +addInstructor(String name) boolean
        +addCourse(String title) boolean
        +assign(String title, String instructorName) boolean
        +instructorOf(String title) String
        +coursesOf(String instructorName) String[]
        +courseCount() int
    }
    Course "*" --> "0..1" Instructor : taught by
    CourseRegistry *-- "*" Instructor : instructors
    CourseRegistry *-- "*" Course : courses
```

The arrow from `Course` to `Instructor` is a **plain association**. A course can refer to an instructor, but neither object controls the other's lifetime.

## Designing the association
- **Start with two small domain types.** `Instructor` stores a name. `Course` stores a title and an optional instructor reference that begins empty (`null`). Neither class creates the other.
- **Store the object, not a copy of its name.** A copied string only records matching data; it does not model a relationship between the two objects. With a reference, `instructorOf` follows the association directly and asks the linked object for its name.
- **Lookups live in one place.** The provided registry centralizes them in `findInstructor` and `findCourse`. `assign` resolves both objects, returns `false` if either is missing, and otherwise updates the course's instructor reference.
- **Reassignment simply replaces the reference.** The former instructor remains in the registry and may still teach other courses. No cleanup or recreation is needed because the assignment does not own either endpoint.
- **The reverse query compares objects.** `coursesOf` first resolves the requested instructor object, then collects courses whose stored reference points to that **same object** (`==`). Scanning the course collection preserves insertion order without sorting.

**Who owns what?** The registry manages object lifetimes, and the course merely participates in an association. In C++ this is visible in the types: the registry owns instructors and courses with smart pointers, while the pointer stored by `Course` is non-owning. In Java both are ordinary references, so the design has to make the distinction clear.

> This is the one-way, `0..1` link from [Relations §1](../../oop/relations/docs/01-association.md): `Course → Instructor` here has the same shape as an order that has no delivery partner until one is assigned. There the partner also had to answer "am I free?", so that link went both ways. Here one direction is enough.

## Code
[`code/CourseRegistry.java`](code/CourseRegistry.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
class Instructor {
    private final String name;

    Instructor(String name) {
        this.name = name;
    }

    String name() {
        return name;
    }
}

class Course {
    private final String title;
    private Instructor instructor;

    Course(String title) {
        this.title = title;
    }

    String title() {
        return title;
    }

    Instructor instructor() {
        return instructor;
    }

    void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }
}

class CourseRegistry {
    private final List<Instructor> instructors = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();

    public CourseRegistry() {
    }

    private Instructor findInstructor(String name) {
        for (Instructor instructor : instructors) {
            if (instructor.name().equals(name)) {
                return instructor;
            }
        }
        return null;
    }

    private Course findCourse(String title) {
        for (Course course : courses) {
            if (course.title().equals(title)) {
                return course;
            }
        }
        return null;
    }

    public boolean addInstructor(String name) {
        if (findInstructor(name) != null) {
            return false;
        }
        instructors.add(new Instructor(name));
        return true;
    }

    public boolean addCourse(String title) {
        if (findCourse(title) != null) {
            return false;
        }
        courses.add(new Course(title));
        return true;
    }

    public boolean assign(String title, String instructorName) {
        Course course = findCourse(title);
        Instructor instructor = findInstructor(instructorName);
        if (course == null || instructor == null) {
            return false;
        }
        course.setInstructor(instructor);
        return true;
    }

    public String instructorOf(String title) {
        Course course = findCourse(title);
        if (course == null) {
            return "NONE";
        }
        Instructor instructor = course.instructor();
        return instructor == null ? "NONE" : instructor.name();
    }

    public String[] coursesOf(String instructorName) {
        Instructor instructor = findInstructor(instructorName);
        if (instructor == null) {
            return new String[0];
        }

        List<String> titles = new ArrayList<>();
        for (Course course : courses) {
            if (course.instructor() == instructor) {
                titles.add(course.title());
            }
        }
        return titles.toArray(new String[0]);
    }

    public int courseCount() {
        return courses.size();
    }
}
```

## Test it
[`code/CourseRegistryTest.java`](code/CourseRegistryTest.java) replays both examples and covers:
- instructors and courses existing on their own, and duplicates being refused without losing the existing assignment
- failed assignments changing nothing and creating nothing
- reassignment replacing the link while the former instructor keeps their other courses
- `coursesOf` following the order courses were added, not the order they were assigned or the alphabet
- the design rules from the grading criteria

```bash
practice/test.sh courseregistry
```
