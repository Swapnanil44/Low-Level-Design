package pillars.code;

public abstract class Vehicle {
    public static final double WAITITNG_CHARGE_PER_MIN = 2;

    private final String regNumber;
    private final String driverName;
    private final int seats;

    public Vehicle(String regNumber, String driverName, int seats) {
        this.regNumber = regNumber;
        this.driverName = driverName;
        this.seats = seats;
    }

    public String getRegNumber() {
        return regNumber;
    }

    public String getDriverName() {
        return driverName;
    }

    public int getSeats() {
        return seats;
    }

    public String describe() {
        return getClass().getSimpleName() + " " + regNumber + " (" + driverName + ", " + seats + "-seater)";
    }

    public abstract double ratePerKm();

    public double baseFare() {
        return 30;
    }

    public final double fare(double km) {
        return baseFare() + km * ratePerKm();
    }

    public final double fare(double km, int waitingMinutes) {
        return fare(km) + waitingMinutes * WAITITNG_CHARGE_PER_MIN;
    }

    public final double fare(Location from, Location to) {
        return fare(from.distanceTo(to));
    }
}
