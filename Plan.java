import java.time.LocalDateTime;

public class Plan {

    private int planId;
    private String name;
    private String description;
    private String planType;
    private boolean available = true;
    private int createdByAdminId;
    private LocalDateTime createdAt;

    private String experienceLevel;
    private String goal;
    private Integer trainingDays;

    private Double dailyCalories;
    private Double proteinG;
    private Double fatG;
    private Double carbG;
    private Integer mealsPerDay;

    private int score;

    public Plan() {
    }

    public int getPlanId() { return planId; }
    public void setPlanId(int planId) { this.planId = planId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPlanType() { return planType; }
    public void setPlanType(String planType) { this.planType = planType; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public int getCreatedByAdminId() { return createdByAdminId; }
    public void setCreatedByAdminId(int createdByAdminId) { this.createdByAdminId = createdByAdminId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }

    public Integer getTrainingDays() { return trainingDays; }
    public void setTrainingDays(Integer trainingDays) { this.trainingDays = trainingDays; }

    public Double getDailyCalories() { return dailyCalories; }
    public void setDailyCalories(Double dailyCalories) { this.dailyCalories = dailyCalories; }

    public Double getProteinG() { return proteinG; }
    public void setProteinG(Double proteinG) { this.proteinG = proteinG; }

    public Double getFatG() { return fatG; }
    public void setFatG(Double fatG) { this.fatG = fatG; }

    public Double getCarbG() { return carbG; }
    public void setCarbG(Double carbG) { this.carbG = carbG; }

    public Integer getMealsPerDay() { return mealsPerDay; }
    public void setMealsPerDay(Integer mealsPerDay) { this.mealsPerDay = mealsPerDay; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public boolean isWorkout() { return "WORKOUT".equalsIgnoreCase(planType); }

    @Override
    public String toString() { return name + " (" + planType + ", score " + score + ")"; }
}
