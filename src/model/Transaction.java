package model;

import javafx.beans.property.*;

/**
 * Transaction.java — Model class representing a book issue/return record.
 * Uses JavaFX Properties for TableView binding.
 */
public class Transaction {

    private final IntegerProperty id         = new SimpleIntegerProperty();
    private final IntegerProperty userId     = new SimpleIntegerProperty();
    private final IntegerProperty bookId     = new SimpleIntegerProperty();
    private final StringProperty  userName   = new SimpleStringProperty();
    private final StringProperty  bookTitle  = new SimpleStringProperty();
    private final StringProperty  issueDate  = new SimpleStringProperty();
    private final StringProperty  dueDate    = new SimpleStringProperty();
    private final StringProperty  returnDate = new SimpleStringProperty();
    private final DoubleProperty  fine       = new SimpleDoubleProperty();
    private final StringProperty  status     = new SimpleStringProperty();

    public Transaction() {}

    // ─── ID ──────────────────────────────────────────────────────────
    public int     getId()              { return id.get(); }
    public void    setId(int v)         { id.set(v); }
    public IntegerProperty idProperty() { return id; }

    // ─── User ID / Book ID ───────────────────────────────────────────
    public int  getUserId()             { return userId.get(); }
    public void setUserId(int v)        { userId.set(v); }
    public int  getBookId()             { return bookId.get(); }
    public void setBookId(int v)        { bookId.set(v); }

    // ─── User Name ───────────────────────────────────────────────────
    public String  getUserName()              { return userName.get(); }
    public void    setUserName(String v)      { userName.set(v); }
    public StringProperty userNameProperty()  { return userName; }

    // ─── Book Title ──────────────────────────────────────────────────
    public String  getBookTitle()              { return bookTitle.get(); }
    public void    setBookTitle(String v)      { bookTitle.set(v); }
    public StringProperty bookTitleProperty()  { return bookTitle; }

    // ─── Issue Date ──────────────────────────────────────────────────
    public String  getIssueDate()              { return issueDate.get(); }
    public void    setIssueDate(String v)      { issueDate.set(v); }
    public StringProperty issueDateProperty()  { return issueDate; }

    // ─── Due Date ────────────────────────────────────────────────────
    public String  getDueDate()              { return dueDate.get(); }
    public void    setDueDate(String v)      { dueDate.set(v); }
    public StringProperty dueDateProperty()  { return dueDate; }

    // ─── Return Date ─────────────────────────────────────────────────
    public String  getReturnDate()              { return returnDate.get(); }
    public void    setReturnDate(String v)      { returnDate.set(v); }
    public StringProperty returnDateProperty()  { return returnDate; }

    // ─── Fine ────────────────────────────────────────────────────────
    public double  getFine()              { return fine.get(); }
    public void    setFine(double v)      { fine.set(v); }
    public DoubleProperty fineProperty()  { return fine; }

    // ─── Status ──────────────────────────────────────────────────────
    public String  getStatus()              { return status.get(); }
    public void    setStatus(String v)      { status.set(v); }
    public StringProperty statusProperty()  { return status; }
}
