package ui;

import dao.LoanDAO;
import dao.TransactionDAO;
import model.Loan;
import model.Repayment;
import model.Transaction;
import service.RepaymentService;
import util.ConsoleInput;

import java.sql.SQLException;
import java.util.List;

/** Console menu for repayments. OWNER: Darasimi. */
public class RepaymentMenu {
    private final RepaymentService service = new RepaymentService();
    private final LoanDAO loanDAO = new LoanDAO();
    private final TransactionDAO txnDAO = new TransactionDAO();

    public void run() {
        boolean back = false;
        while (!back) {
            System.out.println("\n----- REPAYMENTS -----");
            System.out.println("1. Record a repayment");
            System.out.println("2. Check a loan's outstanding balance");
            System.out.println("3. View a member's transaction history");
            System.out.println("0. Back");
            String choice = ConsoleInput.readLine("Choose an option: ");
            try {
                switch (choice) {
                    case "1" -> record();
                    case "2" -> checkBalance();
                    case "3" -> history();
                    case "0" -> back = true;
                    default -> System.out.println("Invalid option.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Not allowed: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void record() throws SQLException {
        int loanId = ConsoleInput.readInt("Loan ID: ");
        double amount = ConsoleInput.readAmount("Repayment amount (NGN): ");
        String note = ConsoleInput.readLine("Note (optional): ");
        Repayment r = service.recordRepayment(loanId, amount, note);
        System.out.println("Repayment saved: " + r.getSummary());
        double left = service.getOutstandingBalance(loanId);
        System.out.println("Outstanding balance now: " + ConsoleInput.money(left));
        if (left == 0) {
            System.out.println("This loan is fully repaid (COMPLETED).");
        }
    }

    private void checkBalance() throws SQLException {
        int loanId = ConsoleInput.readInt("Loan ID: ");
        Loan loan = loanDAO.findById(loanId);
        if (loan == null) {
            throw new IllegalArgumentException("Loan " + loanId + " does not exist.");
        }
        double repaid = txnDAO.getTotalRepaid(loanId);
        System.out.println("Loan " + loanId + " (" + loan.getStatus() + ")");
        System.out.println("  Total payable: " + ConsoleInput.money(loan.getTotalPayable()));
        System.out.println("  Repaid so far: " + ConsoleInput.money(repaid));
        System.out.println("  Outstanding:   " + ConsoleInput.money(service.getOutstandingBalance(loanId)));
    }

    private void history() throws SQLException {
        int memberId = ConsoleInput.readInt("Member ID: ");
        List<Transaction> list = txnDAO.findByMember(memberId);
        if (list.isEmpty()) {
            System.out.println("No transactions for this member.");
            return;
        }
        for (Transaction t : list) {
            System.out.println("  " + t.getSummary());   // polymorphism: each type prints itself
        }
    }
}
