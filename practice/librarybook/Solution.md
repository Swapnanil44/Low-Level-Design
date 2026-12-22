# Design Library Book: Solution

← Back to the [problem](Problem.md)

## Understanding the problem
This class represents **one physical copy** of a book. That distinction matters: even if a library owns several copies with the same title and ISBN, each copy needs its own availability state.

The title, author and ISBN describe the book and stay fixed after construction. The only value that changes is `available`, which says whether this particular copy is on the shelf or currently borrowed.

The four methods have two different roles:
- `borrow` and `returnBook` are **commands**: they try to change the book's state and report whether the change succeeded.
- `isAvailable` and `getInfo` are **queries**: they describe the current state without changing it.

The central rule is simple:

> A book can be borrowed only while it is available, and returned only while it is borrowed.

When a request breaks that rule, the method returns `false` and leaves the object exactly as it was.

## Following the book's lifecycle
A new book begins in the **Available** state. A successful `borrow` moves it to **Borrowed**, and a successful `returnBook` moves it back. Repeating either action at the wrong time does nothing.

```mermaid
stateDiagram-v2
    [*] --> Available: new Book(...)
    Available --> Borrowed: borrow() returns true
    Borrowed --> Available: returnBook() returns true
    Available --> Available: returnBook() returns false
    Borrowed --> Borrowed: borrow() returns false
```

Imagine a copy that has just been added to the library. The first call to `borrow()` succeeds and marks it as borrowed. If someone immediately tries to borrow the same copy again, the call returns `false` and it stays borrowed. Once `returnBook()` succeeds, the copy becomes available again; a second return is rejected in the same way.

Those four possibilities make the transition rules explicit:

| Starting state | Operation | Return value | Ending state |
|---|---|---|---|
| Available | `borrow()` | `true` | Borrowed |
| Available | `returnBook()` | `false` | Available |
| Borrowed | `borrow()` | `false` | Borrowed |
| Borrowed | `returnBook()` | `true` | Available |

Only successful operations cross from one state to the other. A `false` result always means the state was preserved.

## Class diagram
```mermaid
classDiagram
    class Book {
        -String title
        -String author
        -String isbn
        -boolean available
        +Book(String title, String author, String isbn)
        +borrow() boolean
        +returnBook() boolean
        +isAvailable() boolean
        +getInfo() String
    }
```

## Writing the class
- **Constructor:** stores the title, author and ISBN, then sets `available` to `true`. The descriptive fields are `final`, because they never need to change.
- **Keep the availability flag `private` and don't expose a setter.** If callers could assign it directly, they could bypass the borrowing rules and put the object into a state that doesn't reflect what happened. With the field hidden, every state change must go through `borrow` or `returnBook`, so the class protects its own lifecycle.
- **`borrow` and `returnBook` use the same pattern:** inspect the current state, reject an invalid action with an early `return false`, then flip the flag and return `true`. The check must happen **before** the assignment. That ordering is what guarantees a failed call has no side effects.
- **The queries are intentionally small.** `isAvailable` returns the boolean directly, while `getInfo` translates it into the friendlier words `Available` or `Borrowed`. Building that string on each call ensures the displayed status always reflects the book's current state.

## Code
[`code/Book.java`](code/Book.java) (the `package librarybook.code;` line is left out here, as in the judge's form)
```java
class Book {
    private final String title;
    private final String author;
    private final String isbn;
    private boolean available;

    public Book(String title, String author, String isbn) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.available = true;
    }

    public boolean borrow() {
        if (!available) {
            return false;
        }
        available = false;
        return true;
    }

    public boolean returnBook() {
        if (available) {
            return false;
        }
        available = true;
        return true;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getInfo() {
        String status = available ? "Available" : "Borrowed";
        return title + " by " + author + " (ISBN: " + isbn + ") - " + status;
    }
}
```

## Test it
[`code/BookTest.java`](code/BookTest.java) replays both examples, every row of the transition table, repeated borrow/return cycles, independent copies, and the design rules from the grading criteria:
```bash
practice/test.sh librarybook
```
