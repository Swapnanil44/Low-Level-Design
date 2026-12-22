package bankaccount.code;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;

import static testkit.Check.*;

/** Self-check for Design Bank Account. Run from anywhere:  practice/test.sh bankaccount */
public class BankAccountTest {
    public static void main(String[] args) {
        System.out.println("Design Bank Account");

        section("Examples from the problem");
        test("Example 1: John Doe", () -> {
            BankAccount account = new BankAccount("ACC-123", "John Doe");
            eq(true, account.deposit(1000));
            eq(1000.0, account.getBalance());
            eq(true, account.withdraw(500));
            eq(500.0, account.getBalance());
            eq(false, account.withdraw(1000));
            eq("John Doe (ACC-123) | Balance: $500.00", account.getSummary());
        });
        test("Example 2: Ada Lovelace", () -> {
            BankAccount account = new BankAccount("ACC-999", "Ada Lovelace");
            eq(false, account.deposit(-50));
            eq(false, account.deposit(0));
            eq(false, account.withdraw(10));
            eq(0.0, account.getBalance());
        });

        section("Deposits");
        test("a new account starts at 0", () -> {
            BankAccount account = sample();
            eq(0.0, account.getBalance());
            eq("Grace Hopper (ACC-42) | Balance: $0.00", account.getSummary());
        });
        test("deposits add up", () -> {
            BankAccount account = sample();
            eq(true, account.deposit(100));
            eq(true, account.deposit(250.5));
            eq(350.5, account.getBalance());
        });
        test("a deposit of 0 or less is refused and changes nothing", () -> {
            BankAccount account = sample();
            account.deposit(80);
            eq(false, account.deposit(0));
            eq(false, account.deposit(-10));
            eq(false, account.deposit(-1_000_000));
            eq(80.0, account.getBalance());
        });

        section("Withdrawals");
        test("a valid withdrawal subtracts", () -> {
            BankAccount account = sample();
            account.deposit(80);
            eq(true, account.withdraw(30));
            eq(50.0, account.getBalance());
        });
        test("withdrawing exactly the balance is allowed and leaves 0", () -> {
            BankAccount account = sample();
            account.deposit(80);
            eq(true, account.withdraw(80));
            eq(0.0, account.getBalance());
        });
        test("withdrawing more than the balance is refused and changes nothing", () -> {
            BankAccount account = sample();
            account.deposit(80);
            eq(false, account.withdraw(100));
            eq(false, account.withdraw(80.01));
            eq(80.0, account.getBalance());
        });
        test("a withdrawal of 0 or less is refused and changes nothing", () -> {
            BankAccount account = sample();
            account.deposit(80);
            eq(false, account.withdraw(0));
            eq(false, account.withdraw(-20));   // must not add money
            eq(80.0, account.getBalance());
        });
        test("the balance never goes negative", () -> {
            BankAccount account = sample();
            eq(false, account.withdraw(1));
            account.deposit(5);
            account.withdraw(5);
            eq(false, account.withdraw(0.01));
            eq(0.0, account.getBalance());
        });

        section("Summary");
        test("always shows two decimal places", () -> {
            BankAccount account = sample();
            account.deposit(1234.5);
            eq("Grace Hopper (ACC-42) | Balance: $1234.50", account.getSummary());
            account.withdraw(1234.5);
            account.deposit(0.1);
            account.deposit(0.2);                // 0.30000000000000004 in floating point
            eq("Grace Hopper (ACC-42) | Balance: $0.30", account.getSummary());
        });
        test("no thousand separators: one million is $1000000.00", () -> {
            BankAccount account = sample();
            account.deposit(1_000_000);
            eq("Grace Hopper (ACC-42) | Balance: $1000000.00", account.getSummary());
        });
        test("same output on a machine with a German locale", () -> {
            Locale original = Locale.getDefault();
            Locale.setDefault(Locale.GERMANY);
            try {
                BankAccount account = sample();
                account.deposit(1_000_000);
                account.withdraw(0.5);
                eq("Grace Hopper (ACC-42) | Balance: $999999.50", account.getSummary());
            } finally {
                Locale.setDefault(original);
            }
        });
        test("the summary reflects the latest balance", () -> {
            BankAccount account = new BankAccount("ACC-7", "Alan Turing");
            eq("Alan Turing (ACC-7) | Balance: $0.00", account.getSummary());
            account.deposit(60);
            eq("Alan Turing (ACC-7) | Balance: $60.00", account.getSummary());
            account.withdraw(15);
            eq("Alan Turing (ACC-7) | Balance: $45.00", account.getSummary());
        });
        test("two accounts keep their own balance", () -> {
            BankAccount a = new BankAccount("ACC-1", "Ann");
            BankAccount b = new BankAccount("ACC-2", "Bob");
            a.deposit(300);
            b.deposit(20);
            eq(false, b.withdraw(300));         // a's money doesn't count for b
            eq(300.0, a.getBalance());
            eq(20.0, b.getBalance());
        });

        section("Design (from the grading criteria)");
        test("the only constructor is BankAccount(String accountNumber, String ownerName)", () -> {
            onlyConstructor(BankAccount.class, String.class, String.class);
        });
        test("every field is private: no public or package-visible state", () -> {
            List<Field> open = nonPrivateFields(BankAccount.class);
            isTrue(open.isEmpty(), "these fields are not private: " + names(open));
        });
        test("the balance is held in one double instance field", () -> {
            List<Field> doubles = instanceFields(BankAccount.class, double.class);
            isTrue(doubles.size() == 1, "expected 1 double instance field, found " + names(doubles));
        });
        test("accountNumber and ownerName are held in two String instance fields", () -> {
            List<Field> strings = instanceFields(BankAccount.class, String.class);
            isTrue(strings.size() == 2, "expected 2 String instance fields, found " + names(strings));
        });
        test("no shared mutable static state", () -> {
            List<Field> statics = mutableStaticFields(BankAccount.class);
            isTrue(statics.isEmpty(), "static fields are shared by every account: " + names(statics));
        });
        test("the balance changes only through deposit and withdraw: no public setters", () -> {
            List<String> setters = publicMethodsStartingWith(BankAccount.class, "set");
            isTrue(setters.isEmpty(), "found public setters " + setters);
        });
        test("nothing is printed to stdout", () -> {
            String printed = captureStdout(() -> {
                BankAccount account = sample();
                account.deposit(100);
                account.deposit(-1);
                account.withdraw(40);
                account.withdraw(1000);
                account.getBalance();
                account.getSummary();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    private static BankAccount sample() {
        return new BankAccount("ACC-42", "Grace Hopper");
    }

    private static String names(List<Field> fields) {
        return fields.stream().map(Field::getName).toList().toString();
    }
}
