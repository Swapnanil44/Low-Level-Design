package shapecalculator.code;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import static testkit.Check.*;

/** Self-check for Design a Shape Calculator. Run from anywhere:  practice/test.sh shapecalculator */
public class ShapeCalculatorTest {
    public static void main(String[] args) {
        System.out.println("Design a Shape Calculator");

        section("Examples from the problem");
        test("Example 1: a circle and a rectangle", () -> {
            ShapeCalculator calc = new ShapeCalculator();
            eq(0, calc.addCircle(5));
            eq(1, calc.addRectangle(4, 6));
            eq("Shape: Circle, Area: 78.54, Perimeter: 31.42", calc.describe(0));
            eq("Shape: Rectangle, Area: 24.00, Perimeter: 20.00", calc.describe(1));
            near(102.53981633974483, calc.totalArea());
        });
        test("Example 2: a 3 x 3 rectangle", () -> {
            ShapeCalculator calc = new ShapeCalculator();
            eq(0, calc.addRectangle(3, 3));
            near(9.0, calc.area(0));
            near(12.0, calc.perimeter(0));
            near(9.0, calc.totalArea());
        });

        section("Each shape on its own");
        test("Circle: area is pi * r * r, perimeter is 2 * pi * r", () -> {
            Circle c = new Circle(2);
            near(Math.PI * 4, c.area());
            near(Math.PI * 4, c.perimeter());
            Circle unit = new Circle(1);
            near(Math.PI, unit.area());
            near(2 * Math.PI, unit.perimeter());
        });
        test("Rectangle: area is w * h, perimeter is 2 * (w + h)", () -> {
            Rectangle r = new Rectangle(2.5, 4);
            near(10.0, r.area());
            near(13.0, r.perimeter());
        });
        test("Rectangle keeps width and height apart (7 x 2 is not 2 x 7 squared)", () -> {
            Rectangle r = new Rectangle(7, 2);
            near(14.0, r.area());
            near(18.0, r.perimeter());
        });
        test("describe works on a shape directly", () -> {
            eq("Shape: Circle, Area: 3.14, Perimeter: 6.28", new Circle(1).describe());
            eq("Shape: Rectangle, Area: 10.00, Perimeter: 13.00", new Rectangle(2.5, 4).describe());
        });

        section("Calculator");
        test("indices follow insertion order across both kinds", () -> {
            ShapeCalculator calc = new ShapeCalculator();
            eq(0, calc.addRectangle(1, 1));
            eq(1, calc.addCircle(1));
            eq(2, calc.addRectangle(2, 3));
            eq(3, calc.addCircle(2));
            near(6.0, calc.area(2));
            near(4 * Math.PI, calc.perimeter(3));
        });
        test("an empty calculator has a total area of 0", () -> {
            near(0.0, new ShapeCalculator().totalArea());
        });
        test("totalArea adds full-precision areas, not the rounded ones", () -> {
            ShapeCalculator calc = new ShapeCalculator();
            calc.addCircle(1);
            calc.addCircle(1);
            calc.addCircle(1);
            near(3 * Math.PI, calc.totalArea());     // rounding each to 3.14 first gives 9.42
        });
        test("describe rounds to two places: a 1/3 x 1 rectangle shows 0.33 and 2.67", () -> {
            ShapeCalculator calc = new ShapeCalculator();
            calc.addRectangle(1.0 / 3, 1);
            eq("Shape: Rectangle, Area: 0.33, Perimeter: 2.67", calc.describe(0));
        });
        test("large sizes print without thousand separators", () -> {
            ShapeCalculator calc = new ShapeCalculator();
            calc.addRectangle(1000, 1000);
            eq("Shape: Rectangle, Area: 1000000.00, Perimeter: 4000.00", calc.describe(0));
        });
        test("same output on a machine with a German locale", () -> {
            Locale original = Locale.getDefault();
            Locale.setDefault(Locale.GERMANY);
            try {
                ShapeCalculator calc = new ShapeCalculator();
                calc.addCircle(5);
                eq("Shape: Circle, Area: 78.54, Perimeter: 31.42", calc.describe(0));
            } finally {
                Locale.setDefault(original);
            }
        });
        test("two calculators are independent", () -> {
            ShapeCalculator a = new ShapeCalculator();
            ShapeCalculator b = new ShapeCalculator();
            a.addRectangle(2, 2);
            eq(0, b.addRectangle(5, 5));
            near(4.0, a.totalArea());
            near(25.0, b.totalArea());
        });

        section("Design (from the grading criteria)");
        test("Shape is abstract and declares abstract area() and perimeter()", () -> {
            isTrue(Modifier.isAbstract(Shape.class.getModifiers()), "Shape should be abstract");
            for (String name : List.of("area", "perimeter")) {
                Method m = method(Shape.class, name);
                isTrue(m != null && Modifier.isAbstract(m.getModifiers()), "Shape should declare abstract " + name + "()");
            }
        });
        test("Circle and Rectangle are concrete subclasses of Shape", () -> {
            for (Class<?> c : List.of(Circle.class, Rectangle.class)) {
                isTrue(c.getSuperclass() == Shape.class, c.getSimpleName() + " should extend Shape");
                isTrue(!Modifier.isAbstract(c.getModifiers()), c.getSimpleName() + " should be concrete");
            }
        });
        test("describe is written once, on Shape, and not overridden", () -> {
            Method m = method(Shape.class, "describe");
            isTrue(m != null && !Modifier.isAbstract(m.getModifiers()), "Shape should implement describe()");
            isTrue(method(Circle.class, "describe") == null, "Circle should not have its own describe()");
            isTrue(method(Rectangle.class, "describe") == null, "Rectangle should not have its own describe()");
        });
        test("the name is stored once, on Shape", () -> {
            isTrue(instanceFields(Shape.class, String.class).size() == 1, "Shape should hold the name in one String field");
            isTrue(instanceFields(Circle.class, String.class).isEmpty(), "Circle should not store its own name field");
            isTrue(instanceFields(Rectangle.class, String.class).isEmpty(), "Rectangle should not store its own name field");
        });
        test("each shape stores only its own dimensions: Circle 1 double, Rectangle 2", () -> {
            eq(1, instanceFields(Circle.class, double.class).size());
            eq(2, instanceFields(Rectangle.class, double.class).size());
            isTrue(instanceFields(Shape.class, double.class).isEmpty(), "Shape should not hold dimensions");
        });
        test("every field of every shape is private", () -> {
            List<String> open = new ArrayList<>();
            for (Class<?> c : List.of(Shape.class, Circle.class, Rectangle.class)) {
                for (Field f : nonPrivateFields(c)) open.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(open.isEmpty(), "these fields are not private: " + open);
        });
        test("ShapeCalculator is unchanged: it holds only a List of Shape", () -> {
            List<String> fields = new ArrayList<>();
            for (Field f : ShapeCalculator.class.getDeclaredFields()) {
                if (!f.isSynthetic()) fields.add(f.getGenericType().getTypeName().replaceAll("[\\w.]*\\.", "") + " " + f.getName());
            }
            eq(List.of("List<Shape> shapes"), fields);
        });
        test("ShapeCalculator is unchanged: only its six methods", () -> {
            Set<String> methods = new TreeSet<>();
            for (Method m : ShapeCalculator.class.getDeclaredMethods()) {
                if (!m.isSynthetic()) methods.add(m.getName());
            }
            eq(new TreeSet<>(List.of("addCircle", "addRectangle", "area", "describe", "perimeter", "totalArea")), methods);
        });
        test("no shared mutable static state", () -> {
            List<String> statics = new ArrayList<>();
            for (Class<?> c : List.of(Shape.class, Circle.class, Rectangle.class, ShapeCalculator.class)) {
                for (Field f : mutableStaticFields(c)) statics.add(c.getSimpleName() + "." + f.getName());
            }
            isTrue(statics.isEmpty(), "found " + statics);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                ShapeCalculator calc = new ShapeCalculator();
                calc.addCircle(3);
                calc.addRectangle(2, 5);
                calc.area(0);
                calc.perimeter(1);
                calc.describe(0);
                calc.describe(1);
                calc.totalArea();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    /** The no-argument method with this name declared directly on the class, or null. */
    private static Method method(Class<?> c, String name) {
        for (Method m : c.getDeclaredMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == 0 && !m.isSynthetic()) return m;
        }
        return null;
    }
}
