package ui;

import model.Contribution;
import model.Member;

import java.util.List;
import java.util.Map;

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

    /** Prints every registered member alongside their total savings and the cooperative grand total. */
    public void printAllMembersSummary(List<Member> members, Map<Integer, Double> totalsByMemberId) {
        if (members.isEmpty()) {
            System.out.println("\nNo members registered yet.");
            return;
        }

        System.out.println("\n=== All Members & Total Savings ===");
        System.out.printf("%-5s | %-20s | %-14s | %-10s | %16s%n",
                "ID", "Full Name", "Phone", "Status", "Total Savings");
        System.out.println("-".repeat(77));

        double grandTotal = 0.0;
        for (Member member : members) {
            double total = totalsByMemberId.getOrDefault(member.getId(), 0.0);
            grandTotal += total;
            System.out.printf("%-5d | %-20s | %-14s | %-10s | NGN %,12.2f%n",
                    member.getId(),
                    member.getFullName(),
                    member.getPhone(),
                    member.getStatus(),
                    total);
        }

        System.out.println("-".repeat(77));
        System.out.printf("Members: %d | Grand Total Savings: NGN %,.2f%n",
                members.size(), grandTotal);
    }
}