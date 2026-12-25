# Design Course Registry

**Difficulty:** Easy · **Topics:** association, independent lifetimes, object references, single source of truth

Design a course registry that manages **instructors**, **courses**, and the **teaching assignment** between them. Instructors and courses are created independently: an instructor may teach no courses, and a course may remain unassigned.

The provided `CourseRegistry` class supports these operations:

| Member | Behaviour |
|---|---|
| `CourseRegistry()` | Creates a registry with no instructors and no courses. |
| `boolean addInstructor(String name)` | Adds an instructor and returns `true`. A name already present is refused with `false`. |
| `boolean addCourse(String title)` | Adds a course and returns `true`. A title already present is refused with `false`. |
| `boolean assign(String title, String instructorName)` | Assigns the course to the instructor and returns `true`. If either one does not exist, it **changes nothing** and returns `false`. Assigning an already assigned course **replaces** its previous instructor. |
| `String instructorOf(String title)` | Returns the name of the instructor teaching that course, or `"NONE"` when the course has none or does not exist. |
| `String[] coursesOf(String instructorName)` | Returns the titles that instructor teaches, in the order the **courses were added**. |
| `int courseCount()` | Returns how many courses exist. |

Each course can reference **at most one** instructor, while an instructor may teach **many** courses. The relationship is an **association**: replacing or removing the link would not destroy either object.

**Your task** is to implement the `Instructor` and `Course` classes expected by the provided registry. Do not modify `CourseRegistry`. Store the teaching assignment as a **reference from `Course` to `Instructor`**, not as a copied instructor name.

## Examples

### Example 1
```
Input:
operations = ["CourseRegistry","addInstructor","addCourse","assign","instructorOf","coursesOf"]
args       = [[],["Ada"],["LLD"],["LLD","Ada"],["LLD"],["Ada"]]

Output:
[null,true,true,true,"Ada",["LLD"]]
```
**Explanation:** Ada and LLD are created independently, then `assign` links the course to the instructor object. `instructorOf("LLD")` follows that link to Ada, while `coursesOf("Ada")` finds LLD by reading the same association in reverse.

### Example 2
```
Input:
operations = ["CourseRegistry","addCourse","instructorOf","assign","courseCount"]
args       = [[],["DSA"],["DSA"],["DSA","Ghost"],[]]

Output:
[null,true,"NONE",false,1]
```
**Explanation:** DSA exists even though it has no instructor, so `instructorOf("DSA")` returns `"NONE"`. Assigning it to an instructor who was never added fails without changing the course.

## Constraints
- `1 <= name.length <= 40` and `1 <= title.length <= 40`
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Association modelling** | Instructors and courses are separate types created independently of each other, and the link between them is a reference held by one of them rather than a pair of names matched later. | A course stores the instructor's name as a string, or the two are collapsed into one type. |
| **Independent lifetimes** | Adding an instructor and adding a course neither require nor create the other, and an unlinked course is a normal state rather than an error. | A course cannot exist without an instructor, or assigning creates a missing instructor without being asked to. |
| **Structure and naming** | The registry looks each side up in one place, reassignment replaces the previous link, and `coursesOf` reports courses in the order they were added. | Lookup code is duplicated, the result is sorted, or it prints to stdout. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Define an Instructor class that stores a name and exposes name().
// Define a Course class that stores a title and an optional Instructor
// reference, and exposes title(), instructor(), and setInstructor().
//
// CourseRegistry is provided. Do not modify it.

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

/**
 * Your CourseRegistry object will be instantiated and called as such:
 * CourseRegistry obj = new CourseRegistry();
 * boolean param_1 = obj.addInstructor(name);
 * boolean param_2 = obj.addCourse(title);
 * boolean param_3 = obj.assign(title, instructorName);
 * String param_4 = obj.instructorOf(title);
 * String[] param_5 = obj.coursesOf(instructorName);
 * int param_6 = obj.courseCount();
 */
```

---
## Check your answer
Put your code in [`code/CourseRegistry.java`](code/CourseRegistry.java). Keep its first lines, `package courseregistry.code;` and the `java.util` imports that the judge adds for you, and write `Instructor` and `Course` above `CourseRegistry` in the same file. Then run:
```bash
practice/test.sh courseregistry
```
Try it yourself first, then compare with the [solution](Solution.md).
