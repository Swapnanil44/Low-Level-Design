# Design Team Directory: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
The directory **owns** employee records; teams only **organize** those employees. That distinction becomes visible when a team is dissolved.

Someone remains employed regardless of which teams refer to them. Removing a team is a **reorganization** of existing employees, not the removal of those employees from the directory. This is **aggregation**.

## Membership stored once, read both ways
| Action | Team | Directory |
|---|---|---|
| Hire Ada | No change | Stores the employee |
| Assign Ada to Z | Z refers to Ada | No change |
| Assign Ada to A | A refers to the **same** employee | No change |
| Dissolve Z | Z and its references disappear | Ada remains employed |

After the final step, `teamsOf("ada")` reports only A while `employeeCount()` remains unchanged. Ada's employee object was never owned by either team.

**Each membership is stored once**, in the team's member collection. `teamSize` reads that collection directly, while `teamsOf` scans the surviving teams in creation order and asks which ones contain the employee. No second membership list is stored on `Employee`.

```mermaid
classDiagram
    class Employee {
        -String name
        +getName() String
    }
    class Team {
        -String name
        -List~Employee~ members
        +getName() String
        +add(Employee employee) boolean
        +contains(Employee employee) boolean
        +size() int
    }
    class TeamDirectory {
        -Map~String, Employee~ employeesByName
        -Map~String, Team~ teamsByName
        -List~Team~ teamsInCreationOrder
        +hire(String name) boolean
        +createTeam(String name) boolean
        +assign(String teamName, String employeeName) boolean
        +dissolveTeam(String name) boolean
        +employeeCount() int
        +teamsOf(String employeeName) String[]
        +teamSize(String name) int
    }
    TeamDirectory *-- "*" Employee : owns
    TeamDirectory *-- "*" Team : owns
    Team "*" o-- "*" Employee : groups
```

The **filled diamonds** show that the directory owns the `Employee` and `Team` objects it creates. The **hollow diamond** shows that a team only groups employees who exist without it.

## Designing the classes
- **Small types with immutable names.** `Employee` has one immutable value: its name. A `Team` has an immutable name and an insertion-ordered collection of `Employee` references.
- **Only `TeamDirectory.hire` creates employees.** `assign` looks up an existing employee and passes that object to the team. It never creates a replacement from the supplied name.
- **Store references, not copied names.** This lets several teams share the same employee and lets `Team.add` reject a duplicate by checking whether that exact object is already a member.
- **Dissolving touches teams only.** `dissolveTeam` removes the team from both directory indexes, but it does not modify the employee map. Once the team is gone, its membership collection disappears with it; every employee object remains available to other teams.
- **An index is not a second copy.** The directory uses name maps for direct lookup and keeps a creation-order list of the same `Team` objects for `teamsOf`. That ordered list is an index over teams, not a second copy of membership. Removing a team from both collections keeps lookup and output order consistent.

**Membership has one home: `Team`.** If every employee also kept a list of teams, dissolving a team would mean visiting each member to update it, and one missed update would leave the two sides disagreeing.

> This is the same shape as [Design Playlist Library](../playlistlibrary/Solution.md) and `CuratedList` in [Relations §2](../../oop/relations/docs/02-aggregation.md), with two additions. The whole can now be **removed**, not only emptied, and the relationship is also read **in reverse**. That reverse scan is the same idea as `coursesOf` in [Design Course Registry](../courseregistry/Solution.md).

## Code
[`code/TeamDirectory.java`](code/TeamDirectory.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
class Employee {
    private final String name;

    Employee(String name) {
        this.name = name;
    }

    String getName() {
        return name;
    }
}

class Team {
    private final String name;
    private final List<Employee> members = new ArrayList<>();

    Team(String name) {
        this.name = name;
    }

    String getName() {
        return name;
    }

    boolean add(Employee employee) {
        if (members.contains(employee)) {
            return false;
        }
        members.add(employee);
        return true;
    }

    boolean contains(Employee employee) {
        return members.contains(employee);
    }

    int size() {
        return members.size();
    }
}

class TeamDirectory {
    private final Map<String, Employee> employeesByName = new HashMap<>();
    private final Map<String, Team> teamsByName = new HashMap<>();
    private final List<Team> teamsInCreationOrder = new ArrayList<>();

    public TeamDirectory() {
    }

    public boolean hire(String name) {
        if (employeesByName.containsKey(name)) {
            return false;
        }
        employeesByName.put(name, new Employee(name));
        return true;
    }

    public boolean createTeam(String name) {
        if (teamsByName.containsKey(name)) {
            return false;
        }
        Team team = new Team(name);
        teamsByName.put(name, team);
        teamsInCreationOrder.add(team);
        return true;
    }

    public boolean assign(String teamName, String employeeName) {
        Team team = teamsByName.get(teamName);
        Employee employee = employeesByName.get(employeeName);
        return team != null && employee != null && team.add(employee);
    }

    public boolean dissolveTeam(String name) {
        Team team = teamsByName.remove(name);
        if (team == null) {
            return false;
        }
        teamsInCreationOrder.remove(team);
        return true;
    }

    public int employeeCount() {
        return employeesByName.size();
    }

    public String[] teamsOf(String employeeName) {
        Employee employee = employeesByName.get(employeeName);
        if (employee == null) {
            return new String[0];
        }
        List<String> names = new ArrayList<>();
        for (Team team : teamsInCreationOrder) {
            if (team.contains(employee)) {
                names.add(team.getName());
            }
        }
        return names.toArray(new String[0]);
    }

    public int teamSize(String name) {
        Team team = teamsByName.get(name);
        return team == null ? 0 : team.size();
    }
}
```

## Test it
[`code/TeamDirectoryTest.java`](code/TeamDirectoryTest.java) replays both examples and covers:
- `Employee` and `Team` on their own: duplicates, membership and size
- refused assignments changing nothing and hiring nobody
- one employee on several teams, listed in team-creation order (not the order assigned or the alphabet)
- dissolving a team: everyone stays employed, other teams are untouched, and a new team with the same name starts empty
- `teamSize` and `teamsOf` always agreeing
- the design rules from the grading criteria

```bash
practice/test.sh teamdirectory
```
