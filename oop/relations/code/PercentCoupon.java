package relations.code;

public class PercentCoupon implements Coupon{
    private final String code;
    private final double percent;
    private final double maxDiscount;

    public PercentCoupon(String code, double percent, double maxDiscount){
        if(percent <= 0 || percent > 100){
            throw new IllegalArgumentException("precent is invalid");
        }
        this.code = code;
        this.percent = percent;
        this.maxDiscount = maxDiscount;
    }

    @Override
    public String code(){
        return code;
    }

    @Override
    public double discountOn(double subTotal){
        return Math.min(subTotal * percent / 100, maxDiscount);
    }
}
