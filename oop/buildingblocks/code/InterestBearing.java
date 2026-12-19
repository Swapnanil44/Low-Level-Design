package buildingblocks.code;

public interface InterestBearing {
    double getPrincipal();
    double getAnnualRate();

    default double calculateInterest(int years){
        return getPrincipal() * getAnnualRate() * years;
    }
}
