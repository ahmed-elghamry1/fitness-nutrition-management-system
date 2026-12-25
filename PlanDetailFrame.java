// Shows one plan: a workout plan with its sessions and exercises, or a nutrition
// plan with its meals, foods and the calories per meal. The plan row itself is
// read through PlanCache (HashMap), so opening it twice prints HIT.

import java.awt.BorderLayout;
import java.sql.SQLException;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;

public class PlanDetailFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final PlanCache planCache = new PlanCache();
    private final PlanDAO planDAO = new PlanDAO();
    private final JTextArea area = Ui.textArea(22, 56);
    private final JLabel statusLabel = Ui.statusLine();

    public PlanDetailFrame(int planId) {
        setTitle("Fitness & Nutrition - Plan details");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        Ui.Shell root = Ui.shell("Plan details",
                "Sessions and exercises, or meals and foods, of the selected plan",
                Ui.NAV_PLANS);

        JPanel card = Ui.card(new BorderLayout(0, 8));
        card.add(Ui.title("Content"), BorderLayout.NORTH);
        card.add(Ui.scroll(area), BorderLayout.CENTER);
        card.add(statusLabel, BorderLayout.SOUTH);
        root.body().add(card, BorderLayout.CENTER);

        add(root);
        load(planId, statusLabel);
    }

    private void load(int planId, JLabel footer) {
        try {
            Plan plan = planCache.getPlan(planId);
            if (plan == null) {
                area.setText("Plan " + planId + " was not found.");
                Ui.setStatus(footer, "Plan not found.", true);
                return;
            }
            StringBuilder text = new StringBuilder();
            text.append(plan.getName()).append("   [").append(plan.getPlanType()).append("]\n");
            if (plan.getDescription() != null) {
                text.append(plan.getDescription()).append('\n');
            }
            text.append("Goal: ").append(plan.getGoal()).append('\n');
            if (plan.isWorkout()) {
                text.append("Level: ").append(plan.getExperienceLevel())
                        .append("   Training days: ").append(plan.getTrainingDays()).append("\n\n");
                for (WorkoutSession workoutSession : planDAO.findSessions(planId)) {
                    text.append(workoutSession).append('\n');
                    boolean any = false;
                    for (ExerciseEntry entry : planDAO.findEntries(workoutSession.getSessionId())) {
                        text.append("    ").append(entry).append('\n');
                        any = true;
                    }
                    if (!any) {
                        text.append("    (no exercises added yet)\n");
                    }
                }
            } else {
                text.append("Daily calories: ").append(plan.getDailyCalories())
                        .append(" kcal   P ").append(plan.getProteinG())
                        .append(" / F ").append(plan.getFatG())
                        .append(" / C ").append(plan.getCarbG())
                        .append(" g   Meals per day: ").append(plan.getMealsPerDay()).append("\n\n");
                for (Meal meal : planDAO.findMeals(planId)) {
                    double total = 0;
                    StringBuilder items = new StringBuilder();
                    for (MealItem item : planDAO.findMealItems(meal.getMealId())) {
                        items.append("    ").append(item).append('\n');
                        total += item.getCalories();
                    }
                    text.append(meal).append("  (").append(String.format("%.0f", total)).append(" kcal)\n");
                    text.append(items.length() == 0 ? "    (no foods added yet)\n" : items.toString());
                }
            }
            area.setText(text.toString());
            area.setCaretPosition(0);
            Ui.setStatus(footer, planCache.stats(), false);
        } catch (SQLException ex) {
            Ui.setStatus(footer, "Database error.", true);
            JOptionPane.showMessageDialog(this, "Database error:\n" + ex.getMessage(),
                    "Plan details", JOptionPane.ERROR_MESSAGE);
        }
    }
}
