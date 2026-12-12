package dao;

import model.Member;
import model.MemberStatus;
import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MemberDao {

    // Single source of truth for member table columns across SELECT and row mapping
    private static final String MEMBER_COLUMNS =
            "member_id, full_name, phone, address, date_joined, status";

    public void insert(Member member) throws SQLException {
        // member_id is omitted because SQLite generates it automatically
        String sql = """
                INSERT INTO members (full_name, phone, address, date_joined, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindMemberFields(ps, member);
            ps.executeUpdate();

            // Store the generated member_id back onto the Member object for subsequent operations
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    member.setId(keys.getInt(1));
                }
            }
        }
    }

    public Member findById(int id) throws SQLException {
        String sql = "SELECT " + MEMBER_COLUMNS + " FROM members WHERE member_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                // Return null when no matching row exists so callers can check for missing records
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Member> findAll() throws SQLException {
        String sql = "SELECT " + MEMBER_COLUMNS + " FROM members ORDER BY member_id";
        List<Member> members = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                members.add(mapRow(rs));
            }
        }
        return members;
    }

    public boolean update(Member member) throws SQLException {
        String sql = """
                UPDATE members
                SET full_name = ?, phone = ?, address = ?, date_joined = ?, status = ?
                WHERE member_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Fill placeholders 1..5, then bind member_id to placeholder 6 for the WHERE filter
            bindMemberFields(ps, member);
            ps.setInt(6, member.getId());

            // executeUpdate() returns affected row count; true means the member existed and updated
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM members WHERE member_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            // Returns true if a row was actually deleted, false if no row had that ID
            return ps.executeUpdate() > 0;
        }
    }

    // Binds the 5 core member attributes in order so insert() and update() stay consistent
    private void bindMemberFields(PreparedStatement ps, Member member) throws SQLException {
        ps.setString(1, member.getFullName());
        ps.setString(2, member.getPhone());
        ps.setString(3, member.getAddress());
        ps.setString(4, member.getDateJoined().toString());
        ps.setString(5, member.getStatus().name());
    }

    // Converts one SQLite ResultSet row into a Member object
    private Member mapRow(ResultSet rs) throws SQLException {
        return new Member(
                rs.getInt("member_id"),
                rs.getString("full_name"),
                rs.getString("phone"),
                rs.getString("address"),
                LocalDate.parse(rs.getString("date_joined")),
                MemberStatus.valueOf(rs.getString("status"))
        );
    }
}