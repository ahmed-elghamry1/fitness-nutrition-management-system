
// Weight progress. The rows of dbo.WeightRecord live in a TreeMap<LocalDate, Double>,
// so a date range is a subMap call and the table never has to be sorted again.

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class WeightProgressFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Session session;
    private final WeightLogService weightService = new WeightLogService();
    private final ProfileDAO profileDAO = new ProfileDAO();
    private final AssessmentDAO assessmentDAO = new AssessmentDAO();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Date", "Weight (kg)"}, 0);
    private final JTable table = Ui.table(tableModel);
    private final JTextField dateField = Ui.field("yyyy-MM-dd");
    private final JTextField weightField = Ui.field("82.5");
    private final JLabel summaryLabel = Ui.statusLine();
    private final Ui.StatCard latestCard = new Ui.StatCard("Latest weight", "kg", Ui.ICON_BARS, Ui.GLYPH_BARS);
    private final Ui.StatCard changeCard = new Ui.StatCard("Total change", "kg since the first record", Ui.ICON_TREND, Ui.GLYPH_TREND);


    public WeightProgressFrame(Session session) {
        this.session = session;
        dateField.setText(LocalDate.now().toString());

        setTitle("Fitness & Nutrition - Weight progress");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1060, 720);
        setLocationRelativeTo(null);

        Ui.Shell root = Ui.shell("Weight progress",
                "WeightRecord rows kept in a TreeMap: ranges are subMap calls",
                Ui.NAV_WEIGHT, session);

        JPanel stats = new JPanel(new GridLayout(1, 2, 14, 14));
        stats.setOpaque(false);
        stats.add(latestCard);
        stats.add(changeCard);

        JPanel formCard = Ui.card(new BorderLayout(10, 0));
        formCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        JPanel form = new JPanel(new GridLayout(1, 2, 10, 0));
        form.setOpaque(false);
        form.add(labelled("DATE", dateField));
        form.add(labelled("WEIGHT (KG)", weightField));
        dateField.setPreferredSize(new Dimension(140, 34));
        weightField.setPreferredSize(new Dimension(90, 34));
        JButton addButton = Ui.primary("Add weight");
        addButton.addActionListener(e -> addWeight());
        formCard.add(form, BorderLayout.CENTER);
        formCard.add(addButton, BorderLayout.EAST);

        JPanel tableCard = Ui.card(new BorderLayout(0, 8));
        tableCard.add(Ui.title("History"), BorderLayout.NORTH);
        tableCard.add(Ui.scroll(table), BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(stats, BorderLayout.NORTH);
        top.add(formCard, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(top, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        root.body().add(center, BorderLayout.CENTER);

        JButton last30 = Ui.secondary("Last 30 days");
        last30.addActionListener(e -> showRange(LocalDate.now().minusDays(30)));
        JButton last90 = Ui.secondary("Last 3 months");
        last90.addActionListener(e -> showRange(LocalDate.now().minusMonths(3)));
        JButton all = Ui.secondary("All records");
        all.addActionListener(e -> showAll());

        JPanel ranges = new JPanel(new GridLayout(1, 3, 8, 0));
        ranges.setOpaque(false);
        ranges.add(last30);
        ranges.add(last90);
        ranges.add(all);

        JPanel south = new JPanel(new BorderLayout(10, 8));
        south.setOpaque(false);
        south.setBorder(new EmptyBorder(12, 0, 0, 0));
        south.add(ranges, BorderLayout.NORTH);
        south.add(summaryLabel, BorderLayout.SOUTH);
        root.body().add(south, BorderLayout.SOUTH);

        add(root);
        reload();
    }

    private static JPanel labelled(String caption, java.awt.Component field) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.add(Ui.caption(caption), BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void reload() {
        try {
            weightService.load(session.getUserId());
            showAll();
        } catch (SQLException ex) {
            Ui.setStatus(summaryLabel, "Database error.", true);
            JOptionPane.showMessageDialog(this, "Database error:\n" + ex.getMessage(),
                    "Weight progress", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addWeight() {
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            double weight = Double.parseDouble(weightField.getText().trim());
            weightService.add(session.getUserId(), date, weight);
            weightField.setText("");
            showAll();
            recalculateTargets(weight);
        } catch (DateTimeParseException ex) {
            Ui.setStatus(summaryLabel, "Use the date format yyyy-MM-dd, for example 2026-03-02.", true);
        } catch (NumberFormatException ex) {
            Ui.setStatus(summaryLabel, "The weight must be a number.", true);
        } catch (SQLException ex) {
            Ui.setStatus(summaryLabel, "Could not save the weight.", true);
            JOptionPane.showMessageDialog(this, "Could not save the weight:\n" + ex.getMessage(),
                    "Weight progress", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAll() {
        fillTable(weightService.all());
        if (weightService.size() > 0) {
            latestCard.setValue(String.format("%.1f", weightService.latest()));
            changeCard.setValue(String.format("%+.1f", weightService.change()));
            Ui.setStatus(summaryLabel, weightService.size() + " records   |   first "
                    + weightService.first() + " kg   |   latest " + weightService.latest() + " kg", false);
        } else {
            Ui.setStatus(summaryLabel, "No weight records yet.", true);
        }
    }

    private void showRange(LocalDate from) {
        if (weightService.isEmpty()) {
            Ui.setStatus(summaryLabel, "No weight records yet.", true);
            return;
        }
        fillTable(weightService.since(from));
        Ui.setStatus(summaryLabel, "From " + from + ": " + weightService.since(from).size()
                + " records   |   change " + String.format("%+.1f", weightService.changeIn(from)) + " kg", false);
    }

    /** After a new weight the calorie and macro targets are recomputed with it. */
    private void recalculateTargets(double weightKg) throws SQLException {
        FitnessProfile profile = profileDAO.find(session.getUserId());
        if (profile == null || profile.getHeightCm() == null || profile.getAge() == null) {
            return;
        }
        NutritionTarget target = TargetCalculator.compute(session.getUserId(), profile, weightKg);
        assessmentDAO.save(target);
        Ui.setStatus(summaryLabel, "Weight saved and targets recalculated: "
                + String.format("%.0f", target.getCalorieTarget()) + " kcal.", false);
    }


    private void fillTable(Map<LocalDate, Double> data) {
        tableModel.setRowCount(0);
        for (Map.Entry<LocalDate, Double> entry : data.entrySet()) {
            tableModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
        }
    }
}
