/**
 * Abstract base class representing a person in the Library Management System.
 * Demonstrates ABSTRACTION and ENCAPSULATION OOP principles.
 * 
 * @author Suraj (Student ID: 2510412225)
 * @version 1.0
 */
public abstract class Person {

    // Private fields - Encapsulation
    private String name;
    private String email;
    private String phoneNumber;

    /**
     * Constructor for Person.
     * @param name        Full name of the person
     * @param email       Email address
     * @param phoneNumber Contact phone number
     */
    public Person(String name, String email, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    // Getters
    public String getName()        { return name; }
    public String getEmail()       { return email; }
    public String getPhoneNumber() { return phoneNumber; }

    // Setters
    public void setName(String name)               { this.name = name; }
    public void setEmail(String email)             { this.email = email; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    /**
     * Abstract method - forces subclasses to implement their own display logic.
     * Demonstrates ABSTRACTION.
     */
    public abstract void displayInfo();

    /**
     * Overridden toString - demonstrates POLYMORPHISM.
     */
    @Override
    public String toString() {
        return "Name: " + name + " | Email: " + email + " | Phone: " + phoneNumber;
    }
}
