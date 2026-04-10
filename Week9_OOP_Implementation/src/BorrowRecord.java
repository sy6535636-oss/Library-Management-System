import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Represents a borrowing transaction record in the Library Management System.
 * Tracks which member borrowed which book, when, and when it was returned.
 * Demonstrates ENCAPSULATION.
 *
 * @author Suraj (Student ID: 2510412225)
 * @version 1.0
 */
public class BorrowRecord {

    private static final int LOAN_PERIOD_DAYS = 14; // 2 weeks loan period
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private String recordId;
    private String bookId;
    private String bookTitle;
    private String memberId;
    private String memberName;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private boolean isReturned;

    /**
     * Constructor - creates a new borrow record on the current date.
     *
     * @param recordId   Unique record ID
     * @param bookId     ID of the book borrowed
     * @param bookTitle  Title of the book (stored for display convenience)
     * @param memberId   ID of the member who borrowed
     * @param memberName Name of the member (stored for display convenience)
     */
    public BorrowRecord(String recordId, String bookId, String bookTitle,
                        String memberId, String memberName) {
        this.recordId = recordId;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.memberId = memberId;
        this.memberName = memberName;
        this.borrowDate = LocalDate.now();
        this.dueDate = borrowDate.plusDays(LOAN_PERIOD_DAYS);
        this.returnDate = null;
        this.isReturned = false;
    }

    // Getters
    public String getRecordId()   { return recordId; }
    public String getBookId()     { return bookId; }
    public String getBookTitle()  { return bookTitle; }
    public String getMemberId()   { return memberId; }
    public String getMemberName() { return memberName; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate()    { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public boolean isReturned()   { return isReturned; }

    /**
     * Marks this record as returned on today's date.
     */
    public void markAsReturned() {
        this.returnDate = LocalDate.now();
        this.isReturned = true;
    }

    /**
     * Checks if the loan is overdue (not returned and past due date).
     * @return true if overdue
     */
    public boolean isOverdue() {
        if (isReturned) return false;
        return LocalDate.now().isAfter(dueDate);
    }

    /**
     * Calculates the number of overdue days (0 if not overdue).
     * @return number of overdue days
     */
    public long getOverdueDays() {
        if (!isOverdue()) return 0;
        return ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }

    @Override
    public String toString() {
        String status = isReturned
                ? "Returned on: " + returnDate.format(DATE_FORMAT)
                : (isOverdue() ? "OVERDUE by " + getOverdueDays() + " days!" : "Active");

        return String.format("Record[%s] | Book: \"%s\" | Member: %s | Borrowed: %s | Due: %s | Status: %s",
                recordId, bookTitle, memberName,
                borrowDate.format(DATE_FORMAT),
                dueDate.format(DATE_FORMAT),
                status);
    }
}
