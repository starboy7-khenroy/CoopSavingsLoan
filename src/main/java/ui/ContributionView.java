package ui;

import model.Contribution;
import model.Member;

import java.util.List;

/**
 * Formats member savings history and total balance output for the console.
 */
public class ContributionView {

    /** Prints a member's savings balance and each recorded contribution. */
    public void printSavingsStatement(Member member, List<Contribution> contributions, double totalSavings) {
        System.out.println("\n=== Savings Statement ===");
        System.out.println("Member: " + member.getFullName() + " (ID: " + member.getId() + ")");
        System.out.printf("Total Savings: NGN %,.2f%n", totalSavings);
        System.out.println("-------------------------");

        if (contributions.isEmpty()) {
            System.out.println("No contributions recorded yet.");
            return;
        }

        for (Contribution c : contributions) {
            String notePart = (c.getNote() == null || c.getNote().isBlank()) ? "" : " | Note: " + c.getNote();
            // Uses Transaction.getSummary() so formatting stays consistent across transaction types.
            System.out.println("[" + c.getDate() + "] " + c.getSummary() + notePart);
        }
    }
}