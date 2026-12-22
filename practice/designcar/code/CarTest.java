package designcar.code;

import java.lang.reflect.Field;
import java.util.List;

import static testkit.Check.*;

/** Self-check for Design Car. Run from practice/:  ./test.sh designcar */
public class CarTest {
    public static void main(String[] args) {
        System.out.println("Design Car");

        section("Examples from the problem");
        test("Example 1: Toyota Corolla", () -> {
            Car car = new Car("Toyota", "Corolla");
            eq("Toyota Corolla at 0 km/h", car.describe());
            eq(20, car.accelerate(20));
            eq(20, car.getSpeed());
            eq("Toyota Corolla at 20 km/h", car.describe());
        });
        test("Example 2: Ford Mustang", () -> {
            Car car = new Car("Ford", "Mustang");
            eq(40, car.accelerate(40));
            eq(70, car.accelerate(30));
            eq(45, car.brake(25));
            eq(45, car.getSpeed());
            eq("Ford Mustang at 45 km/h", car.describe());
        });

        section("Behaviour");
        test("a new car starts at 0 km/h", () -> {
            eq(0, new Car("Tata", "Nexon").getSpeed());
        });
        test("accelerate adds to the current speed (20 then 15 gives 35)", () -> {
            Car car = new Car("Tata", "Nexon");
            car.accelerate(20);
            eq(35, car.accelerate(15));
            eq(35, car.getSpeed());
        });
        test("brake subtracts from the current speed", () -> {
            Car car = new Car("Tata", "Nexon");
            car.accelerate(50);
            eq(30, car.brake(20));
            eq(30, car.getSpeed());
        });
        test("braking by more than the speed stops at 0, never negative", () -> {
            Car car = new Car("Tata", "Nexon");
            car.accelerate(35);
            eq(0, car.brake(100));
            eq(0, car.getSpeed());
            eq("Tata Nexon at 0 km/h", car.describe());
        });
        test("braking a stopped car keeps it at 0", () -> {
            Car car = new Car("Tata", "Nexon");
            eq(0, car.brake(10));
            eq(10, car.accelerate(10));   // the clamp left 0, not -10
        });
        test("braking by exactly the speed gives 0", () -> {
            Car car = new Car("Tata", "Nexon");
            car.accelerate(40);
            eq(0, car.brake(40));
        });
        test("accelerate(0) and brake(0) change nothing", () -> {
            Car car = new Car("Tata", "Nexon");
            car.accelerate(25);
            eq(25, car.accelerate(0));
            eq(25, car.brake(0));
        });
        test("getSpeed only reads: calling it twice gives the same answer", () -> {
            Car car = new Car("Tata", "Nexon");
            car.accelerate(15);
            eq(15, car.getSpeed());
            eq(15, car.getSpeed());
        });
        test("describe always uses the latest speed, never a stale copy", () -> {
            Car car = new Car("Maruti", "Swift");
            eq("Maruti Swift at 0 km/h", car.describe());
            car.accelerate(60);
            eq("Maruti Swift at 60 km/h", car.describe());
            car.brake(15);
            eq("Maruti Swift at 45 km/h", car.describe());
        });
        test("two cars keep their own speed", () -> {
            Car a = new Car("Toyota", "Corolla");
            Car b = new Car("Ford", "Mustang");
            a.accelerate(30);
            b.accelerate(80);
            eq(30, a.getSpeed());
            eq(80, b.getSpeed());
            eq("Toyota Corolla at 30 km/h", a.describe());
        });

        section("Design (from the grading criteria)");
        test("the only constructor is Car(String brand, String model): speed is not a parameter", () -> {
            onlyConstructor(Car.class, String.class, String.class);
        });
        test("speed is held in one private instance int field", () -> {
            List<Field> ints = instanceFields(Car.class, int.class);
            isTrue(ints.size() == 1, "expected 1 int instance field, found " + names(ints));
            isTrue(isPrivate(ints.get(0)), "field '" + ints.get(0).getName() + "' should be private");
        });
        test("brand and model are held in two private instance String fields", () -> {
            List<Field> strings = instanceFields(Car.class, String.class);
            isTrue(strings.size() == 2, "expected 2 String instance fields, found " + names(strings));
            for (Field f : strings) {
                isTrue(isPrivate(f), "field '" + f.getName() + "' should be private");
            }
        });
        test("no shared mutable static state", () -> {
            List<Field> statics = mutableStaticFields(Car.class);
            isTrue(statics.isEmpty(), "static fields are shared by every car: " + names(statics));
        });
        test("speed changes only through accelerate and brake: no public setters", () -> {
            List<String> setters = publicMethodsStartingWith(Car.class, "set");
            isTrue(setters.isEmpty(), "found public setters " + setters);
        });
        test("methods return their results instead of printing them", () -> {
            String printed = captureStdout(() -> {
                Car car = new Car("Toyota", "Corolla");
                car.accelerate(20);
                car.brake(5);
                car.getSpeed();
                car.describe();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    private static String names(List<Field> fields) {
        return fields.stream().map(Field::getName).toList().toString();
    }
}
