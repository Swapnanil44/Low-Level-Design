package buildingblocks.code;

public class FixedDeposit implements InterestBearing {
    private final Customer owner;
    private final double principal;
    private final double rate;
    private final int years;


    public FixedDeposit(Customer owner, double principal, double rate, int years){
        this.owner = owner;
        this.principal = principal;
        this.rate = rate;
        this.years = years;
    }


    @Override
    public double getPrincipal(){
        return principal;
    }

    @Override
    public double getAnnualRate(){
        return rate;
    }

    public double maturityAmount(){
        return principal + calculateInterest(years);
    }
}
