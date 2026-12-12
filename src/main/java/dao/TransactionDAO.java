package dao;

import model.*;
import util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * SHARED by everyone: saves and reads rows of the "transactions" table.
 *  - Kolade (savings):    save(new Contribution(...)), getTotalSavings(memberId)
 *  - Darasimi (repay):    save(new Repayment(...)),    getTotalRepaid(loanId)
 *  - Leader (loans):      save(new LoanDisbursement(...))
 */
public class TransactionDAO {

    public int save(Transaction t) throws SQLException {
        String sql = "INSERT INTO transactions(member_id, loan_id, type, amount, txn_date, note) "
                   + "VALUES (?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            Integer loanId = null;
            if (t instanceof LoanDisbursement d) loanId = d.getLoanId();
            else if (t instanceof Repayment r) loanId = r.getLoanId();

            ps.setInt(1, t.getMemberId());
            if (loanId == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, loanId);
            ps.setString(3, t.getType());          // polymorphism: each subclass gives its own type
            ps.setDouble(4, t.getAmount());
            ps.setString(5, t.getDate().toString());
            ps.setString(6, t.getNote());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    t.setId(keys.getInt(1));
                    return t.getId();
                }
            }
            return -1;
        }
    }

    /** Total of all CONTRIBUTION rows for one member. */
    public double getTotalSavings(int memberId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM transactions "
                   + "WHERE member_id=? AND type='CONTRIBUTION'";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    /** Total of all REPAYMENT rows for one loan. */
    public double getTotalRepaid(int loanId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM transactions "
                   + "WHERE loan_id=? AND type='REPAYMENT'";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    /** Full history of a member, as the correct subclass of Transaction (POLYMORPHISM). */
    public List<Transaction> findByMember(int memberId) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE member_id=? ORDER BY txn_date, txn_id";
        List<Transaction> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("txn_id");
                    int loanId = rs.getInt("loan_id");
                    double amount = rs.getDouble("amount");
                    LocalDate date = LocalDate.parse(rs.getString("txn_date"));
                    String note = rs.getString("note");
                    String type = rs.getString("type");
                    switch (type) {
                        case "CONTRIBUTION" -> list.add(new Contribution(id, memberId, amount, date, note));
                        case "DISBURSEMENT" -> list.add(new LoanDisbursement(id, memberId, loanId, amount, date, note));
                        case "REPAYMENT"    -> list.add(new Repayment(id, memberId, loanId, amount, date, note));
                        default -> { /* ignore unknown types */ }
                    }
                }
            }
        }
        return list;
    }
}
