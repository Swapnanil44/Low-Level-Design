# 5. Putting It Together: `RideApp.java`

[← 4. Polymorphism](04-polymorphism.md) · [Overview](../README.md) · **Next:** [6. How the pillars connect →](06-how-the-pillars-connect.md)

---

```java
import java.util.List;

public class RideApp {
    public static void main(String[] args) {
        Location home    = new Location("Home", 0, 0);
        Location office  = new Location("Office", 6, 8);
        Location mall    = new Location("Mall", 9, 12);
        Location airport = new Location("Airport", 21, 28);

        // 3. Inheritance: four vehicle types, one shared parent
        Vehicle bike   = new Bike("KA01EX1111", "Ravi");
        Vehicle auto   = new Auto("KA01EX2222", "Meena");
        Vehicle car    = new Car("KA01EX3333", "John", "Swift");
        Vehicle luxury = new LuxuryCar("KA01EX4444", "Arjun", "Mercedes E");
        List<Vehicle> fleet = List.of(bike, auto, car, luxury);

        // 4. Runtime polymorphism: one call, four different answers
        System.out.println("--- Fleet: fare for 10 km ---");
        for (Vehicle v : fleet) {
            System.out.println(v.describe() + " -> " + v.fare(10));
        }

        // 4. Compile-time polymorphism: the overloads of fare()
        System.out.println("--- Overloads on the Car ---");
        System.out.println("fare(10)             = " + car.fare(10));
        System.out.println("fare(10, 5 min wait) = " + car.fare(10, 5));
        System.out.println("fare(home, office)   = " + car.fare(home, office));

        // 4. Downcasting safely: only a Car has a model
        System.out.println("--- Cars only ---");
        for (Vehicle v : fleet) {
            if (v instanceof Car c) {                    // pattern matching (Java 16+)
                System.out.println(c.getRegNumber() + " is a " + c.getModel());
            }
        }

        // 1 + 2 + 4. A day of rides for Asha
        Wallet ashaWallet = new Wallet(300);
        PaymentMethod wallet = new WalletPayment(ashaWallet);
        PaymentMethod card   = new CardPayment("4111222233334444");
        RideHistory history  = new RideHistory();

        System.out.println("--- Ride 1: bike, paid by wallet ---");
        Ride r1 = new Ride("Asha", home, office);
        r1.accept(bike);
        r1.start();
        r1.complete(wallet);
        history.add(r1);

        System.out.println("--- Ride 2: car, paid by wallet ---");
        Ride r2 = new Ride("Asha", office, mall);
        r2.accept(car);
        r2.start();
        r2.complete(wallet);
        history.add(r2);

        System.out.println("--- Ride 3: luxury, wallet fails, card works ---");
        Ride r3 = new Ride("Asha", mall, airport);
        r3.accept(luxury);
        r3.start();
        if (!r3.complete(wallet)) {
            r3.complete(card);                           // same call, different object
        }
        history.add(r3);

        System.out.println("--- Ride 4: cancelled, then misused ---");
        Ride r4 = new Ride("Asha", airport, home);
        r4.accept(auto);
        r4.cancel();
        try {
            r4.start();
        } catch (IllegalStateException e) {
            System.out.println("Blocked: " + e.getMessage());
        }

        System.out.println("--- Ride 5: cash ---");
        Ride r5 = new Ride("Ravi", office, home);
        r5.accept(auto);
        r5.start();
        r5.complete(new CashPayment());

        // 1. Encapsulation: the objects protect themselves
        System.out.println("--- Encapsulation ---");
        try {
            ashaWallet.debit(-500);
        } catch (IllegalArgumentException e) {
            System.out.println("Blocked: " + e.getMessage());
        }
        try {
            history.getRides().clear();
        } catch (UnsupportedOperationException e) {
            System.out.println("Blocked: history is read-only");
        }

        System.out.println("--- Asha's history ---");
        for (Ride ride : history.getRides()) {
            System.out.println(ride);
        }
        System.out.println("Total spent: " + history.totalSpent());
        System.out.println(r4);
    }
}
```

**Expected output** (compare it with your implementation):
```
--- Fleet: fare for 10 km ---
Bike KA01EX1111 (Ravi, 1-seater) -> 100.0
Auto KA01EX2222 (Meena, 3-seater) -> 150.0
Car KA01EX3333 (John, 4-seater) Swift -> 200.0
LuxuryCar KA01EX4444 (Arjun, 4-seater) Mercedes E [luxury] -> 350.0
--- Overloads on the Car ---
fare(10)             = 200.0
fare(10, 5 min wait) = 210.0
fare(home, office)   = 200.0
--- Cars only ---
KA01EX3333 is a Swift
KA01EX4444 is a Mercedes E
--- Ride 1: bike, paid by wallet ---
  WALLET paid 100.0 for R1 (balance 200.0)
--- Ride 2: car, paid by wallet ---
  WALLET paid 125.0 for R2 (balance 75.0)
--- Ride 3: luxury, wallet fails, card works ---
  WALLET declined 650.0 for R3 (balance 75.0)
  CARD **** 4444 charged 650.0 for R3 (TXN5001)
--- Ride 4: cancelled, then misused ---
Blocked: Cannot start ride R4 when it is CANCELLED
--- Ride 5: cash ---
  CASH: driver collects 150.0 for R5
--- Encapsulation ---
Blocked: Debit must be positive
Blocked: history is read-only
--- Asha's history ---
R1 Asha: Home -> Office by Bike, COMPLETED, fare 100.0
R2 Asha: Office -> Mall by Car, COMPLETED, fare 125.0
R3 Asha: Mall -> Airport by LuxuryCar, COMPLETED, fare 650.0
Total spent: 875.0
R4 Asha: Airport -> Home by Auto, CANCELLED, fare 0.0
```
Check the fares by hand: Ride 2 is a car over 5 km, so 50 + 15 × 5 = 125. Ride 3 is a luxury car over 20 km, so 50 + 30 × 20 = 650.

## Practice tasks (try them without looking)
1. **Polymorphism:** add `ElectricCar extends Car` with a rate of 12 per km. Which existing classes do you have to change? (None. Only `RideApp`, to create one.)
2. **Abstraction:** add `UpiPayment(String upiId)` that rejects ids without an `@`. Does `Ride` change?
3. **`@Override`:** in `Bike`, rename `baseFare` to `basefare` and remove `@Override`. What does a 10 km bike ride cost now? Put `@Override` back and read the compiler error.
4. **Encapsulation:** add a `REFUNDED` status that can only be reached from `COMPLETED`, through a `refund(Wallet)` method that puts the fare back. Which class holds all the new rules?
5. **Inheritance trap:** rewrite `RideHistory` as `extends ArrayList<Ride>` and sneak a cancelled ride in with `addAll`. Then switch back to composition.
6. **Immutability:** turn `Location` into a `record`. What changes for callers, and what happens to the expected output? (Hint: a record's `toString()` looks like `Location[name=Home, x=0.0, y=0.0]`, so override it.)
7. **Overload trap:** write `who(Vehicle)` and `who(Car)`, call them with a `Vehicle` variable that holds a `Car`, and predict the output before you run it.

---

**Next:** [6. How the pillars connect →](06-how-the-pillars-connect.md)
