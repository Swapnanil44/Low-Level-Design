package steptracker.code;

class StepTracker {
    private final int dailyGoal;
    private int taken;

    public StepTracker(int goal) {
        this.dailyGoal = goal;
        this.taken = 0;
    }

    public int addSteps(int count) {
        if (count < 1) {
            return taken;
        }
        taken += count;
        return taken;
    }

    public int steps() {
        return taken;
    }

    public int goal() {
        return dailyGoal;
    }

    public int remaining() {
        int left = dailyGoal - taken;
        return left < 0 ? 0 : left;
    }

    public boolean goalReached() {
        return taken >= dailyGoal;
    }

    public int percentComplete() {
        int percent = taken * 100 / dailyGoal;
        return percent > 100 ? 100 : percent;
    }

    public String summary() {
        if (goalReached()) {
            return taken + " of " + dailyGoal + " steps, goal reached";
        }
        return taken + " of " + dailyGoal + " steps, " + remaining() + " to go";
    }
}
