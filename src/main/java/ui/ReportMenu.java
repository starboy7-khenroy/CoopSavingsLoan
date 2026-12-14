package ui;

import dao.ReportDAO;
import util.ConsoleInput;

import java.sql.SQLException;

/** Console menu for reports. OWNER: Darasimi. */
public class ReportMenu {
    private final ReportDAO reports = new ReportDAO();

    public void run() {
        boolean back = false;
        while (!back) {
            System.out.println("\n----- REPORTS -----");
            System.out.println("1. Financial summary (whole cooperative)");
            System.out.println("2. Member report");
            System.out.println("0. Back");
            String choice = ConsoleInput.readLine("Choose an option: ");
            try {
                switch (choice) {
                    case "1" -> summary();
                    case "2" -> memberReport();
                    case "0" -> back = true;
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void summary() throws SQLException {
        ReportDAO.Summary s = reports.getSummary();
        System.out.println("\n--- FINANCIAL SUMMARY ---");
        System.out.println("Members:            " + s.members());
        System.out.println("Total savings:      " + ConsoleInput.money(s.totalSavings()));
        System.out.println("Loans disbursed:    " + ConsoleInput.money(s.totalDisbursed()));
        System.out.println("Repayments:         " + ConsoleInput.money(s.totalRepaid()));
        System.out.println("Outstanding owed:   " + ConsoleInput.money(s.totalOutstanding()));
        System.out.println("Active loans:       " + s.activeLoans());
    }

    private void memberReport() throws SQLException {
        System.out.printf("%n%-4s %-18s %14s %14s %14s %14s%n",
                "ID", "MEMBER", "SAVINGS", "TOTAL OWED", "REPAID", "BALANCE");
        for (ReportDAO.MemberRow r : reports.getMemberReport()) {
            System.out.printf("%-4d %-18s %,14.2f %,14.2f %,14.2f %,14.2f%n",
                    r.memberId(), r.name(), r.savings(), r.totalPayable(), r.repaid(), r.outstanding());
        }
    }
}
