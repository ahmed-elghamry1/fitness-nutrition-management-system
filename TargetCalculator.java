// The BMR / TDEE / macro formula in one place, so the assessment screen and the
// weight screen can never disagree about the numbers.

public class TargetCalculator {

    /** Builds a ready-to-save target from the profile and one weight in kg. */
    public static NutritionTarget compute(int userId, FitnessProfile profile, double weightKg) {
        double height = profile.getHeightCm() == null ? 0 : profile.getHeightCm();
        int age = profile.getAge() == null ? 0 : profile.getAge();

        // Mifflin-St Jeor: the +5 / -161 is the male / female constant.
        double bmr;
        if ("Female".equalsIgnoreCase(profile.getGender())) {
            bmr = 10 * weightKg + 6.25 * height - 5 * age - 161;
        } else {
            bmr = 10 * weightKg + 6.25 * height - 5 * age + 5;
        }

        double tdee = bmr * activityFactor(profile.getActivityLevel());
        double calorieTarget = tdee * goalFactor(profile.getGoal());

        // 2.2 g of protein per kg while cutting keeps muscle; 2.0 g otherwise.
        double proteinG = weightKg * ("Weight Loss".equalsIgnoreCase(profile.getGoal()) ? 2.2 : 2.0);
        double fatG = calorieTarget * 0.25 / 9.0;                       // 25% of the calories, 9 kcal per gram
        double carbG = Math.max(0, (calorieTarget - proteinG * 4 - fatG * 9) / 4.0);  // the rest, 4 kcal per gram

        NutritionTarget target = new NutritionTarget();
        target.setUserId(userId);
        target.setBmrKcal(bmr);
        target.setTdeeKcal(tdee);
        target.setCalorieTarget(calorieTarget);
        target.setProteinG(proteinG);
        target.setFatG(fatG);
        target.setCarbG(carbG);
        return target;
    }

    private static double activityFactor(String activityLevel) {
        if (activityLevel == null) {
            return 1.375;
        }
        switch (activityLevel) {
            case "Sedentary":  return 1.2;
            case "Light":      return 1.375;
            case "Moderate":   return 1.55;
            case "VeryActive": return 1.725;
            default:           return 1.375;
        }
    }

    private static double goalFactor(String goal) {
        if (goal == null) {
            return 1.0;
        }
        switch (goal) {
            case "Weight Loss":        return 0.80;
            case "Muscle Gain":        return 1.15;
            case "Body Recomposition": return 0.95;
            default:                   return 1.0;
        }
    }
}
