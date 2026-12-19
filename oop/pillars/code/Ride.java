package pillars.code;

public class Ride {
    private static int nextId = 1;

    private final String id;
    private final String riderName;
    private final Location pickup;
    private final Location drop;

    private RideStatus status = RideStatus.REQUESTED;
    private Vehicle vehicle;
    private double fare;

    public Ride(String riderName, Location pickup, Location drop) {
        this.id = "R" + nextId++;
        this.riderName = riderName;
        this.pickup = pickup;
        this.drop = drop;
    }

    public String getId() {
        return id;
    }

    public String getRider() {
        return riderName;
    }

    public void accept(Vehicle vehicle) {
        requireStatus(RideStatus.REQUESTED, "accept");
        this.vehicle = vehicle;
        status = RideStatus.ACCEPTED;
    }

    public void start() {
        requireStatus(RideStatus.ACCEPTED, "start");
        status = RideStatus.STARTED;
    }

    public boolean complete(PaymentMethod payment) {
        requireStatus(RideStatus.STARTED, "complete");
        double amount = vehicle.fare(pickup, drop);
        if(!payment.pay(id,amount)){
            return false;
        }
        fare = amount;
        status = RideStatus.COMPLETED;
        return false;
    }

    public void cancel() {
        if (status != RideStatus.REQUESTED && status != RideStatus.ACCEPTED) {
            throw new IllegalStateException("Can't cancel ride: " + id + "When status is: " + status);
        }
        status = RideStatus.CANCELLED;
    }

    private void requireStatus(RideStatus expected, String action) {
        if (status != expected) {
            throw new IllegalArgumentException("Cannot " + action + "On : " + id + "When Status: " + status);
        }
    }

    @Override
    public String toString() {
        String by = (vehicle == null) ? "no vehicle" : vehicle.getClass().getSimpleName();
        return id + " " + riderName + ": " + pickup + " -> " + drop + " by " + by + ", " + status + ", fare " + fare;
    }
}
