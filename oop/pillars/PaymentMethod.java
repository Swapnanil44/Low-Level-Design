package pillars;

public interface PaymentMethod {
    boolean pay(String rideId, double amount);
}
