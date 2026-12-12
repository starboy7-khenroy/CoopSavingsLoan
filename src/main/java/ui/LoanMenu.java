package ui;

import model.Loan;
import service.LoanService;
import util.ConsoleInput;

import java.sql.SQLException;
import java.util.List;

/** Console menu for loans. OWNER: Group leader. */
public class LoanMenu {
    private final LoanService service = new LoanService();

    public void run() {
        boolean back = false;
        while (!back) {
            System.out.println("\n----- LOANS -----");
            System.out.println("1. Apply for a loan");
            System.out.println("2. View pending applications");
            System.out.println("3. Approve a loan");
            System.out.println("4. Reject a loan");
            System.out.println("5. Disburse an approved loan");
            System.out.println("6. View a member's loans");
            System.out.println("0. Back");
            String choice = ConsoleInput.readLine("Choose an option: ");
            switch (choice) {
                case "1" -> safely(this::apply);
                case "2" -> safely(this::showPending);
                case "3" -> safely(this::approve);
                case "4" -> safely(this::reject);
                case "5" -> safely(this::disburse);
                case "6" -> safely(this::showMemberLoans);
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    @FunctionalInterface
    private interface Action { void run() throws SQLException; }

    /** One place that turns every rule violation into a friendly message. */
    private void safely(Action action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Not allowed: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private void apply() throws SQLException {
        int memberId = ConsoleInput.readInt("Member ID: ");
        double amount = ConsoleInput.readAmount("Loan amount (NGN): ");
        int months = ConsoleInput.readInt("Duration in months: ");
        Loan loan = service.applyForLoan(memberId, amount, months);
        System.out.println("Application received. Loan ID: " + loan.getLoanId() + " (PENDING)");
        System.out.println("  Loan amount:     " + ConsoleInput.money(loan.getPrincipal()));
        System.out.println("  Interest (10%):  " + ConsoleInput.money(loan.getTotalPayable() - loan.getPrincipal()));
        System.out.println("  Total payable:   " + ConsoleInput.money(loan.getTotalPayable()));
        System.out.println("  Monthly payment: " + ConsoleInput.money(loan.getMonthlyInstallment()));
    }

    private void showPending() throws SQLException {
        List<Loan> pending = service.getPendingLoans();
        if (pending.isEmpty()) {
            System.out.println("No pending applications.");
            return;
        }
        printLoans(pending);
    }

    private void approve() throws SQLException {
        int id = ConsoleInput.readInt("Loan ID to approve: ");
        Loan loan = service.approve(id);
        System.out.println("Loan " + loan.getLoanId() + " approved. Next: disburse it (option 5).");
    }

    private void reject() throws SQLException {
        int id = ConsoleInput.readInt("Loan ID to reject: ");
        Loan loan = service.reject(id);
        System.out.println("Loan " + loan.getLoanId() + " rejected.");
    }

    private void disburse() throws SQLException {
        int id = ConsoleInput.readInt("Loan ID to disburse: ");
        Loan loan = service.disburse(id);
        System.out.println("Loan " + loan.getLoanId() + " disbursed: "
                + ConsoleInput.money(loan.getPrincipal()) + ". Status: " + loan.getStatus());
        System.out.println("Member now owes " + ConsoleInput.money(service.getOutstandingBalance(id)) + ".");
    }

    private void showMemberLoans() throws SQLException {
        int memberId = ConsoleInput.readInt("Member ID: ");
        List<Loan> loans = service.getLoansForMember(memberId);
        if (loans.isEmpty()) {
            System.out.println("This member has no loans.");
            return;
        }
        printLoans(loans);
    }

    private void printLoans(List<Loan> loans) {
        System.out.printf("%-6s %-8s %16s %16s %7s %-10s%n",
                "LOAN", "MEMBER", "AMOUNT", "TOTAL PAYABLE", "MONTHS", "STATUS");
        for (Loan l : loans) {
            System.out.printf("%-6d %-8d %,16.2f %,16.2f %7d %-10s%n",
                    l.getLoanId(), l.getMemberId(), l.getPrincipal(),
                    l.getTotalPayable(), l.getDurationMonths(), l.getStatus());
        }
    }
}
