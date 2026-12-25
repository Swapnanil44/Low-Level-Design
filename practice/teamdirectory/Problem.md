# Design Team Directory

**Difficulty:** Medium · **Topics:** aggregation, shared references, independent lifetimes, single source of truth

Design a team directory that tracks **employees** and the **teams** they work with. Each employee is hired **once**, then any number of teams may refer to that same employee object.

The provided `TeamDirectory` class supports these operations:

| Member | Behaviour |
|---|---|
| `TeamDirectory()` | Creates a directory with no employees and no teams. |
| `boolean hire(String name)` | Hires an employee and returns `true`. A name already hired is refused with `false`. |
| `boolean createTeam(String name)` | Creates an empty team and returns `true`. A name already used is refused with `false`. |
| `boolean assign(String teamName, String employeeName)` | Puts that employee on that team and returns `true`. It **changes nothing** and returns `false` when the team does not exist, when the employee was never hired, or when they are already on that team. |
| `boolean dissolveTeam(String name)` | Removes the team and returns `true`, or returns `false` when it does not exist. Everyone who was on it **stays employed**. |
| `int employeeCount()` | Returns how many people are employed. |
| `String[] teamsOf(String employeeName)` | Returns that employee's current teams in **team-creation order**. An unknown employee returns an empty result. |
| `int teamSize(String name)` | Returns how many people are on that team, or `0` when it does not exist. |

A team **aggregates** employees but does not own them. Dissolving a team removes only that group: its members remain employed and keep their memberships in any other teams.

**Your task** is to implement the `Employee` and `Team` classes expected by the provided directory. Do not modify `TeamDirectory`. `Employee` represents one directory-owned employee, while `Team` stores **references to existing `Employee` objects** and rejects duplicate memberships.

## Examples

### Example 1
```
Input:
operations = ["TeamDirectory","hire","createTeam","assign","teamsOf","teamSize","employeeCount"]
args       = [[],["ada"],["core"],["core","ada"],["ada"],["core"],[]]

Output:
[null,true,true,true,["core"],1,1]
```
**Explanation:** Ada is hired before Core refers to her. The team's member count and Ada's team list are two queries over the same membership.

### Example 2
```
Input:
operations = ["TeamDirectory","hire","createTeam","createTeam","assign","assign","teamsOf","employeeCount"]
args       = [[],["ada"],["core"],["ui"],["core","ada"],["ui","ada"],["ada"],[]]

Output:
[null,true,true,true,true,true,["core","ui"],1]
```
**Explanation:** Core and UI both refer to the same employee. Ada appears in both teams, but the directory still stores one employee record.

## Constraints
- `1 <= name.length <= 40`
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Aggregation modelling** | Employees are created by and owned by the directory, and a team holds references to existing employees rather than copies of their names. | (heavily) A team stores names as strings, or assigning creates an employee that was never hired. |
| **Parts outlive the whole** | Dissolving a team removes only the team and leaves every employee employed, and one employee can sit on several teams at once. | Dissolving reduces the employee count, or an employee can belong to only one team. |
| **Structure and naming** | Membership is stored once and read from both directions, assigning an unknown employee is refused, and `teamsOf` reports teams in creation order. | A second copy of membership is kept on the employee, the result is sorted, or it prints to stdout. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Define Employee with an immutable name and getName().
//
// Define Team with an immutable name, an insertion-ordered collection of
// Employee references, getName(), add(), contains(), and size(). add() should
// reject an Employee reference already in that team.
// TeamDirectory is provided. Do not modify it.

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

/**
 * Your TeamDirectory object will be instantiated and called as such:
 * TeamDirectory obj = new TeamDirectory();
 * boolean param_1 = obj.hire(name);
 * boolean param_2 = obj.createTeam(name);
 * boolean param_3 = obj.assign(teamName, employeeName);
 * boolean param_4 = obj.dissolveTeam(name);
 * int param_5 = obj.employeeCount();
 * String[] param_6 = obj.teamsOf(employeeName);
 * int param_7 = obj.teamSize(name);
 */
```

---
## Check your answer
Put your code in [`code/TeamDirectory.java`](code/TeamDirectory.java). Keep its first lines, `package teamdirectory.code;` and the `java.util` imports that the judge adds for you, and write `Employee` and `Team` above `TeamDirectory` in the same file. Then run:
```bash
practice/test.sh teamdirectory
```
Try it yourself first, then compare with the [solution](Solution.md).
