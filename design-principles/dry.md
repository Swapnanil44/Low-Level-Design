# Don't Repeat Yourself (DRY) Principle

In this lesson, we'll explore the **Don't Repeat Yourself** principle, commonly known as **DRY**, one of the fundamental principles of software design.

We'll understand what DRY means, why code duplication creates problems, how to eliminate unnecessary repetition, and how to apply this principle effectively in low-level design interviews.

---

## 1. Understanding the Problem
Imagine you're designing a **movie ticket booking system**.

The cinema allows customers to book seats, either through a clerk at the box office or through a self-service kiosk in the lobby.

```mermaid
flowchart LR
    C["Customer #427"] --> B["BoxOffice<br/>bookAtCounter()"]
    C --> K["SelfServiceKiosk<br/>bookAtKiosk()"]
    B --> S["Seats for the show"]
    K --> S
```

Before issuing a ticket, the system needs to verify a few things:

- The customer's account must be active.
- They must not have exceeded their ticket limit.
- The requested seat must be available.

Now, suppose we implement these validation rules separately in the box office workflow and the kiosk workflow.

```java
class BoxOffice {
    public Ticket bookAtCounter(String customerId, String seatId) {
        Customer customer = customers.find(customerId);
        if (!customer.isActive()) {
            throw new BookingException("inactive");
        }
        if (customer.activeTickets() >= 6) {
            throw new BookingException("limit reached");
        }
        ShowSeat seat = seats.find(seatId);
        if (!seat.isAvailable()) {
            throw new BookingException("not available");
        }
        return tickets.issue(customer, seat);
    }
}

class SelfServiceKiosk {
    // The same rules, copied into a second workflow
    public Ticket bookAtKiosk(String customerId, String seatId) {
        Customer customer = customers.find(customerId);
        if (!customer.isActive()) {
            throw new BookingException("inactive");
        }
        if (customer.activeTickets() >= 6) {
            throw new BookingException("limit reached");
        }
        ShowSeat seat = seats.find(seatId);
        if (!seat.isAvailable()) {
            throw new BookingException("not available");
        }
        return tickets.issue(customer, seat);
    }
}
```

Initially, everything works fine.

But what happens when the cinema changes its ticket limit from six to ten? We need to update the same rule in two different places.

If we forget to update one implementation, a customer might be allowed to book ten tickets at the box office but only six at the kiosk.

The problem is that we've duplicated the same business rules across multiple parts of our system.

This is exactly what the DRY principle helps us avoid.

## 2. What Is DRY?
DRY stands for **Don't Repeat Yourself**. The principle was introduced by Andy Hunt and Dave Thomas in their book, *The Pragmatic Programmer*.

It states that **every piece of knowledge should have a single, clear, authoritative representation within a system**.

In simpler terms, the same business rule or piece of logic should not be independently maintained in multiple places.

When something changes, we should ideally need to update it in one place rather than searching through the entire codebase.

This reduces inconsistencies, prevents bugs, and makes the system easier to maintain.

However, DRY isn't simply about eliminating repeated lines of code. It's about avoiding duplicated **knowledge and responsibilities**. Let's understand this distinction.

## 3. Code Duplication vs. Knowledge Duplication

### Code duplication
Consider our ticket booking system.

Suppose two methods contain similar code for iterating through a list. While we could refactor this code to reduce duplication, the similarity doesn't necessarily mean both methods are implementing the same business rule.

```java
// Similar loops, but each one answers a different question
public List<String> availableSeatIds(List<ShowSeat> seats) {
    List<String> seatIds = new ArrayList<>();
    for (ShowSeat seat : seats) {
        if (seat.isAvailable()) {
            seatIds.add(seat.getSeatId());
        }
    }
    return seatIds;
}

public List<String> cancelledSeatIds(List<Ticket> tickets) {
    List<String> seatIds = new ArrayList<>();
    for (Ticket ticket : tickets) {
        if (ticket.isCancelled()) {
            seatIds.add(ticket.getSeat().getSeatId());
        }
    }
    return seatIds;
}
```

### Knowledge duplication
Now, consider a different situation where two classes independently define the maximum number of tickets a customer can hold.

This is a more serious problem because both classes contain the same business knowledge, and they must remain consistent whenever the booking policy changes. That's **knowledge duplication**.

```java
class BoxOffice {
    // The ticket limit, defined here...
    private static final int MAX_TICKETS = 6;
}

class SelfServiceKiosk {
    // ...and again here. Both must change together.
    private static final int MAX_TICKETS = 6;
}
```

