import java.time.LocalDateTime;

public class NutritionTarget {

    private int userId;
    private double bmrKcal;
    private double tdeeKcal;
    private double calorieTarget;
    private double proteinG;
    private double fatG;
    private double carbG;
    private LocalDateTime computedAt;

    public NutritionTarget() {
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public double getBmrKcal() { return bmrKcal; }
    public void setBmrKcal(double bmrKcal) { this.bmrKcal = bmrKcal; }

    public double getTdeeKcal() { return tdeeKcal; }
    public void setTdeeKcal(double tdeeKcal) { this.tdeeKcal = tdeeKcal; }

    public double getCalorieTarget() { return calorieTarget; }
    public void setCalorieTarget(double calorieTarget) { this.calorieTarget = calorieTarget; }

    public double getProteinG() { return proteinG; }
    public void setProteinG(double proteinG) { this.proteinG = proteinG; }

    public double getFatG() { return fatG; }
    public void setFatG(double fatG) { this.fatG = fatG; }

    public double getCarbG() { return carbG; }
    public void setCarbG(double carbG) { this.carbG = carbG; }

    public LocalDateTime getComputedAt() { return computedAt; }
    public void setComputedAt(LocalDateTime computedAt) { this.computedAt = computedAt; }

    @Override
    public String toString() {
        return String.format("BMR %.0f kcal, TDEE %.0f kcal, target %.0f kcal", bmrKcal, tdeeKcal, calorieTarget);
    }
}
