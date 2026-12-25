
// Window after login. A user sees the training screens, an admin sees the plan
// management screens. The active plans are read through PlanCache, so the console
// prints HIT / MISS while the window is used.
// Layout: sidebar on the left, header on top, stat cards and the overview below.

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class DashboardFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Session session;
    private final PlanCache planCache = new PlanCache();

    private final JPanel overviewLeft = new JPanel(new GridBagLayout());
    private final JPanel overviewRight = new JPanel(new GridBagLayout());
    private final JLabel cacheLabel = Ui.small(" ");
    private final Ui.StatCard bmrCard = new Ui.StatCard("BMR", "kcal / day", Ui.ICON_FLAME, Ui.GLYPH_FLAME);
    private final Ui.StatCard tdeeCard = new Ui.StatCard("TDEE", "kcal / day", Ui.ICON_BOLT, Ui.GLYPH_BOLT);
    private final Ui.StatCard calorieCard = new Ui.StatCard("Calorie target", "kcal / day", Ui.ICON_PLATE, Ui.GLYPH_PLATE);
    private final Ui.StatCard proteinCard = new Ui.StatCard("Protein", "g / day", Ui.ICON_MEAT, Ui.GLYPH_MEAT);
    private final JLabel statusLabel = Ui.statusLine();
    private final JPanel overviewWrap = new JPanel(new BorderLayout());
    private JPanel overviewCard;
    private Ui.Shell shell;
    private int leftIndex = 0;
    private int rightIndex = 0;

    public DashboardFrame(Session session) {
        this.session = session;
        Ui.setSession(session);

        setTitle("Fitness & Nutrition - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 760);
        setLocationRelativeTo(null);

        Ui.Shell root = Ui.shell("Dashboard",
                session.isAdmin() ? "Plan management overview" : "Your training and nutrition at a glance",
                Ui.NAV_DASHBOARD, session);
        this.shell = root;

        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 14));
        stats.setOpaque(false);
        stats.add(bmrCard);
        stats.add(tdeeCard);
        stats.add(calorieCard);
        stats.add(proteinCard);

        // ---- overview: key / value rows in the normal UI font ----
        overviewLeft.setOpaque(false);
        overviewRight.setOpaque(false);
        JPanel rowsHolder = new JPanel(new GridLayout(1, 2, 28, 0));
        rowsHolder.setOpaque(false);
        rowsHolder.add(overviewLeft);
        rowsHolder.add(overviewRight);

        overviewCard = Ui.photoCard("dashboard.jpg", 0.55f, new BorderLayout(0, 14));
        overviewCard.add(Ui.title("Overview"), BorderLayout.NORTH);
        JPanel rowsWrap = new JPanel(new BorderLayout());
        rowsWrap.setOpaque(false);
        rowsWrap.add(rowsHolder, BorderLayout.NORTH);
        overviewCard.add(rowsWrap, BorderLayout.CENTER);

        JPanel overviewFooter = new JPanel(new BorderLayout(0, 4));
        overviewFooter.setOpaque(false);
        overviewFooter.add(cacheLabel, BorderLayout.NORTH);
        overviewFooter.add(statusLabel, BorderLayout.SOUTH);
        overviewCard.add(overviewFooter, BorderLayout.SOUTH);


        // ---- bottom actions ----
        JButton refresh = Ui.secondary("Refresh");
        refresh.addActionListener(e -> refresh());

        JPanel actions = new JPanel(new GridLayout(1, session.isAdmin() ? 2 : 1, 10, 0));
        actions.setOpaque(false);
        if (session.isAdmin()) {
            JButton manage = Ui.primary("Manage plans");
            manage.addActionListener(e -> new AdminFrame(session).setVisible(true));
            actions.add(manage);
        }
        actions.add(refresh);
        JPanel bottom = new JPanel(new BorderLayout(10, 0));
        bottom.setOpaque(false);
        bottom.add(actions, BorderLayout.EAST);

        Ui.Column page = new Ui.Column();
        if (!session.isAdmin()) {
            page.add(Ui.stacked(stats));
            page.add(Ui.spacer(14));
        }
        overviewWrap.setOpaque(false);
        overviewWrap.add(overviewCard, BorderLayout.NORTH);
        page.add(overviewWrap);
        page.add(Ui.spacer(14));
        if (!session.isAdmin()) {
            page.add(quickCard());
            page.add(Ui.spacer(14));
        }
        page.add(Ui.stacked(bottom));
        root.body().add(Ui.scrollList(page), BorderLayout.CENTER);

        add(root);
        refresh();
    }

    /** Three tiles that open the screens a user needs most from here. */
    private JPanel quickCard() {
        JPanel card = Ui.card(new BorderLayout(0, 14));
        card.add(Ui.title("Quick actions"), BorderLayout.NORTH);

        JButton assessmentTile = Ui.secondary("Body assessment");
        assessmentTile.addActionListener(e -> new AssessmentFrame(session).setVisible(true));
        JButton recommendTile = Ui.secondary("Recommendations");
        recommendTile.addActionListener(e -> new RecommendationsFrame(session).setVisible(true));
        JButton plansTile = Ui.secondary("My plans");
        plansTile.addActionListener(e -> Ui.openActivePlans(session));

        JPanel tiles = new JPanel(new GridLayout(1, 3, 12, 12));
        tiles.setOpaque(false);
        tiles.add(assessmentTile);
        tiles.add(recommendTile);
        tiles.add(plansTile);
        card.add(tiles, BorderLayout.CENTER);
        return card;
    }

    /** One key / value line; the first five rows go to the left column, the rest right. */
    private void addRow(String key, String value) {
        boolean leftColumn = leftIndex < 5;
        JPanel column = leftColumn ? overviewLeft : overviewRight;
        int row = leftColumn ? leftIndex++ : rightIndex++;

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(0, 0, 11, 26);
        column.add(Ui.caption(key), constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        JLabel valueLabel = Ui.label(value == null || value.trim().isEmpty() ? "-" : value);
        column.add(valueLabel, constraints);
    }

    private void clearRows() {
        overviewLeft.removeAll();
        overviewRight.removeAll();
        leftIndex = 0;
        rightIndex = 0;
    }

    private void refresh() {
        clearRows();
        if (session.isAdmin()) {
            addRow("Login", session.getLoginName());
            addRow("Admin id", String.valueOf(session.getAdminId()));
            addRow("Access", "Plan management: create a plan, its sessions and its meals");
            cacheLabel.setText(" ");
            Ui.setStatus(statusLabel, "Signed in as administrator.", false);
            overviewLeft.revalidate();
            overviewRight.revalidate();
            overviewLeft.repaint();
            overviewRight.repaint();
            return;
        }

        try {
            FitnessProfile profile = new ProfileDAO().find(session.getUserId());
            if (profile == null) {
                addRow("Profile", "missing - register the body data first");
            } else {
                addRow("Age", profile.getAge() == null ? "-" : profile.getAge() + " years");
                addRow("Gender", profile.getGender());
                addRow("Height", profile.getHeightCm() == null ? "-"
                        : String.format("%.1f cm", profile.getHeightCm()));
                addRow("Weight", profile.getCurrentWeightKg() == null ? "-"
                        : String.format("%.1f kg", profile.getCurrentWeightKg()));
                addRow("Goal", profile.getGoal());
                addRow("Activity level", profile.getActivityLevel());
                addRow("Experience level", profile.getExperienceLevel());
                shell.setUserCaption(profile.getGoal());
            }

            NutritionTarget target = new AssessmentDAO().find(session.getUserId());
            if (target != null) {
                bmrCard.setValue(String.format("%.0f", target.getBmrKcal()));
                tdeeCard.setValue(String.format("%.0f", target.getTdeeKcal()));
                calorieCard.setValue(String.format("%.0f", target.getCalorieTarget()));
                proteinCard.setValue(String.format("%.0f", target.getProteinG()));

                double max = Math.max(target.getTdeeKcal(), target.getCalorieTarget());
                max = Math.max(max, target.getBmrKcal());
                if (max > 0) {
                    bmrCard.setProgress(target.getBmrKcal() / max);
                    tdeeCard.setProgress(target.getTdeeKcal() / max);
                    calorieCard.setProgress(target.getCalorieTarget() / max);
                }
                proteinCard.setProgress(target.getProteinG() / 250.0);
            } else {
                addRow("Targets", "not calculated yet - open Body assessment");
            }

            AssignmentDAO assignmentDAO = new AssignmentDAO();
            addRow("Workout plan", describe("WORKOUT", assignmentDAO));
            addRow("Nutrition plan", describe("NUTRITION", assignmentDAO));

            cacheLabel.setText("Plan cache: " + planCache.size() + " entries, "
                    + planCache.getHits() + " hits, " + planCache.getMisses() + " misses");
            Ui.setStatus(statusLabel, "Data loaded.", false);
        } catch (SQLException ex) {
            clearRows();
            addRow("Database", ex.getMessage());
            cacheLabel.setText(" ");
            Ui.setStatus(statusLabel, "Could not read the database.", true);
        }
        overviewLeft.revalidate();
        overviewRight.revalidate();
        overviewLeft.repaint();
        overviewRight.repaint();
        overviewCard.revalidate();
        overviewWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                overviewCard.getPreferredSize().height));
        overviewWrap.revalidate();
        overviewWrap.repaint();
    }

    private String describe(String planType, AssignmentDAO assignmentDAO) throws SQLException {
        Integer planId = assignmentDAO.findActivePlanId(session.getUserId(), planType);
        if (planId == null) {
            return "none yet";
        }
        Plan plan = planCache.getPlan(planId);       // HIT / MISS printed on the console
        return plan == null ? "missing row" : plan.getName();
    }
}
