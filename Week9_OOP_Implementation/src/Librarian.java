/**
 * Represents a Librarian (staff member) in the Library Management System.
 * Demonstrates INHERITANCE (extends Person) and POLYMORPHISM (overrides displayInfo).
 *
 * @author Suraj (Student ID: 2510412225)
 * @version 1.0
 */
public class Librarian extends Person {

    private String staffId;
    private String department;
    private int booksManaged; // Count of books this librarian has added

    /**
     * Constructor for Librarian.
     * Uses super() to initialize inherited Person attributes.
     *
     * @param staffId    Unique staff ID
     * @param name       Full name
     * @param email      Email address
     * @param phone      Contact phone
     * @param department Department/section name
     */
    public Librarian(String staffId, String name, String email, String phone, String department) {
        super(name, email, phone); // Inheritance - calling parent constructor
        this.staffId = staffId;
        this.department = department;
        this.booksManaged = 0;
    }

    // Getters
    public String getStaffId()     { return staffId; }
    public String getDepartment()  { return department; }
    public int getBooksManaged()   { return booksManaged; }

    // Setter
    public void setDepartment(String department) { this.department = department; }

    /**
     * Increments the count of books managed by this librarian.
     */
    public void incrementBooksManaged() {
        booksManaged++;
    }

    /**
     * Overrides abstract displayInfo() from Person - demonstrates POLYMORPHISM.
     * Each subclass of Person has its own unique implementation.
     */
    @Override
    public void displayInfo() {
        System.out.println("=== LIBRARIAN INFO ===");
        System.out.println("  Staff ID   : " + staffId);
        System.out.println("  Name       : " + getName());
        System.out.println("  Email      : " + getEmail());
        System.out.println("  Phone      : " + getPhoneNumber());
        System.out.println("  Department : " + department);
        System.out.println("  Books Managed: " + booksManaged);
    }

    @Override
    public String toString() {
        return String.format("[%s] Librarian: %s | Dept: %s | Books Managed: %d",
                staffId, getName(), department, booksManaged);
    }
}
