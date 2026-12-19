package pillars.code;

public class CashPayment implements PaymentMethod {
    @Override
    public boolean pay(String rideId, double amount){
        System.out.println("Driver collects cash: " + amount + " for " + rideId);
        return true;
    }
}
