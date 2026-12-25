// Model of one row of dbo.Meal: one meal of a nutrition plan.

public class Meal {

    private int mealId;
    private int planId;
    private int mealNumber;
    private String mealName;

    public Meal() {
    }

    public Meal(int mealId, int planId, int mealNumber, String mealName) {
        this.mealId = mealId;
        this.planId = planId;
        this.mealNumber = mealNumber;
        this.mealName = mealName;
    }

    public int getMealId() { return mealId; }
    public void setMealId(int mealId) { this.mealId = mealId; }

    public int getPlanId() { return planId; }
    public void setPlanId(int planId) { this.planId = planId; }

    public int getMealNumber() { return mealNumber; }
    public void setMealNumber(int mealNumber) { this.mealNumber = mealNumber; }

    public String getMealName() { return mealName; }
    public void setMealName(String mealName) { this.mealName = mealName; }

    @Override
    public String toString() { return mealNumber + ". " + mealName; }
}
