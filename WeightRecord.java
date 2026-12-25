import java.time.LocalDateTime;

public class WeightRecord {

    private int weightRecordId;
    private int userId;
    private double weightKg;
    private LocalDateTime recordedOn;

    public WeightRecord() {
    }

    public int getWeightRecordId() { return weightRecordId; }
    public void setWeightRecordId(int weightRecordId) { this.weightRecordId = weightRecordId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) { this.weightKg = weightKg; }

    public LocalDateTime getRecordedOn() { return recordedOn; }
    public void setRecordedOn(LocalDateTime recordedOn) { this.recordedOn = recordedOn; }

    @Override
    public String toString() { return recordedOn + " -> " + weightKg + " kg"; }
}
