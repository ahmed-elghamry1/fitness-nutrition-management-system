// Model of one row of dbo.MealItem: one food inside one meal.

public class MealItem {

    private int mealItemId;
    private int mealId;
    private int foodId;
    private String foodName;        // joined from dbo.Food
    private double kcalPer100g;     // joined from dbo.Food, used for the calorie total
    private double quantityGrams;

    public MealItem() {
    }

    public int getMealItemId() { return mealItemId; }
    public void setMealItemId(int mealItemId) { this.mealItemId = mealItemId; }

    public int getMealId() { return mealId; }
    public void setMealId(int mealId) { this.mealId = mealId; }

    public int getFoodId() { return foodId; }
    public void setFoodId(int foodId) { this.foodId = foodId; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public double getKcalPer100g() { return kcalPer100g; }
    public void setKcalPer100g(double kcalPer100g) { this.kcalPer100g = kcalPer100g; }

    public double getQuantityGrams() { return quantityGrams; }
    public void setQuantityGrams(double quantityGrams) { this.quantityGrams = quantityGrams; }

    public double getCalories() { return kcalPer100g * quantityGrams / 100.0; }

    @Override
    public String toString() {
        return foodName + " " + quantityGrams + " g (" + String.format("%.0f", getCalories()) + " kcal)";
    }
}
