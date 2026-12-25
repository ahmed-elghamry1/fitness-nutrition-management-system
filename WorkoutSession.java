// Model of one row of dbo.WorkoutSession: "day N" of a workout plan.

public class WorkoutSession {

    private int sessionId;
    private int planId;
    private int sessionNumber;

    public WorkoutSession() {
    }

    public WorkoutSession(int sessionId, int planId, int sessionNumber) {
        this.sessionId = sessionId;
        this.planId = planId;
        this.sessionNumber = sessionNumber;
    }

    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }

    public int getPlanId() { return planId; }
    public void setPlanId(int planId) { this.planId = planId; }

    public int getSessionNumber() { return sessionNumber; }
    public void setSessionNumber(int sessionNumber) { this.sessionNumber = sessionNumber; }

    @Override
    public String toString() { return "Session " + sessionNumber; }
}
