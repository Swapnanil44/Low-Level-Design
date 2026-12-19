package pillars.code;

public class Car extends Vehicle {
    private final String model;

    public Car(String regNumber, String driverName, String model) {
        super(regNumber, driverName, 4);
        this.model = model;
    }

    public String getModel(){
        return model;
    }

    @Override
    public String describe(){
        return super.describe() + " " + model;
    }

    @Override
    public double ratePerKm(){
        return 15;
    }

    @Override
    public double baseFare(){
        return 50;
    }
}
