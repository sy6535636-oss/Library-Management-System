import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Library Member who can borrow and return books.
 * Demonstrates INHERITANCE (extends Person) and ENCAPSULATION.
 *
 * @author Suraj (Student ID: 2510412225)
 * @version 1.0
 */
public class Member extends Person {

    private static final int MAX_BORROW_LIMIT = 5; // Maximum books a member can borrow

    private String memberId;
    private List<String> borrowedBookIds; // Stores Book IDs currently borrowed
    private int totalBorrowedCount;       // Lifetime count of books borrowed

    /**
     * Constructor for Member.
     * Calls super() to initialize inherited Person fields.
     *
     * @param memberId    Unique member ID
     * @param name        Full name
     * @param email       Email address
     * @param phoneNumber Contact phone
     */
    public Member(String memberId, String name, String email, String phoneNumber) {
        super(name, email, phoneNumber); // Call parent constructor - Inheritance
        this.memberId = memberId;
        this.borrowedBookIds = new ArrayList<>();
        this.totalBorrowedCount = 0;
    }

    // Getters
    public String getMemberId()              { return memberId; }
    public List<String> getBorrowedBookIds() { return borrowedBookIds; }
    public int getTotalBorrowedCount()       { return totalBorrowedCount; }
    public int getCurrentBorrowCount()       { return borrowedBookIds.size(); }

    /**
     * Checks if member has reached the borrowing limit.
     * @return true if member can borrow more books
     */
    public boolean canBorrow() {
        return borrowedBookIds.size() < MAX_BORROW_LIMIT;
    }

    /**
     * Records a borrowed book for this member.
     * @param bookId ID of the book being borrowed
     * @return true if successful, false if borrow limit reached
     */
    public boolean borrowBook(String bookId) {
        if (!canBorrow()) {
            System.out.println("  !! Member " + getName() + " has reached the borrow limit of " + MAX_BORROW_LIMIT);
            return false;
        }
        if (borrowedBookIds.contains(bookId)) {
            System.out.println("  !! Member already has a copy of Book ID: " + bookId);
            return false;
        }
        borrowedBookIds.add(bookId);
        totalBorrowedCount++;
        return true;
    }

    /**
     * Records a returned book for this member.
     * @param bookId ID of the book being returned
     * @return true if successful, false if book wasn't borrowed by this member
     */
    public boolean returnBook(String bookId) {
        return borrowedBookIds.remove(bookId);
    }

    /**
     * Checks if the member currently has a specific book.
     * @param bookId ID of the book to check
     * @return true if member has it
     */
    public boolean hasBorrowed(String bookId) {
        return borrowedBookIds.contains(bookId);
    }

    /**
     * Overrides abstract displayInfo() from Person - demonstrates POLYMORPHISM.
     */
    @Override
    public void displayInfo() {
        System.out.println("=== MEMBER INFO ===");
        System.out.println("  Member ID   : " + memberId);
        System.out.println("  Name        : " + getName());
        System.out.println("  Email       : " + getEmail());
        System.out.println("  Phone       : " + getPhoneNumber());
        System.out.println("  Currently Borrowed: " + borrowedBookIds.size() + "/" + MAX_BORROW_LIMIT);
        System.out.println("  Total Borrowed (all time): " + totalBorrowedCount);
        if (!borrowedBookIds.isEmpty()) {
            System.out.println("  Book IDs Held: " + borrowedBookIds);
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Email: %s | Borrowed: %d/%d",
                memberId, getName(), getEmail(), borrowedBookIds.size(), MAX_BORROW_LIMIT);
    }
}
