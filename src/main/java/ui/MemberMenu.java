package ui;

import model.Member;
import model.MemberStatus;
import service.MemberService;
import util.ConsoleInput;

import java.sql.SQLException;
import java.util.List;

/**
 * Console menu for member registration, viewing, and single-field editing. OWNER: Kolade.
 */
public class MemberMenu {

    private final MemberService memberService;

    public MemberMenu() {
        this(new MemberService());
    }

    public MemberMenu(MemberService memberService) {
        this.memberService = memberService;
    }

    public void run() {
        boolean back = false;
        while (!back) {
            printMenu();
            String choice = ConsoleInput.readLine("Choose an option: ");
            switch (choice) {
                case "1" -> safely(this::handleAddMember);
                case "2" -> safely(this::handleSeeMembers);
                case "3" -> safely(this::handleEditMember);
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
        System.out.println("\n----- MEMBERS -----");
        System.out.println("1. Add a member");
        System.out.println("2. See members");
        System.out.println("3. Edit a member");
        System.out.println("0. Back");
    }

    private void handleAddMember() throws SQLException {
        String fullName = promptNonBlank("Full name: ");
        String phone = promptNonBlank("Phone number: ");
        String address = promptNonBlank("Address: ");

        Member created = memberService.registerMember(fullName, phone, address);
        System.out.println("Member added with ID: " + created.getId());
    }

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