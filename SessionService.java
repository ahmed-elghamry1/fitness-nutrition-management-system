//DS
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class SessionService {

    private final Deque<ExerciseEntry> upcoming = new ArrayDeque<>();
    private final Deque<ExerciseEntry> finished = new ArrayDeque<>();

    /** Starts a session with the entries of one dbo.WorkoutSession, in plan order. */
    public void start(List<ExerciseEntry> entries) {
        upcoming.clear();
        finished.clear();
        for (ExerciseEntry entry : entries) {
            upcoming.addLast(entry);        // queue: add at the tail
        }
    }

    public boolean hasNext() { return !upcoming.isEmpty(); }

    public boolean hasPrevious() { return !finished.isEmpty(); }

    /** Takes the next exercise from the head of the queue. */
    public ExerciseEntry next() {
        if (upcoming.isEmpty()) {
            return null;
        }
        ExerciseEntry entry = upcoming.pollFirst();
        finished.push(entry);               // stack push, so previous() can come back
        return entry;
    }

    /** Puts the last finished exercise back at the head of the queue. */
    public ExerciseEntry previous() {
        if (finished.isEmpty()) {
            return null;
        }
        ExerciseEntry entry = finished.pop();   // stack pop
        upcoming.addFirst(entry);
        return entry;
    }

    public ExerciseEntry peekNext() { return upcoming.peekFirst(); }

    public int remaining() { return upcoming.size(); }

    public int done() { return finished.size(); }

    public List<ExerciseEntry> remainingItems() { return new ArrayList<>(upcoming); }
}