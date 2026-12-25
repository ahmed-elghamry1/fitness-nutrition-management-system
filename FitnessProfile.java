// Model of one row of dbo.FitnessProfile (the body data of a user).
// The check constraints of the table allow only these exact strings:
//   gender           Male | Female
//   activity_Level   Sedentary | Light | Moderate | VeryActive
//   experience_Level Beginner | Intermediate | Advanced
//   goal             Weight Loss | Muscle Gain | Body Recomposition | General Fitness

import java.time.LocalDateTime;

public class FitnessProfile {

    public static final String[] GENDERS = {"Male", "Female"};
    public static final String[] ACTIVITY_LEVELS = {"Sedentary", "Light", "Moderate", "VeryActive"};
    public static final String[] EXPERIENCE_LEVELS = {"Beginner", "Intermediate", "Advanced"};
    public static final String[] GOALS =
            {"Weight Loss", "Muscle Gain", "Body Recomposition", "General Fitness"};

    private int userId;
    private Integer age;
    private String gender;
    private Double heightCm;
    private Double currentWeightKg;
    private String activityLevel;
    private String experienceLevel;
    private String goal;
    private Integer availableDays;
    private LocalDateTime updatedAt;

    public FitnessProfile() {
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Double getHeightCm() { return heightCm; }
    public void setHeightCm(Double heightCm) { this.heightCm = heightCm; }

    public Double getCurrentWeightKg() { return currentWeightKg; }
    public void setCurrentWeightKg(Double currentWeightKg) { this.currentWeightKg = currentWeightKg; }

    public String getActivityLevel() { return activityLevel; }
    public void setActivityLevel(String activityLevel) { this.activityLevel = activityLevel; }

    public String getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }

    public Integer getAvailableDays() { return availableDays; }
    public void setAvailableDays(Integer availableDays) { this.availableDays = availableDays; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "age " + age + ", " + gender + ", " + heightCm + " cm, " + currentWeightKg
                + " kg, " + activityLevel + ", " + experienceLevel + ", " + goal
                + ", " + availableDays + " days";
    }
}
