// DAO — بيتكلم مع الداتابيز (مش داتا استركشر)
// Reads dbo.Exercise.

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ExerciseDAO {

    public List<Exercise> findAll() throws SQLException {
        List<Exercise> exercises = new ArrayList<>();
        String sql ="SELECT exerciseId, e_name, e_nameAr, e_description, muscleGroup, category, equipment, mediaPath "
                + "FROM dbo.Exercise ORDER BY muscleGroup, e_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Exercise exercise = new Exercise();
                exercise.setExerciseId(rs.getInt("exerciseId"));
                exercise.setName(rs.getString("e_name"));
                exercise.setDescription(rs.getString("e_description"));
                exercise.setMuscleGroup(rs.getString("muscleGroup"));
                exercise.setCategory(rs.getString("category"));
                exercise.setEquipment(rs.getString("equipment"));
                exercise.setNameAr(rs.getString("e_nameAr"));
                exercise.setMediaPath(rs.getString("mediaPath"));
                exercises.add(exercise);
            }
        }
        return exercises;


    }
    /** Inserts a new exercise and returns its generated id. */
    public int insert(Exercise exercise) throws SQLException {
        String sql = "INSERT INTO dbo.Exercise (e_name, e_nameAr, e_description, muscleGroup, category, equipment, mediaPath) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, exercise.getName());
            ps.setString(2, exercise.getNameAr());
            ps.setString(3, exercise.getDescription());
            ps.setString(4, exercise.getMuscleGroup());
            ps.setString(5, exercise.getCategory());
            ps.setString(6, exercise.getEquipment());
            ps.setString(7, exercise.getMediaPath());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }
}