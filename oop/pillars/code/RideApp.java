package pillars.code;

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


        System.out.println("--- Ride 1: bike, paid by wallet ---");
        Ride r1 = new Ride("Asha", home, office);
        r1.accept(bike);
        r1.start();
        r1.complete(wallet);

        System.out.println("--- Ride 2: car, paid by wallet ---");
        Ride r2 = new Ride("Asha", office, mall);
        r2.accept(car);
        r2.start();
        r2.complete(wallet);

        System.out.println("--- Ride 3: luxury, wallet fails, card works ---");
        Ride r3 = new Ride("Asha", mall, airport);
        r3.accept(luxury);
        r3.start();
        if (!r3.complete(wallet)) {
            r3.complete(card);                           // same call, different object
        }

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
    }
}
