package pillars;

public class Auto extends Vehicle {
    public Auto(String regNumber, String driverName){
        super(regNumber, driverName, 3);
    }

    @Override
    public double ratePerKm(){
        return 12;
    }
}
