package ui;

import model.Contribution;
import model.Member;
import model.MemberStatus;
import service.ContributionService;
import service.MemberService;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Runs the console menu loop and connects user input to service methods.
 */
public class ConsoleMenu {

    // Service layer dependencies for member and savings operations.
    private final MemberService memberService;
    private final ContributionService contributionService;
    private final ContributionView contributionView;
    private final Scanner scanner;

    public ConsoleMenu(
            MemberService memberService,
            ContributionService contributionService,
            ContributionView contributionView,
            Scanner scanner
    ) {
        this.memberService = memberService;
        this.contributionService = contributionService;
        this.contributionView = contributionView;
        this.scanner = scanner;
    }

    /** Displays menu choices and routes each selection safely. */
    public void start() {
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> handleRegisterMember();
                    case "2" -> handleEditMember();
                    case "3" -> handleRecordContribution();
                    case "4" -> handleViewSavingsHistory();
                    case "5" -> handleViewAllMembersAndSavings();
                    case "0" -> {
                        running = false;
                        System.out.println("Exiting menu.");
                    }
                    default -> System.out.println("Invalid option. Enter a number from the menu.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                // Show validation or business-rule messages clearly without crashing the loop.
                System.out.println("Action blocked: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== Cooperative Savings Menu ===");
        System.out.println("1. Register Member");
        System.out.println("2. Edit Member");
        System.out.println("3. Record Contribution");
        System.out.println("4. View Savings History & Total");
        System.out.println("5. View All Members & Total Savings");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private void handleRegisterMember() throws SQLException {
        System.out.print("Member full name: ");
        String fullName = scanner.nextLine().trim();
        System.out.print("Phone number: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Address: ");
        String address = scanner.nextLine().trim();

        Member created = memberService.registerMember(fullName, phone, address);
        System.out.println("Member registered with ID: " + created.getId());
    }

    private void handleEditMember() throws SQLException {
        int memberId = readInt("Enter member ID to edit: ");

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
        System.out.println(updated ? "Member record updated." : "Could not update member record.");
    }

    /** Loops until the user picks a valid field option (0-4). */
    private String readEditableFieldChoice(Member member) {
        while (true) {
            System.out.println("\nCurrent Member Details:");
            System.out.println("1. Full Name : " + member.getFullName());
            System.out.println("2. Phone     : " + member.getPhone());
            System.out.println("3. Address   : " + member.getAddress());
            System.out.println("4. Status    : " + member.getStatus());
            System.out.println("0. Cancel");
            System.out.print("Which field do you want to edit? ");

            String choice = scanner.nextLine().trim();
            if (choice.equals("0") || choice.equals("1") || choice.equals("2")
                    || choice.equals("3") || choice.equals("4")) {
                return choice;
            }
            System.out.println("Invalid option. Enter a digit from 0 to 4.");
        }
    }

    /** Prompts until a non-blank string is entered so text edits do not waste a round-trip. */
    private String promptNonBlank(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Value cannot be blank. Try again.");
        }
    }

    private void handleRecordContribution() throws SQLException {
        int memberId = readInt("Enter member ID: ");
        double amount = readDouble("Enter contribution amount (NGN): ");
        System.out.print("Note (optional, press Enter to skip): ");
        String note = scanner.nextLine().trim();

        Contribution saved = contributionService.recordContribution(memberId, amount, note);
        System.out.println("Saved -> " + saved.getSummary());
    }

    private void handleViewSavingsHistory() throws SQLException {
        int memberId = readInt("Enter member ID: ");

        Member member = memberService.getMemberById(memberId);
        if (member == null) {
            System.out.println("No member found with ID: " + memberId);
            return;
        }

        List<Contribution> history = contributionService.getMemberContributions(memberId);
        double total = contributionService.getTotalSavings(memberId);
        contributionView.printSavingsStatement(member, history, total);
    }

    private void handleViewAllMembersAndSavings() throws SQLException {
        List<Member> members = memberService.getAllMembers();
        Map<Integer, Double> totalsByMemberId = collectSavingsTotals(members);
        contributionView.printAllMembersSummary(members, totalsByMemberId);
    }

    /** Maps each member ID to their total savings balance. */
    private Map<Integer, Double> collectSavingsTotals(List<Member> members) throws SQLException {
        Map<Integer, Double> totals = new HashMap<>();
        for (Member member : members) {
            totals.put(member.getId(), contributionService.getTotalSavings(member.getId()));
        }
        return totals;
    }

    /** Reads a MemberStatus choice, keeping the current status if the user presses Enter. */
    private MemberStatus readMemberStatus(MemberStatus currentStatus) {
        MemberStatus[] values = MemberStatus.values();
        while (true) {
            System.out.println("Select status (current: " + currentStatus + ", press Enter to keep):");
            for (int i = 0; i < values.length; i++) {
                System.out.println((i + 1) + ". " + values[i]);
            }
            System.out.print("Choice: ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                return currentStatus;
            }

            try {
                int index = Integer.parseInt(input) - 1;
                if (index >= 0 && index < values.length) {
                    return values[index];
                }
            } catch (NumberFormatException ignored) {
                // Allow matching enum names like ACTIVE or INACTIVE directly.
                try {
                    return MemberStatus.valueOf(input.toUpperCase());
                } catch (IllegalArgumentException ignoredToo) {
                    // Fall through to prompt again.
                }
            }
            System.out.println("Invalid status selection. Try again.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid numeric amount.");
            }
        }
    }
}