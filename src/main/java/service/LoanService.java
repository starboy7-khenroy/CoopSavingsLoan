package service;

import dao.LoanDAO;
import dao.TransactionDAO;
import model.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Business rules for loans. OWNER: Group leader.
 * The menu never touches the database; it only calls this class.
 *
 * RULES (agreed by the group):
 *  - only ACTIVE members can apply
 *  - member must have savings greater than zero
 *  - loan cannot exceed 3 x total savings
 *  - only one open loan (PENDING / APPROVED / ACTIVE) per member
 *  - 10% flat interest
 */
public class LoanService {
    private final LoanDAO loanDAO = new LoanDAO();
    private final TransactionDAO txnDAO = new TransactionDAO();
    private final InterestPolicy interestPolicy;   // ABSTRACTION: depends on the interface

    public LoanService() {
        this(new FlatRateInterest());
    }

    public LoanService(InterestPolicy interestPolicy) {
        this.interestPolicy = interestPolicy;
    }

    /** Step 1: member applies. Creates a PENDING loan if every rule passes. */
    public Loan applyForLoan(int memberId, double amount, int months) throws SQLException {
        String status = loanDAO.getMemberStatus(memberId);
        if (status == null) {
            throw new IllegalArgumentException("Member " + memberId + " does not exist.");
        }
        if (!status.equals("ACTIVE")) {
            throw new IllegalStateException("Only active members can apply for a loan.");
        }
        if (amount <= 0 || months <= 0) {
            throw new IllegalArgumentException("Loan amount and duration must be greater than zero.");
        }
        double savings = txnDAO.getTotalSavings(memberId);
        if (savings <= 0) {
            throw new IllegalStateException("Member has no savings, so cannot apply for a loan.");
        }
        if (!Loan.isWithinLimit(amount, savings)) {
            throw new IllegalStateException(String.format(
                "Loan too large. Maximum for this member is NGN %,.2f (3 x savings of NGN %,.2f).",
                savings * Loan.MAX_LOAN_MULTIPLIER, savings));
        }
        if (loanDAO.hasOpenLoan(memberId)) {
            throw new IllegalStateException(
                "Member already has a pending, approved or active loan.");
        }
        Loan loan = new Loan(memberId, amount, months, interestPolicy);
        loanDAO.save(loan);
        return loan;
    }

    /** Step 2: administrator approves a PENDING loan. */
    public Loan approve(int loanId) throws SQLException {
        Loan loan = getLoanOrThrow(loanId);
        loan.approve();                 // Loan enforces PENDING -> APPROVED
        loanDAO.updateStatus(loan);
        return loan;
    }

    public Loan reject(int loanId) throws SQLException {
        Loan loan = getLoanOrThrow(loanId);
        loan.reject();                  // PENDING -> REJECTED
        loanDAO.updateStatus(loan);
        return loan;
    }

    /** Step 3: money is paid out. Loan becomes ACTIVE and a DISBURSEMENT is recorded. */
    public Loan disburse(int loanId) throws SQLException {
        Loan loan = getLoanOrThrow(loanId);
        loan.activate();                // APPROVED -> ACTIVE (throws if the order is wrong)
        txnDAO.save(new LoanDisbursement(0, loan.getMemberId(), loan.getLoanId(),
                loan.getPrincipal(), LocalDate.now(), "Loan disbursed"));
        loanDAO.updateStatus(loan);
        return loan;
    }

    /** Outstanding = total payable (loan + interest) minus all repayments. */
    public double getOutstandingBalance(int loanId) throws SQLException {
        Loan loan = getLoanOrThrow(loanId);
        double balance = loan.getTotalPayable() - txnDAO.getTotalRepaid(loanId);
        return balance < 0.005 ? 0 : balance;
    }

    /**
     * Darasimi: call this right AFTER saving a repayment.
     * If nothing is owed any more, the loan becomes COMPLETED.
     */
    public void completeIfFullyRepaid(int loanId) throws SQLException {
        Loan loan = getLoanOrThrow(loanId);
        if (loan.getStatus() == LoanStatus.ACTIVE && getOutstandingBalance(loanId) == 0) {
            loan.markCompleted();
            loanDAO.updateStatus(loan);
        }
    }

    public List<Loan> getPendingLoans() throws SQLException {
        return loanDAO.findByStatus(LoanStatus.PENDING);
    }

    public List<Loan> getApprovedLoans() throws SQLException {
        return loanDAO.findByStatus(LoanStatus.APPROVED);
    }

    public List<Loan> getLoansForMember(int memberId) throws SQLException {
        return loanDAO.findByMember(memberId);
    }

    private Loan getLoanOrThrow(int loanId) throws SQLException {
        Loan loan = loanDAO.findById(loanId);
        if (loan == null) {
            throw new IllegalArgumentException("Loan " + loanId + " does not exist.");
        }
        return loan;
    }
}
