package teamdirectory.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design Team Directory. Run from anywhere:  practice/test.sh teamdirectory */
public class TeamDirectoryTest {
    public static void main(String[] args) {
        System.out.println("Design Team Directory");

        section("Examples from the problem");
        test("Example 1: one membership, read from both sides", () -> {
            TeamDirectory directory = new TeamDirectory();
            eq(true, directory.hire("ada"));
            eq(true, directory.createTeam("core"));
            eq(true, directory.assign("core", "ada"));
            eq(List.of("core"), teams(directory, "ada"));
            eq(1, directory.teamSize("core"));
            eq(1, directory.employeeCount());
        });
        test("Example 2: two teams share one employee", () -> {
            TeamDirectory directory = new TeamDirectory();
            eq(true, directory.hire("ada"));
            eq(true, directory.createTeam("core"));
            eq(true, directory.createTeam("ui"));
            eq(true, directory.assign("core", "ada"));
            eq(true, directory.assign("ui", "ada"));
            eq(List.of("core", "ui"), teams(directory, "ada"));
            eq(1, directory.employeeCount());
        });

        section("Employee and Team on their own");
        test("Employee stores its name", () -> eq("ada", new Employee("ada").getName()));
        test("a new Team has its name and no members", () -> {
            Team core = new Team("core");
            eq("core", core.getName());
            eq(0, core.size());
            eq(false, core.contains(new Employee("ada")));
        });
        test("add makes the employee a member", () -> {
            Employee ada = new Employee("ada");
            Employee alan = new Employee("alan");
            Team core = new Team("core");
            eq(true, core.add(ada));
            eq(1, core.size());
            eq(true, core.contains(ada));
            eq(false, core.contains(alan));
        });
        test("add refuses an employee already on the team", () -> {
            Employee ada = new Employee("ada");
            Team core = new Team("core");
            eq(true, core.add(ada));
            eq(false, core.add(ada));
            eq(1, core.size());
        });
        test("two teams can hold the same employee independently", () -> {
            Employee ada = new Employee("ada");
            Team core = new Team("core");
            Team ui = new Team("ui");
            eq(true, core.add(ada));
            eq(false, ui.contains(ada));
            eq(true, ui.add(ada));
            eq(true, core.contains(ada));
        });

        section("Hiring and creating teams");
        test("a new directory is empty", () -> {
            TeamDirectory directory = new TeamDirectory();
            eq(0, directory.employeeCount());
            eq(0, directory.teamSize("core"));
            eq(List.of(), teams(directory, "ada"));
            eq(false, directory.dissolveTeam("core"));
        });
        test("an employee with no team and a team with no members are both valid", () -> {
            TeamDirectory directory = directory(List.of("ada"), List.of("core"));
            eq(List.of(), teams(directory, "ada"));
            eq(0, directory.teamSize("core"));
            eq(1, directory.employeeCount());
        });
        test("duplicates are refused and keep the existing membership", () -> {
            TeamDirectory directory = directory(List.of("ada"), List.of("core"));
            directory.assign("core", "ada");
            eq(false, directory.hire("ada"));
            eq(false, directory.createTeam("core"));
            eq(1, directory.employeeCount());
            eq(1, directory.teamSize("core"));
            eq(List.of("core"), teams(directory, "ada"));
        });
        test("an employee and a team may share the same name", () -> {
            TeamDirectory directory = directory(List.of("core"), List.of("core"));
            eq(true, directory.assign("core", "core"));
            eq(List.of("core"), teams(directory, "core"));
        });

        section("Assigning");
        test("an unknown team, an unknown employee, or both: false", () -> {
            TeamDirectory directory = directory(List.of("ada"), List.of("core"));
            eq(false, directory.assign("ghost", "ada"));
            eq(false, directory.assign("core", "ghost"));
            eq(false, directory.assign("ghost", "ghost"));
        });
        test("a refused assignment changes nothing and creates nothing", () -> {
            TeamDirectory directory = directory(List.of("ada"), List.of("core"));
            directory.assign("new team", "ada");
            directory.assign("core", "new person");
            eq(1, directory.employeeCount());
            eq(0, directory.teamSize("core"));
            eq(List.of(), teams(directory, "ada"));
            eq(true, directory.hire("new person"));
            eq(true, directory.createTeam("new team"));
        });
        test("assigning twice to one team is refused and counted once", () -> {
            TeamDirectory directory = directory(List.of("ada"), List.of("core"));
            eq(true, directory.assign("core", "ada"));
            eq(false, directory.assign("core", "ada"));
            eq(1, directory.teamSize("core"));
            eq(List.of("core"), teams(directory, "ada"));
        });
        test("teamsOf follows team-creation order (not assigned, not alphabetical)", () -> {
            TeamDirectory directory = directory(List.of("ada"), List.of("zeta", "alpha", "mid"));
            for (String team : List.of("mid", "alpha", "zeta")) directory.assign(team, "ada");
            eq(List.of("zeta", "alpha", "mid"), teams(directory, "ada"));
        });
        test("teamsOf lists only that employee's teams", () -> {
            TeamDirectory directory = directory(List.of("ada", "alan"), List.of("core", "ui", "ops"));
            directory.assign("core", "ada");
            directory.assign("ops", "ada");
            directory.assign("ui", "alan");
            eq(List.of("core", "ops"), teams(directory, "ada"));
            eq(List.of("ui"), teams(directory, "alan"));
        });

        section("Dissolving: the members outlive the team");
        test("dissolving a team keeps everyone employed", () -> {
            TeamDirectory directory = directory(List.of("ada", "alan"), List.of("core"));
            directory.assign("core", "ada");
            directory.assign("core", "alan");
            eq(true, directory.dissolveTeam("core"));
            eq(2, directory.employeeCount());
            eq(false, directory.hire("ada"));
            eq(0, directory.teamSize("core"));
            eq(List.of(), teams(directory, "ada"));
        });
        test("members keep their other teams (the table in the solution)", () -> {
            TeamDirectory directory = directory(List.of("ada"), List.of("Z", "A"));
            directory.assign("Z", "ada");
            directory.assign("A", "ada");
            directory.dissolveTeam("Z");
            eq(List.of("A"), teams(directory, "ada"));
            eq(1, directory.teamSize("A"));
            eq(1, directory.employeeCount());
        });
        test("an unknown team, or one already dissolved: false", () -> {
            TeamDirectory directory = directory(List.of("ada"), List.of("core"));
            eq(false, directory.dissolveTeam("ghost"));
            eq(true, directory.dissolveTeam("core"));
            eq(false, directory.dissolveTeam("core"));
            eq(false, directory.assign("core", "ada"));
        });
        test("a new team with a dissolved team's name starts empty, last in order", () -> {
            TeamDirectory directory = directory(List.of("ada"), List.of("core", "ui"));
            directory.assign("core", "ada");
            directory.assign("ui", "ada");
            directory.dissolveTeam("core");
            eq(true, directory.createTeam("core"));
            eq(0, directory.teamSize("core"));
            eq(List.of("ui"), teams(directory, "ada"));
            eq(true, directory.assign("core", "ada"));
            eq(List.of("ui", "core"), teams(directory, "ada"));
        });

        section("One membership, two queries");
        test("teamSize and teamsOf agree after a mix of assigning and dissolving", () -> {
            List<String> people = List.of("ada", "alan", "grace");
            List<String> teams = List.of("core", "ui", "ops");
            TeamDirectory directory = directory(people, teams);
            directory.assign("core", "ada");
            directory.assign("core", "alan");
            directory.assign("ui", "ada");
            directory.assign("ui", "grace");
            directory.assign("ops", "grace");
            directory.assign("core", "ada");
            directory.dissolveTeam("ui");
            for (String team : teams) {
                int listed = 0;
                for (String person : people) {
                    if (teams(directory, person).contains(team)) listed++;
                }
                eq(listed, directory.teamSize(team));
            }
            eq(2, directory.teamSize("core"));
            eq(1, directory.teamSize("ops"));
        });
        test("two directories are independent", () -> {
            TeamDirectory a = directory(List.of("ada"), List.of("core"));
            TeamDirectory b = directory(List.of("ada"), List.of("core"));
            a.assign("core", "ada");
            eq(0, b.teamSize("core"));
            b.dissolveTeam("core");
            eq(1, a.teamSize("core"));
        });

        section("Design (from the grading criteria)");
        test("Team holds a collection of Employee references", () -> {
            boolean found = false;
            for (Field f : ownFields(Team.class)) {
                if (typeOf(f).contains("Employee")) found = true;
            }
            isTrue(found, "Team should have a field such as List<Employee>");
        });
        test("Team's only text is its name (no copied employee names)", () -> {
            List<String> text = new ArrayList<>();
            for (Field f : ownFields(Team.class)) {
                if (typeOf(f).contains("String")) text.add(typeOf(f));
            }
            eq(List.of("String"), text);
        });
        test("Employee stores only its name: no second copy of membership", () -> {
            eq(1, instanceFields(Employee.class, String.class).size());
            eq(1, ownFields(Employee.class).size());
        });
        test("both names are immutable (final)", () -> {
            for (Class<?> c : List.of(Employee.class, Team.class)) {
                for (Field f : instanceFields(c, String.class)) {
                    isTrue(Modifier.isFinal(f.getModifiers()), c.getSimpleName() + "." + f.getName() + " should be final");
                }
            }
        });
        test("each is created on its own: Employee(String) and Team(String)", () -> {
            onlyConstructor(Employee.class, String.class);
            onlyConstructor(Team.class, String.class);
        });
        test("Team.add takes an Employee, so it can't create one from a name", () -> {
            for (Method m : Team.class.getDeclaredMethods()) {
                if (m.getName().equals("add")) eq(List.of(Employee.class), List.of(m.getParameterTypes()));
            }
        });
        test("all fields are private", () -> {
            List<String> open = new ArrayList<>();
            for (Class<?> c : List.of(Employee.class, Team.class)) {
                for (Field f : nonPrivateFields(c)) open.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(open.isEmpty(), "found non-private fields " + open);
        });
        test("TeamDirectory is unchanged: it holds only its two maps and one list", () -> {
            Set<String> fields = new TreeSet<>();
            for (Field f : TeamDirectory.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(typeOf(f) + " " + f.getName());
            }
            eq(new TreeSet<>(List.of("Map<String, Employee> employeesByName", "Map<String, Team> teamsByName",
                    "List<Team> teamsInCreationOrder")), fields);
        });
        test("TeamDirectory is unchanged: only its seven operations", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : TeamDirectory.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("assign", "createTeam", "dissolveTeam", "employeeCount", "hire", "teamSize", "teamsOf")), methods);
        });
        test("no shared mutable static state", () -> {
            List<String> statics = new ArrayList<>();
            for (Class<?> c : List.of(Employee.class, Team.class, TeamDirectory.class)) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                TeamDirectory directory = directory(List.of("ada"), List.of("core"));
                directory.hire("ada");
                directory.assign("core", "ada");
                directory.assign("core", "ghost");
                directory.teamsOf("ada");
                directory.teamSize("core");
                directory.dissolveTeam("core");
                directory.employeeCount();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    /** A directory with these employees and empty teams. */
    private static TeamDirectory directory(List<String> employees, List<String> teams) {
        TeamDirectory directory = new TeamDirectory();
        for (String name : employees) directory.hire(name);
        for (String name : teams) directory.createTeam(name);
        return directory;
    }

    /** teamsOf as a List, so it can be compared and printed. */
    private static List<String> teams(TeamDirectory directory, String employeeName) {
        return List.of(directory.teamsOf(employeeName));
    }

    /** The class's own instance (non-static) fields. */
    private static List<Field> ownFields(Class<?> c) {
        List<Field> result = new ArrayList<>();
        for (Field f : c.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) result.add(f);
        }
        return result;
    }

    /** The field's type with generics but no package names, e.g. "List<Employee>". */
    private static String typeOf(Field f) {
        return f.getGenericType().getTypeName().replaceAll("[\\w.]*\\.", "");
    }
}
