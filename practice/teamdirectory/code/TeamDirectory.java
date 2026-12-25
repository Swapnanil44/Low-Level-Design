package teamdirectory.code;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
