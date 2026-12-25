
// Workout session. The exercises of the chosen dbo.WorkoutSession go into an
// ArrayDeque: "Next" takes the head of the queue, "Previous" pushes the last
// finished exercise back to the head.

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class WorkoutSessionFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Session session;
    private final JComboBox<String> dayBox = Ui.combo(new String[0]);
    private final JLabel currentLabel = new JLabel("No session started.");
    private final JLabel counterLabel = Ui.small("Remaining in queue: 0    |    finished: 0");
    private final JLabel statusLabel = Ui.statusLine();
    private final Ui.Progress progress = new Ui.Progress();
    private final SessionService sessionService = new SessionService();
    private final PlanDAO planDAO = new PlanDAO();
    private final AssignmentDAO assignmentDAO = new AssignmentDAO();
    private final List<WorkoutSession> days = new ArrayList<>();

    public WorkoutSessionFrame(Session session) {
        this.session = session;

        setTitle("Fitness & Nutrition - Workout session");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 640);
        setLocationRelativeTo(null);

        Ui.Shell root = Ui.shell("Workout session",
                "The exercises of the session as a queue: next, previous, done",
                Ui.NAV_SESSION, session);

        JPanel topCard = Ui.card(new BorderLayout(12, 0));
        topCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        topCard.add(Ui.caption("Plan session"), BorderLayout.WEST);
        dayBox.setPreferredSize(new Dimension(200, 34));
        topCard.add(dayBox, BorderLayout.CENTER);
        JButton startButton = Ui.primary("Start session");
        startButton.addActionListener(e -> startSession());
        topCard.add(startButton, BorderLayout.EAST);

        JPanel stage = Ui.card(new BorderLayout(0, 10));
        currentLabel.setFont(Ui.HERO);
        currentLabel.setForeground(Ui.TEXT);
        stage.add(Ui.caption("Current exercise"), BorderLayout.NORTH);
        stage.add(currentLabel, BorderLayout.CENTER);
        JPanel stageFoot = new JPanel(new BorderLayout(0, 10));
        stageFoot.setOpaque(false);
        stageFoot.add(counterLabel, BorderLayout.NORTH);
        stageFoot.add(progress, BorderLayout.SOUTH);
        stage.add(stageFoot, BorderLayout.SOUTH);

        JButton previousButton = Ui.secondary("Previous exercise");
        previousButton.addActionListener(e -> previousExercise());
        JButton nextButton = Ui.primary("Next exercise");
        nextButton.addActionListener(e -> nextExercise());
        JPanel controls = new JPanel(new GridLayout(1, 2, 10, 0));
        controls.setOpaque(false);
        controls.add(previousButton);
        controls.add(nextButton);

        JPanel south = new JPanel(new BorderLayout(10, 0));
        south.setOpaque(false);
        south.setBorder(new EmptyBorder(12, 0, 0, 0));
        south.add(statusLabel, BorderLayout.CENTER);
        south.add(controls, BorderLayout.EAST);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(topCard, BorderLayout.NORTH);
        center.add(stage, BorderLayout.CENTER);
        root.body().add(center, BorderLayout.CENTER);
        root.body().add(south, BorderLayout.SOUTH);

        add(root);
        loadDays();
    }

    private void loadDays() {
        try {
            Integer planId = assignmentDAO.findActivePlanId(session.getUserId(), "WORKOUT");
            if (planId == null) {
                currentLabel.setText("No active workout plan");
                Ui.setStatus(statusLabel, "Assign a workout plan in Recommendations first.", true);
                return;
            }
            days.clear();
            dayBox.removeAllItems();
            for (WorkoutSession workoutSession : planDAO.findSessions(planId)) {
                days.add(workoutSession);
                dayBox.addItem(workoutSession.toString());
            }
            if (days.isEmpty()) {
                currentLabel.setText("No sessions in this plan");
                Ui.setStatus(statusLabel, "This plan has no sessions yet.", true);
            }
        } catch (SQLException ex) {
            Ui.setStatus(statusLabel, "Database error.", true);
            JOptionPane.showMessageDialog(this, "Database error:\n" + ex.getMessage(),
                    "Workout session", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void startSession() {
        int index = dayBox.getSelectedIndex();
        if (index < 0 || index >= days.size()) {
            Ui.setStatus(statusLabel, "Choose a session first.", true);
            return;
        }
        try {
            sessionService.start(planDAO.findEntries(days.get(index).getSessionId()));
            if (!sessionService.hasNext()) {
                currentLabel.setText("No exercises in this session");
                Ui.setStatus(statusLabel, "This session has no exercises yet.", true);
            } else {
                currentLabel.setText("Ready - press Next exercise");
                Ui.setStatus(statusLabel, "Session loaded: "
                        + sessionService.remaining() + " exercises in the queue.", false);
            }
            updateCounter();
        } catch (SQLException ex) {
            Ui.setStatus(statusLabel, "Database error.", true);
            JOptionPane.showMessageDialog(this, "Database error:\n" + ex.getMessage(),
                    "Workout session", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void nextExercise() {
        ExerciseEntry entry = sessionService.next();
        if (entry == null) {
            currentLabel.setText("Session finished - well done");
            Ui.setStatus(statusLabel, "All exercises are done.", false);
        } else {
            currentLabel.setText(entry.getExerciseName());
            Ui.setStatus(statusLabel, entry.getSets() + " sets x " + entry.getReps()
                    + " reps   |   rest " + entry.getRestSeconds() + "s", false);
        }
        updateCounter();
    }

    private void previousExercise() {
        ExerciseEntry entry = sessionService.previous();
        if (entry == null) {
            Ui.setStatus(statusLabel, "Nothing to go back to.", true);
            return;
        }
        currentLabel.setText(entry.getExerciseName());
        Ui.setStatus(statusLabel, "Back to " + entry.getExerciseName(), false);
        updateCounter();
    }

    private void updateCounter() {
        counterLabel.setText("Remaining in queue: " + sessionService.remaining()
                + "    |    finished: " + sessionService.done());
        int total = sessionService.remaining() + sessionService.done();
        progress.setValue(total == 0 ? 0 : (double) sessionService.done() / total);
    }
}
