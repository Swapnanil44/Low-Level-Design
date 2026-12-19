# Design Library Book

**Difficulty:** Easy · **Topics:** encapsulation, object state, state transitions

Design a `Book` class that represents **one physical library copy**. Its title, author and ISBN identify the book, while its availability changes as people borrow and return it. A copy is always in one of two states: **available** on the shelf or currently **borrowed**.

## Implement the `Book` class
| Member | Behaviour |
|---|---|
| `Book(String title, String author, String isbn)` | Creates a copy with the given details. Every new copy starts **available**. |
| `boolean borrow()` | Checks out an available copy, changes its state to borrowed, and returns `true`. If the copy is already borrowed, leaves it unchanged and returns `false`. |
| `boolean returnBook()` | Returns a borrowed copy to the shelf, changes its state to available, and returns `true`. If the copy is already available, leaves it unchanged and returns `false`. |
| `boolean isAvailable()` | Returns `true` when the copy is on the shelf and `false` when it is borrowed. It does not change the state. |
| `String getInfo()` | Returns the copy's current details in the exact format `"<title> by <author> (ISBN: <isbn>) - <status>"`, where `<status>` is `Available` or `Borrowed` based on the state at the time of the call. |

For example, an available copy of *Clean Code* by Robert Martin with ISBN 978-0132350884 returns `"Clean Code by Robert Martin (ISBN: 978-0132350884) - Available"`.

**Keep the book's state encapsulated.** Callers may borrow, return or inspect the copy, but they must not be able to assign its availability directly.

## Examples

### Example 1
```
Input:
operations = ["Book","getInfo","borrow","getInfo","borrow","returnBook","getInfo"]
args       = [["The Pragmatic Programmer","David Thomas","978-0135957059"],[],[],[],[],[],[]]

Output:
[null,
 "The Pragmatic Programmer by David Thomas (ISBN: 978-0135957059) - Available",
 true,
 "The Pragmatic Programmer by David Thomas (ISBN: 978-0135957059) - Borrowed",
 false,
 true,
 "The Pragmatic Programmer by David Thomas (ISBN: 978-0135957059) - Available"]
```
**Explanation:**
```java
Book book = new Book("The Pragmatic Programmer", "David Thomas", "978-0135957059"); // starts available
book.getInfo();    // returns "... - Available"
book.borrow();     // returns true, the book is now checked out
book.getInfo();    // returns "... - Borrowed"
book.borrow();     // returns false, it is already checked out, nothing changes
book.returnBook(); // returns true, the book is back on the shelf
book.getInfo();    // returns "... - Available"
```

### Example 2
```
Input:
operations = ["Book","isAvailable","returnBook","isAvailable","borrow","isAvailable"]
args       = [["Clean Code","Robert Martin","978-0132350884"],[],[],[],[],[]]

Output:
[null,true,false,true,true,false]
```
**Explanation:** Returning a book that was never borrowed fails and leaves it on the shelf. Borrowing then succeeds and it is no longer available.

## Constraints
- `1 <= title.length <= 100`
- `1 <= author.length <= 60`
- `1 <= isbn.length <= 20`
- At most 100 calls will be made across all methods.

## How the design is graded
You need **7/10** to pass.

| Criterion | Full marks when | Lose points when |
|---|---|---|
| **Encapsulation** | `title`, `author`, `isbn` and the availability flag are `private`, and no method lets a caller set availability directly. | There is public mutable state, or a `setAvailable`-style method that bypasses the borrow and return rules. |
| **State transitions** | `borrow` and `returnBook` each check the current state first, and a rejected operation leaves the book exactly as it was. | A failed operation still mutates state, the two operations can both succeed from the same state, or the guard is written around specific test values rather than the rule. |
| **Structure and naming** | One cohesive class with descriptive names and no dead code. | There are unused fields, it prints to stdout instead of returning, or it has logic unrelated to a library book. |

> Passing every test is not enough on its own. A submission is accepted only when the design also clears the bar.

## Starter code
```java
class Book {

    public Book(String title, String author, String isbn) {

    }

    public boolean borrow() {

    }

    public boolean returnBook() {

    }

    public boolean isAvailable() {

    }

    public String getInfo() {

    }
}

/**
 * Your Book object will be instantiated and called as such:
 * Book obj = new Book(title, author, isbn);
 * boolean param_1 = obj.borrow();
 * boolean param_2 = obj.returnBook();
 * boolean param_3 = obj.isAvailable();
 * String param_4 = obj.getInfo();
 */
```

---
## Check your answer
Put your code in [`code/Book.java`](code/Book.java) (keep its `package librarybook.code;` line), then run:
```bash
practice/test.sh librarybook
```
Try it yourself first, then compare with the [solution](Solution.md).
