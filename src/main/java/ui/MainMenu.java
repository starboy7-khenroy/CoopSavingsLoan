package ui;

import util.ConsoleInput;
import util.SampleData;

import java.sql.SQLException;

/**
 * The top-level menu. Each person connects ONLY their own line(s):
 *   Kolade  -> openMembers(), openSavings()
 *   Darasimi-> openRepayments(), openReports()
 *   Leader  -> openLoans()  (already connected)
 */
public class MainMenu {

    public void run() {
        System.out.println("========================================");
        System.out.println("   COOPERATIVE SAVINGS AND LOAN SYSTEM");
        System.out.println("========================================");
        boolean running = true;
        while (running) {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Members");
            System.out.println("2. Savings");
            System.out.println("3. Loans");
            System.out.println("4. Repayments");
            System.out.println("5. Reports");
            System.out.println("9. Load sample data (for testing/demo only)");
            System.out.println("0. Exit");
            String choice = ConsoleInput.readLine("Choose an option: ");
            switch (choice) {
                case "1" -> openMembers();
                case "2" -> openSavings();
                case "3" -> openLoans();
                case "4" -> openRepayments();
                case "5" -> openReports();
                case "9" -> loadSampleData();
                case "0" -> running = false;
                default -> System.out.println("Invalid option.");
            }
        }
        System.out.println("Goodbye.");
    }

    // ---- KOLADE: replace the message with:  new MemberMenu().run();
    private void openMembers() {
        System.out.println("(Members module not connected yet. Kolade)");
    }

    // ---- KOLADE: replace the message with:  new SavingsMenu().run();
    private void openSavings() {
        System.out.println("(Savings module not connected yet. Kolade)");
    }

    // ---- LEADER: connected
    private void openLoans() {
        new LoanMenu().run();
    }

    // ---- DARASIMI: replace the message with:  new RepaymentMenu().run();
    private void openRepayments() {
        System.out.println("(Repayments module not connected yet. Darasimi)");
    }

    // ---- DARASIMI: replace the message with:  new ReportMenu().run();
    private void openReports() {
        System.out.println("(Reports module not connected yet. Darasimi)");
    }

    private void loadSampleData() {
        try {
            System.out.println(SampleData.load());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
