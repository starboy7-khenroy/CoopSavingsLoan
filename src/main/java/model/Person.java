package model;

/**
 * Abstract parent class for any person in the system.
 * ABSTRACTION: we never create a plain "Person"; we create a Member (or Administrator).
 * ENCAPSULATION: fields are private and accessed only through getters/setters.
 */
public abstract class Person {
    private int id;
    private String fullName;
    private String phone;

    public Person(int id, String fullName, String phone) {
        this.id = id;
        setFullName(fullName);
        this.phone = phone;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        this.fullName = fullName.trim();
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    /** Every subclass must say what role it plays (POLYMORPHISM). */
    public abstract String getRole();

    @Override
    public String toString() {
        return getRole() + ": " + fullName;
    }
}
