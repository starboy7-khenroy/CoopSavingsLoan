package ui;

import dao.TransactionDAO;
import model.Contribution;
import model.Member;
import model.Transaction;
import service.MemberService;
import util.ConsoleInput;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Console menu for recording and viewing member savings using TransactionDAO. OWNER: Kolade.
 */
public class SavingsMenu {

    private final MemberService memberService;
    private final TransactionDAO transactionDAO;

    public SavingsMenu() {
        this(new MemberService(), new TransactionDAO());
    }

    public SavingsMenu(MemberService memberService, TransactionDAO transactionDAO) {
        this.memberService = memberService;
        this.transactionDAO = transactionDAO;
    }

    public void run() {
        boolean back = false;
        while (!back) {
            printMenu();
            String choice = ConsoleInput.readLine("Choose an option: ");
            switch (choice) {
                case "1" -> safely(this::handleRecordSavings);
                case "2" -> safely(this::handleSeeMemberSavings);
                case "3" -> safely(this::handleSeeAllMembersSavings);
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    @FunctionalInterface
    private interface Action {
        void run() throws SQLException;
    }

    private void safely(Action action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Not allowed: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private void printMenu() {
        System.out.println("\n----- SAVINGS -----");
        System.out.println("1. Record savings for a member");
        System.out.println("2. See a member's savings");
        System.out.println("3. See all members' total savings");
        System.out.println("0. Back");
    }

    private void handleRecordSavings() throws SQLException {
        int memberId = ConsoleInput.readInt("Member ID: ");
        Member member = memberService.getMemberById(memberId);
        if (member == null) {
            System.out.println("No member found with ID: " + memberId);
            return;
        }
        if (!member.isActive()) {
            throw new IllegalStateException("Only ACTIVE members can record savings.");
        }

        double amount = ConsoleInput.readAmount("Savings amount (NGN): ");
        String note = ConsoleInput.readLine("Note (optional, press Enter to skip): ");

        Contribution contribution = new Contribution(0, memberId, amount, LocalDate.now(), note);
        int txnId = transactionDAO.save(contribution);
        System.out.println("Savings recorded (Txn ID: " + txnId + "): " + ConsoleInput.money(amount));
    }

    private void handleSeeMemberSavings() throws SQLException {
        int memberId = ConsoleInput.readInt("Member ID: ");
        Member member = memberService.getMemberById(memberId);
        if (member == null) {
            System.out.println("No member found with ID: " + memberId);
            return;
        }

        List<Transaction> txns = transactionDAO.findByMember(memberId);
        List<Contribution> contributions = new ArrayList<>();
        for (Transaction t : txns) {
            if (t instanceof Contribution c) {
                contributions.add(c);
            }
        }

        double totalSavings = transactionDAO.getTotalSavings(memberId);

        System.out.println("\n=== Savings Statement ===");
        System.out.println("Member: " + member.getFullName() + " (ID: " + member.getId() + ")");
        System.out.println("Total Savings: " + ConsoleInput.money(totalSavings));
        System.out.println("-------------------------");

        if (contributions.isEmpty()) {
            System.out.println("No savings recorded yet.");
            return;
        }

        for (Contribution c : contributions) {
            String notePart = (c.getNote() == null || c.getNote().isBlank())
                    ? ""
                    : " | Note: " + c.getNote();
            System.out.println("[" + c.getDate() + "] " + ConsoleInput.money(c.getAmount()) + notePart);
        }
    }

    private void handleSeeAllMembersSavings() throws SQLException {
        List<Member> members = memberService.getAllMembers();
        if (members.isEmpty()) {
            System.out.println("No members found.");
            return;
        }

        System.out.println("\n=== All Members & Total Savings ===");
        System.out.printf("%-5s | %-20s | %-10s | %16s%n",
                "ID", "Full Name", "Status", "Total Savings");
        System.out.println("-".repeat(60));

        double grandTotal = 0.0;
        for (Member m : members) {
            double total = transactionDAO.getTotalSavings(m.getId());
            grandTotal += total;
            System.out.printf("%-5d | %-20s | %-10s | %16s%n",
                    m.getId(), m.getFullName(), m.getStatus(), ConsoleInput.money(total));
        }

        System.out.println("-".repeat(60));
        System.out.println("Grand Total Savings: " + ConsoleInput.money(grandTotal));
    }
}