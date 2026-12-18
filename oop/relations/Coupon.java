package relations;

public interface Coupon {

    public String code();

    public double discountOn(double subTotal);
}
