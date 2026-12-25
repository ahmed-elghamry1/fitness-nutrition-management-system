
// Login screen. The schema keeps users and admins in two tables, so the screen
// has a User / Admin switch: User -> dbo.Users (email), Admin -> dbo.[admin] (userName).
// Layout: burgundy brand panel on the left, the form on the right.

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JToggleButton;

public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JToggleButton userToggle = Ui.segmented("User", true);
    private final JToggleButton adminToggle = Ui.segmented("Admin", false);
    private final JLabel nameCaption = Ui.caption("Email");
    private final JTextField nameField = Ui.field("you@example.com");
    private final JPasswordField passwordField = Ui.passwordField("Your password");
    private final JButton loginButton = Ui.primary("Login");
    private final JButton registerButton = Ui.ghost("Create account");
    private final JLabel statusLabel = Ui.statusLine();

    public LoginFrame() {
        useFlatLafIfAvailable();

        setTitle("Fitness & Nutrition - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 580);
        setLocationRelativeTo(null);

        JPanel root = new Ui.Background();
        root.add(brandSide(), BorderLayout.WEST);
        root.add(formSide(), BorderLayout.CENTER);
        add(root);

        userToggle.addActionListener(e -> {
            nameCaption.setText("EMAIL");
            nameField.putClientProperty("JTextField.placeholderText", "you@example.com");
            registerButton.setEnabled(true);
        });
        adminToggle.addActionListener(e -> {
            nameCaption.setText("ADMIN USER NAME");
            nameField.putClientProperty("JTextField.placeholderText", "admin");
            registerButton.setEnabled(false);
        });
        loginButton.addActionListener(e -> doLogin());
        passwordField.addActionListener(e -> doLogin());
        registerButton.addActionListener(e -> new RegisterFrame().setVisible(true));
        getRootPane().setDefaultButton(loginButton);
    }

    /** Left half: the gym photo, the brand and three feature rows. */
    private JPanel brandSide() {
        JPanel panel = Ui.brandPanel();

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));

        JPanel brandRow = new JPanel(new BorderLayout(12, 0));
        brandRow.setOpaque(false);
        brandRow.add(new Ui.Glyph(Ui.ICON_DUMBBELL, Ui.GLYPH_DUMBBELL, 46, true), BorderLayout.WEST);
        brandRow.add(Ui.wordmark(26), BorderLayout.CENTER);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        JLabel tagline = new JLabel("Training and nutrition built from your own data");
        tagline.setFont(Ui.BASE);
        tagline.setForeground(new java.awt.Color(0xE6D9EC));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        head.add(brandRow);
        head.add(Ui.spacer(20));
        head.add(tagline);
        head.add(Ui.spacer(36));

        JPanel features = new JPanel();
        features.setOpaque(false);
        features.setLayout(new BoxLayout(features, BoxLayout.Y_AXIS));
        features.add(Ui.feature(Ui.ICON_FLAME, Ui.GLYPH_FLAME, "Calories from your data",
                "BMR, TDEE and macros from your profile"));
        features.add(Ui.spacer(16));
        features.add(Ui.feature(Ui.ICON_STAR, Ui.GLYPH_STAR, "Plans ranked for you",
                "Workout and nutrition plans scored for your goal"));
        features.add(Ui.spacer(16));
        features.add(Ui.feature(Ui.ICON_BARS, Ui.GLYPH_BARS, "Track the progress",
                "Sessions, weight and meals in one place"));

        JLabel footer = new JLabel("Database project   |   Java 17   |   SQL Server");
        footer.setFont(Ui.SMALL);
        footer.setForeground(new java.awt.Color(0xE0C6D6));

        panel.add(head, BorderLayout.NORTH);
        panel.add(features, BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    /** Right half: the glass sign-in card, centred. */
    private JPanel formSide() {
        JPanel side = new JPanel(new GridBagLayout());
        side.setOpaque(false);

        JPanel card = Ui.glassCard(new BorderLayout(0, 0));
        card.setPreferredSize(new Dimension(430, 520));

        javax.swing.JComponent lock = Ui.ringIcon(Ui.ICON_LOCK, Ui.GLYPH_LOCK, 48);
        JLabel heading = Ui.title("Welcome back");
        JLabel sub = Ui.small("Sign in to open your dashboard");
        lock.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel headingBlock = new JPanel();
        headingBlock.setOpaque(false);
        headingBlock.setLayout(new BoxLayout(headingBlock, BoxLayout.Y_AXIS));
        headingBlock.add(lock);
        headingBlock.add(Ui.spacer(14));
        headingBlock.add(heading);
        headingBlock.add(Ui.spacer(5));
        headingBlock.add(sub);

        ButtonGroup group = new ButtonGroup();
        group.add(userToggle);
        group.add(adminToggle);
        JPanel switchPanel = new JPanel(new GridLayout(1, 2, 6, 0));
        switchPanel.setOpaque(false);
        switchPanel.add(userToggle);
        switchPanel.add(adminToggle);

        nameField.setPreferredSize(new Dimension(0, 46));
        passwordField.setPreferredSize(new Dimension(0, 46));

        JPanel nameRow = Ui.fieldRow(Ui.ICON_USER, Ui.GLYPH_USER, nameField);
        JPanel passwordRow = Ui.fieldRow(Ui.ICON_LOCK, Ui.GLYPH_LOCK, passwordField);
        nameRow.setPreferredSize(new Dimension(0, 46));
        passwordRow.setPreferredSize(new Dimension(0, 46));

        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 16));
        fields.setOpaque(false);
        JPanel nameBlock = new JPanel(new BorderLayout(0, 6));
        nameBlock.setOpaque(false);
        nameBlock.add(nameCaption, BorderLayout.NORTH);
        nameBlock.add(nameRow, BorderLayout.CENTER);
        fields.add(nameBlock);
        fields.add(Ui.labelled("Password", passwordRow));

        JPanel form = new JPanel(new BorderLayout(0, 20));
        form.setOpaque(false);
        form.add(switchPanel, BorderLayout.NORTH);
        form.add(fields, BorderLayout.CENTER);

        loginButton.setPreferredSize(new Dimension(0, 46));

        JPanel ruleRow = new JPanel(new GridBagLayout());
        ruleRow.setOpaque(false);
        GridBagConstraints ruleLeft = new GridBagConstraints();
        ruleLeft.gridx = 0;
        ruleLeft.gridy = 0;
        ruleLeft.weightx = 1;
        ruleLeft.fill = GridBagConstraints.HORIZONTAL;
        ruleRow.add(rule(), ruleLeft);
        GridBagConstraints ruleButton = new GridBagConstraints();
        ruleButton.gridx = 1;
        ruleButton.gridy = 0;
        ruleButton.weightx = 0;
        ruleButton.insets = new Insets(0, 14, 0, 14);
        ruleRow.add(registerButton, ruleButton);
        GridBagConstraints ruleRight = new GridBagConstraints();
        ruleRight.gridx = 2;
        ruleRight.gridy = 0;
        ruleRight.weightx = 1;
        ruleRight.fill = GridBagConstraints.HORIZONTAL;
        ruleRow.add(rule(), ruleRight);

        JPanel actions = new JPanel(new BorderLayout(0, 10));
        actions.setOpaque(false);
        actions.add(loginButton, BorderLayout.NORTH);
        actions.add(ruleRow, BorderLayout.CENTER);
        actions.add(statusLabel, BorderLayout.SOUTH);

        JPanel middle = new JPanel(new BorderLayout(0, 24));
        middle.setOpaque(false);
        middle.add(form, BorderLayout.NORTH);
        middle.add(actions, BorderLayout.SOUTH);

        card.add(headingBlock, BorderLayout.NORTH);
        card.add(middle, BorderLayout.CENTER);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.insets = new Insets(0, 0, 0, 0);
        side.add(card, constraints);
        return side;
    }

    /** A thin line, used on both sides of "Create account". */
    private static javax.swing.JComponent rule() {
        return new javax.swing.JComponent() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(java.awt.Graphics g) {
                g.setColor(Ui.alpha(Ui.ACCENT, 70));
                g.fillRect(0, getHeight() / 2, getWidth(), 1);
            }
        };
    }

    private boolean isAdminSelected() {
        return adminToggle.isSelected();
    }

    private void doLogin() {
        String name = nameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (name.isEmpty() || password.isEmpty()) {
            Ui.setStatus(statusLabel, "Enter your "
                    + (isAdminSelected() ? "user name" : "email") + " and password.", true);
            return;
        }

        loginButton.setEnabled(false);
        Ui.setStatus(statusLabel, "Checking credentials...", false);
        try {
            UserDAO userDAO = new UserDAO();
            if (isAdminSelected()) {
                AdminAccount admin = userDAO.loginAdmin(name, password);
                if (admin == null) {
                    Ui.setStatus(statusLabel, "Wrong admin user name or password.", true);
                } else {
                    openDashboard(Session.forAdmin(admin.getAdminId(), admin.getFullName(),
                            admin.getUserName()));
                }
            } else {
                User user = userDAO.loginUser(name, password);
                if (user == null) {
                    Ui.setStatus(statusLabel, "Wrong email or password.", true);
                } else {
                    openDashboard(Session.forUser(user.getUserId(), user.getFullName(), user.getEmail()));
                }
            }
        } catch (SQLException ex) {
            Ui.setStatus(statusLabel, "Database error.", true);
            showError("Database error:\n" + ex.getMessage());
        } finally {
            loginButton.setEnabled(true);
        }
    }

    private void openDashboard(Session session) {
        Ui.setSession(session);
        new DashboardFrame(session).setVisible(true);
        dispose();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Login failed", JOptionPane.ERROR_MESSAGE);
    }

    private static void useFlatLafIfAvailable() {
        Ui.ensureLookAndFeel();
    }
}
