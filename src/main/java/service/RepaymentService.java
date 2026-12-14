package service;

import dao.LoanDAO;
import dao.TransactionDAO;
import model.Loan;
import model.LoanStatus;
import model.Repayment;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Rules for loan repayments. OWNER: Darasimi.
 *  - loan must exist and be ACTIVE (money already paid out)
 *  - amount must be greater than zero
 *  - amount cannot be more than what is still owed (loan + 10% interest - already repaid)
 * After a repayment, if nothing is owed any more, the loan becomes COMPLETED.
 */
public class RepaymentService {
    private final LoanDAO loanDAO = new LoanDAO();
    private final TransactionDAO txnDAO = new TransactionDAO();
    private final LoanService loanService = new LoanService();

    public Repayment recordRepayment(int loanId, double amount, String note) throws SQLException {
        Loan loan = loanDAO.findById(loanId);
        if (loan == null) {
            throw new IllegalArgumentException("Loan " + loanId + " does not exist.");
        }
        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new IllegalStateException(
                "Only ACTIVE (disbursed) loans can be repaid. This loan is " + loan.getStatus() + ".");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Repayment must be greater than zero.");
        }
        double owed = loanService.getOutstandingBalance(loanId);
        if (amount > owed + 0.005) {
            throw new IllegalStateException(String.format(
                "Repayment of NGN %,.2f is more than the outstanding balance of NGN %,.2f.",
                amount, owed));
        }
        Repayment repayment = new Repayment(0, loan.getMemberId(), loanId, amount,
                LocalDate.now(), note == null ? "" : note);
        txnDAO.save(repayment);
        loanService.completeIfFullyRepaid(loanId);   // marks the loan COMPLETED when fully paid
        return repayment;
    }

    /** What is still owed on a loan. */
    public double getOutstandingBalance(int loanId) throws SQLException {
        return loanService.getOutstandingBalance(loanId);
    }
}
