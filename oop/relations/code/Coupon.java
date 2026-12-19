package relations.code;

public interface Coupon {

    public String code();

    public double discountOn(double subTotal);
}
