public class Food {
    private int foodId;
    private String name;
    private double kcalPer100g;
    private double proteinPer100g;
    private double carbsPer100g;
    private double fatPer100g;
    private double servingGrams;

    public int getFoodId() { return foodId; }
    public void setFoodId(int foodId) { this.foodId = foodId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getKcalPer100g() { return kcalPer100g; }
    public void setKcalPer100g(double kcalPer100g) { this.kcalPer100g = kcalPer100g; }

    public double getProteinPer100g() { return proteinPer100g; }
    public void setProteinPer100g(double proteinPer100g) { this.proteinPer100g = proteinPer100g; }

    public double getCarbsPer100g() { return carbsPer100g; }
    public void setCarbsPer100g(double carbsPer100g) { this.carbsPer100g = carbsPer100g; }

    public double getFatPer100g() { return fatPer100g; }
    public void setFatPer100g(double fatPer100g) { this.fatPer100g = fatPer100g; }

    public double getServingGrams() { return servingGrams; }
    public void setServingGrams(double servingGrams) { this.servingGrams = servingGrams; }
}
