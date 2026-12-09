package model;

import java.time.LocalDate;

/**
 * A cooperative member. INHERITANCE: Member extends Person.
 */
public class Member extends Person {
    private String address;
    private LocalDate dateJoined;
    private MemberStatus status;

    /** Used when loading an existing member from the database. */
    public Member(int id, String fullName, String phone, String address,
                  LocalDate dateJoined, MemberStatus status) {
        super(id, fullName, phone);
        this.address = address;
        this.dateJoined = dateJoined;
        this.status = status;
    }

    /** CONSTRUCTOR OVERLOADING: used when registering a brand-new member. */
    public Member(String fullName, String phone, String address) {
        this(0, fullName, phone, address, LocalDate.now(), MemberStatus.ACTIVE);
    }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public LocalDate getDateJoined() { return dateJoined; }

    public MemberStatus getStatus() { return status; }
    public void setStatus(MemberStatus status) { this.status = status; }

    public boolean isActive() { return status == MemberStatus.ACTIVE; }

    /** METHOD OVERRIDING: implements the abstract method from Person. */
    @Override
    public String getRole() { return "Member"; }
}
