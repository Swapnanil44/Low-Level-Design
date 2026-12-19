package librarybook.code;

import java.lang.reflect.Field;
import java.util.List;

import static testkit.Check.*;

/** Self-check for Design Library Book. Run from anywhere:  practice/test.sh librarybook */
public class BookTest {
    private static final String PRAGMATIC = "The Pragmatic Programmer by David Thomas (ISBN: 978-0135957059)";

    public static void main(String[] args) {
        System.out.println("Design Library Book");

        section("Examples from the problem");
        test("Example 1: The Pragmatic Programmer", () -> {
            Book book = new Book("The Pragmatic Programmer", "David Thomas", "978-0135957059");
            eq(PRAGMATIC + " - Available", book.getInfo());
            eq(true, book.borrow());
            eq(PRAGMATIC + " - Borrowed", book.getInfo());
            eq(false, book.borrow());
            eq(true, book.returnBook());
            eq(PRAGMATIC + " - Available", book.getInfo());
        });
        test("Example 2: Clean Code", () -> {
            Book book = new Book("Clean Code", "Robert Martin", "978-0132350884");
            eq(true, book.isAvailable());
            eq(false, book.returnBook());
            eq(true, book.isAvailable());
            eq(true, book.borrow());
            eq(false, book.isAvailable());
        });

        section("State transitions (every row of the table)");
        test("a new copy starts available", () -> {
            Book book = sample();
            eq(true, book.isAvailable());
            eq("Refactoring by Martin Fowler (ISBN: 978-0134757599) - Available", book.getInfo());
        });
        test("Available + borrow()     -> true,  now Borrowed", () -> {
            Book book = sample();
            eq(true, book.borrow());
            eq(false, book.isAvailable());
        });
        test("Available + returnBook() -> false, still Available", () -> {
            Book book = sample();
            eq(false, book.returnBook());
            eq(true, book.isAvailable());
            eq("Refactoring by Martin Fowler (ISBN: 978-0134757599) - Available", book.getInfo());
        });
        test("Borrowed  + borrow()     -> false, still Borrowed", () -> {
            Book book = sample();
            book.borrow();
            eq(false, book.borrow());
            eq(false, book.isAvailable());
            eq("Refactoring by Martin Fowler (ISBN: 978-0134757599) - Borrowed", book.getInfo());
        });
        test("Borrowed  + returnBook() -> true,  now Available", () -> {
            Book book = sample();
            book.borrow();
            eq(true, book.returnBook());
            eq(true, book.isAvailable());
        });

        section("Behaviour");
        test("repeated failed calls change nothing", () -> {
            Book book = sample();
            eq(false, book.returnBook());
            eq(false, book.returnBook());
            eq(true, book.borrow());       // still borrowable after the failed returns
            eq(false, book.borrow());
            eq(false, book.borrow());
            eq(true, book.returnBook());   // still returnable after the failed borrows
        });
        test("a copy can go round the cycle many times", () -> {
            Book book = sample();
            for (int i = 1; i <= 3; i++) {
                eq(true, book.borrow());
                eq(true, book.returnBook());
            }
            eq(true, book.isAvailable());
        });
        test("isAvailable and getInfo only read the state", () -> {
            Book book = sample();
            book.borrow();
            book.isAvailable();
            book.getInfo();
            book.isAvailable();
            eq(false, book.isAvailable());
            eq(true, book.returnBook());
        });
        test("getInfo uses the state at the time of the call", () -> {
            Book book = new Book("Dune", "Frank Herbert", "978-0441013593");
            eq("Dune by Frank Herbert (ISBN: 978-0441013593) - Available", book.getInfo());
            book.borrow();
            eq("Dune by Frank Herbert (ISBN: 978-0441013593) - Borrowed", book.getInfo());
            book.returnBook();
            eq("Dune by Frank Herbert (ISBN: 978-0441013593) - Available", book.getInfo());
        });
        test("two copies of the same book keep their own state", () -> {
            Book first = new Book("Clean Code", "Robert Martin", "978-0132350884");
            Book second = new Book("Clean Code", "Robert Martin", "978-0132350884");
            eq(true, first.borrow());
            eq(false, first.isAvailable());
            eq(true, second.isAvailable());
            eq(true, second.borrow());     // borrowing one copy doesn't block the other
        });

        section("Design (from the grading criteria)");
        test("the only constructor is Book(String title, String author, String isbn)", () -> {
            onlyConstructor(Book.class, String.class, String.class, String.class);
        });
        test("every field is private: no public mutable state", () -> {
            List<Field> open = nonPrivateFields(Book.class);
            isTrue(open.isEmpty(), "these fields are not private: " + names(open));
        });
        test("availability is held in one boolean instance field", () -> {
            List<Field> flags = instanceFields(Book.class, boolean.class);
            isTrue(flags.size() == 1, "expected 1 boolean instance field, found " + names(flags));
        });
        test("title, author and isbn are held in three String instance fields", () -> {
            List<Field> strings = instanceFields(Book.class, String.class);
            isTrue(strings.size() == 3, "expected 3 String instance fields, found " + names(strings));
        });
        test("no shared mutable static state", () -> {
            List<Field> statics = mutableStaticFields(Book.class);
            isTrue(statics.isEmpty(), "static fields are shared by every copy: " + names(statics));
        });
        test("availability changes only through borrow and returnBook: no public setters", () -> {
            List<String> setters = publicMethodsStartingWith(Book.class, "set");
            isTrue(setters.isEmpty(), "found public setters " + setters);
        });
        test("methods return their results instead of printing them", () -> {
            String printed = captureStdout(() -> {
                Book book = sample();
                book.getInfo();
                book.borrow();
                book.borrow();
                book.returnBook();
                book.returnBook();
                book.isAvailable();
            });
            isTrue(printed.isEmpty(), "printed to stdout: " + printed.strip());
        });

        done();
    }

    private static Book sample() {
        return new Book("Refactoring", "Martin Fowler", "978-0134757599");
    }

    private static String names(List<Field> fields) {
        return fields.stream().map(Field::getName).toList().toString();
    }
}
