package buildingblocks.code;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Account {
    private static int nextNumber = 1001;

    private final String accountNumber;
    private final Customer owner;
    private final List<String> statement = new ArrayList<>();
    private double balance;
    private final Notifier notifier;

    protected Account(Customer owner, double openingBalance, Notifier notifier) {
        if (openingBalance < 0) {
            throw new IllegalArgumentException("Opening balance can't be negetive");
        }
        this.accountNumber = "ACC" + nextNumber++;
        this.owner = owner;
        this.balance = openingBalance;
        statement.add("Opened with: " + balance);
        this.notifier = notifier;
    }

    protected Account(Customer owner, Notifier notifier) {
        this(owner, 0, notifier);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    public List<String> getStatement(){
        return Collections.unmodifiableList(statement);
    }

    public void deposit(double amount) {
        if(amount <= 0){
            throw new IllegalArgumentException("amount must be positive");
        }
        balance += amount;
        notifier.send(owner, "DEPOSIT " + amount + " on " + accountNumber + ", balance " + balance);
        record("Deposit " + amount);
    }

    public boolean withdraw(double amount) {
        if (amount <= 0){
            throw new IllegalArgumentException("amount must be positive");
        }
        if(!canWithdraw(amount)){
            notifier.sendAlert(owner, "Withdrawal of " + amount + "declined on " + accountNumber);
            return false;
        }
        balance -= amount;
        record("Withdraw " + amount);
        notifier.send(owner, "WITHDRAWL " + amount + " on " + accountNumber + ", balance " + balance);
        return true;
    }

    protected abstract boolean canWithdraw(double amount);
    public abstract String getType();


    private void record(String entry){
        statement.add(entry);
        notifier.send(owner, entry + " at " + accountNumber + " balance: " + balance);
    }

    @Override
    public String toString(){
        return getType() + accountNumber + " [ " + owner.getName() + " ] balance = " + balance;
    }
}
