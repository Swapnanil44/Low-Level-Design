package pillars.code;

public class WalletPayment implements PaymentMethod{
    private final Wallet wallet;

    public WalletPayment(Wallet wallet){
        this.wallet = wallet;
    }

    @Override
    public boolean pay(String rideId,double amount){
        if(!wallet.debit(amount)){
            System.out.println("Wallet declined  " + amount + " for " + rideId + " ( Balance: " + wallet.getBalance() + " )");
            return false;
        }

        System.out.println("Wallet paid  " + amount + " for " + rideId + " ( Balance: " + wallet.getBalance() + " )");
        return true;
    }
}
