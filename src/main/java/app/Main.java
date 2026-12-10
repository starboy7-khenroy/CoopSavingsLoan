package app;

import dao.ContributionDao;
import dao.MemberDao;
import service.ContributionService;
import service.MemberService;
import ui.ConsoleMenu;
import ui.ContributionView;
import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Starts the database and launches the console menu for member and savings operations.
 */
public class Main {
    public static void main(String[] args) {
        try {
            DatabaseConnection.initializeDatabase();

            MemberDao memberDao = new MemberDao();
            MemberService memberService = new MemberService(memberDao);

            // Keep this connection open while the console menu runs if ContributionDao stores it.
            try (Connection conn = DatabaseConnection.getConnection();
                 Scanner scanner = new Scanner(System.in)) {

                ContributionDao contributionDao = new ContributionDao(conn);
                ContributionService contributionService = new ContributionService(memberDao, contributionDao);
                ContributionView contributionView = new ContributionView();

                ConsoleMenu menu = new ConsoleMenu(
                        memberService,
                        contributionService,
                        contributionView,
                        scanner
                );
                menu.start();
            }
        } catch (SQLException e) {
            System.out.println("Startup database error: " + e.getMessage());
        }
    }
}