import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

public class RecommendationEngine {

    private static final int WEIGHT_GOAL = 40;
    private static final int WEIGHT_LEVEL = 25;
    private static final int WEIGHT_DAYS = 20;
    private static final int WEIGHT_ACTIVITY = 10;
    private static final int WEIGHT_PREFERENCE = 5;

    private static final Comparator<Plan> BY_SCORE_DESC =
            (a, b) -> Integer.compare(b.getScore(), a.getScore());

    private final PlanDAO planDAO = new PlanDAO();
    private final ProfileDAO profileDAO = new ProfileDAO();
    private final AssessmentDAO assessmentDAO = new AssessmentDAO();
    private final FoodDAO foodDAO = new FoodDAO();

    private final Set<Integer> flaggedFoodIds = new HashSet<>();
    private FitnessProfile profile;
    private NutritionTarget target;
    private Set<String> userEquipment = new HashSet<>();

    /**
     * Returns at most five plans of this type, best first.
     * Nutrition plans that contain a flagged food are dropped before scoring.
     */
    public List<Plan> recommend(int userId, String planType) throws SQLException {
        profile = profileDAO.find(userId);
        target = assessmentDAO.find(userId);
        flaggedFoodIds.clear();
        flaggedFoodIds.addAll(foodDAO.flaggedFoodIds(userId));
        userEquipment = profileDAO.equipment(userId);

        PriorityQueue<Plan> queue = new PriorityQueue<>(BY_SCORE_DESC);
        for (Plan plan : planDAO.findAvailable(planType)) {
            if (plan.isWorkout()) {
                plan.setScore(scoreWorkout(plan));
            } else if (containsFlaggedFood(plan)) {
                System.out.println("[RecommendationEngine] excluded " + plan.getName()
                        + " (allergen or disliked food)");
                continue;
            } else {
                plan.setScore(scoreNutrition(plan));
            }
            queue.add(plan);
        }

        List<Plan> top = new ArrayList<>();
        while (top.size() < 5 && !queue.isEmpty()) {
            top.add(queue.poll());
        }
        return top;
    }

    public int flaggedCount() { return flaggedFoodIds.size(); }

    private int scoreWorkout(Plan plan) {
        int score = 0;

        if (sameText(plan.getGoal(), profile == null ? null : profile.getGoal())) {
            score += WEIGHT_GOAL;
        } else if (relatedGoals(plan.getGoal(), profile == null ? null : profile.getGoal())) {
            score += WEIGHT_GOAL / 2;
        }

        if (sameText(plan.getExperienceLevel(), profile == null ? null : profile.getExperienceLevel())) {
            score += WEIGHT_LEVEL;
        }

        int trainingDays = plan.getTrainingDays() == null ? 0 : plan.getTrainingDays();
        Integer availableDays = profile == null ? null : profile.getAvailableDays();
        if (availableDays != null) {
            int difference = Math.abs(trainingDays - availableDays);
            if (difference == 0) {
                score += WEIGHT_DAYS;
            } else if (difference == 1) {
                score += 12;
            }
        }

        if (profile != null && fitsActivity(trainingDays, profile.getActivityLevel())) {
            score += WEIGHT_ACTIVITY;
        }

        Set<String> needed = new HashSet<>();
        try {
            needed = planDAO.equipmentOfPlan(plan.getPlanId());
        } catch (SQLException e) {
            System.out.println("[RecommendationEngine] equipment lookup failed: " + e.getMessage());
        }
        if (userEquipment.isEmpty() || userEquipment.containsAll(needed)) {
            score += WEIGHT_PREFERENCE;
        }

        return score;
    }

    private int scoreNutrition(Plan plan) {
        int score = 0;

        if (sameText(plan.getGoal(), profile == null ? null : profile.getGoal())) {
            score += WEIGHT_GOAL;
        } else if (relatedGoals(plan.getGoal(), profile == null ? null : profile.getGoal())) {
            score += WEIGHT_GOAL / 2;
        }

        double calories = plan.getDailyCalories() == null ? 0 : plan.getDailyCalories();
        if (target != null && target.getCalorieTarget() > 0) {
            double difference = Math.abs(calories - target.getCalorieTarget()) / target.getCalorieTarget();
            if (difference <= 0.05) {
                score += WEIGHT_LEVEL;
            } else if (difference <= 0.10) {
                score += 15;
            }
        } else if (calories >= 1500 && calories <= 3500) {
            score += WEIGHT_LEVEL;
        }

        int meals = plan.getMealsPerDay() == null ? 0 : plan.getMealsPerDay();
        if (meals == 3) {
            score += WEIGHT_DAYS;
        } else if (meals == 2 || meals == 4) {
            score += 12;
        }

        if (target == null || calories >= target.getTdeeKcal() * 0.8) {
            score += WEIGHT_ACTIVITY;
        }

        score += WEIGHT_PREFERENCE;

        return score;
    }

    private boolean containsFlaggedFood(Plan plan) throws SQLException {
        if (flaggedFoodIds.isEmpty()) {
            return false;
        }
        for (Integer foodId : planDAO.foodIdsOfPlan(plan.getPlanId())) {
            if (flaggedFoodIds.contains(foodId)) {
                return true;
            }
        }
        return false;
    }

    private static boolean sameText(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }

    private static boolean relatedGoals(String planGoal, String userGoal) {
        if (planGoal == null || userGoal == null) {
            return false;
        }
        boolean planCuts = "Weight Loss".equalsIgnoreCase(planGoal)
                || "Body Recomposition".equalsIgnoreCase(planGoal);
        boolean userCuts = "Weight Loss".equalsIgnoreCase(userGoal)
                || "Body Recomposition".equalsIgnoreCase(userGoal);
        boolean planBuilds = "Muscle Gain".equalsIgnoreCase(planGoal)
                || "Body Recomposition".equalsIgnoreCase(planGoal);
        boolean userBuilds = "Muscle Gain".equalsIgnoreCase(userGoal)
                || "Body Recomposition".equalsIgnoreCase(userGoal);
        return (planCuts && userCuts) || (planBuilds && userBuilds);
    }

    private static boolean fitsActivity(int trainingDays, String activityLevel) {
        if (activityLevel == null) {
            return false;
        }
        switch (activityLevel) {
            case "Sedentary":  return trainingDays <= 3;
            case "Light":      return trainingDays >= 2 && trainingDays <= 4;
            case "Moderate":   return trainingDays >= 3 && trainingDays <= 5;
            case "VeryActive": return trainingDays >= 4;
            default:           return false;
        }
    }
}
