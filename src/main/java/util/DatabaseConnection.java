package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens the SQLite database. OWNER: Kolade.
 * STATIC: the whole application shares one way of getting a connection.
 */
public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:cooperative.db";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    /** Creates the three tables if they do not exist yet. */
    public static void initializeDatabase() throws SQLException {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS members (
                    member_id   INTEGER PRIMARY KEY AUTOINCREMENT,
                    full_name   TEXT NOT NULL,
                    phone       TEXT,
                    address     TEXT,
                    date_joined TEXT NOT NULL,
                    status      TEXT NOT NULL CHECK (status IN ('ACTIVE','INACTIVE'))
                )""");
            st.execute("""
                CREATE TABLE IF NOT EXISTS loans (
                    loan_id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    member_id        INTEGER NOT NULL REFERENCES members(member_id),
                    principal        REAL NOT NULL,
                    interest_rate    REAL NOT NULL,
                    duration_months  INTEGER NOT NULL,
                    total_payable    REAL NOT NULL,
                    application_date TEXT NOT NULL,
                    approval_date    TEXT,
                    status           TEXT NOT NULL CHECK (status IN
                        ('PENDING','APPROVED','ACTIVE','REJECTED','COMPLETED'))
                )""");
            st.execute("""
                CREATE TABLE IF NOT EXISTS transactions (
                    txn_id    INTEGER PRIMARY KEY AUTOINCREMENT,
                    member_id INTEGER NOT NULL REFERENCES members(member_id),
                    loan_id   INTEGER REFERENCES loans(loan_id),
                    type      TEXT NOT NULL CHECK (type IN
                        ('CONTRIBUTION','DISBURSEMENT','REPAYMENT')),
                    amount    REAL NOT NULL CHECK (amount > 0),
                    txn_date  TEXT NOT NULL,
                    note      TEXT
                )""");
        }
    }
}
