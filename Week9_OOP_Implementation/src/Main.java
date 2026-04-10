/**
 * Main class for the Library Management System.
 * Demonstrates the full OOP architecture with test cases.
 *
 * OOP Principles Demonstrated:
 *  - Encapsulation  : Private fields with getters/setters in all classes
 *  - Inheritance    : Member and Librarian extend abstract Person
 *  - Polymorphism   : displayInfo() overridden in Member and Librarian
 *  - Abstraction    : Abstract Person class with abstract displayInfo() method
 *
 * @author Suraj (Student ID: 2510412225)
 * @version 1.0
 */
public class Main {

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║      LIBRARY MANAGEMENT SYSTEM v1.0         ║");
        System.out.println("║     CIS096-1 - Week 9 OOP Implementation    ║");
        System.out.println("╚══════════════════════════════════════════════╝\n");

        // ---- TEST 1: Create Library ----
        printTestHeader("TEST 1: Initialise Library");
        Library library = new Library("University of Bedfordshire Library");
        System.out.println("  >> Library created: " + library.getLibraryName());

        // ---- TEST 2: Register Librarians ----
        printTestHeader("TEST 2: Register Librarians (Inheritance Demo)");
        Librarian lib1 = new Librarian("STF001", "Alice Johnson", "alice@uob.ac.uk", "01234567890", "Main Desk");
        Librarian lib2 = new Librarian("STF002", "Bob Williams", "bob@uob.ac.uk",   "09876543210", "Digital Resources");
        library.registerLibrarian(lib1);
        library.registerLibrarian(lib2);

        // Polymorphism demo - Person reference calling overridden displayInfo()
        System.out.println("\n  >> Polymorphism - calling displayInfo() via Person reference:");
        Person personRef = lib1; // Person reference pointing to Librarian object
        personRef.displayInfo(); // Calls Librarian's version - Polymorphism!

        // ---- TEST 3: Add Books ----
        printTestHeader("TEST 3: Add Books to Library");
        Book b1 = new Book("B001", "Clean Code",                "Robert C. Martin", "978-0132350884", "Programming",  3);
        Book b2 = new Book("B002", "The Great Gatsby",          "F. Scott Fitzgerald","978-0743273565","Fiction",      2);
        Book b3 = new Book("B003", "Introduction to Algorithms","Cormen et al.",    "978-0262033848", "Computing",    2);
        Book b4 = new Book("B004", "Harry Potter and the Sorcerer's Stone", "J.K. Rowling", "978-0439708180", "Fantasy", 4);
        Book b5 = new Book("B005", "Java: The Complete Reference", "Herbert Schildt","978-1260440249","Programming",  3);

        library.addBook(b1, lib1);
        library.addBook(b2, lib1);
        library.addBook(b3, lib2);
        library.addBook(b4, lib2);
        library.addBook(b5, lib1);
        library.displayAllBooks();

        // ---- TEST 4: Register Members ----
        printTestHeader("TEST 4: Register Members (Inheritance Demo)");
        Member m1 = new Member("MEM001", "Suraj Tamang",   "suraj@student.uob.ac.uk", "07700900111");
        Member m2 = new Member("MEM002", "Priya Sharma",   "priya@student.uob.ac.uk", "07700900222");
        Member m3 = new Member("MEM003", "James Carter",   "james@student.uob.ac.uk", "07700900333");
        library.registerMember(m1);
        library.registerMember(m2);
        library.registerMember(m3);
        library.displayAllMembers();

        // ---- TEST 5: Borrow Books ----
        printTestHeader("TEST 5: Borrow Books");
        System.out.println("\n  -- Suraj borrows Clean Code and Harry Potter:");
        library.borrowBook("MEM001", "B001");
        library.borrowBook("MEM001", "B004");

        System.out.println("\n  -- Priya borrows Harry Potter and Introduction to Algorithms:");
        library.borrowBook("MEM002", "B004");
        library.borrowBook("MEM002", "B003");

        System.out.println("\n  -- James borrows Java Complete Reference:");
        library.borrowBook("MEM003", "B005");

        library.displayAvailableBooks();
        library.displayBorrowRecords();

        // ---- TEST 6: Edge Case - Borrow unavailable book ----
        printTestHeader("TEST 6: Edge Case - Borrow when no copies left");
        Book b6 = new Book("B006", "Rare Book", "Rare Author", "000-0000000000", "Rare", 1);
        library.addBook(b6, lib1);
        library.borrowBook("MEM001", "B006"); // First borrow - should work
        System.out.println("  -- Trying to borrow the same book again (no copies left):");
        library.borrowBook("MEM002", "B006"); // Should fail - no copies

        // ---- TEST 7: Edge Case - Duplicate borrow ----
        printTestHeader("TEST 7: Edge Case - Member already has this book");
        System.out.println("  -- Suraj tries to borrow Clean Code again:");
        library.borrowBook("MEM001", "B001"); // Should fail - already has it

        // ---- TEST 8: Return Books ----
        printTestHeader("TEST 8: Return Books");
        System.out.println("  -- Suraj returns Clean Code:");
        library.returnBook("MEM001", "B001");
        System.out.println("  -- Priya returns Harry Potter:");
        library.returnBook("MEM002", "B004");

        library.displayAvailableBooks();

        // ---- TEST 9: Search Books ----
        printTestHeader("TEST 9: Search Books");
        System.out.println("  -- Search by title keyword 'java':");
        library.searchByTitle("java").forEach(System.out::println);

        System.out.println("\n  -- Search by author 'martin':");
        library.searchByAuthor("martin").forEach(System.out::println);

        System.out.println("\n  -- Search by title 'xyz' (not found):");
        var results = library.searchByTitle("xyz");
        if (results.isEmpty()) System.out.println("  (No books found matching 'xyz')");

        // ---- TEST 10: Polymorphism Demo ----
        printTestHeader("TEST 10: Polymorphism Demo - displayInfo()");
        System.out.println("  -- Calling displayInfo() on Member (via Person reference):");
        Person personMember = m1;
        personMember.displayInfo(); // Calls Member's version

        System.out.println("\n  -- Calling displayInfo() on Librarian (via Person reference):");
        Person personLib = lib2;
        personLib.displayInfo(); // Calls Librarian's version

        // ---- TEST 11: Invalid Operations ----
        printTestHeader("TEST 11: Edge Cases - Invalid Operations");
        System.out.println("  -- Return a book not borrowed by this member:");
        library.returnBook("MEM003", "B001");

        System.out.println("  -- Borrow a non-existent book:");
        library.borrowBook("MEM001", "B999");

        System.out.println("  -- Register existing member again:");
        library.registerMember(new Member("MEM001", "Duplicate", "dup@email.com", "000"));

        // ---- TEST 12: Final Summary ----
        printTestHeader("FINAL SUMMARY");
        System.out.println("  Library  : " + library.getLibraryName());
        System.out.println("  Books    : " + library.getTotalBooks());
        System.out.println("  Members  : " + library.getTotalMembers());
        System.out.println("  Records  : " + library.getTotalBorrowRecords());
        library.displayBorrowRecords();

        System.out.println("\n╔══════════════════════════════════════════════╗");
        System.out.println("║       ALL TESTS COMPLETED SUCCESSFULLY      ║");
        System.out.println("╚══════════════════════════════════════════════╝");
    }

    /** Helper to print formatted test section headers. */
    private static void printTestHeader(String title) {
        System.out.println("\n--------------------------------------------------");
        System.out.println("  " + title);
        System.out.println("--------------------------------------------------");
    }
}
