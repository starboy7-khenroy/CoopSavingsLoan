package service;

import dao.MemberDao;
import model.Member;
import model.MemberStatus;

import java.sql.SQLException;
import java.util.List;


 //Coordinates member operations and business validation between the UI and MemberDao.
public class MemberService {

    // Data-access dependency used to persist and query member records in SQLite.
    private final MemberDao memberDao;

    public MemberService(MemberDao memberDao) {
        this.memberDao = memberDao;
    }

    /** Registers a new member using Member's 3-arg constructor (defaults dateJoined and ACTIVE status). */
    public Member registerMember(String fullName, String phone, String address) throws SQLException {
        // Reject blank inputs before opening a database connection or inserting a row.
        requireNonBlank(fullName, "Full name is required.");
        requireNonBlank(phone, "Phone number is required.");
        requireNonBlank(address, "Address is required.");

        Member member = new Member(fullName.trim(), phone.trim(), address.trim());
        memberDao.insert(member);
        return member;
    }

    public Member getMemberById(int id) throws SQLException {
        requireValidId(id);
        return memberDao.findById(id);
    }

    public List<Member> getAllMembers() throws SQLException {
        return memberDao.findAll();
    }

    /** Updates an existing member's profile and status while preserving dateJoined. */
    public boolean updateMemberDetails(int id, String fullName, String phone, String address, MemberStatus status)
            throws SQLException {
        requireValidId(id);
        requireNonBlank(fullName, "Full name is required.");
        requireNonBlank(phone, "Phone number is required.");
        requireNonBlank(address, "Address is required.");

        if (status == null) {
            throw new IllegalArgumentException("Member status is required.");
        }

        // Fetch existing row first so we only update records that exist in the database.
        Member existing = memberDao.findById(id);
        if (existing == null) {
            return false;
        }

        // ENCAPSULATION: update fields through public setters rather than direct field access.
        existing.setFullName(fullName.trim());
        existing.setPhone(phone.trim());
        existing.setAddress(address.trim());
        existing.setStatus(status);

        return memberDao.update(existing);
    }

    public boolean deleteMember(int id) throws SQLException {
        requireValidId(id);
        return memberDao.deleteById(id);
    }

    /** Ensures IDs passed into lookups, updates, and deletes are positive numbers. */
    private void requireValidId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Member ID must be greater than zero.");
        }
    }

    /** Ensures required string fields are neither null nor empty/whitespace. */
    private void requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}