package relations.code;

public class FlatCoupon implements Coupon{
    private final String code;
    private final double amount;
    private final double minOrder;

    public FlatCoupon(String code, double amount, double minOrder){
        this.code = code;
        this.amount = amount;
        this.minOrder = minOrder;
    }

    @Override
    public String code(){
        return code;
    }

    @Override
    public double discountOn(double subTotal){
        return subTotal >= minOrder ? amount : 0;
    }
}
