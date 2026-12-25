// DATA STRUCTURE 6 - hand-written singly linked list
// The workout log screen keeps the dbo.WorkoutLog rows in this chain: entries are
// appended as the user trains, deleted by id, searched by exercise name and
// printed in order. Nothing here uses java.util - the list is written by hand.

import java.util.ArrayList;
import java.util.List;

public class WorkoutLogChain {

    private static class Node {
        final WorkoutLog log;
        Node next;

        Node(WorkoutLog log) {
            this.log = log;
        }
    }

    private Node head;
    private Node tail;        // keeps insert at the end O(1)
    private int size;

    /** Inserts a log entry at the end of the chain. */
    public void insert(WorkoutLog log) {
        Node node = new Node(log);
        if (head == null) {
            head = node;
            tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    /** Builds the chain from the rows returned by the DAO. */
    public void insertAll(List<WorkoutLog> logs) {
        clear();
        for (WorkoutLog log : logs) {
            insert(log);
        }
    }

    /** Removes the node with this log id. Returns true when it was found. */
    public boolean delete(int workoutLogId) {
        Node previous = null;
        Node current = head;
        while (current != null) {
            if (current.log.getWorkoutLogId() == workoutLogId) {
                if (previous == null) {
                    head = current.next;
                } else {
                    previous.next = current.next;
                }
                if (current == tail) {
                    tail = previous;
                }
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    /** Every entry whose exercise name contains the text (case-insensitive). */
    public List<WorkoutLog> searchAll(String exerciseName) {
        List<WorkoutLog> matches = new ArrayList<>();
        String needle = exerciseName == null ? "" : exerciseName.toLowerCase();
        for (Node node = head; node != null; node = node.next) {
            String name = node.log.getExerciseName();
            if (name != null && name.toLowerCase().contains(needle)) {
                matches.add(node.log);
            }
        }
        return matches;
    }

    /** The first matching entry, or null. */
    public WorkoutLog search(String exerciseName) {
        List<WorkoutLog> matches = searchAll(exerciseName);
        return matches.isEmpty() ? null : matches.get(0);
    }

    /** Walks the chain and returns the entries in order. */
    public List<WorkoutLog> toList() {
        List<WorkoutLog> logs = new ArrayList<>();
        for (Node node = head; node != null; node = node.next) {
            logs.add(node.log);
        }
        return logs;
    }

    /** Text version of the chain, used by the log screen. */
    public String display() {
        StringBuilder text = new StringBuilder();
        text.append("Workout log chain (").append(size).append(" nodes)\n");
        for (Node node = head; node != null; node = node.next) {
            text.append("  ").append(node.log).append('\n');
        }
        return text.toString();
    }

    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    public int size() { return size; }

    public boolean isEmpty() { return head == null; }
}
