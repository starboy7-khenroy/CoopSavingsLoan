package dao;

import model.Loan;
import model.LoanStatus;
import util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes the "loans" table. OWNER: Group leader. */
public class LoanDAO {

    public int save(Loan loan) throws SQLException {
        String sql = "INSERT INTO loans(member_id, principal, interest_rate, duration_months, "
                   + "total_payable, application_date, approval_date, status) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loan.getMemberId());
            ps.setDouble(2, loan.getPrincipal());
            ps.setDouble(3, loan.getInterestRate());
            ps.setInt(4, loan.getDurationMonths());
            ps.setDouble(5, loan.getTotalPayable());
            ps.setString(6, loan.getApplicationDate().toString());
            ps.setString(7, loan.getApprovalDate() == null ? null : loan.getApprovalDate().toString());
            ps.setString(8, loan.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    loan.setLoanId(keys.getInt(1));
                    return loan.getLoanId();
                }
            }
            return -1;
        }
    }

    public Loan findById(int loanId) throws SQLException {
        String sql = "SELECT * FROM loans WHERE loan_id=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Loan> findByStatus(LoanStatus status) throws SQLException {
        return query("SELECT * FROM loans WHERE status=? ORDER BY loan_id", status.name());
    }

    public List<Loan> findByMember(int memberId) throws SQLException {
        String sql = "SELECT * FROM loans WHERE member_id=? ORDER BY loan_id";
        List<Loan> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Saves the loan's new status (and approval date). */
    public void updateStatus(Loan loan) throws SQLException {
        String sql = "UPDATE loans SET status=?, approval_date=? WHERE loan_id=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, loan.getStatus().name());
            ps.setString(2, loan.getApprovalDate() == null ? null : loan.getApprovalDate().toString());
            ps.setInt(3, loan.getLoanId());
            ps.executeUpdate();
        }
    }

    /** True if the member already has a PENDING, APPROVED or ACTIVE loan. */
    public boolean hasOpenLoan(int memberId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM loans WHERE member_id=? "
                   + "AND status IN ('PENDING','APPROVED','ACTIVE')";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Returns "ACTIVE", "INACTIVE", or null if there is no such member. */
    public String getMemberStatus(int memberId) throws SQLException {
        String sql = "SELECT status FROM members WHERE member_id=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    private List<Loan> query(String sql, String param) throws SQLException {
        List<Loan> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        String approval = rs.getString("approval_date");
        return new Loan(
            rs.getInt("loan_id"),
            rs.getInt("member_id"),
            rs.getDouble("principal"),
            rs.getDouble("interest_rate"),
            rs.getInt("duration_months"),
            rs.getDouble("total_payable"),
            LocalDate.parse(rs.getString("application_date")),
            approval == null ? null : LocalDate.parse(approval),
            LoanStatus.valueOf(rs.getString("status")));
    }
}
