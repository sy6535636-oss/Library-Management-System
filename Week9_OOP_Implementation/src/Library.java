import java.util.*;
import java.util.stream.Collectors;

/**
 * Core Library class that manages all books, members, librarians, and borrow records.
 * This is the central controller of the Library Management System.
 * Demonstrates ENCAPSULATION through private collections with controlled access.
 *
 * @author Suraj (Student ID: 2510412225)
 * @version 1.0
 */
public class Library {

    private String libraryName;
    private Map<String, Book>       books;       // bookId -> Book
    private Map<String, Member>     members;     // memberId -> Member
    private Map<String, Librarian>  librarians;  // staffId -> Librarian
    private List<BorrowRecord>      borrowRecords;
    private int                     recordCounter;

    /**
     * Constructor for Library.
     * @param libraryName Name of the library
     */
    public Library(String libraryName) {
        this.libraryName = libraryName;
        this.books = new HashMap<>();
        this.members = new HashMap<>();
        this.librarians = new HashMap<>();
        this.borrowRecords = new ArrayList<>();
        this.recordCounter = 1;
    }

    // ===================== BOOK MANAGEMENT =====================

    /**
     * Adds a new book to the library.
     * @param book      Book object to add
     * @param librarian Librarian performing the action (can be null)
     */
    public void addBook(Book book, Librarian librarian) {
        if (books.containsKey(book.getBookId())) {
            System.out.println("  !! Book with ID " + book.getBookId() + " already exists.");
            return;
        }
        books.put(book.getBookId(), book);
        if (librarian != null) librarian.incrementBooksManaged();
        System.out.println("  >> Book added: " + book.getTitle());
    }

    /**
     * Removes a book from the library.
     * @param bookId ID of the book to remove
     */
    public void removeBook(String bookId) {
        if (!books.containsKey(bookId)) {
            System.out.println("  !! Book not found: " + bookId);
            return;
        }
        Book book = books.remove(bookId);
        System.out.println("  >> Book removed: " + book.getTitle());
    }

