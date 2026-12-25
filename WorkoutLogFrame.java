// Workout log screen. The rows of dbo.WorkoutLog are kept in WorkoutLogChain, the
// hand-written singly linked list: insert at the end, delete by id, search by name.

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class WorkoutLogFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Session session;
    private final LogDAO logDAO = new LogDAO();
    private final WorkoutLogChain chain = new WorkoutLogChain();
    private final List<Exercise> exercises = new ArrayList<>();

    private final JComboBox<String> exerciseBox = Ui.combo(new String[0]);
    private final JTextField setsField = Ui.field("3");
    private final JTextField repsField = Ui.field("10");
    private final JTextField weightField = Ui.field("20");
    private final JTextField deleteField = Ui.field("id");
    private final JTextField searchField = Ui.field("Exercise name");
    private final JTextArea chainArea = Ui.textArea(16, 54);
    private final JLabel statusLabel = Ui.statusLine();

    public WorkoutLogFrame(Session session) {
        this.session = session;

        setTitle("Fitness & Nutrition - Workout log");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1080, 720);
        setLocationRelativeTo(null);

        Ui.Shell root = Ui.shell("Workout log",
                "Every entry lives in a hand-written singly linked list (insert, delete, search)",
                Ui.NAV_LOG, session);

        JPanel formCard = Ui.card(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(1, 4, 10, 0));
        form.setOpaque(false);
        form.add(labelled("EXERCISE", exerciseBox));
        form.add(labelled("SETS", setsField));
        form.add(labelled("REPS", repsField));
        form.add(labelled("WEIGHT (KG)", weightField));
        exerciseBox.setPreferredSize(new Dimension(180, 34));
        JButton addButton = Ui.primary("Add entry");
        addButton.addActionListener(e -> addEntry());
        formCard.add(form, BorderLayout.CENTER);
        formCard.add(addButton, BorderLayout.EAST);

        JPanel listCard = Ui.card(new BorderLayout(0, 8));
        listCard.add(Ui.title("Log chain"), BorderLayout.NORTH);
        listCard.add(Ui.scroll(chainArea), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(formCard, BorderLayout.NORTH);
        center.add(listCard, BorderLayout.CENTER);
        root.body().add(center, BorderLayout.CENTER);

        JButton deleteButton = Ui.secondary("Delete id");
        deleteButton.addActionListener(e -> deleteEntry());
        JButton searchButton = Ui.secondary("Search");
        searchButton.addActionListener(e -> search());
        JButton reloadButton = Ui.secondary("Show all");
        reloadButton.addActionListener(e -> reload());

        JPanel tools = new JPanel(new GridLayout(1, 5, 8, 0));
        tools.setOpaque(false);
        tools.add(deleteField);
        tools.add(deleteButton);
        tools.add(searchField);
        tools.add(searchButton);
        tools.add(reloadButton);

        JPanel south = new JPanel(new BorderLayout(10, 8));
        south.setOpaque(false);
        south.setBorder(new EmptyBorder(12, 0, 0, 0));
        south.add(tools, BorderLayout.NORTH);
        south.add(statusLabel, BorderLayout.SOUTH);
        root.body().add(south, BorderLayout.SOUTH);

        add(root);
        loadExercises();
        reload();
    }

    private static JPanel labelled(String caption, java.awt.Component field) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.add(Ui.caption(caption), BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void loadExercises() {
        try {
            exercises.clear();
            exerciseBox.removeAllItems();
            for (Exercise exercise : new ExerciseDAO().findAll()) {
                exercises.add(exercise);
                exerciseBox.addItem(exercise.getName());
            }
        } catch (SQLException ex) {
            Ui.setStatus(statusLabel, "Could not load the exercises.", true);
            showError("Could not load the exercises:\n" + ex.getMessage());
        }
    }

    /** Reads the log rows from dbo.WorkoutLog into the linked list. */
    private void reload() {
        try {
            chain.insertAll(logDAO.findWorkoutLogs(session.getUserId()));
            chainArea.setText(chain.display());
            chainArea.setCaretPosition(0);
            Ui.setStatus(statusLabel, chain.size() + " entries in the chain.", false);
        } catch (SQLException ex) {
            Ui.setStatus(statusLabel, "Database error.", true);
            showError("Database error:\n" + ex.getMessage());
        }
    }

    private void addEntry() {
        int index = exerciseBox.getSelectedIndex();
        if (index < 0 || index >= exercises.size()) {
            Ui.setStatus(statusLabel, "Choose an exercise first.", true);
            return;
        }
        try {
            int sets = Integer.parseInt(setsField.getText().trim());
            int reps = Integer.parseInt(repsField.getText().trim());
            String weightText = weightField.getText().trim();
            Double weight = weightText.isEmpty() ? null : Double.valueOf(weightText);
            logDAO.insertWorkoutLog(session.getUserId(), exercises.get(index).getExerciseId(),
                    weight, sets, reps, LocalDateTime.now());
            reload();
            Ui.setStatus(statusLabel, "Entry added for " + exercises.get(index).getName() + ".", false);
        } catch (NumberFormatException ex) {
            Ui.setStatus(statusLabel, "Sets and reps must be whole numbers, the weight a number.", true);
        } catch (SQLException ex) {
            Ui.setStatus(statusLabel, "Could not save the entry.", true);
            showError("Could not save the entry:\n" + ex.getMessage());
        }
    }

    private void deleteEntry() {
        try {
            int id = Integer.parseInt(deleteField.getText().trim());
            boolean removedFromChain = chain.delete(id);
            boolean removedFromDb = logDAO.deleteWorkoutLog(session.getUserId(), id);            chainArea.setText(chain.display());
            if (!removedFromChain && !removedFromDb) {
                Ui.setStatus(statusLabel, "No entry with id " + id + ".", true);
            } else {
                Ui.setStatus(statusLabel, "Entry " + id + " deleted.", false);
            }
        } catch (NumberFormatException ex) {
            Ui.setStatus(statusLabel, "The id must be a whole number.", true);
        } catch (SQLException ex) {
            Ui.setStatus(statusLabel, "Could not delete the entry.", true);
            showError("Could not delete the entry:\n" + ex.getMessage());
        }
    }

    private void search() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) {
            chainArea.setText(chain.display());
            return;
        }
        List<WorkoutLog> matches = chain.searchAll(text);
        StringBuilder output = new StringBuilder();
        output.append("Search \"").append(text).append("\": ").append(matches.size())
                .append(" match(es) in the chain\n");
        for (WorkoutLog log : matches) {
            output.append("  ").append(log).append('\n');
        }
        chainArea.setText(output.toString());
        Ui.setStatus(statusLabel, matches.size() + " match(es) for \"" + text + "\".", false);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Workout log", JOptionPane.ERROR_MESSAGE);
    }
}
