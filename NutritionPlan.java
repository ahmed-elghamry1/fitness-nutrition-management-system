public class NutritionPlan {
    private int planId;
    private String planType;
    private String goal;
    private double dailyCalories;
    private double proteinG;
    private double fatG;
    private double carbG;
    private int mealsPerDay;

    public int getPlanId() { return planId; }
    public void setPlanId(int planId) { this.planId = planId; }

    public String getPlanType() { return planType; }
    public void setPlanType(String planType) { this.planType = planType; }

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }

    public double getDailyCalories() { return dailyCalories; }
    public void setDailyCalories(double dailyCalories) { this.dailyCalories = dailyCalories; }

    public double getProteinG() { return proteinG; }
    public void setProteinG(double proteinG) { this.proteinG = proteinG; }

    public double getFatG() { return fatG; }
    public void setFatG(double fatG) { this.fatG = fatG; }

    public double getCarbG() { return carbG; }
    public void setCarbG(double carbG) { this.carbG = carbG; }

    public int getMealsPerDay() { return mealsPerDay; }
    public void setMealsPerDay(int mealsPerDay) { this.mealsPerDay = mealsPerDay; }
}
