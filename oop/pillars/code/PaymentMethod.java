package pillars.code;

public interface PaymentMethod {
    boolean pay(String rideId, double amount);
}
