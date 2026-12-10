package dao;

import model.Contribution;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles SQLite persistence and queries for contribution rows in the transactions table.
 */
public class ContributionDao {

    // Shared column list aligned with the transactions table schema.
    private static final String COLUMNS = "txn_id, member_id, amount, txn_date, note";

    // Database connection injected so the DAO stays focused on SQL operations.
    private final Connection connection;

    public ContributionDao(Connection connection) {
        this.connection = connection;
    }

    /** Inserts a CONTRIBUTION row into transactions and sets the generated txn_id. */
    public Contribution insert(Contribution contribution) throws SQLException {
        String sql = """
                INSERT INTO transactions (member_id, loan_id, type, amount, txn_date, note)
                VALUES (?, NULL, 'CONTRIBUTION', ?, ?, ?)
                """;

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, contribution.getMemberId());
            stmt.setDouble(2, contribution.getAmount());
            // Store LocalDate as ISO-8601 text (YYYY-MM-DD) to match txn_date ordering.
            stmt.setString(3, contribution.getDate().toString());
            stmt.setString(4, contribution.getNote());

            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    contribution.setId(keys.getInt(1));
                }
            }
        }

        return contribution;
    }

    /** Retrieves all CONTRIBUTION rows for a member, ordered newest first. */
    public List<Contribution> findByMemberId(int memberId) throws SQLException {
        String sql = """
                SELECT %s
                FROM transactions
                WHERE member_id = ? AND type = 'CONTRIBUTION'
                ORDER BY txn_date DESC, txn_id DESC
                """.formatted(COLUMNS);

        List<Contribution> contributions = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    contributions.add(mapRow(rs));
                }
            }
        }

        return contributions;
    }

    /** Computes total savings for a member from CONTRIBUTION rows only. */
    public double getTotalByMemberId(int memberId) throws SQLException {
        String sql = """
                SELECT COALESCE(SUM(amount), 0) AS total
                FROM transactions
                WHERE member_id = ? AND type = 'CONTRIBUTION'
                """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        }

        return 0.0;
    }

    /** Maps a transactions row into a Contribution model instance. */
    private Contribution mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("txn_id");
        int memberId = rs.getInt("member_id");
        double amount = rs.getDouble("amount");
        LocalDate date = LocalDate.parse(rs.getString("txn_date"));
        String note = rs.getString("note");
        if (note == null) {
            note = "";
        }

        return new Contribution(id, memberId, amount, date, note);
    }
}