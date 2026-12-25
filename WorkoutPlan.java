public class WorkoutPlan {
    private int planId;
    private String planType;
    private String experienceLevel;
    private String goal;
    private int trainingDays;

    public int getPlanId() { return planId; }
    public void setPlanId(int planId) { this.planId = planId; }

    public String getPlanType() { return planType; }
    public void setPlanType(String planType) { this.planType = planType; }

    public String getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }

    public int getTrainingDays() { return trainingDays; }
    public void setTrainingDays(int trainingDays) { this.trainingDays = trainingDays; }
}
