package model;

/** Life cycle of a loan: PENDING -> APPROVED -> ACTIVE -> COMPLETED (or REJECTED). */
public enum LoanStatus {
    PENDING, APPROVED, ACTIVE, REJECTED, COMPLETED
}
