// DAO — بيتكلم مع الداتابيز (مش داتا استركشر)
// Reads and writes dbo.PlanAssignment - which plan a user is using now.
// The table has a filtered unique index (userId, planType) WHERE Pstatus = 'ACTIVE',
// so a new plan must supersede the old one first.

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AssignmentDAO {

    /** The plan id of the ACTIVE assignment of this type, or null when there is none. */
    public Integer findActivePlanId(int userId, String planType) throws SQLException {
        String sql = "SELECT planId FROM dbo.PlanAssignment "
                + "WHERE userId = ? AND planType = ? AND Pstatus = 'ACTIVE'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, planType);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Integer.valueOf(rs.getInt(1)) : null;
            }
        }
    }

    public String findActiveStatus(int userId, String planType) throws SQLException {
        String sql = "SELECT Pstatus, activationDate FROM dbo.PlanAssignment "
                + "WHERE userId = ? AND planType = ? AND Pstatus = 'ACTIVE'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, planType);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return "none";
                }
                return rs.getString("Pstatus") + " since " + rs.getDate("activationDate");
            }
        }
    }

    /**
     * Closes the ACTIVE assignment of that type as SUPERSEDED (endDate = today)
     * and inserts the new ACTIVE row. Both statements run in one transaction.
     */
    public void assign(int userId, int planId, String planType) throws SQLException {
        String supersede = "UPDATE dbo.PlanAssignment SET Pstatus = 'SUPERSEDED', "
                + "endDate = CAST(SYSDATETIME() AS date) "
                + "WHERE userId = ? AND planType = ? AND Pstatus = 'ACTIVE'";
        String insert = "INSERT INTO dbo.PlanAssignment (userId, planId, planType, Pstatus, activationDate) "
                + "VALUES (?,?,?,'ACTIVE', CAST(SYSDATETIME() AS date))";

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(supersede)) {
                ps.setInt(1, userId);
                ps.setString(2, planType);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(insert)) {
                ps.setInt(1, userId);
                ps.setInt(2, planId);
                ps.setString(3, planType);
                ps.executeUpdate();
            }
            con.commit();
        } catch (SQLException e) {
            if (con != null) {
                con.rollback();
            }
            throw e;
        } finally {
            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }
}