package dao;

import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Read-only queries for reports. OWNER: Darasimi. */
public class ReportDAO {

    public record Summary(int members, double totalSavings, double totalDisbursed,
                          double totalRepaid, double totalOutstanding, int activeLoans) { }

    public record MemberRow(int memberId, String name, double savings,
                            double totalPayable, double repaid, double outstanding) { }

    /** Society-wide totals. */
    public Summary getSummary() throws SQLException {
        String sql = """
            SELECT
              (SELECT COUNT(*) FROM members) AS members,
              (SELECT COALESCE(SUM(amount),0) FROM transactions WHERE type='CONTRIBUTION') AS savings,
              (SELECT COALESCE(SUM(amount),0) FROM transactions WHERE type='DISBURSEMENT') AS disbursed,
              (SELECT COALESCE(SUM(amount),0) FROM transactions WHERE type='REPAYMENT') AS repaid,
              (SELECT COALESCE(SUM(total_payable),0) FROM loans
                 WHERE status IN ('ACTIVE','COMPLETED')) AS payable,
              (SELECT COUNT(*) FROM loans WHERE status='ACTIVE') AS active_loans
            """;
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            double outstanding = Math.max(0, rs.getDouble("payable") - rs.getDouble("repaid"));
            return new Summary(rs.getInt("members"), rs.getDouble("savings"),
                    rs.getDouble("disbursed"), rs.getDouble("repaid"),
                    outstanding, rs.getInt("active_loans"));
        }
    }

    /** One row per member: savings, what they owe in total, what they paid, what is left. */
    public List<MemberRow> getMemberReport() throws SQLException {
        String sql = """
            SELECT m.member_id, m.full_name,
              COALESCE((SELECT SUM(t.amount) FROM transactions t
                        WHERE t.member_id=m.member_id AND t.type='CONTRIBUTION'),0) AS savings,
              COALESCE((SELECT SUM(l.total_payable) FROM loans l
                        WHERE l.member_id=m.member_id AND l.status IN ('ACTIVE','COMPLETED')),0) AS payable,
              COALESCE((SELECT SUM(t.amount) FROM transactions t
                        WHERE t.member_id=m.member_id AND t.type='REPAYMENT'),0) AS repaid
            FROM members m
            ORDER BY m.full_name
            """;
        List<MemberRow> rows = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                double payable = rs.getDouble("payable");
                double repaid = rs.getDouble("repaid");
                rows.add(new MemberRow(rs.getInt("member_id"), rs.getString("full_name"),
                        rs.getDouble("savings"), payable, repaid, Math.max(0, payable - repaid)));
            }
        }
        return rows;
    }
}
