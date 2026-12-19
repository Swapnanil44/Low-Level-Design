# Design Car: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
A `Car` combines two kinds of information. Its **brand** and **model** tell us *which* car it is, while its **speed** tells us what the car is doing *right now*. The brand and model stay fixed, but the speed changes as methods are called.

Every new car begins at rest, so `speed` starts at `0` inside the constructor. It is **not** a constructor argument, because callers don't get to choose a different starting speed.

The methods also fall into two groups. `accelerate` and `brake` **change** the car's state, while `getSpeed` and `describe` only **report** it.

| Member | Responsibility |
|---|---|
| `brand`, `model` | Store the car's identity |
| `speed` | Store the current speed between calls |
| `accelerate`, `brake` | Update the speed and return its new value |
| `getSpeed`, `describe` | Read the current state without changing it |

The class has one important **invariant**: `speed` can reach zero, but it must never become negative.

## Tracking the current speed
The word *current* is the key to the problem. Each operation starts from the speed the previous operation left behind, updates it, and stores the result for the next call.

Consider this short drive:

| Step | Calculation | New speed |
|---|---|---|
| New car | Starts at rest | 0 |
| `accelerate(40)` | 0 + 40 | 40 |
| `accelerate(30)` | 40 + 30 | 70 |
| `brake(25)` | 70 - 25 | 45 |
| `brake(100)` | Would be negative, so stop at zero | 0 |

The second acceleration must produce **70, not 30**. Writing `speed = amount` would appear to work on the first call, but it throws away the speed the object had already remembered.

Braking follows the same stateful pattern with one extra boundary rule: subtract the amount, and if the result would fall below zero, keep the speed at `0`. In other words, the new speed is `max(0, speed - amount)`.

## Class diagram
```mermaid
classDiagram
    class Car {
        -String brand
        -String model
        -int speed
        +Car(String brand, String model)
        +accelerate(int amount) int
        +brake(int amount) int
        +getSpeed() int
        +describe() String
    }
```

## Writing the class
- **Constructor:** stores `brand` and `model`, then sets `speed` to `0`. The identity fields are `final`, because they never change. `speed` stays mutable because it represents the car's changing state.
- **All three fields are `private`.** Callers can change the speed only through `accelerate` and `brake`, so the class enforces the zero-speed boundary in **one place** instead of relying on every caller to remember it.
- **`accelerate`** adds the amount to the stored speed and returns the updated value. The assignment is essential: computing `speed + amount` without storing it would make the car forget the change as soon as the method returns.
- **`brake`** subtracts from the stored speed, then clamps a negative result back to zero. It returns the value that was actually stored, so braking by more than the current speed correctly reports `0`.
- **`getSpeed` and `describe` are read-only.** `getSpeed` returns the field directly, and `describe` builds its sentence from the current field values **every time** it is called. That keeps the description in sync after every acceleration or braking operation.

## Code
[`code/Car.java`](code/Car.java) (the `package designcar.code;` line is left out here, as in the judge's form)
```java
class Car {
    private final String brand;
    private final String model;
    private int speed;

    public Car(String brand, String model) {
        this.brand = brand;
        this.model = model;
        this.speed = 0;
    }

    public int accelerate(int amount) {
        speed += amount;
        return speed;
    }

    public int brake(int amount) {
        speed -= amount;
        if (speed < 0) {
            speed = 0;
        }
        return speed;
    }

    public int getSpeed() {
        return speed;
    }

    public String describe() {
        return brand + " " + model + " at " + speed + " km/h";
    }
}
```

## Test it
[`code/CarTest.java`](code/CarTest.java) replays both examples, the edge cases (braking below zero, amounts of 0, two independent cars) and the design rules from the grading criteria:
```bash
practice/test.sh designcar
```
