# Law of Demeter (Principle of Least Knowledge)

In this lesson, we'll explore the **Law of Demeter**, also known as the **Principle of Least Knowledge**, an important principle of object-oriented design.

We'll understand what it means, why excessive dependencies between objects create problems, how to design systems with better encapsulation and lower coupling, and how to apply this principle effectively in low-level design interviews.

---

## 1. Understanding the Problem
Imagine you're designing a movie ticket booking system. The system allows users to browse movies, select shows, reserve seats, and book tickets.

Now, suppose we have a `BookingService` responsible for coordinating the booking process. When a user selects a seat, the service needs to check whether that seat is available before reserving it.

One approach is to let `BookingService` access the `Show` object, retrieve its `SeatInventory`, find the selected `Seat`, and then check its availability. If the seat is available, `BookingService` directly updates its reservation status.

```java
class BookingService {
    public void bookSeat(Show show, String seatId) {
        SeatInventory inventory = show.getSeatInventory();
        Seat seat = inventory.getSeat(seatId);
        if (!seat.isAvailable()) {
            throw new IllegalStateException("seat " + seatId + " is not available");
        }
        // BookingService changes the seat's reservation status itself
        seat.markReserved();
    }
}
```

At first, this approach might seem reasonable. But notice what's happening.

`BookingService` needs to know that:

- A `Show` contains a `SeatInventory`.
- `SeatInventory` manages `Seat` objects.
- Each `Seat` maintains its own reservation status.

It depends on the internal structure of several other objects.

What happens if we change how seats are managed? Perhaps we replace the collection of `Seat` objects with a more efficient reservation data structure. Now, `BookingService` might also need to change, even though its responsibility hasn't changed.

This is the kind of unnecessary coupling that the Law of Demeter helps us avoid.

## 2. What Is the Law of Demeter?
The Law of Demeter was developed during the Demeter Project at Northeastern University in the late 1980s. It's also called the **Principle of Least Knowledge**.

The central idea is simple: **An object should have limited knowledge about other objects and interact primarily with its immediate collaborators.**

This is often summarized as **"Only talk to your immediate friends."**

In object-oriented programming, objects collaborate by calling methods on one another. But an object shouldn't need to navigate through several other objects just to perform an operation.

Instead, it should interact with an appropriate object that exposes the required behavior. This reduces dependencies on internal implementation details and allows different parts of the system to evolve more independently.

## 3. Method Chaining and Train Wrecks
In our booking system, the `BookingService` retrieves the seat inventory from the show, retrieves a particular seat, and checks whether it's available.

Now, imagine we also need to reserve that seat. `BookingService` might retrieve the same objects again and call a method to mark the seat as reserved.

This style of navigating through multiple objects is sometimes called a **train wreck**.

The problem is that `BookingService` becomes tightly coupled to the internal structure of `Show` and `SeatInventory`. If that structure changes, we may also need to update `BookingService`.

```mermaid
classDiagram
    class BookingService {
        +bookSeat(show, seatId) void
    }
    class Show {
        -seatInventory: SeatInventory
        +getSeatInventory() SeatInventory
    }
    class SeatInventory {
        -seats: Map~String, Seat~
        +getSeat(seatId) Seat
    }
    class Seat {
        -reserved: boolean
        +isAvailable() boolean
        +markReserved() void
    }
    BookingService ..> Show
    BookingService ..> SeatInventory
    BookingService ..> Seat
    Show --> SeatInventory
    SeatInventory --> "*" Seat
```

It also exposes internal details and allows `BookingService` to modify state that should ideally be managed by the component responsible for seat reservations.

## 4. Applying the Law of Demeter to Our Design
How can we improve this design?

Instead of letting `BookingService` navigate through the internal objects, we can expose a meaningful operation on `Show`. For example, we can define a method called `reserveSeats` that accepts the selected seat IDs.

Now, `BookingService` simply calls `show.reserveSeats(seatIds)`.

- The `Show` object can delegate the actual reservation to its `SeatInventory`.
- `SeatInventory` checks whether the requested seats are available and reserves them according to the system's concurrency rules.
- If any seat is unavailable, the operation returns an appropriate failure.