    /**
     * Searches for books by title (case-insensitive partial match).
     * @param keyword Search keyword
     * @return List of matching books
     */
    public List<Book> searchByTitle(String keyword) {
        String lowerKey = keyword.toLowerCase();
        return books.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(lowerKey))
                .collect(Collectors.toList());
    }

    /**
     * Searches for books by author (case-insensitive partial match).
     * @param author Author name keyword
     * @return List of matching books
     */
    public List<Book> searchByAuthor(String author) {
        String lowerAuthor = author.toLowerCase();
        return books.values().stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(lowerAuthor))
                .collect(Collectors.toList());
    }

    /**
     * Gets a book by ID.
     * @param bookId Book ID
     * @return Book object or null
     */
    public Book getBook(String bookId) {
        return books.get(bookId);
    }

    // ===================== MEMBER MANAGEMENT =====================

    /**
     * Registers a new member.
     * @param member Member object to register
     */
    public void registerMember(Member member) {
        if (members.containsKey(member.getMemberId())) {
            System.out.println("  !! Member ID already exists: " + member.getMemberId());
            return;
        }
        members.put(member.getMemberId(), member);
        System.out.println("  >> Member registered: " + member.getName());
    }

    /**
     * Removes a member from the library.
     * @param memberId ID of the member to remove
     */
    public void removeMember(String memberId) {
        Member member = members.get(memberId);
        if (member == null) {
            System.out.println("  !! Member not found: " + memberId);
            return;
        }
        if (!member.getBorrowedBookIds().isEmpty()) {
            System.out.println("  !! Cannot remove member with active borrows.");
            return;
        }
        members.remove(memberId);
        System.out.println("  >> Member removed: " + member.getName());
    }

    /**
     * Gets a member by ID.
     * @param memberId Member ID
     * @return Member object or null
     */
    public Member getMember(String memberId) {
        return members.get(memberId);
    }

    // ===================== LIBRARIAN MANAGEMENT =====================

    /**
     * Registers a librarian.
     * @param librarian Librarian object to register
     */
    public void registerLibrarian(Librarian librarian) {
        librarians.put(librarian.getStaffId(), librarian);
        System.out.println("  >> Librarian registered: " + librarian.getName());
    }

    // ===================== BORROW / RETURN =====================

    /**
     * Processes a book borrow request.
     * @param memberId ID of the borrowing member
     * @param bookId   ID of the book to borrow
     * @return true if successful
     */
    public boolean borrowBook(String memberId, String bookId) {
        Member member = members.get(memberId);
        Book book = books.get(bookId);

        if (member == null) {
            System.out.println("  !! Member not found: " + memberId);
            return false;
        }
        if (book == null) {
            System.out.println("  !! Book not found: " + bookId);
            return false;
        }
        if (!book.isAvailable()) {
            System.out.println("  !! No copies available for: " + book.getTitle());
            return false;
        }
        if (!member.canBorrow()) {
            System.out.println("  !! Member has reached the borrowing limit.");
            return false;
        }

        // Process the borrow
        book.borrowCopy();
        member.borrowBook(bookId);

        String recordId = "REC" + String.format("%04d", recordCounter++);
        BorrowRecord record = new BorrowRecord(recordId, bookId, book.getTitle(), memberId, member.getName());
        borrowRecords.add(record);

        System.out.println("  >> Borrowed successfully! Record ID: " + recordId);
        System.out.println("     " + member.getName() + " borrowed \"" + book.getTitle() + "\"");
        System.out.println("     Due date: " + record.getDueDate());
        return true;
    }

    /**
     * Processes a book return.
     * @param memberId ID of the returning member
     * @param bookId   ID of the book being returned
     * @return true if successful
     */
    public boolean returnBook(String memberId, String bookId) {
        Member member = members.get(memberId);
        Book book = books.get(bookId);

        if (member == null) {
            System.out.println("  !! Member not found: " + memberId);
            return false;
        }
        if (book == null) {
            System.out.println("  !! Book not found: " + bookId);
            return false;
        }
        if (!member.hasBorrowed(bookId)) {
            System.out.println("  !! Member " + member.getName() + " did not borrow Book ID: " + bookId);
            return false;
        }

        // Find the active borrow record
        BorrowRecord record = borrowRecords.stream()
                .filter(r -> r.getMemberId().equals(memberId)
                          && r.getBookId().equals(bookId)
                          && !r.isReturned())
                .findFirst()
                .orElse(null);

        if (record != null) {
            record.markAsReturned();
            if (record.isOverdue()) {
                System.out.println("  !! Book returned LATE by " + record.getOverdueDays() + " day(s).");
            }
        }

        book.returnCopy();
        member.returnBook(bookId);
        System.out.println("  >> Book returned: \"" + book.getTitle() + "\" by " + member.getName());
        return true;
    }

    // ===================== DISPLAY METHODS =====================

    /** Displays all books in the library. */
    public void displayAllBooks() {
        System.out.println("\n========== ALL BOOKS IN " + libraryName.toUpperCase() + " ==========");
        if (books.isEmpty()) {
            System.out.println("  (No books found)");
            return;
        }
        books.values().forEach(System.out::println);
        System.out.println("  Total books: " + books.size());
    }

    /** Displays all registered members. */
    public void displayAllMembers() {
        System.out.println("\n========== ALL MEMBERS ==========");
        if (members.isEmpty()) {
            System.out.println("  (No members found)");
            return;
        }
        members.values().forEach(System.out::println);
        System.out.println("  Total members: " + members.size());
    }

    /** Displays all borrow records. */
    public void displayBorrowRecords() {
        System.out.println("\n========== BORROW RECORDS ==========");
        if (borrowRecords.isEmpty()) {
            System.out.println("  (No records found)");
            return;
        }
        borrowRecords.forEach(System.out::println);
        long active = borrowRecords.stream().filter(r -> !r.isReturned()).count();
        long overdue = borrowRecords.stream().filter(BorrowRecord::isOverdue).count();
        System.out.println("  Total Records: " + borrowRecords.size()
                + " | Active: " + active + " | Overdue: " + overdue);
    }

    /** Displays all available (in-stock) books. */
    public void displayAvailableBooks() {
        System.out.println("\n========== AVAILABLE BOOKS ==========");
        List<Book> available = books.values().stream()
                .filter(Book::isAvailable)
                .collect(Collectors.toList());
        if (available.isEmpty()) {
            System.out.println("  (No books currently available)");
            return;
        }
        available.forEach(System.out::println);
        System.out.println("  Available titles: " + available.size());
    }

    // Getters
    public String getLibraryName()        { return libraryName; }
    public int getTotalBooks()            { return books.size(); }
    public int getTotalMembers()          { return members.size(); }
    public int getTotalBorrowRecords()    { return borrowRecords.size(); }

    /** Returns all books as a list (for GUI TableView). */
    public java.util.List<Book> getAllBooks() {
        return new java.util.ArrayList<>(books.values());
    }

    /** Returns all members as a list (for GUI TableView). */
    public java.util.List<Member> getAllMembers() {
        return new java.util.ArrayList<>(members.values());
    }

    /** Returns all borrow records (for GUI TableView). */
    public java.util.List<BorrowRecord> getBorrowRecords() {
        return new java.util.ArrayList<>(borrowRecords);
    }

    /** Count of books with at least one available copy. */
    public long countAvailableBooks() {
        return books.values().stream().filter(Book::isAvailable).count();
    }
}
