import java.time.LocalDateTime;

public class WorkoutLog {

    private int workoutLogId;
    private int userId;
    private int exerciseId;
    private String exerciseName;
    private LocalDateTime performedOn;
    private Double actualWeightKg;
    private int completedSets;
    private int completedReps;

    public WorkoutLog() {
    }

    public int getWorkoutLogId() { return workoutLogId; }
    public void setWorkoutLogId(int workoutLogId) { this.workoutLogId = workoutLogId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getExerciseId() { return exerciseId; }
    public void setExerciseId(int exerciseId) { this.exerciseId = exerciseId; }

    public String getExerciseName() { return exerciseName; }
    public void setExerciseName(String exerciseName) { this.exerciseName = exerciseName; }

    public LocalDateTime getPerformedOn() { return performedOn; }
    public void setPerformedOn(LocalDateTime performedOn) { this.performedOn = performedOn; }

    public Double getActualWeightKg() { return actualWeightKg; }
    public void setActualWeightKg(Double actualWeightKg) { this.actualWeightKg = actualWeightKg; }

    public int getCompletedSets() { return completedSets; }
    public void setCompletedSets(int completedSets) { this.completedSets = completedSets; }

    public int getCompletedReps() { return completedReps; }
    public void setCompletedReps(int completedReps) { this.completedReps = completedReps; }

    @Override
    public String toString() {
        String date = performedOn == null ? "?" : performedOn.toLocalDate().toString();
        return "#" + workoutLogId + " " + date + " " + exerciseName + " "
                + completedSets + "x" + completedReps
                + (actualWeightKg == null ? "" : " @ " + actualWeightKg + " kg");
    }
}
