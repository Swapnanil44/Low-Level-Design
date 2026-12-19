package pillars.code;

public class CardPayment implements PaymentMethod {
    private static int nextTxn = 5001;

    private final String cardNumber;

    public CardPayment(String cardNumber){
        if(!cardNumber.matches("\\d{16}")){
            throw new IllegalArgumentException("Card number must be 16 digit");
        }
        this.cardNumber = cardNumber;
    }

    @Override
    public boolean pay(String rideId, double amount){
        String token = tokenise();
        String txnId = callGateway(token, amount);
        System.out.println(" Card " + masked() + " charged " + amount + " for " + rideId + " ( " + txnId + " ) ");
        return true;
    }

    private String tokenise(){
        return "tok_" + cardNumber.substring(12);
    }

    private String callGateway(String token, double amount){
        return "txn" + nextTxn++;
    }
    
    private String masked(){
        return "*****" + cardNumber.substring(12);
    }
}
