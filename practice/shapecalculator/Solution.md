# Design a Shape Calculator: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
The calculator **coordinates** shapes; it should not perform their geometry. A circle knows its radius and its formulas, while a rectangle knows its width, height and formulas. The calculator only needs a common way to ask either object for an area, a perimeter or a description.

A tempting design is to store raw dimensions alongside a type label such as `"circle"` or `"rectangle"`, then use an `if` or `switch` in every calculator method. That works at first, but every new shape forces changes throughout the calculator. It also leaves the formulas far away from the data they use.

The better boundary is a **`Shape` abstraction**. Each concrete shape owns its dimensions and geometry, while the calculator stores and uses all shapes through the same contract. With that design, `totalArea` can simply ask every shape for its area, regardless of how that area is calculated.

## One abstraction, different formulas
Put the **varying formulas** in the concrete shapes and the **shared behaviour** in the abstraction above them:

```mermaid
classDiagram
    class Shape {
        <<abstract>>
        -String name
        #Shape(String name)
        +area()* double
        +perimeter()* double
        +describe() String
    }
    class Circle {
        -double radius
        +area() double
        +perimeter() double
    }
    class Rectangle {
        -double width
        -double height
        +area() double
        +perimeter() double
    }
    class ShapeCalculator {
        -List~Shape~ shapes
        +addCircle(double radius) int
        +addRectangle(double width, double height) int
        +area(int index) double
        +perimeter(int index) double
        +describe(int index) String
        +totalArea() double
    }
    Shape <|-- Circle
    Shape <|-- Rectangle
    ShapeCalculator o-- "*" Shape : shapes
```

`Shape` declares `area` and `perimeter` because every shape supports them, but there is no universal formula it could provide. `Circle` and `Rectangle` supply their own:

| Shape | Stores | Area | Perimeter |
|---|---|---|---|
| `Circle` | radius | `pi * r * r` | `2 * pi * r` |
| `Rectangle` | width and height | `w * h` | `2 * (w + h)` |

The **description format, however, is shared**. It belongs in one implementation on the abstraction, not copied into both concrete classes or assembled by the calculator. That shared method calls `area()` and `perimeter()`, and polymorphism makes those calls reach the correct concrete formulas. (This is the Template Method pattern: the base class fixes the steps, subclasses fill in the parts that vary.)

The calculator can now hold `Shape` values and never ask which concrete type it is using.

## Designing the types
The design has four types: the `Shape` abstraction, two concrete shapes, and the calculator that coordinates them.

- **`Shape`** stores the display name and declares the two measurements as `abstract`. Its shared `describe` method formats the name together with the results of `area()` and `perimeter()`. Because those calls are polymorphic, one method body works for every current and future shape. Its constructor is `protected`: only subclasses call it.
- **`Circle` and `Rectangle`** each store only the dimensions their formulas need. Neither knows about the calculator or the other shape. This keeps the geometry close to the data it uses.
- **`ShapeCalculator`** stores a single list of `Shape` objects. The two `add` methods create concrete objects because the caller explicitly asked for a particular shape. After that, every operation delegates through the abstraction:
  - `area`, `perimeter` and `describe` forward to the shape at the requested index.
  - `totalArea` walks the list and sums each shape's area.

Adding a triangle would need a new `Triangle` class and an `addTriangle` method, but **no new branch** in any existing query method.

**Display precision is not calculation precision.** `describe` shows two decimal places, but the shapes always return full-precision values, and `totalArea` sums those originals, not the rounded text. In the first example the exact total is 102.53981633974483, even though the displayed circle area is 78.54.

`String.format` follows the machine's locale, so `describe` passes `Locale.US` to keep the decimal separator a `.` (a German machine would otherwise print `78,54`).

## Code
[`code/ShapeCalculator.java`](code/ShapeCalculator.java) (the `package` and `import` lines are left out here, as in the judge's form)
```java
abstract class Shape {
    private final String name;

    protected Shape(String name) {
        this.name = name;
    }

    public abstract double area();

    public abstract double perimeter();

    public String describe() {
        return String.format(java.util.Locale.US,
            "Shape: %s, Area: %.2f, Perimeter: %.2f", name, area(), perimeter());
    }
}

class Circle extends Shape {
    private final double radius;

    Circle(double radius) {
        super("Circle");
        this.radius = radius;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }

    @Override
    public double perimeter() {
        return 2 * Math.PI * radius;
    }
}

class Rectangle extends Shape {
    private final double width;
    private final double height;

    Rectangle(double width, double height) {
        super("Rectangle");
        this.width = width;
        this.height = height;
    }

    @Override
    public double area() {
        return width * height;
    }

    @Override
    public double perimeter() {
        return 2 * (width + height);
    }
}

class ShapeCalculator {
    private final List<Shape> shapes = new ArrayList<>();

    public ShapeCalculator() {
    }

    public int addCircle(double radius) {
        shapes.add(new Circle(radius));
        return shapes.size() - 1;
    }

    public int addRectangle(double width, double height) {
        shapes.add(new Rectangle(width, height));
        return shapes.size() - 1;
    }

    public double area(int index) {
        return shapes.get(index).area();
    }

    public double perimeter(int index) {
        return shapes.get(index).perimeter();
    }

    public String describe(int index) {
        return shapes.get(index).describe();
    }

    public double totalArea() {
        double sum = 0;
        for (Shape shape : shapes) {
            sum += shape.area();
        }
        return sum;
    }
}
```

## Test it
[`code/ShapeCalculatorTest.java`](code/ShapeCalculatorTest.java) replays both examples, each shape's formulas on their own, index order, full-precision totals, formatting (including on a machine with a German locale), and the design rules from the grading criteria:
```bash
practice/test.sh shapecalculator
```
