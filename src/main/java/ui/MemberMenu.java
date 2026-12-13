package ui;

import model.Member;
import model.MemberStatus;
import service.MemberService;
import util.ConsoleInput;

import java.sql.SQLException;
import java.util.List;

/**
 * Console menu for member registration, viewing, editing, and deactivation. OWNER: Kolade.
 */
public class MemberMenu {

    private final MemberService memberService;

    public MemberMenu() {
        this(new MemberService());
    }

    public MemberMenu(MemberService memberService) {
        this.memberService = memberService;
    }

    /** Main loop displaying member options until the user selects Back (0). */
    public void run() {
        boolean back = false;
        while (!back) {
            printMenu();
            String choice = ConsoleInput.readLine("Choose an option: ");
            switch (choice) {
                case "1" -> safely(this::handleAddMember);
                case "2" -> safely(this::handleSeeMembers);
                case "3" -> safely(this::handleEditMember);
                case "4" -> safely(this::handleDeactivateMember);
                case "0" -> back = true;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    @FunctionalInterface
    private interface Action {
        void run() throws SQLException;
    }

    /** Catches validation, business rule, and SQL exceptions and prints clean feedback. */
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
        System.out.println("\n----- MEMBERS -----");
        System.out.println("1. Add a member");
        System.out.println("2. See members");
        System.out.println("3. Edit a member");
        System.out.println("4. Deactivate a member");
        System.out.println("0. Back");
    }

    /** Prompts for required member details and saves a new ACTIVE member. */
    private void handleAddMember() throws SQLException {
        String fullName = promptNonBlank("Full name: ");
        String phone = promptNonBlank("Phone number: ");
        String address = promptNonBlank("Address: ");

        Member created = memberService.registerMember(fullName, phone, address);
        System.out.println("Member added with ID: " + created.getId());
    }

    /** Displays all registered members in a formatted table. */
    private void handleSeeMembers() throws SQLException {
        List<Member> members = memberService.getAllMembers();
        if (members.isEmpty()) {
            System.out.println("No members found.");
            return;
        }

        System.out.printf("%-5s | %-20s | %-14s | %-15s | %-10s | %-10s%n",
                "ID", "Full Name", "Phone", "Address", "Joined", "Status");
        System.out.println("-".repeat(86));
        for (Member m : members) {
            System.out.printf("%-5d | %-20s | %-14s | %-15s | %-10s | %-10s%n",
                    m.getId(), m.getFullName(), m.getPhone(), m.getAddress(),
                    m.getDateJoined(), m.getStatus());
        }
    }

    /** Loads an existing member by ID and updates only the selected field. */
    private void handleEditMember() throws SQLException {
        int memberId = ConsoleInput.readInt("Member ID to edit: ");

        Member existing = memberService.getMemberById(memberId);
        if (existing == null) {
            System.out.println("No member found with ID: " + memberId);
            return;
        }

        String fullName = existing.getFullName();
        String phone = existing.getPhone();
        String address = existing.getAddress();
        MemberStatus status = existing.getStatus();

        String choice = readEditableFieldChoice(existing);
        if ("0".equals(choice)) {
            System.out.println("Edit cancelled.");
            return;
        }

        switch (choice) {
            case "1" -> fullName = promptNonBlank("New full name: ");
            case "2" -> phone = promptNonBlank("New phone number: ");
            case "3" -> address = promptNonBlank("New address: ");
            case "4" -> status = readMemberStatus(status);
            default -> throw new IllegalStateException("Unexpected field choice: " + choice);
        }

        boolean updated = memberService.updateMemberDetails(memberId, fullName, phone, address, status);
        System.out.println(updated ? "Member updated." : "Could not update member.");
    }

    /** Confirms and sets a member's status to INACTIVE instead of deleting their record. */
    private void handleDeactivateMember() throws SQLException {
        int memberId = ConsoleInput.readInt("Member ID to deactivate: ");

        Member existing = memberService.getMemberById(memberId);
        if (existing == null) {
            System.out.println("No member found with ID: " + memberId);
            return;
        }

        String confirm = ConsoleInput.readLine(
                "Deactivate " + existing.getFullName() + " (ID: " + memberId + ")? (y/n): ");
        if (!confirm.equalsIgnoreCase("y")) {
            System.out.println("Deactivation cancelled.");
            return;
        }

        boolean deactivated = memberService.deactivateMember(memberId);
        System.out.println(deactivated
                ? "Member deactivated (status set to INACTIVE; savings and loan records preserved)."
                : "Could not deactivate member.");
    }

    /** Re-prompts until the user picks a valid field number (0-4). */
    private String readEditableFieldChoice(Member member) {
        while (true) {
            System.out.println("\nCurrent Member Details:");
            System.out.println("1. Full Name : " + member.getFullName());
            System.out.println("2. Phone     : " + member.getPhone());
            System.out.println("3. Address   : " + member.getAddress());
            System.out.println("4. Status    : " + member.getStatus());
            System.out.println("0. Cancel");
            String choice = ConsoleInput.readLine("Which field do you want to edit? ");
            if (choice.equals("0") || choice.equals("1") || choice.equals("2")
                    || choice.equals("3") || choice.equals("4")) {
                return choice;
            }
            System.out.println("Invalid option. Enter a digit from 0 to 4.");
        }
    }

    /** Reads a valid MemberStatus by menu number or enum name, keeping current on blank input. */
    private MemberStatus readMemberStatus(MemberStatus currentStatus) {
        MemberStatus[] values = MemberStatus.values();
        while (true) {
            System.out.println("Select status (current: " + currentStatus + ", press Enter to keep):");
            for (int i = 0; i < values.length; i++) {
                System.out.println((i + 1) + ". " + values[i]);
            }
            String input = ConsoleInput.readLine("Choice: ");
            if (input.isEmpty()) {
                return currentStatus;
            }
            try {
                int index = Integer.parseInt(input) - 1;
                if (index >= 0 && index < values.length) {
                    return values[index];
                }
            } catch (NumberFormatException ignored) {
                try {
                    return MemberStatus.valueOf(input.toUpperCase());
                } catch (IllegalArgumentException ignoredToo) {
                    // Retry prompt
                }
            }
            System.out.println("Invalid status selection. Try again.");
        }
    }

    /** Loops until the user enters a non-empty string. */
    private String promptNonBlank(String prompt) {
        while (true) {
            String value = ConsoleInput.readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Value cannot be blank. Try again.");
        }
    }
}