Another example is maintaining a seat's availability in two independent places. If one component marks the seat as booked while another still considers it available, the system can become inconsistent, and the same seat can be sold twice.

```java
class SeatAllocator {
    private final Set<String> bookedSeatIds = new HashSet<>();

    public void allocate(ShowSeat seat) {
        bookedSeatIds.add(seat.getSeatId());
    }
}

class SeatMap {
    // A second, independent record of the same fact
    private final Map<String, Boolean> availability = new HashMap<>();

    public boolean isAvailable(ShowSeat seat) {
        // Still true after the allocator books the seat
        return availability.getOrDefault(seat.getSeatId(), true);
    }
}
```

A better approach is to maintain an authoritative record of each seat's availability.

```java
class SeatAllocator {
    public void allocate(ShowSeat seat) {
        seat.markBooked();
    }
}

class SeatMap {
    public boolean isAvailable(ShowSeat seat) {
        // Reads the same record the allocator updates
        return seat.isAvailable();
    }
}
```

## 4. Applying DRY to Our Design
Let's return to our ticket booking system.

Currently, the box office and kiosk workflows each contain their own booking validation and ticket issuance logic.

A better approach is to extract this shared functionality into a dedicated component.

```mermaid
classDiagram
    class BoxOffice {
        +bookAtCounter(customerId, seatId) Ticket
    }
    class SelfServiceKiosk {
        +bookAtKiosk(customerId, seatId) Ticket
    }
    class BookingService {
        -MAX_TICKETS: int
        +bookSeat(customerId, seatId) Ticket
    }
    BoxOffice --> BookingService
    SelfServiceKiosk --> BookingService
```

We can introduce a class called `BookingService`. This class is responsible for coordinating the process of booking seats.

1. It accepts the customer ID and the requested seat ID.
2. It verifies that the customer is eligible to book, checks the ticket limit, and confirms that the requested seat is available.
3. If the checks pass, it records the ticket and updates the seat's availability.

Now, instead of implementing these rules independently, both workflows use the same `BookingService`.

### `ShowSeat.java`
```java
// A seat for one particular show
class ShowSeat {
    private final String seatId;
    private final String movieTitle;
    private boolean available;

    public ShowSeat(String seatId, String movieTitle) {
        this.seatId = seatId;
        this.movieTitle = movieTitle;
        this.available = true;
    }

    public String getSeatId() {
        return seatId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public boolean isAvailable() {
        return available;
    }

    public void markBooked() {
        available = false;
    }
}
```

### `Customer.java`
```java
class Customer {
    private final String customerId;
    private final String name;
    private final boolean active;
    private int activeTickets;

    public Customer(String customerId, String name, boolean active, int activeTickets) {
        this.customerId = customerId;
        this.name = name;
        this.active = active;
        this.activeTickets = activeTickets;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }

    public int activeTickets() {
        return activeTickets;
    }

    public void recordTicket() {
        activeTickets++;
    }
}
```

### `Ticket.java`
```java
class Ticket {
    private final Customer customer;
    private final ShowSeat seat;

    public Ticket(Customer customer, ShowSeat seat) {
        this.customer = customer;
        this.seat = seat;
    }

    public String describe() {
        return customer.getName() + " booked " + seat.getSeatId() + " (" + seat.getMovieTitle() + ")";
    }
}
```

### `BookingException.java`
```java
class BookingException extends RuntimeException {
    public BookingException(String reason) {
        super(reason);
    }
}
```

### `BookingService.java`
```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class BookingService {
    // The ticket limit lives in exactly one place
    private static final int MAX_TICKETS = 6;

    private final Map<String, Customer> customers = new HashMap<>();
    private final Map<String, ShowSeat> seats = new HashMap<>();
    private final List<Ticket> tickets = new ArrayList<>();

    public void addCustomer(Customer customer) {
        customers.put(customer.getCustomerId(), customer);
    }

    public void addSeat(ShowSeat seat) {
        seats.put(seat.getSeatId(), seat);
    }

    public Ticket bookSeat(String customerId, String seatId) {
        Customer customer = customers.get(customerId);
        ShowSeat seat = seats.get(seatId);
        if (!customer.isActive()) {
            throw new BookingException("inactive");
        }
        if (customer.activeTickets() >= MAX_TICKETS) {
            throw new BookingException("limit reached");
        }
        if (!seat.isAvailable()) {
            throw new BookingException("not available");
        }
        Ticket ticket = new Ticket(customer, seat);
        tickets.add(ticket);
        customer.recordTicket();
        seat.markBooked();
        return ticket;
    }
}
```