```mermaid
classDiagram
    class BookingService {
        +bookSeats(show, seatIds) Booking
    }
    class Show {
        -seatInventory: SeatInventory
        +reserveSeats(seatIds) boolean
    }
    class SeatInventory {
        -seats: Map~String, Seat~
        +reserve(seatIds) boolean
    }
    class Seat {
        -reserved: boolean
        +isAvailable() boolean
        +markReserved() void
    }
    BookingService ..> Show
    Show --> SeatInventory
    SeatInventory --> "*" Seat
```

### `Booking.java`
```java
import java.util.List;

class Booking {
    private final Show show;
    private final List<String> seatIds;

    public Booking(Show show, List<String> seatIds) {
        this.show = show;
        this.seatIds = seatIds;
    }

    public String describe() {
        return String.join(", ", seatIds) + " for " + show.getMovie();
    }
}
```

### `BookingService.java`
```java
import java.util.List;

class BookingService {
    public Booking bookSeats(Show show, List<String> seatIds) {
        // One call on Show; no reaching into SeatInventory or Seat
        if (!show.reserveSeats(seatIds)) {
            throw new IllegalStateException("seats not available");
        }
        return new Booking(show, seatIds);
    }
}
```

### `Main.java`
```java
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Show show = new Show("Inception", List.of("A7", "A8", "A9"));
        BookingService service = new BookingService();

        attempt(service, show, List.of("A7", "A8"));
        attempt(service, show, List.of("A8", "A9"));
        attempt(service, show, List.of("A9"));
    }

    private static void attempt(BookingService service, Show show, List<String> seatIds) {
        try {
            Booking booking = service.bookSeats(show, seatIds);
            System.out.println("Booked " + booking.describe());
        } catch (IllegalStateException e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }
}
```

### `Seat.java`
```java
class Seat {
    private final String id;
    private boolean reserved;

    public Seat(String id) {
        this.id = id;
        this.reserved = false;
    }

    public String getId() {
        return id;
    }

    public boolean isAvailable() {
        return !reserved;
    }

    public void markReserved() {
        reserved = true;
    }
}
```

### `SeatInventory.java`
```java
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class SeatInventory {
    private final Map<String, Seat> seats = new HashMap<>();

    public SeatInventory(List<String> seatIds) {
        for (String id : seatIds) {
            seats.put(id, new Seat(id));
        }
    }

    // synchronized: two bookings can't reserve the same seat at the same time
    public synchronized boolean reserve(List<String> seatIds) {
        // Check every seat first, so a failed request reserves nothing
        for (String id : seatIds) {
            Seat seat = seats.get(id);
            if (seat == null || !seat.isAvailable()) {
                return false;
            }
        }
        for (String id : seatIds) {
            seats.get(id).markReserved();
        }
        return true;
    }
}
```

### `Show.java`
```java
import java.util.List;

class Show {
    private final String movie;
    private final SeatInventory seatInventory;

    public Show(String movie, List<String> seatIds) {
        this.movie = movie;
        this.seatInventory = new SeatInventory(seatIds);
    }

    public String getMovie() {
        return movie;
    }

    public boolean reserveSeats(List<String> seatIds) {
        return seatInventory.reserve(seatIds);
    }
}
```

**Output**
```
Booked A7, A8 for Inception
Booking failed: seats not available
Booked A9 for Inception
```

`BookingService` no longer needs to know how seats are stored, retrieved, or updated. It only needs to know that `Show` supports a seat reservation operation.

## 5. Which Objects Should a Method Talk To?
The Law of Demeter provides a useful guideline for deciding which objects a method should interact with.

In its commonly used object-oriented form, a method should generally call methods on:

- Its own object.
- Objects passed as parameters.
- Objects stored directly as its fields.
- Objects created within the method.

These are considered its **immediate collaborators**.

For example, suppose `BookingService` has a `PaymentService` field. Calling a method on `PaymentService` follows the principle because it's a direct collaborator.

Similarly, if a method receives a `Booking` object as a parameter, it can call methods on that object. However, if it retrieves another object from `Booking` and then calls methods on that object, it starts depending on the internal structure of `Booking`.

