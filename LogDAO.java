import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LogDAO {

    public void insertWorkoutLog(int userId, int exerciseId, Double weightKg, int sets, int reps,
                                 LocalDateTime performedOn) throws SQLException {
        String sql = "INSERT INTO dbo.WorkoutLog (userId, exerciseId, performedOn, actualWeightKg, "
                + "completedSets, completedReps) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, exerciseId);
            ps.setTimestamp(3, Timestamp.valueOf(performedOn));
            if (weightKg == null) {
                ps.setNull(4, java.sql.Types.DECIMAL);
            } else {
                ps.setDouble(4, weightKg);
            }
            ps.setInt(5, sets);
            ps.setInt(6, reps);
            ps.executeUpdate();
        }
    }

    public List<WorkoutLog> findWorkoutLogs(int userId) throws SQLException {
        List<WorkoutLog> logs = new ArrayList<>();
        String sql = "SELECT w.WorkoutLogId, w.userId, w.exerciseId, e.e_name, w.performedOn, "
                + "       w.actualWeightKg, w.completedSets, w.completedReps "
                + "FROM dbo.WorkoutLog w JOIN dbo.Exercise e ON e.exerciseId = w.exerciseId "
                + "WHERE w.userId = ? ORDER BY w.performedOn DESC, w.WorkoutLogId DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    WorkoutLog log = new WorkoutLog();
                    log.setWorkoutLogId(rs.getInt("WorkoutLogId"));
                    log.setUserId(rs.getInt("userId"));
                    log.setExerciseId(rs.getInt("exerciseId"));
                    log.setExerciseName(rs.getString("e_name"));
                    log.setPerformedOn(UserDAO.getDateTime(rs, "performedOn"));
                    log.setActualWeightKg(UserDAO.getDouble(rs, "actualWeightKg"));
                    log.setCompletedSets(rs.getInt("completedSets"));
                    log.setCompletedReps(rs.getInt("completedReps"));
                    logs.add(log);
                }
            }
        }
        return logs;
    }

    public boolean deleteWorkoutLog(int userId, int workoutLogId) throws SQLException {
        String sql = "DELETE FROM dbo.WorkoutLog WHERE WorkoutLogId = ? AND userId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, workoutLogId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }


    public void insertWeight(int userId, double weightKg, LocalDateTime recordedOn) throws SQLException {
        String sql = "INSERT INTO dbo.WeightRecord (userId, weightKg, recordedOn) VALUES (?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setDouble(2, weightKg);
            ps.setTimestamp(3, Timestamp.valueOf(recordedOn));
            ps.executeUpdate();
        }
    }

    public List<WeightRecord> findWeights(int userId) throws SQLException {
        List<WeightRecord> records = new ArrayList<>();
        String sql = "SELECT weightRecordId, userId, weightKg, recordedOn FROM dbo.WeightRecord "
                + "WHERE userId = ? ORDER BY recordedOn";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    WeightRecord record = new WeightRecord();
                    record.setWeightRecordId(rs.getInt("weightRecordId"));
                    record.setUserId(rs.getInt("userId"));
                    record.setWeightKg(rs.getDouble("weightKg"));
                    record.setRecordedOn(UserDAO.getDateTime(rs, "recordedOn"));
                    records.add(record);
                }
            }
        }
        return records;
    }

    public boolean deleteWeight(int weightRecordId) throws SQLException {
        String sql = "DELETE FROM dbo.WeightRecord WHERE weightRecordId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, weightRecordId);
            return ps.executeUpdate() > 0;
        }
    }
}
