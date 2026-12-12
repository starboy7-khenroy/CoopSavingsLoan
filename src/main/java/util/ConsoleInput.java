package util;

import java.util.Scanner;

/**
 * ONE shared Scanner for the whole app (two Scanners on System.in cause bugs).
 * Everybody's menus use these helpers.
 */
public final class ConsoleInput {
    private static final Scanner SC = new Scanner(System.in);

    private ConsoleInput() { }

    public static String readLine(String prompt) {
        System.out.print(prompt);
        return SC.nextLine().trim();
    }

    public static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    public static double readAmount(String prompt) {
        while (true) {
            try {
                double v = Double.parseDouble(readLine(prompt).replace(",", ""));
                if (v <= 0) {
                    System.out.println("Amount must be greater than zero.");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }

    public static String money(double value) {
        return String.format("NGN %,.2f", value);
    }
}
