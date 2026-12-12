package app;

import model.*;
import util.DatabaseConnection;

import java.util.ArrayList;
import java.util.List;

/**
 * Smoke test: if this runs, your setup works.
 * Model demo for the presentation (shows OOP: inheritance + polymorphism).
 */
public class ModelDemo {
    public static void main(String[] args) throws Exception {
        System.out.println("Java version: " + System.getProperty("java.version"));

        DatabaseConnection.initializeDatabase();
        System.out.println("Database ready: cooperative.db created with 3 tables.");

        Member m = new Member("Ada Obi", "08012345678", "Omu-Aran");
        double savings = 50000;
        System.out.println(m + " | active: " + m.isActive());

        double requested = 100000;
        if (Loan.isWithinLimit(requested, savings)) {
            Loan loan = new Loan(1, requested, 6, new FlatRateInterest());
            loan.approve();
            loan.activate();
            System.out.printf("Loan %s, total payable: %,.2f%n", loan.getStatus(), loan.getTotalPayable());

            // POLYMORPHISM: one list, three different kinds of Transaction
            List<Transaction> history = new ArrayList<>();
            history.add(new Contribution(1, 50000));
            history.add(new LoanDisbursement(0, 1, 1, requested, java.time.LocalDate.now(), ""));
            history.add(new Repayment(0, 1, 1, 30000, java.time.LocalDate.now(), ""));
            for (Transaction t : history) {
                System.out.println(t.getSummary());
            }
            System.out.printf("Outstanding: %,.2f%n", loan.getTotalPayable() - 30000);
        }
    }
}
