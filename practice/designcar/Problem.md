# Design Car

**Difficulty:** Easy · **Topics:** class & object, constructors, object state

Design a `Car` class that remembers both its identity and its current speed as it is driven. The **brand** and **model** stay the same for the lifetime of the object, while the **speed** changes after every acceleration or braking operation.

## Implement the `Car` class
| Member | Behaviour |
|---|---|
| `Car(String brand, String model)` | Creates a car with the given brand and model. Every new car starts at **0 km/h**. |
| `int accelerate(int amount)` | Increases the current speed by `amount`, stores the result, and returns the new speed. |
| `int brake(int amount)` | Decreases the current speed by `amount`, stores the result, and returns the new speed. If braking would make the speed negative, sets it to **0** instead. |
| `int getSpeed()` | Returns the car's current speed without changing it. |
| `String describe()` | Returns the latest state in the exact format `"<brand> <model> at <speed> km/h"`. |

All method calls operate on the **same object**. For example, accelerating by 20 and then by 15 produces a speed of 35, not 15. Braking by more than 35 then brings the car to a stop at 0.

## Examples

### Example 1
```
Input:
operations = ["Car","describe","accelerate","getSpeed","describe"]
args       = [["Toyota","Corolla"],[],[20],[],[]]

Output:
[null,"Toyota Corolla at 0 km/h",20,20,"Toyota Corolla at 20 km/h"]
```
**Explanation:** A new car is standing still, so it describes itself at 0 km/h. After accelerating by 20 it holds that speed and reports it.

### Example 2
```
Input:
operations = ["Car","accelerate","accelerate","brake","getSpeed","describe"]
args       = [["Ford","Mustang"],[40],[30],[25],[],[]]

Output:
[null,40,70,45,45,"Ford Mustang at 45 km/h"]
```
**Explanation:** Speeding up twice adds to what was already there, reaching 70, and braking by 25 brings it down to 45.

## Constraints
- `1 <= brand.length, model.length <= 20`
- `0 <= amount <= 100`
- At most 100 calls in total are made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Fields and constructor** | `brand`, `model` and `speed` are fields on the class, the constructor stores the two it is given, and `speed` starts at zero without being passed in. | `speed` is a parameter of the constructor, or a value the class needs is passed into every method instead of being held. |
| **Methods change the object's own state** | `accelerate` and `brake` adjust the car's own `speed` field and return the new value, so the car remembers what happened between calls. | (heavily) `accelerate` replaces the speed instead of adding to it, or a method computes a number without storing it. |
| **Structure and naming** | Braking below zero leaves the speed at zero, and `describe` reads the current values rather than a copy made earlier. | The description is built from stale values, or is printed to stdout. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
// Implement class Car

class Car {
    public Car(String brand, String model) {

    }

    public int accelerate(int amount) {

    }

    public int brake(int amount) {

    }

    public int getSpeed() {

    }

    public String describe() {

    }

}

/**
 * Your Car object will be instantiated and called as such:
 * Car obj = new Car(brand, model);
 * int param_1 = obj.accelerate(amount);
 * int param_2 = obj.brake(amount);
 * int param_3 = obj.getSpeed();
 * String param_4 = obj.describe();
 */
```

---
## Check your answer
Put your code in [`code/Car.java`](code/Car.java) (keep its `package designcar.code;` line), then run:
```bash
practice/test.sh designcar
```
Try it yourself first, then compare with the [solution](Solution.md).
