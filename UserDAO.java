import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class UserDAO {

    public User loginUser(String email, String plainPassword) throws SQLException {
        String sql = "SELECT userId, fullName, email, passwordHash, isactive, createdAt "
                + "FROM dbo.Users WHERE email = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                if (!sha256(plainPassword).equalsIgnoreCase(trim(rs.getString("passwordHash")))) {
                    return null;
                }
                if (!rs.getBoolean("isactive")) {
                    return null;
                }
                User user = new User();
                user.setUserId(rs.getInt("userId"));
                user.setFullName(rs.getString("fullName"));
                user.setEmail(rs.getString("email"));
                user.setActive(true);
                user.setCreatedAt(getDateTime(rs, "createdAt"));
                return user;
            }
        }
    }

    public AdminAccount loginAdmin(String userName, String plainPassword) throws SQLException {
        String sql = "SELECT adminID, userName, passwordHash, fullName, isactive, createdAt "
                + "FROM dbo.[admin] WHERE userName = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userName);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                if (!sha256(plainPassword).equalsIgnoreCase(trim(rs.getString("passwordHash")))) {
                    return null;
                }
                if (!rs.getBoolean("isactive")) {
                    return null;
                }
                AdminAccount admin = new AdminAccount();
                admin.setAdminId(rs.getInt("adminID"));
                admin.setUserName(rs.getString("userName"));
                admin.setFullName(rs.getString("fullName"));
                admin.setActive(true);
                admin.setCreatedAt(getDateTime(rs, "createdAt"));
                return admin;
            }
        }
    }

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM dbo.Users WHERE email = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int register(User user, FitnessProfile profile) throws SQLException {

        String insertUser = "INSERT INTO dbo.Users (fullName, email, passwordHash) VALUES (?,?,?)";
        String insertProfile =
                "INSERT INTO dbo.FitnessProfile (userId, age, gender, height_Cm, current_Weight_Kg, "
                        + "activity_Level, experience_Level, goal, available_Days) VALUES (?,?,?,?,?,?,?,?,?)";

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            int userId;
            try (PreparedStatement ps = con.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, user.getFullName());
                ps.setString(2, user.getEmail());
                ps.setString(3, sha256(user.getPasswordHash()));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("The new user id was not returned by SQL Server.");
                    }
                    userId = keys.getInt(1);
                }
            }

            try (PreparedStatement ps = con.prepareStatement(insertProfile)) {
                ps.setInt(1, userId);
                setInteger(ps, 2, profile.getAge());
                ps.setString(3, profile.getGender());
                setDouble(ps, 4, profile.getHeightCm());
                setDouble(ps, 5, profile.getCurrentWeightKg());
                ps.setString(6, profile.getActivityLevel());
                ps.setString(7, profile.getExperienceLevel());
                ps.setString(8, profile.getGoal());
                setInteger(ps, 9, profile.getAvailableDays());
                ps.executeUpdate();
            }

            con.commit();
            return userId;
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

    public static String sha256(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(64);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    static String trim(String value) {
        return value == null ? null : value.trim();
    }

    static Integer getInteger(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    static Double getDouble(ResultSet rs, String column) throws SQLException {
        double value = rs.getDouble(column);
        return rs.wasNull() ? null : value;
    }

    static LocalDateTime getDateTime(ResultSet rs, String column) throws SQLException {
        Timestamp stamp = rs.getTimestamp(column);
        return stamp == null ? null : stamp.toLocalDateTime();
    }

    static void setInteger(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, java.sql.Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    static void setDouble(PreparedStatement ps, int index, Double value) throws SQLException {
        if (value == null) {
            ps.setNull(index, java.sql.Types.DECIMAL);
        } else {
            ps.setDouble(index, value);
        }
    }
}
