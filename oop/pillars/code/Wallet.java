package pillars.code;

public class Wallet {
    private double balance;

    public Wallet(double openingBalance) {
        if (openingBalance <= 0)
            throw new IllegalArgumentException("Opening balance cannot be negative");
        this.balance = openingBalance;
    }

    public double getBalance() {
        return balance;
    }

    public void topUP(double amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Top-up must be positive");
        balance += amount;
    }

    public boolean debit(double amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Debit must be positive");
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        return true;
    }
}
