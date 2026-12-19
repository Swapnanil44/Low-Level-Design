package pillars.code;

public class Bike extends Vehicle {
    public Bike(String regNumber, String driverName){
        super(regNumber, driverName, 1);
    }

    @Override
    public double ratePerKm(){
        return 8;
    }

    @Override
    public double baseFare(){
        return 20;
    }
}
