package buildingblocks.code;

public class CurrentAccount extends Account{
    private final double overDraftlimit;

    public CurrentAccount(Customer owner, double openingBalance, double overDraftlimit,Notifier notifier){
        super(owner, openingBalance, notifier);
        this.overDraftlimit = overDraftlimit;
    }
    
    @Override
    protected boolean canWithdraw(double amount){
        return getBalance() + overDraftlimit >= amount;
    }

    @Override
    public String getType(){
        return "Current";
    }
}
