// DAO — بيتكلم مع الداتابيز (مش داتا استركشر)
// Reads dbo.Food and the food preferences of a user:
// dbo.Allergen, dbo.UserAllergen, dbo.Food_Allergen and dbo.UserDislikeFood.

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FoodDAO {

    public List<Food> findAll() throws SQLException {
        List<Food> foods = new ArrayList<>();
        String sql = "SELECT foodId, f_name, kcalPer100g, proteinPer100g, carbsPer100g, fatPer100g, servingGrams "
                + "FROM dbo.Food ORDER BY f_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Food food = new Food();
                food.setFoodId(rs.getInt("foodId"));
                food.setName(rs.getString("f_name"));
                food.setKcalPer100g(rs.getDouble("kcalPer100g"));
                food.setProteinPer100g(rs.getDouble("proteinPer100g"));
                food.setCarbsPer100g(rs.getDouble("carbsPer100g"));
                food.setFatPer100g(rs.getDouble("fatPer100g"));
                food.setServingGrams(rs.getDouble("servingGrams"));
                foods.add(food);
            }
        }
        return foods;
    }

    /** allergenId -> name, used by the registration screen. */
    public Map<Integer, String> allergens() throws SQLException {
        Map<Integer, String> allergens = new LinkedHashMap<>();
        String sql = "SELECT allergenId, A_name FROM dbo.Allergen ORDER BY A_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                allergens.put(rs.getInt("allergenId"), rs.getString("A_name"));
            }
        }
        return allergens;
    }

    /**
     * The food ids a user must avoid: the foods they dislike plus every food
     * that contains one of their allergens. RecommendationEngine keeps this in
     * a HashSet, so a whole nutrition plan can be checked in one pass.
     */
    public Set<Integer> flaggedFoodIds(int userId) throws SQLException {
        Set<Integer> ids = new HashSet<>();
        String byAllergen = "SELECT DISTINCT fa.foodId FROM dbo.Food_Allergen fa "
                + "JOIN dbo.UserAllergen ua ON ua.allergenId = fa.allergenId "
                + "WHERE ua.userId = ?";
        String byDislike = "SELECT foodId FROM dbo.UserDislikeFood WHERE userId = ?";
        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(byAllergen)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ids.add(rs.getInt(1));
                    }
                }
            }
            try (PreparedStatement ps = con.prepareStatement(byDislike)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ids.add(rs.getInt(1));
                    }
                }
            }
        }
        return ids;
    }

    public Set<Integer> userAllergenIds(int userId) throws SQLException {
        Set<Integer> ids = new HashSet<>();
        String sql = "SELECT allergenId FROM dbo.UserAllergen WHERE userId = ?";try (Connection con = DBConnection.getConnection();
                                                                                     PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
        }
        return ids;
    }

    public Set<Integer> userDislikeFoodIds(int userId) throws SQLException {
        Set<Integer> ids = new HashSet<>();
        String sql = "SELECT foodId FROM dbo.UserDislikeFood WHERE userId = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
        }
        return ids;
    }

    public void saveAllergens(int userId, Collection<Integer> allergenIds) throws SQLException {
        String delete = "DELETE FROM dbo.UserAllergen WHERE userId = ?";
        String insert = "INSERT INTO dbo.UserAllergen (userId, allergenId) VALUES (?,?)";
        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(delete)) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(insert)) {
                for (Integer allergenId : allergenIds) {
                    ps.setInt(1, userId);
                    ps.setInt(2, allergenId);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        }
    }

    public void saveDislikes(int userId, Collection<Integer> foodIds) throws SQLException {
        String delete = "DELETE FROM dbo.UserDislikeFood WHERE userId = ?";
        String insert = "INSERT INTO dbo.UserDislikeFood (userId, foodId) VALUES (?,?)";
        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(delete)) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(insert)) {
                for (Integer foodId : foodIds) {
                    ps.setInt(1, userId);
                    ps.setInt(2, foodId);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        }
    }

    /** Inserts a new food and returns its generated id. */
    public int insert(Food food) throws SQLException {
        String sql = "INSERT INTO dbo.Food (f_name, kcalPer100g, proteinPer100g, carbsPer100g, fatPer100g, servingGrams) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, food.getName());
            ps.setDouble(2, food.getKcalPer100g());
            ps.setDouble(3, food.getProteinPer100g());
            ps.setDouble(4, food.getCarbsPer100g());
            ps.setDouble(5, food.getFatPer100g());
            ps.setDouble(6, food.getServingGrams());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

}