### `BoxOffice.java`
```java
class BoxOffice {
    private final BookingService bookingService;

    public BoxOffice(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    public Ticket bookAtCounter(String customerId, String seatId) {
        return bookingService.bookSeat(customerId, seatId);
    }
}
```

### `SelfServiceKiosk.java`
```java
class SelfServiceKiosk {
    private final BookingService bookingService;

    public SelfServiceKiosk(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    public Ticket bookAtKiosk(String customerId, String seatId) {
        return bookingService.bookSeat(customerId, seatId);
    }
}
```

### `Main.java`
```java
import java.util.function.Supplier;

public class Main {
    public static void main(String[] args) {
        BookingService bookingService = new BookingService();
        bookingService.addCustomer(new Customer("C-1", "Alice", true, 0));
        bookingService.addCustomer(new Customer("C-2", "Bob", false, 0));
        bookingService.addCustomer(new Customer("C-3", "Carol", true, 6));
        bookingService.addSeat(new ShowSeat("A-1", "Interstellar"));
        bookingService.addSeat(new ShowSeat("A-2", "Interstellar"));

        // Both workflows share the same BookingService, so they apply the same rules
        BoxOffice boxOffice = new BoxOffice(bookingService);
        SelfServiceKiosk kiosk = new SelfServiceKiosk(bookingService);

        attempt("Box office", () -> boxOffice.bookAtCounter("C-1", "A-1"));
        attempt("Kiosk", () -> kiosk.bookAtKiosk("C-1", "A-1"));
        attempt("Kiosk", () -> kiosk.bookAtKiosk("C-1", "A-2"));
        attempt("Kiosk", () -> kiosk.bookAtKiosk("C-2", "A-2"));
        attempt("Box office", () -> boxOffice.bookAtCounter("C-3", "A-1"));
    }

    private static void attempt(String channel, Supplier<Ticket> booking) {
        try {
            System.out.println(channel + ": " + booking.get().describe());
        } catch (BookingException e) {
            System.out.println(channel + " rejected: " + e.getMessage());
        }
    }
}
```

**Output**
```
Box office: Alice booked A-1 (Interstellar)
Kiosk rejected: not available
Kiosk: Alice booked A-2 (Interstellar)
Kiosk rejected: inactive
Box office rejected: limit reached
```

If the cinema changes its booking policy, we update the shared logic rather than modifying every booking workflow.

## 5. Extracting Reusable Methods
Not every duplication requires a new class. Sometimes, extracting a reusable method is enough.

Suppose our `BookingService` has multiple operations that need to verify whether a customer is eligible to book seats.

Instead of repeating the same checks, we can extract them into a method called `validateCustomerEligibility`.

This method checks whether the customer's account is active and whether they satisfy the applicable booking restrictions. Any operation that requires the same eligibility rules can reuse this method.

```java
class BookingService {
    public Ticket bookSeat(Customer customer, ShowSeat seat) {
        validateCustomerEligibility(customer);
        return tickets.issue(customer, seat);
    }

    public WaitlistEntry joinWaitlist(Customer customer, Show show) {
        validateCustomerEligibility(customer);
        return waitlist.add(customer, show);
    }

    private void validateCustomerEligibility(Customer customer) {
        if (!customer.isActive()) {
            throw new BookingException("inactive");
        }
        if (customer.activeTickets() >= MAX_TICKETS) {
            throw new BookingException("limit reached");
        }
        // A new restriction is added in one place
        if (customer.hasUnpaidFees()) {
            throw new BookingException("unpaid fees");
        }
    }
}
```

Now, if the cinema introduces a new restriction, such as preventing customers with unpaid cancellation fees from booking more seats, we only need to update the shared validation logic.

This technique is commonly known as **Extract Method**. It's one of the simplest ways to eliminate unnecessary duplication.

## 6. Benefits of DRY
Following the DRY principle provides several important benefits.

- **It improves maintainability.** When a business rule changes, we can update its authoritative implementation rather than modifying multiple independent copies.
- **It reduces inconsistencies.** For example, both the box office and kiosk workflows follow the same booking policies.
- **It improves testability.** We can test `BookingService` independently using different account statuses, ticket limits, and seat availability scenarios.
- **It improves reusability.** If the cinema later introduces a mobile application for booking seats, it can reuse the existing booking functionality instead of implementing the same rules again.

Overall, DRY helps us build systems that are easier to understand, modify, and extend.

## 7. When DRY Can Go Wrong
Although DRY is useful, applying it too aggressively can introduce unnecessary complexity.

Consider two operations in our ticket booking system: **booking a seat** and **rescheduling an existing ticket** to a different show.

