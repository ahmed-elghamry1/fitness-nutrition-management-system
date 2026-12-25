// Model of one row of dbo.ExerciseEntry: one exercise inside one workout session.

public class ExerciseEntry {

    private int entryId;
    private int sessionId;
    private int exerciseId;
    private String exerciseName;    // joined from dbo.Exercise for display
    private String equipment;       // joined from dbo.Exercise
    private int exerciseOrder;
    private int sets;
    private int reps;
    private int restSeconds;

    public ExerciseEntry() {
    }

    public int getEntryId() { return entryId; }
    public void setEntryId(int entryId) { this.entryId = entryId; }

    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }

    public int getExerciseId() { return exerciseId; }
    public void setExerciseId(int exerciseId) { this.exerciseId = exerciseId; }

    public String getExerciseName() { return exerciseName; }
    public void setExerciseName(String exerciseName) { this.exerciseName = exerciseName; }

    public String getEquipment() { return equipment; }
    public void setEquipment(String equipment) { this.equipment = equipment; }

    public int getExerciseOrder() { return exerciseOrder; }
    public void setExerciseOrder(int exerciseOrder) { this.exerciseOrder = exerciseOrder; }

    public int getSets() { return sets; }
    public void setSets(int sets) { this.sets = sets; }

    public int getReps() { return reps; }
    public void setReps(int reps) { this.reps = reps; }

    public int getRestSeconds() { return restSeconds; }
    public void setRestSeconds(int restSeconds) { this.restSeconds = restSeconds; }

    @Override
    public String toString() {
        return exerciseOrder + ". " + exerciseName + " - " + sets + " x " + reps
                + " (rest " + restSeconds + "s)";
    }
}
