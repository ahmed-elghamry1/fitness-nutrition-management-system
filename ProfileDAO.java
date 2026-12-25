import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class ProfileDAO {

    public FitnessProfile find(int userId) throws SQLException {
        String sql = "SELECT userId, age, gender, height_Cm, current_Weight_Kg, activity_Level, "
                + "       experience_Level, goal, available_Days, updatedAt "
                + "FROM dbo.FitnessProfile WHERE userId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                FitnessProfile profile = new FitnessProfile();
                profile.setUserId(rs.getInt("userId"));
                profile.setAge(UserDAO.getInteger(rs, "age"));
                profile.setGender(rs.getString("gender"));
                profile.setHeightCm(UserDAO.getDouble(rs, "height_Cm"));
                profile.setCurrentWeightKg(UserDAO.getDouble(rs, "current_Weight_Kg"));
                profile.setActivityLevel(rs.getString("activity_Level"));
                profile.setExperienceLevel(rs.getString("experience_Level"));
                profile.setGoal(rs.getString("goal"));
                profile.setAvailableDays(UserDAO.getInteger(rs, "available_Days"));
                profile.setUpdatedAt(UserDAO.getDateTime(rs, "updatedAt"));
                return profile;
            }
        }
    }

    public void update(FitnessProfile profile) throws SQLException {
        String sql = "UPDATE dbo.FitnessProfile SET age = ?, gender = ?, height_Cm = ?, "
                + "current_Weight_Kg = ?, activity_Level = ?, experience_Level = ?, goal = ?, "
                + "available_Days = ?, updatedAt = SYSDATETIME() WHERE userId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            UserDAO.setInteger(ps, 1, profile.getAge());
            ps.setString(2, profile.getGender());
            UserDAO.setDouble(ps, 3, profile.getHeightCm());
            UserDAO.setDouble(ps, 4, profile.getCurrentWeightKg());
            ps.setString(5, profile.getActivityLevel());
            ps.setString(6, profile.getExperienceLevel());
            ps.setString(7, profile.getGoal());
            UserDAO.setInteger(ps, 8, profile.getAvailableDays());
            ps.setInt(9, profile.getUserId());
            ps.executeUpdate();
        }
    }

    public Set<String> equipment(int userId) throws SQLException {
        Set<String> items = new HashSet<>();
        String sql = "SELECT equipment FROM dbo.ProfileEquipment WHERE userId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(rs.getString(1).toLowerCase());
                }
            }
        }
        return items;
    }

    public void addEquipment(int userId, String equipment) throws SQLException {
        String sql = "IF NOT EXISTS (SELECT 1 FROM dbo.ProfileEquipment WHERE userId = ? AND equipment = ?) "
                + "INSERT INTO dbo.ProfileEquipment (userId, equipment) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, equipment);
            ps.setInt(3, userId);
            ps.setString(4, equipment);
            ps.executeUpdate();
        }
    }
}

