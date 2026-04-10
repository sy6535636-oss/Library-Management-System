/**
 * Represents a Book in the Library Management System.
 * Demonstrates ENCAPSULATION with private fields and public getters/setters.
 *
 * @author Suraj (Student ID: 2510412225)
 * @version 1.0
 */
public class Book {

    // Private fields - Encapsulation
    private String bookId;
    private String title;
    private String author;
    private String isbn;
    private String genre;
    private int totalCopies;
    private int availableCopies;

    /**
     * Constructor for Book.
     * @param bookId       Unique ID for the book
     * @param title        Title of the book
     * @param author       Author name
     * @param isbn         ISBN number
     * @param genre        Genre/category
     * @param totalCopies  Total copies in the library
     */
    public Book(String bookId, String title, String author, String isbn, String genre, int totalCopies) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.genre = genre;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies; // Initially all copies are available
    }

    // Getters
    public String getBookId()          { return bookId; }
    public String getTitle()           { return title; }
    public String getAuthor()          { return author; }
    public String getIsbn()            { return isbn; }
    public String getGenre()           { return genre; }
    public int getTotalCopies()        { return totalCopies; }
    public int getAvailableCopies()    { return availableCopies; }

    // Setters
    public void setTitle(String title)   { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setGenre(String genre)   { this.genre = genre; }

    /**
     * Checks if the book has at least one available copy.
     * @return true if available, false otherwise
     */
    public boolean isAvailable() {
        return availableCopies > 0;
    }

    /**
     * Decrements available copies when a book is borrowed.
     * @return true if successful, false if no copies available
     */
    public boolean borrowCopy() {
        if (availableCopies > 0) {
            availableCopies--;
            return true;
        }
        return false;
    }

    /**
     * Increments available copies when a book is returned.
     */
    public void returnCopy() {
        if (availableCopies < totalCopies) {
            availableCopies++;
        }
    }

    /**
     * Adds more copies to the library inventory.
     * @param count Number of copies to add
     */
    public void addCopies(int count) {
        totalCopies += count;
        availableCopies += count;
    }

    @Override
    public String toString() {
        return String.format("[%s] \"%s\" by %s | Genre: %s | ISBN: %s | Available: %d/%d",
                bookId, title, author, genre, isbn, availableCopies, totalCopies);
    }
}
