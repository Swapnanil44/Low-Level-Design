package buildingblocks.code;

import java.util.List;

public class BankApp {
    public static void main(String[] args) {
        // 1 & 2. Classes, objects, constructors
        Customer asha = new Customer("Asha", "asha@mail.com", "9876500001");
        Customer ravi = new Customer("Ravi", "ravi@mail.com", "9876500002");

        // 4. Interface: choose HOW each customer is notified
        Notifier sms = new SmsNotifier();
        Notifier email = new EmailNotifier();

        // 5. Abstract class: only concrete account types can be created
        SavingsAccount ashaSavings = new SavingsAccount(asha, 5000, 0.04, sms);
        CurrentAccount raviCurrent = new CurrentAccount(ravi, 2000, 10000, email);
        // new Account(asha, sms);   // compile error: Account is abstract

        System.out.println("--- Asha (Savings, min balance 1000) ---");
        ashaSavings.deposit(3000);         // 8000
        ashaSavings.withdraw(7500);        // declined: would leave 500
        ashaSavings.withdraw(2000);        // 6000

        System.out.println("--- Ravi (Current, overdraft 10000) ---");
        raviCurrent.withdraw(9000);        // allowed: -7000
        raviCurrent.withdraw(5000);        // declined: beyond overdraft

        // Polymorphism: one loop, each object uses its own getType()/rules
        System.out.println("--- All accounts ---");
        List<Account> accounts = List.of(ashaSavings, raviCurrent);
        for (Account account : accounts) {
            System.out.println(account);
        }

        // 6. Interface across unrelated classes: SavingsAccount and FixedDeposit both earn interest
        System.out.println("--- Interest for 1 year ---");
        FixedDeposit ashaFd = new FixedDeposit(asha, 100000, 0.075, 3);
        List<InterestBearing> earners = List.of(ashaSavings, ashaFd);
        for (InterestBearing earner : earners) {
            System.out.println(earner.getClass().getSimpleName() + ": " + earner.calculateInterest(1));
        }
        System.out.println("FD maturity after 3 years: " + ashaFd.maturityAmount());

        // 4. Lambda: Notifier has one abstract method, so a lambda can implement it
        System.out.println("--- Lambda notifier ---");
        Notifier console = (to, message) -> System.out.println("  APP to " + to.getName() + ": " + message);
        Account raviBusiness = new CurrentAccount(ravi, 0, 0, console);
        raviBusiness.deposit(500);

        Account quiet = new SavingsAccount(asha, 2000, 0.04, Notifier.silent());
        quiet.deposit(100);                 // prints nothing

        // 1. static members belong to the class, not an object
        System.out.println("--- Static ---");
        System.out.println("Customers: " + Customer.getTotalCustomers());

        // 3. Encapsulation in action
        System.out.println("--- Encapsulation ---");
        // ashaSavings.balance = 1_000_000;   // compile error: balance is private
        System.out.println("Statement: " + ashaSavings.getStatement());
        try {
            ashaSavings.getStatement().add("DEPOSIT 1000000");
        } catch (UnsupportedOperationException e) {
            System.out.println("Cannot tamper with the statement");
        }
    }
}
