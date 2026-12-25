
// Ranked recommendations for workout plans and nutrition plans.
// RecommendationEngine returns them from a PriorityQueue (best score first) and
// drops the nutrition plans that contain an allergen or a disliked food.
// "Assign" writes dbo.PlanAssignment: the old ACTIVE row becomes SUPERSEDED.

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class RecommendationsFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Session session;
    private final JComboBox<String> typeBox = Ui.combo(new String[]{"WORKOUT", "NUTRITION"});
    private final Ui.Column listPanel = new Ui.Column();
    private final JLabel statusLabel = Ui.statusLine();
    private final List<Plan> currentPlans = new ArrayList<>();
    private final List<JPanel> planCards = new ArrayList<>();
    private int selectedIndex = -1;

    /** The only place the original orange is kept: the best-match score badge. */
    private static final Color BEST_MATCH_ORANGE = new Color(0xFF7A1A);

    private final RecommendationEngine engine = new RecommendationEngine();
    private final AssignmentDAO assignmentDAO = new AssignmentDAO();

    public RecommendationsFrame(Session session) {
        this.session = session;

        setTitle("Fitness & Nutrition - Recommendations");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1080, 760);
        setLocationRelativeTo(null);

        Ui.Shell root = Ui.shell("Recommendations",
                "Scored by goal, level, training days, activity and food preferences",
                Ui.NAV_RECOMMENDATIONS, session);

        // ---- top bar ----
        JPanel topCard = Ui.card(new BorderLayout(12, 0));
        topCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        topCard.add(Ui.caption("Plan type"), BorderLayout.WEST);
        typeBox.setPreferredSize(new Dimension(160, 34));
        topCard.add(typeBox, BorderLayout.CENTER);
        JButton recommendButton = Ui.primary("Recommend");
        recommendButton.addActionListener(e -> recommend());
        topCard.add(recommendButton, BorderLayout.EAST);

        // ---- plan cards ----
        listPanel.setBorder(new EmptyBorder(4, 2, 4, 2));

        // ---- bottom bar ----
        JButton detailsButton = Ui.secondary("View details");
        detailsButton.addActionListener(e -> openDetails());
        JButton assignButton = Ui.primary("Assign this plan");
        assignButton.addActionListener(e -> assignSelectedPlan());
        JPanel bottom = new JPanel(new BorderLayout(10, 0));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(12, 0, 0, 0));
        bottom.add(statusLabel, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new GridLayout(1, 2, 8, 0));
        buttons.setOpaque(false);
        buttons.add(detailsButton);
        buttons.add(assignButton);
        bottom.add(buttons, BorderLayout.EAST);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(topCard, BorderLayout.NORTH);
        center.add(Ui.scrollList(listPanel), BorderLayout.CENTER);
        root.body().add(center, BorderLayout.CENTER);
        root.body().add(bottom, BorderLayout.SOUTH);

        add(root);
    }

    private void recommend() {
        listPanel.removeAll();
        currentPlans.clear();
        planCards.clear();
        selectedIndex = -1;
        String planType = (String) typeBox.getSelectedItem();
        try {
            List<Plan> plans = engine.recommend(session.getUserId(), planType);
            if (plans.isEmpty()) {
                Ui.setStatus(statusLabel, "No available " + planType + " plan yet (or all were excluded).", true);
                listPanel.revalidate();
                listPanel.repaint();
                return;
            }
            for (int i = 0; i < plans.size(); i++) {
                currentPlans.add(plans.get(i));
                JPanel card = planCard(plans.get(i), i);
                planCards.add(card);
                listPanel.add(card);
                listPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
            Ui.setStatus(statusLabel, plans.size() + " plan(s) ranked   |   flagged foods: "
                    + engine.flaggedCount() + "   |   active: "
                    + assignmentDAO.findActiveStatus(session.getUserId(), planType), false);
            listPanel.revalidate();
            listPanel.repaint();
        } catch (SQLException ex) {
            Ui.setStatus(statusLabel, "Database error.", true);
            JOptionPane.showMessageDialog(this, "Database error:\n" + ex.getMessage(),
                    "Recommendations", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** One plan as a card: name, details and a score badge; the best one is accented. */
    private JPanel planCard(Plan plan, int index) {
        JPanel card = Ui.card(new BorderLayout(12, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(index == 0 ? Ui.ACCENT : Ui.BORDER, 1),
                new EmptyBorder(14, 16, 14, 16)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        String detail = plan.isWorkout()
                ? "Level " + plan.getExperienceLevel() + "   |   goal " + plan.getGoal()
                  + "   |   " + plan.getTrainingDays() + " training days"
                : plan.getDailyCalories() + " kcal   |   " + plan.getMealsPerDay() + " meals   |   goal "
                  + plan.getGoal();

        JLabel name = new JLabel(plan.getName());
        name.setFont(Ui.SUBTITLE);
        name.setForeground(index == 0 ? Ui.ACCENT_TEXT : Ui.TEXT);

        JPanel text = new JPanel(new BorderLayout(0, 4));
        text.setOpaque(false);
        text.add(name, BorderLayout.NORTH);
        text.add(Ui.small(detail), BorderLayout.CENTER);

        JPanel score = new JPanel(new BorderLayout());
        score.setOpaque(false);
        score.add(Ui.badge("score " + plan.getScore(), index == 0 ? BEST_MATCH_ORANGE : Ui.CARD_2),
                BorderLayout.NORTH);
        if (index == 0) {
            JLabel best = Ui.small("best match");
            best.setForeground(Ui.MUTED);
            best.setBorder(new EmptyBorder(6, 6, 0, 0));
            score.add(best, BorderLayout.CENTER);
        }

        card.add(text, BorderLayout.CENTER);
        card.add(score, BorderLayout.EAST);
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                select(index);
            }
        });
        return card;
    }

    private void select(int index) {
        selectedIndex = index;
        for (int i = 0; i < planCards.size(); i++) {
            boolean chosen = i == index;
            planCards.get(i).setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(chosen ? Ui.ACCENT : Ui.BORDER, 1),
                    new EmptyBorder(14, 16, 14, 16)));
        }
        Ui.setStatus(statusLabel, "Selected: " + currentPlans.get(index).getName(), false);
        listPanel.repaint();
    }

    private void openDetails() {
        if (selectedIndex < 0 || selectedIndex >= currentPlans.size()) {
            Ui.setStatus(statusLabel, "Select a plan first.", true);
            return;
        }
        new PlanDetailFrame(currentPlans.get(selectedIndex).getPlanId()).setVisible(true);
    }

    private void assignSelectedPlan() {
        if (selectedIndex < 0 || selectedIndex >= currentPlans.size()) {
            Ui.setStatus(statusLabel, "Select a plan first.", true);
            return;
        }
        Plan plan = currentPlans.get(selectedIndex);
        try {
            assignmentDAO.assign(session.getUserId(), plan.getPlanId(), plan.getPlanType());
            Ui.setStatus(statusLabel, "Assigned: " + plan.getName(), false);
            JOptionPane.showMessageDialog(this,
                    "The previous " + plan.getPlanType() + " assignment is now SUPERSEDED\n"
                            + "(endDate = today) and \"" + plan.getName() + "\" is ACTIVE.",
                    "Plan assigned", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            Ui.setStatus(statusLabel, "Could not assign the plan.", true);
            JOptionPane.showMessageDialog(this, "Could not assign the plan:\n" + ex.getMessage(),
                    "Recommendations", JOptionPane.ERROR_MESSAGE);
        }
    }
}
