// Reads and writes dbo.Nutrition_Target. One row per user, so save() updates
// the existing row and inserts it the first time.

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AssessmentDAO {

    public void save(NutritionTarget target) throws SQLException {
        String update = "UPDATE dbo.Nutrition_Target SET bmrKcal = ?, tdeeKcal = ?, calorieTarget = ?, "
                + "protein_G = ?, fat_G = ?, carb_G = ?, computedAt = SYSDATETIME() WHERE userId = ?";
        String insert = "INSERT INTO dbo.Nutrition_Target (userId, bmrKcal, tdeeKcal, calorieTarget, "
                + "protein_G, fat_G, carb_G) VALUES (?,?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection()) {
            int updated;
            try (PreparedStatement ps = con.prepareStatement(update)) {
                ps.setDouble(1, target.getBmrKcal());
                ps.setDouble(2, target.getTdeeKcal());
                ps.setDouble(3, target.getCalorieTarget());
                ps.setDouble(4, target.getProteinG());
                ps.setDouble(5, target.getFatG());
                ps.setDouble(6, target.getCarbG());
                ps.setInt(7, target.getUserId());
                updated = ps.executeUpdate();
            }
            if (updated == 0) {
                try (PreparedStatement ps = con.prepareStatement(insert)) {
                    ps.setInt(1, target.getUserId());
                    ps.setDouble(2, target.getBmrKcal());
                    ps.setDouble(3, target.getTdeeKcal());
                    ps.setDouble(4, target.getCalorieTarget());
                    ps.setDouble(5, target.getProteinG());
                    ps.setDouble(6, target.getFatG());
                    ps.setDouble(7, target.getCarbG());
                    ps.executeUpdate();
                }
            }
        }
    }

    public NutritionTarget find(int userId) throws SQLException {
        String sql = "SELECT userId, bmrKcal, tdeeKcal, calorieTarget, protein_G, fat_G, carb_G, computedAt "
                + "FROM dbo.Nutrition_Target WHERE userId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                NutritionTarget target = new NutritionTarget();
                target.setUserId(rs.getInt("userId"));
                target.setBmrKcal(rs.getDouble("bmrKcal"));
                target.setTdeeKcal(rs.getDouble("tdeeKcal"));
                target.setCalorieTarget(rs.getDouble("calorieTarget"));
                target.setProteinG(rs.getDouble("protein_G"));
                target.setFatG(rs.getDouble("fat_G"));
                target.setCarbG(rs.getDouble("carb_G"));
                target.setComputedAt(UserDAO.getDateTime(rs, "computedAt"));
                return target;
            }
        }
    }
}
