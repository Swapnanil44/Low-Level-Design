package steptracker.code;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static testkit.Check.*;

/** Self-check for Design Step Tracker. Run from anywhere:  practice/test.sh steptracker */
public class StepTrackerTest {
    public static void main(String[] args) {
        System.out.println("Design Step Tracker");

        section("Examples from the problem");
        test("Example 1: 4000 of 10000", () -> {
            StepTracker t = new StepTracker(10000);
            eq(4000, t.addSteps(4000));
            eq(4000, t.steps());
            eq(6000, t.remaining());
            eq(40, t.percentComplete());
            eq(false, t.goalReached());
            eq("4000 of 10000 steps, 6000 to go", t.summary());
        });
        test("Example 2: two walks pass a 5000 goal", () -> {
            StepTracker t = new StepTracker(5000);
            eq(3000, t.addSteps(3000));
            eq(5500, t.addSteps(2500));
            eq(0, t.remaining());
            eq(100, t.percentComplete());
            eq(true, t.goalReached());
            eq("5500 of 5000 steps, goal reached", t.summary());
        });

        section("A new tracker");
        test("starts at 0 steps with the whole goal remaining", () -> {
            StepTracker t = new StepTracker(8000);
            eq(0, t.steps());
            eq(8000, t.goal());
            eq(8000, t.remaining());
            eq(0, t.percentComplete());
            eq(false, t.goalReached());
            eq("0 of 8000 steps, 8000 to go", t.summary());
        });

        section("Adding steps");
        test("walks accumulate and addSteps returns the new total", () -> {
            StepTracker t = new StepTracker(10000);
            eq(1200, t.addSteps(1200));
            eq(1500, t.addSteps(300));
            eq(1501, t.addSteps(1));          // 1 is the smallest valid count
            eq(1501, t.steps());
        });
        test("a count of 0 or less adds nothing and returns the current total", () -> {
            StepTracker t = new StepTracker(10000);
            t.addSteps(700);
            eq(700, t.addSteps(0));
            eq(700, t.addSteps(-1));
            eq(700, t.addSteps(-100));        // must not subtract
            eq(700, t.steps());
            eq(9300, t.remaining());
        });
        test("ignored counts on a new tracker leave it at 0", () -> {
            StepTracker t = new StepTracker(50);
            eq(0, t.addSteps(-5));
            eq(0, t.steps());
        });
        test("the goal never changes", () -> {
            StepTracker t = new StepTracker(6000);
            t.addSteps(9000);
            eq(6000, t.goal());
        });

        section("Boundaries");
        test("one step short: 9999 of 10000", () -> {
            StepTracker t = new StepTracker(10000);
            t.addSteps(9999);
            eq(1, t.remaining());
            eq(99, t.percentComplete());      // 99.99 rounds down
            eq(false, t.goalReached());
            eq("9999 of 10000 steps, 1 to go", t.summary());
        });
        test("exactly on the goal counts as reached", () -> {
            StepTracker t = new StepTracker(10000);
            t.addSteps(10000);
            eq(0, t.remaining());
            eq(100, t.percentComplete());
            eq(true, t.goalReached());
            eq("10000 of 10000 steps, goal reached", t.summary());
        });
        test("past the goal: total keeps growing, remaining stays 0, percent stays 100", () -> {
            StepTracker t = new StepTracker(10000);
            t.addSteps(10000);
            eq(12500, t.addSteps(2500));
            eq(12500, t.steps());
            eq(0, t.remaining());
            eq(100, t.percentComplete());
            eq(true, t.goalReached());
            eq("12500 of 10000 steps, goal reached", t.summary());
        });
        test("percent rounds down: 1 of 3 is 33, 2 of 3 is 66", () -> {
            StepTracker t = new StepTracker(3);
            t.addSteps(1);
            eq(33, t.percentComplete());
            t.addSteps(1);
            eq(66, t.percentComplete());
        });
        test("percent works when steps are far below the goal (no integer-division zero)", () -> {
            StepTracker t = new StepTracker(100000);
            t.addSteps(999);
            eq(0, t.percentComplete());
            t.addSteps(1);
            eq(1, t.percentComplete());
        });
        test("a goal of 1 is reached by a single step", () -> {
            StepTracker t = new StepTracker(1);
            eq(false, t.goalReached());
            t.addSteps(1);
            eq(true, t.goalReached());
            eq(100, t.percentComplete());
        });
        test("the largest totals the constraints allow don't overflow", () -> {
            StepTracker t = new StepTracker(100000);
            for (int i = 0; i < 99; i++) t.addSteps(50000);   // 4,950,000 steps
            eq(4950000, t.steps());
            eq(100, t.percentComplete());
            eq(0, t.remaining());
        });
        test("two trackers are independent", () -> {
            StepTracker a = new StepTracker(1000);
            StepTracker b = new StepTracker(2000);
            a.addSteps(1000);
            eq(true, a.goalReached());
            eq(false, b.goalReached());
            eq(2000, b.remaining());
        });

        section("Design (from the grading criteria)");
        test("the only constructor is StepTracker(int goal)", () -> {
            onlyConstructor(StepTracker.class, int.class);
        });
        test("only two fields: the goal and the step total (remaining, percent and status are worked out)", () -> {
            List<String> fields = new ArrayList<>();
            for (Field f : StepTracker.class.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) fields.add(f.getType().getSimpleName() + " " + f.getName());
            }
            isTrue(fields.size() == 2 && instanceFields(StepTracker.class, int.class).size() == 2,
                    "expected exactly two int fields, but found " + fields);
        });
        test("every field is private", () -> {
            List<Field> open = nonPrivateFields(StepTracker.class);
            isTrue(open.isEmpty(), "these fields are not private: " + open.stream().map(Field::getName).toList());
        });
        test("steps change only through addSteps: no public setters", () -> {
            List<String> setters = publicMethodsStartingWith(StepTracker.class, "set");
            isTrue(setters.isEmpty(), "found public setters " + setters);
        });
        test("no shared mutable static state", () -> {
            List<Field> statics = mutableStaticFields(StepTracker.class);
            isTrue(statics.isEmpty(), "static fields are shared by every tracker: " + statics.stream().map(Field::getName).toList());
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                StepTracker t = new StepTracker(100);
                t.addSteps(-1);
                t.addSteps(60);
                t.summary();
                t.addSteps(60);
                t.steps();
                t.goal();
                t.remaining();
                t.goalReached();
                t.percentComplete();
                t.summary();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }
}
