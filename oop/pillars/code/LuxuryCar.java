package pillars.code;

public class LuxuryCar extends Car{
    public LuxuryCar(String regNumber, String driverName, String model){
        super(regNumber, driverName, model);
    }

    @Override
    public String describe(){
        return super.describe() + " [luxury]";
    }

    @Override
    public double ratePerKm(){
        return super.ratePerKm() * 2;
    }
}
