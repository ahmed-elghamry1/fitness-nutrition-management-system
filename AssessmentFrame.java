
// Body assessment: Mifflin-St Jeor BMR from the FitnessProfile, TDEE from the
// activity level, calorie target from the goal, macros from body weight.
// The result is stored in dbo.Nutrition_Target (one row per user).

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

public class AssessmentFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Session session;
    private final AssessmentDAO assessmentDAO = new AssessmentDAO();
    private final ProfileDAO profileDAO = new ProfileDAO();

    private final JTextArea output = Ui.textArea(6, 44);
    private final Ui.StatCard bmrCard = new Ui.StatCard("BMR", "kcal / day", Ui.ICON_FLAME, Ui.GLYPH_FLAME);
    private final Ui.StatCard tdeeCard = new Ui.StatCard("TDEE", "kcal / day", Ui.ICON_BOLT, Ui.GLYPH_BOLT);
    private final Ui.StatCard calorieCard = new Ui.StatCard("Calorie target", "kcal / day", Ui.ICON_PLATE, Ui.GLYPH_PLATE);
    private final Ui.StatCard proteinCard = new Ui.StatCard("Protein", "g / day", Ui.ICON_MEAT, Ui.GLYPH_MEAT);
    private final JLabel statusLabel = Ui.statusLine();

    public AssessmentFrame(Session session) {
        this.session = session;

        setTitle("Fitness & Nutrition - Body assessment");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1040, 680);
        setLocationRelativeTo(null);

        Ui.Shell root = Ui.shell("Body assessment",
                "Mifflin-St Jeor BMR, TDEE and the macro split saved in Nutrition_Target",
                Ui.NAV_ASSESSMENT, session);

        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 14));
        stats.setOpaque(false);
        stats.add(bmrCard);
        stats.add(tdeeCard);
        stats.add(calorieCard);
        stats.add(proteinCard);

        JPanel detailCard = Ui.card(new BorderLayout(0, 8));
        detailCard.add(Ui.title("Details"), BorderLayout.NORTH);
        detailCard.add(Ui.scroll(output), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(stats, BorderLayout.NORTH);
        center.add(detailCard, BorderLayout.CENTER);
        root.body().add(center, BorderLayout.CENTER);

        JButton calculate = Ui.primary("Calculate and save");
        calculate.addActionListener(e -> calculate());
        JPanel bottom = new JPanel(new BorderLayout(12, 0));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(12, 0, 0, 0));
        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(calculate, BorderLayout.EAST);
        root.body().add(bottom, BorderLayout.SOUTH);

        add(root);
        showCurrent();
    }

    private void showCurrent() {
        try {
            FitnessProfile profile = profileDAO.find(session.getUserId());
            NutritionTarget target = assessmentDAO.find(session.getUserId());
            StringBuilder text = new StringBuilder();
            text.append("Profile: ").append(profile == null ? "missing" : profile.toString()).append("\n\n");
            if (target == null) {
                text.append("No target row yet. Press \"Calculate and save\".\n");
            } else {
                text.append("Saved targets (").append(target.getComputedAt()).append(")\n")
                        .append("BMR:            ").append(round(target.getBmrKcal())).append(" kcal\n")
                        .append("TDEE:           ").append(round(target.getTdeeKcal())).append(" kcal\n")
                        .append("Calorie target: ").append(round(target.getCalorieTarget())).append(" kcal\n")
                        .append("Protein:        ").append(round(target.getProteinG())).append(" g\n")
                        .append("Fat:            ").append(round(target.getFatG())).append(" g\n")
                        .append("Carbs:          ").append(round(target.getCarbG())).append(" g\n");
                bmrCard.setValue(round(target.getBmrKcal()));
                tdeeCard.setValue(round(target.getTdeeKcal()));
                calorieCard.setValue(round(target.getCalorieTarget()));
                proteinCard.setValue(round(target.getProteinG()));
                showProgress(target.getBmrKcal(), target.getTdeeKcal(),
                        target.getCalorieTarget(), target.getProteinG());
            }
            output.setText(text.toString());
        } catch (SQLException ex) {
            Ui.setStatus(statusLabel, "Database error.", true);
            showError("Database error:\n" + ex.getMessage());
        }
    }

    private void calculate() {
        try {
            FitnessProfile profile = profileDAO.find(session.getUserId());
            if (profile == null || profile.getAge() == null || profile.getHeightCm() == null
                    || profile.getCurrentWeightKg() == null) {
                Ui.setStatus(statusLabel, "The FitnessProfile needs age, height and weight first.", true);
                return;
            }

            double weight = profile.getCurrentWeightKg();
            double height = profile.getHeightCm();
            int age = profile.getAge();

            double bmr;
            if ("Female".equalsIgnoreCase(profile.getGender())) {
                bmr = 10 * weight + 6.25 * height - 5 * age - 161;
            } else {
                bmr = 10 * weight + 6.25 * height - 5 * age + 5;
            }

            double tdee = bmr * activityFactor(profile.getActivityLevel());
            double calorieTarget = tdee * goalFactor(profile.getGoal());

            double proteinG = weight * ("Weight Loss".equalsIgnoreCase(profile.getGoal()) ? 2.2 : 2.0);
            double fatG = calorieTarget * 0.25 / 9.0;
            double carbG = Math.max(0, (calorieTarget - proteinG * 4 - fatG * 9) / 4.0);

            NutritionTarget target = new NutritionTarget();
            target.setUserId(session.getUserId());
            target.setBmrKcal(bmr);
            target.setTdeeKcal(tdee);
            target.setCalorieTarget(calorieTarget);
            target.setProteinG(proteinG);
            target.setFatG(fatG);
            target.setCarbG(carbG);
            assessmentDAO.save(target);

            output.setText("Saved in dbo.Nutrition_Target\n\n"
                    + "BMR:            " + round(bmr) + " kcal\n"
                    + "TDEE:           " + round(tdee) + " kcal\n"
                    + "Calorie target: " + round(calorieTarget) + " kcal\n"
                    + "Protein:        " + round(proteinG) + " g\n"
                    + "Fat:            " + round(fatG) + " g\n"
                    + "Carbs:          " + round(carbG) + " g\n");
            bmrCard.setValue(round(bmr));
            tdeeCard.setValue(round(tdee));
            calorieCard.setValue(round(calorieTarget));
            proteinCard.setValue(round(proteinG));
            showProgress(bmr, tdee, calorieTarget, proteinG);
            Ui.setStatus(statusLabel, "Assessment saved.", false);
        } catch (SQLException ex) {
            Ui.setStatus(statusLabel, "Could not save the assessment.", true);
            showError("Could not save the assessment:\n" + ex.getMessage());
        }
    }

    /** Fills the thin bars: BMR / TDEE / target against the biggest of the three. */
    private void showProgress(double bmr, double tdee, double calorieTarget, double protein) {
        double max = Math.max(bmr, Math.max(tdee, calorieTarget));
        if (max > 0) {
            bmrCard.setProgress(bmr / max);
            tdeeCard.setProgress(tdee / max);
            calorieCard.setProgress(calorieTarget / max);
        }
        proteinCard.setProgress(protein / 250.0);
    }

    private static double activityFactor(String activityLevel) {
        if (activityLevel == null) {
            return 1.375;
        }
        switch (activityLevel) {
            case "Sedentary":  return 1.2;
            case "Light":      return 1.375;
            case "Moderate":   return 1.55;
            case "VeryActive": return 1.725;
            default:           return 1.375;
        }
    }

    private static double goalFactor(String goal) {
        if (goal == null) {
            return 1.0;
        }
        switch (goal) {
            case "Weight Loss":        return 0.80;
            case "Muscle Gain":        return 1.15;
            case "Body Recomposition": return 0.95;
            default:                   return 1.0;
        }
    }

    private static String round(double value) {
        return String.format("%.0f", value);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Assessment", JOptionPane.ERROR_MESSAGE);
    }
}
