# Design a Shape Calculator

**Difficulty:** Medium · **Topics:** abstract classes, polymorphism, shared behaviour on the base class

Design a `ShapeCalculator` that stores different kinds of shapes and works with them through **one shared abstraction**. Circles and rectangles use different formulas, but the calculator should be able to ask either shape for its area, perimeter and description **without checking its concrete type**.

The provided `ShapeCalculator` class supports these operations:

| Member | Behaviour |
|---|---|
| `ShapeCalculator()` | Creates a calculator holding no shapes. |
| `int addCircle(double radius)` | Adds a circle and returns the index it was stored at. |
| `int addRectangle(double width, double height)` | Adds a rectangle and returns the index it was stored at. |
| `double area(int index)` | Returns the area of the shape at `index`: `pi * radius * radius` for a circle, `width * height` for a rectangle. |
| `double perimeter(int index)` | Returns the perimeter of the shape at `index`: `2 * pi * radius` for a circle, `2 * (width + height)` for a rectangle. |
| `String describe(int index)` | Returns `"Shape: <name>, Area: <area>, Perimeter: <perimeter>"`. The name is `Circle` or `Rectangle`, and both measurements display **exactly two decimal places**. |
| `double totalArea()` | Returns the sum of every shape's **full-precision** area. Do not round individual areas before adding them. |

Indices are assigned in insertion order starting at 0. Store **shape objects**, not separate type labels and dimensions. Adding another shape type later must not require changing the existing `describe` or `totalArea` logic.

**Your task** is to implement the `Shape` abstraction and the concrete `Circle` and `Rectangle` classes it depends on. Do not modify the provided `ShapeCalculator`. Keep every geometry formula inside its own shape.

## Examples

### Example 1
```
Input:
operations = ["ShapeCalculator","addCircle","addRectangle","describe","describe","totalArea"]
args       = [[],[5],[4,6],[0],[1],[]]

Output:
[null,0,1,
 "Shape: Circle, Area: 78.54, Perimeter: 31.42",
 "Shape: Rectangle, Area: 24.00, Perimeter: 20.00",
 102.53981633974483]
```
**Explanation:** The circle is stored at index 0 and the rectangle at index 1. Their descriptions format area and perimeter to two decimal places. `totalArea()` adds the **unrounded** areas, so it returns 78.53981633974483 + 24 = 102.53981633974483.

### Example 2
```
Input:
operations = ["ShapeCalculator","addRectangle","area","perimeter","totalArea"]
args       = [[],[3,3],[0],[0],[]]

Output:
[null,0,9.0,12.0,9.0]
```
**Explanation:** A 3 × 3 rectangle has an area of 9.0 and a perimeter of 12.0. Because it is the only stored shape, the total area is also 9.0.

## Constraints
- `0 < radius, width, height <= 1000`
- `index` always refers to a shape that has been added.
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Abstraction** | There is a shape abstraction (abstract class or interface) declaring `area` and `perimeter`, with a concrete circle and rectangle implementing them. | (heavily) The calculator branches on a stored type tag, or uses an `if`/`switch` over shape kind instead of delegating to the shape. |
| **Shared behaviour placement** | The `describe` sentence is written **once** on the abstraction and reused by every shape, not duplicated per shape or assembled inside the calculator. | Adding a third shape would require editing existing `describe` logic. |
| **Structure and naming** | The calculator stores shapes rather than raw dimensions, names are descriptive, and there's no dead code. | There are parallel arrays of radii and widths, it prints to stdout, or geometry constants are duplicated across methods. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Define an abstract Shape class that stores its name, declares area()
// and perimeter(), and implements describe() once for every shape.
//
// Implement Circle and Rectangle as concrete Shape subclasses.
// ShapeCalculator is provided. Do not modify it.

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

/**
 * Your ShapeCalculator object will be instantiated and called as such:
 * ShapeCalculator obj = new ShapeCalculator();
 * int param_1 = obj.addCircle(radius);
 * int param_2 = obj.addRectangle(width, height);
 * double param_3 = obj.area(index);
 * double param_4 = obj.perimeter(index);
 * String param_5 = obj.describe(index);
 * double param_6 = obj.totalArea();
 */
```

---
## Check your answer
Put your code in [`code/ShapeCalculator.java`](code/ShapeCalculator.java). Keep its first lines, `package shapecalculator.code;` and the `java.util` imports that the judge adds for you, and write `Shape`, `Circle` and `Rectangle` above `ShapeCalculator` in the same file. Then run:
```bash
practice/test.sh shapecalculator
```
Try it yourself first, then compare with the [solution](Solution.md).
