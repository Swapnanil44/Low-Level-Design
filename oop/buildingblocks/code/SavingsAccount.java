package buildingblocks.code;

public class SavingsAccount extends Account implements InterestBearing {
    public static final double MIN_BALANCE = 1000;

    private final double annualRate;

    public SavingsAccount(Customer owner, double openingBalance, double annualRate, Notifier notifier) {
        super(owner, openingBalance, notifier);
        this.annualRate = annualRate;
    }

    @Override
    protected boolean canWithdraw(double amount){
        return getBalance() - amount >= MIN_BALANCE;
    }

    @Override
    public String getType(){
        return "Savings";
    }

    @Override
    public double getPrincipal(){
        return getBalance();
    }

    @Override
    public double getAnnualRate(){
        return annualRate;
    }

}