Both operations involve checking the customer's account, checking that a seat is available, and updating ticket records. You might be tempted to combine them into one generic method because some of their code looks similar.

But these operations have different business rules.

- **Booking** requires checking the ticket limit and creating a new ticket.
- **Rescheduling** might require checking whether the original show has already started and whether the maximum number of reschedules has been reached.

As the system evolves, a shared method could accumulate conditional statements and parameters to handle both workflows. Eventually, it becomes harder to understand and maintain.

```java
// One generic method trying to serve both workflows
public Ticket processTicket(Customer customer, ShowSeat seat, Ticket existingTicket, boolean isReschedule) {
    requireActiveAccount(customer);
    requireAvailable(seat);
    Ticket ticket;
    if (isReschedule) {
        requireShowNotStarted(existingTicket);
        requireUnderMaxReschedules(existingTicket);
        existingTicket.moveTo(seat);
        ticket = existingTicket;
    } else {
        requireUnderTicketLimit(customer);
        ticket = tickets.create(customer, seat);
    }
    // Every new rule for either workflow adds another branch here
    updateTicketRecords(ticket);
    return ticket;
}
```

In this situation, keeping the workflows separate may be better, while extracting only the behavior they genuinely share.

```java
public Ticket bookSeat(Customer customer, ShowSeat seat) {
    requireActiveAccount(customer);
    requireAvailable(seat);
    requireUnderTicketLimit(customer);
    Ticket ticket = tickets.create(customer, seat);
    updateTicketRecords(ticket);
    return ticket;
}

public Ticket rescheduleTicket(Customer customer, Ticket ticket, ShowSeat newSeat) {
    requireActiveAccount(customer);
    requireAvailable(newSeat);
    requireShowNotStarted(ticket);
    requireUnderMaxReschedules(ticket);
    ticket.moveTo(newSeat);
    updateTicketRecords(ticket);
    return ticket;
}
```

## 8. Finding the Right Balance
So how do we decide when to remove duplication? A useful question to ask is:

> **If this behavior changes, should all its occurrences change together?**

If the answer is **yes**, they likely represent the same logic or business rule and might benefit from a shared abstraction.

If they can evolve independently, combining them might introduce unnecessary coupling.

```mermaid
flowchart TD
    Q{"Change together?"}
    Q -- YES --> S["One shared BookingService<br/>limit = 10"]
    S --- B["BoxOffice"]
    S --- K["SelfServiceKiosk"]
    S --- M["MobileApp"]
    Q -- NO --> N["Keep them separate,<br/>no coupling between them"]
    N --- W1["BookingWorkflow"]
    N --- W2["RescheduleWorkflow"]
```

We should also avoid creating abstractions for every small repetition. Sometimes, two simple methods are easier to understand than one complicated method with several parameters and conditional branches.

A good approach is to start with a simple, straightforward implementation and extract shared logic once a clear pattern emerges.

Remember, the goal of DRY isn't to write fewer lines of code. It's to avoid duplicating the same knowledge or business rules while keeping the code simple, readable, and maintainable.

## 9. DRY in Low-Level Design Interviews
DRY is an important principle to keep in mind when designing classes and their responsibilities in low-level design interviews.

For example:

- In an **expense sharing application** like Splitwise, different expense-splitting strategies should reuse the same balance update logic rather than implementing it separately.
- Similarly, in an **ATM system**, withdrawal and fund transfer operations can reuse the same account validation logic.

```mermaid
classDiagram
    class BalanceUpdater {
        +update(expense) void
    }
    class AccountService {
        +validate(account, amount) void
    }
    EqualSplit --> BalanceUpdater
    ExactSplit --> BalanceUpdater
    PercentSplit --> BalanceUpdater
    Withdraw --> AccountService
    Transfer --> AccountService
```

When designing a system, look for business rules or responsibilities that appear in multiple places. Then consider whether that logic should be moved into a reusable method, a dedicated class, or another suitable abstraction.

However, avoid introducing unnecessary interfaces, inheritance hierarchies, or generic utilities just to eliminate a few repeated lines of code.

A good design focuses on meaningful reuse while keeping responsibilities clear and manageable.

---

## Key Takeaways
- The Don't Repeat Yourself principle encourages us to maintain a **single authoritative representation** of each piece of knowledge within a system.
- It helps reduce duplicated logic, prevent inconsistencies, and make future changes easier.
- We can apply DRY by extracting reusable methods, centralizing shared business rules, and assigning responsibilities to appropriate classes.
- However, we should avoid combining unrelated behaviors simply because their implementations look similar.
