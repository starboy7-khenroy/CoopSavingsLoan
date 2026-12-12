package app;

import ui.MainMenu;
import util.DatabaseConnection;

import java.sql.SQLException;

/** Entry point of the Cooperative Savings and Loan Management System (console). */
public class Main {
    public static void main(String[] args) {
        try {
            DatabaseConnection.initializeDatabase();
            new MainMenu().run();
        } catch (SQLException e) {
            System.out.println("Database startup error: " + e.getMessage());
        }
    }
}
