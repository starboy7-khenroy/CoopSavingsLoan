package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Inserts FICTIONAL members and savings so the app can be tested and demonstrated.
 * This is sample data, not real cooperative data. It only loads into an EMPTY members table.
 */
public final class SampleData {
    private SampleData() { }

    public static String load() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM members")) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return "Sample data NOT loaded: there are already members in the database.";
                }
            }
            String[][] members = {
                {"Ada Obi", "08011111111", "Omu-Aran"},
                {"Tunde Bello", "08022222222", "Ilorin"},
                {"Chika Eze", "08033333333", "Lagos"}
            };
            String addMember = "INSERT INTO members(full_name, phone, address, date_joined, status) "
                             + "VALUES (?,?,?,date('now'),'ACTIVE')";
            try (PreparedStatement ps = c.prepareStatement(addMember)) {
                for (String[] m : members) {
                    ps.setString(1, m[0]);
                    ps.setString(2, m[1]);
                    ps.setString(3, m[2]);
                    ps.executeUpdate();
                }
            }
            // member 1 = Ada (50,000), member 2 = Tunde (80,000), member 3 = Chika (20,000)
            double[][] savings = {{1, 30000}, {1, 20000}, {2, 80000}, {3, 20000}};
            String addSaving = "INSERT INTO transactions(member_id, type, amount, txn_date, note) "
                             + "VALUES (?, 'CONTRIBUTION', ?, date('now'), 'sample data')";
            try (PreparedStatement ps = c.prepareStatement(addSaving)) {
                for (double[] s : savings) {
                    ps.setInt(1, (int) s[0]);
                    ps.setDouble(2, s[1]);
                    ps.executeUpdate();
                }
            }
        }
        return "Sample data loaded: Ada (50,000 saved), Tunde (80,000), Chika (20,000).";
    }
}
