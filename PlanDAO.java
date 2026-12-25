import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PlanDAO {

    private static final String SELECT_WORKOUT =
            "SELECT p.planId, p.pname, p.p_description, p.planType, p.isAvailable, p.createdByAdminId, "
                    + "       p.createdAt, w.experienceLevel, w.goal, w.trainingDays "
                    + "FROM dbo.[Plan] p JOIN dbo.WorkoutPlan w ON w.planId = p.planId "
                    + "WHERE p.planType = 'WORKOUT' AND p.isAvailable = 1 ORDER BY p.pname";

    private static final String SELECT_NUTRITION =
            "SELECT p.planId, p.pname, p.p_description, p.planType, p.isAvailable, p.createdByAdminId, "
                    + "       p.createdAt, n.goal, n.dailyCalories, n.proteinG, n.fatG, n.carbG, n.mealsPerDay "
                    + "FROM dbo.[Plan] p JOIN dbo.NutritionPlan n ON n.planId = p.planId "
                    + "WHERE p.planType = 'NUTRITION' AND p.isAvailable = 1 ORDER BY p.pname";

    private static final String SELECT_BASE =
            "SELECT planId, pname, p_description, planType, isAvailable, createdByAdminId, createdAt "
                    + "FROM dbo.[Plan] WHERE planId = ?";

    public List<Plan> findAvailable(String planType) throws SQLException {
        List<Plan> plans = new ArrayList<>();
        boolean workout = "WORKOUT".equalsIgnoreCase(planType);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(workout ? SELECT_WORKOUT : SELECT_NUTRITION);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                plans.add(workout ? mapWorkout(rs) : mapNutrition(rs));
            }
        }
        return plans;
    }

    public Plan findById(int planId) throws SQLException {
        Plan base;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE)) {
            ps.setInt(1, planId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                base = new Plan();
                base.setPlanId(rs.getInt("planId"));
                base.setName(rs.getString("pname"));
                base.setDescription(rs.getString("p_description"));
                base.setPlanType(UserDAO.trim(rs.getString("planType")));
                base.setAvailable(rs.getBoolean("isAvailable"));
                base.setCreatedByAdminId(rs.getInt("createdByAdminId"));
                base.setCreatedAt(UserDAO.getDateTime(rs, "createdAt"));
            }
        }
        if (base.isWorkout()) {
            String sql = "SELECT experienceLevel, goal, trainingDays FROM dbo.WorkoutPlan WHERE planId = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, planId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        base.setExperienceLevel(rs.getString("experienceLevel"));
                        base.setGoal(rs.getString("goal"));
                        base.setTrainingDays(UserDAO.getInteger(rs, "trainingDays"));
                    }
                }
            }
        } else {
            String sql = "SELECT goal, dailyCalories, proteinG, fatG, carbG, mealsPerDay "
                    + "FROM dbo.NutritionPlan WHERE planId = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, planId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        base.setGoal(rs.getString("goal"));
                        base.setDailyCalories(UserDAO.getDouble(rs, "dailyCalories"));
                        base.setProteinG(UserDAO.getDouble(rs, "proteinG"));
                        base.setFatG(UserDAO.getDouble(rs, "fatG"));
                        base.setCarbG(UserDAO.getDouble(rs, "carbG"));
                        base.setMealsPerDay(UserDAO.getInteger(rs, "mealsPerDay"));
                    }
                }
            }
        }
        return base;
    }

    public List<WorkoutSession> findSessions(int planId) throws SQLException {
        List<WorkoutSession> sessions = new ArrayList<>();
        String sql = "SELECT sessionId, planId, sessionNumber FROM dbo.WorkoutSession "
                + "WHERE planId = ? ORDER BY sessionNumber";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, planId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sessions.add(new WorkoutSession(rs.getInt("sessionId"), rs.getInt("planId"),
                            rs.getInt("sessionNumber")));
                }
            }
        }
        return sessions;
    }

    public List<ExerciseEntry> findEntries(int sessionId) throws SQLException {
        List<ExerciseEntry> entries = new ArrayList<>();
        String sql = "SELECT ee.entryId, ee.sessionId, ee.exerciseId, e.e_name, e.equipment, "
                + "       ee.exerciseOrder, ee.sets, ee.reps, ee.restSeconds "
                + "FROM dbo.ExerciseEntry ee JOIN dbo.Exercise e ON e.exerciseId = ee.exerciseId "
                + "WHERE ee.sessionId = ? ORDER BY ee.exerciseOrder";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ExerciseEntry entry = new ExerciseEntry();
                    entry.setEntryId(rs.getInt("entryId"));
                    entry.setSessionId(rs.getInt("sessionId"));
                    entry.setExerciseId(rs.getInt("exerciseId"));
                    entry.setExerciseName(rs.getString("e_name"));
                    entry.setEquipment(rs.getString("equipment"));
                    entry.setExerciseOrder(rs.getInt("exerciseOrder"));
                    entry.setSets(rs.getInt("sets"));
                    entry.setReps(rs.getInt("reps"));
                    entry.setRestSeconds(rs.getInt("restSeconds"));
                    entries.add(entry);
                }
            }
        }
        return entries;
    }

    public List<Meal> findMeals(int planId) throws SQLException {
        List<Meal> meals = new ArrayList<>();
        String sql = "SELECT mealId, planId, mealNumber, mealName FROM dbo.Meal "
                + "WHERE planId = ? ORDER BY mealNumber";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, planId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    meals.add(new Meal(rs.getInt("mealId"), rs.getInt("planId"),
                            rs.getInt("mealNumber"), rs.getString("mealName")));
                }
            }
        }
        return meals;
    }

    public List<MealItem> findMealItems(int mealId) throws SQLException {
        List<MealItem> items = new ArrayList<>();
        String sql = "SELECT mi.mealItemId, mi.mealId, mi.foodId, f.f_name, f.kcalPer100g, mi.quantityGrams "
                + "FROM dbo.MealItem mi JOIN dbo.Food f ON f.foodId = mi.foodId "
                + "WHERE mi.mealId = ? ORDER BY f.f_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, mealId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MealItem item = new MealItem();
                    item.setMealItemId(rs.getInt("mealItemId"));
                    item.setMealId(rs.getInt("mealId"));
                    item.setFoodId(rs.getInt("foodId"));
                    item.setFoodName(rs.getString("f_name"));
                    item.setKcalPer100g(rs.getDouble("kcalPer100g"));
                    item.setQuantityGrams(rs.getDouble("quantityGrams"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    public Set<Integer> foodIdsOfPlan(int planId) throws SQLException {
        Set<Integer> ids = new HashSet<>();
        String sql = "SELECT DISTINCT mi.foodId FROM dbo.MealItem mi "
                + "JOIN dbo.Meal m ON m.mealId = mi.mealId WHERE m.planId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, planId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
        }
        return ids;
    }

    public Set<String> equipmentOfPlan(int planId) throws SQLException {
        Set<String> equipment = new HashSet<>();
        String sql = "SELECT DISTINCT e.equipment FROM dbo.ExerciseEntry ee "
                + "JOIN dbo.WorkoutSession ws ON ws.sessionId = ee.sessionId "
                + "JOIN dbo.Exercise e ON e.exerciseId = ee.exerciseId WHERE ws.planId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, planId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    equipment.add(rs.getString(1).toLowerCase());
                }
            }
        }
        return equipment;
    }

    public int insertPlan(Plan plan) throws SQLException {
        String sql = "INSERT INTO dbo.[Plan] (pname, p_description, planType, isAvailable, createdByAdminId) "
                + "VALUES (?,?,?,1,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, plan.getName());
            ps.setString(2, plan.getDescription());
            ps.setString(3, plan.getPlanType());
            ps.setInt(4, plan.getCreatedByAdminId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public void insertWorkoutPlan(int planId, String experienceLevel, String goal, int trainingDays)
            throws SQLException {
        String sql = "INSERT INTO dbo.WorkoutPlan (planId, planType, experienceLevel, goal, trainingDays) "
                + "VALUES (?, 'WORKOUT', ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, planId);
            ps.setString(2, experienceLevel);
            ps.setString(3, goal);
            ps.setInt(4, trainingDays);
            ps.executeUpdate();
        }
    }

    public void insertNutritionPlan(int planId, String goal, double dailyCalories, double proteinG,
                                    double fatG, double carbG, int mealsPerDay) throws SQLException {
        String sql = "INSERT INTO dbo.NutritionPlan (planId, planType, goal, dailyCalories, proteinG, "
                + "fatG, carbG, mealsPerDay) VALUES (?, 'NUTRITION', ?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, planId);
            ps.setString(2, goal);
            ps.setDouble(3, dailyCalories);
            ps.setDouble(4, proteinG);
            ps.setDouble(5, fatG);
            ps.setDouble(6, carbG);
            ps.setInt(7, mealsPerDay);
            ps.executeUpdate();
        }
    }

    public int insertSession(int planId, int sessionNumber) throws SQLException {
        String sql = "INSERT INTO dbo.WorkoutSession (planId, sessionNumber) VALUES (?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, planId);
            ps.setInt(2, sessionNumber);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public void insertEntry(int sessionId, int exerciseId, int exerciseOrder, int sets, int reps,
                            int restSeconds) throws SQLException {
        String sql = "INSERT INTO dbo.ExerciseEntry (sessionId, exerciseId, exerciseOrder, sets, reps, "
                + "restSeconds) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            ps.setInt(2, exerciseId);
            ps.setInt(3, exerciseOrder);
            ps.setInt(4, sets);
            ps.setInt(5, reps);
            ps.setInt(6, restSeconds);
            ps.executeUpdate();
        }
    }

    public int insertMeal(int planId, int mealNumber, String mealName) throws SQLException {
        String sql = "INSERT INTO dbo.Meal (planId, mealNumber, mealName) VALUES (?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, planId);
            ps.setInt(2, mealNumber);
            ps.setString(3, mealName);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public void insertMealItem(int mealId, int foodId, double quantityGrams) throws SQLException {
        String sql = "INSERT INTO dbo.MealItem (mealId, foodId, quantityGrams) VALUES (?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, mealId);
            ps.setInt(2, foodId);
            ps.setDouble(3, quantityGrams);
            ps.executeUpdate();
        }
    }

    private static Plan mapWorkout(ResultSet rs) throws SQLException {
        Plan plan = mapBase(rs);
        plan.setExperienceLevel(rs.getString("experienceLevel"));
        plan.setGoal(rs.getString("goal"));
        plan.setTrainingDays(UserDAO.getInteger(rs, "trainingDays"));
        return plan;
    }

    private static Plan mapNutrition(ResultSet rs) throws SQLException {
        Plan plan = mapBase(rs);
        plan.setGoal(rs.getString("goal"));
        plan.setDailyCalories(UserDAO.getDouble(rs, "dailyCalories"));
        plan.setProteinG(UserDAO.getDouble(rs, "proteinG"));
        plan.setFatG(UserDAO.getDouble(rs, "fatG"));
        plan.setCarbG(UserDAO.getDouble(rs, "carbG"));
        plan.setMealsPerDay(UserDAO.getInteger(rs, "mealsPerDay"));
        return plan;
    }

    private static Plan mapBase(ResultSet rs) throws SQLException {
        Plan plan = new Plan();
        plan.setPlanId(rs.getInt("planId"));
        plan.setName(rs.getString("pname"));
        plan.setDescription(rs.getString("p_description"));
        plan.setPlanType(UserDAO.trim(rs.getString("planType")));
        plan.setAvailable(rs.getBoolean("isAvailable"));
        plan.setCreatedByAdminId(rs.getInt("createdByAdminId"));
        plan.setCreatedAt(UserDAO.getDateTime(rs, "createdAt"));
        return plan;
    }
}
