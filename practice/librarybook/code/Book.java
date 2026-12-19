package librarybook.code;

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
        if (available) {
            available = false;
            return true;
        }
        return false;
    }

    public boolean returnBook() {
        if (!available) {
            available = true;
            return true;
        }
        return false;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getInfo() {
        String status = available ? "Available" : "Borrowed";
        return title + " by " + author + " (ISBN: " + isbn + ") - " + status;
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
