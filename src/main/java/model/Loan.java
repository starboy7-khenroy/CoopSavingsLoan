package model;

import java.time.LocalDate;

/**
 * A loan and its terms.
 * ENCAPSULATION: status can only change through approve(), reject(), activate()
 * and markCompleted(), which enforce the correct order.
 */
public class Loan {
    // STATIC MEMBERS: rules shared by every loan (agreed by the group)
    public static final double MAX_LOAN_MULTIPLIER = 3.0;
    public static final double DEFAULT_INTEREST_RATE = 0.10;

    private int loanId;
    private int memberId;
    private double principal;
    private double interestRate;
    private int durationMonths;
    private double totalPayable;
    private LocalDate applicationDate;
    private LocalDate approvalDate;
    private LoanStatus status;

    /** New application: calculates total payable using an InterestPolicy. */
    public Loan(int memberId, double principal, int durationMonths, InterestPolicy policy) {
        if (principal <= 0 || durationMonths <= 0) {
            throw new IllegalArgumentException("Loan amount and duration must be positive.");
        }
        double interest = policy.calculateInterest(principal, durationMonths);
        this.loanId = 0;
        this.memberId = memberId;
        this.principal = principal;
        this.interestRate = interest / principal;
        this.durationMonths = durationMonths;
        this.totalPayable = principal + interest;
        this.applicationDate = LocalDate.now();
        this.status = LoanStatus.PENDING;
    }

    /** Used when loading an existing loan from the database. */
    public Loan(int loanId, int memberId, double principal, double interestRate,
                int durationMonths, double totalPayable, LocalDate applicationDate,
                LocalDate approvalDate, LoanStatus status) {
        this.loanId = loanId;
        this.memberId = memberId;
        this.principal = principal;
        this.interestRate = interestRate;
        this.durationMonths = durationMonths;
        this.totalPayable = totalPayable;
        this.applicationDate = applicationDate;
        this.approvalDate = approvalDate;
        this.status = status;
    }

    /** Eligibility rule: loan must not exceed 3 times total savings. */
    public static boolean isWithinLimit(double requestedAmount, double totalSavings) {
        return requestedAmount <= totalSavings * MAX_LOAN_MULTIPLIER;
    }

    public void approve() {
        requireStatus(LoanStatus.PENDING, "approve");
        status = LoanStatus.APPROVED;
        approvalDate = LocalDate.now();
    }

    public void reject() {
        requireStatus(LoanStatus.PENDING, "reject");
        status = LoanStatus.REJECTED;
    }

    /** Called when the money is paid out (disbursed). */
    public void activate() {
        requireStatus(LoanStatus.APPROVED, "disburse");
        status = LoanStatus.ACTIVE;
    }

    public void markCompleted() {
        requireStatus(LoanStatus.ACTIVE, "complete");
        status = LoanStatus.COMPLETED;
    }

    private void requireStatus(LoanStatus expected, String action) {
        if (status != expected) {
            throw new IllegalStateException(
                "Cannot " + action + " a loan that is " + status + ".");
        }
    }

    public double getMonthlyInstallment() { return totalPayable / durationMonths; }

    public int getLoanId() { return loanId; }
    public void setLoanId(int loanId) { this.loanId = loanId; }
    public int getMemberId() { return memberId; }
    public double getPrincipal() { return principal; }
    public double getInterestRate() { return interestRate; }
    public int getDurationMonths() { return durationMonths; }
    public double getTotalPayable() { return totalPayable; }
    public LocalDate getApplicationDate() { return applicationDate; }
    public LocalDate getApprovalDate() { return approvalDate; }
    public LoanStatus getStatus() { return status; }
}