```java
class BookingService {
    private final PaymentService payments;

    public BookingService(PaymentService payments) {
        this.payments = payments;
    }

    public Ticket confirm(Booking booking) {
        // Its own object
        validate(booking);

        // An object stored directly as a field
        payments.charge(booking.getAmount());

        // An object passed as a parameter
        booking.confirm();

        // An object created within the method
        Ticket ticket = new Ticket(booking);
        ticket.send();
        return ticket;
    }

    private void validate(Booking booking) {
        if (booking.getSeatIds().isEmpty()) {
            throw new IllegalArgumentException("no seats selected");
        }
    }

    // Avoid: reaching through Booking into the internals of its Show
    // booking.getShow().getSeatInventory().getSeat(seatId).markReserved();
}
```

The goal is to keep interactions focused on direct collaborators and avoid unnecessary dependencies on the internal details of other objects.

## 6. Benefits of the Law of Demeter
Following the Law of Demeter offers several benefits.

- **It reduces coupling.** Classes depend on the public behavior of their collaborators rather than their internal object structures.
- **It improves encapsulation.** Objects can manage their internal state and enforce their own business rules.
- **It improves maintainability.** For example, if we change how `SeatInventory` stores reservations, `BookingService` doesn't necessarily need to change.
- **It can simplify testing.** We can test `BookingService` through the behavior exposed by `Show` rather than configuring or mocking several layers of internal objects.

Overall, the principle helps us build systems where changes in one component are less likely to affect unrelated components.

## 7. When Not to Apply It Too Strictly
Although the Law of Demeter is useful, following it too strictly can introduce unnecessary complexity.

The key is to understand whether the calling code depends on internal implementation details that should ideally remain hidden.

We should also avoid creating too many wrapper methods that simply forward calls to other objects without adding meaningful value.

For example, adding multiple methods to `Booking` just to expose every property of its associated `Show` would unnecessarily complicate the `Booking` interface.

```java
class Booking {
    private final Show show;

    public Booking(Show show) {
        this.show = show;
    }

    // Each method only forwards one of Show's properties
    public String getShowMovie() {
        return show.getMovie();
    }

    public String getShowScreen() {
        return show.getScreen();
    }

    public String getShowLanguage() {
        return show.getLanguage();
    }

    public LocalDateTime getShowStartTime() {
        return show.getStartTime();
    }
}
```

Instead, introduce methods that represent meaningful behavior or expose information that the object is naturally responsible for providing.

```java
class Booking {
    private final Show show;
    private final List<String> seatIds;
    private final double pricePerSeat;
    private boolean confirmed;

    public Booking(Show show, List<String> seatIds, double pricePerSeat) {
        this.show = show;
        this.seatIds = seatIds;
        this.pricePerSeat = pricePerSeat;
        this.confirmed = false;
    }

    // Information that a booking is responsible for providing
    public double getTotalPrice() {
        return pricePerSeat * seatIds.size();
    }

    // Behavior that a booking is responsible for
    public void confirm() {
        confirmed = true;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
```

## 8. Law of Demeter in Low-Level Design Interviews
The Law of Demeter is an important principle to keep in mind during low-level design interviews, especially when designing systems where multiple objects interact with one another.

For example, in a parking lot system, a `ParkingService` shouldn't need to navigate through a `ParkingFloor` to access a `ParkingSpot` and directly change its availability status.

Instead, `ParkingFloor` can expose methods like `assignSpot()` and `releaseSpot()` to manage its parking spots and enforce the necessary rules.

```mermaid
classDiagram
    class ParkingService {
        -floor: ParkingFloor
        +park(vehicle) ParkingSpot
    }
    class ParkingFloor {
        -spots: List~ParkingSpot~
        +assignSpot(vehicle) ParkingSpot
        +releaseSpot(spotId) void
    }
    class ParkingSpot {
        -available: boolean
        +occupy(vehicle) void
        +vacate() void
    }
    ParkingService --> ParkingFloor
    ParkingFloor --> "*" ParkingSpot
```

This keeps responsibilities clearly defined and reduces unnecessary dependencies between classes.

However, avoid introducing additional methods or abstractions just to follow the principle. Apply it when it genuinely improves the clarity, maintainability, or flexibility of your design.

---

## Key Takeaways
- The Law of Demeter encourages objects to interact primarily with their immediate collaborators rather than depending on the internal structure of other objects.
- It's also known as the Principle of Least Knowledge.
- By following this principle, we can reduce coupling, improve encapsulation, and make systems easier to modify and maintain.
- A useful approach is to expose meaningful operations instead of repeatedly navigating through chains of objects.
