
// Registration: creates the dbo.Users row, the dbo.FitnessProfile row, the first
// dbo.WeightRecord row, and the food preferences (UserAllergen + UserDislikeFood).

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class RegisterFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JTextField nameField = Ui.field("Full name");
    private final JTextField emailField = Ui.field("you@example.com");
    private final JPasswordField passwordField = Ui.passwordField("At least 4 characters");
    private final JTextField ageField = Ui.field("22");
    private final JComboBox<String> genderBox = Ui.combo(FitnessProfile.GENDERS);
    private final JTextField heightField = Ui.field("178");
    private final JTextField weightField = Ui.field("82.5");
    private final JComboBox<String> activityBox = Ui.combo(FitnessProfile.ACTIVITY_LEVELS);
    private final JComboBox<String> levelBox = Ui.combo(FitnessProfile.EXPERIENCE_LEVELS);
    private final JComboBox<String> goalBox = Ui.combo(FitnessProfile.GOALS);
    private final JTextField daysField = Ui.field("3");
    private final JTextField equipmentField = Ui.field("dumbbells, barbell");

    private final JList<String> allergenList = new JList<>();
    private final JList<String> dislikeList = new JList<>();
    private final JLabel statusLabel = Ui.statusLine();
    private final JButton saveButton = Ui.primary("Create account");

    private Map<Integer, String> allergens = new LinkedHashMap<>();
    private List<Food> foods = new ArrayList<>();

    public RegisterFrame() {
        setTitle("Fitness & Nutrition - Register");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(960, 740);
        setLocationRelativeTo(null);

        JPanel root = Ui.root("Create your account",
                "The body data is what the assessment and the recommendations use");

        JPanel bodyCard = Ui.card(new BorderLayout(0, 10));
        JPanel bodyForm = new JPanel(new GridLayout(0, 2, 14, 12));
        bodyForm.setOpaque(false);
        bodyForm.add(Ui.labelled("Full name", nameField));
        bodyForm.add(Ui.labelled("Email", emailField));
        bodyForm.add(Ui.labelled("Password", passwordField));
        bodyForm.add(Ui.labelled("Age (13-65)", ageField));
        bodyForm.add(Ui.labelled("Gender", genderBox));
        bodyForm.add(Ui.labelled("Height (cm)", heightField));
        bodyForm.add(Ui.labelled("Weight (kg)", weightField));
        bodyForm.add(Ui.labelled("Activity level", activityBox));
        bodyForm.add(Ui.labelled("Experience level", levelBox));
        bodyForm.add(Ui.labelled("Goal", goalBox));
        bodyForm.add(Ui.labelled("Available days per week", daysField));
        bodyForm.add(Ui.labelled("Equipment (comma separated)", equipmentField));
        bodyCard.add(Ui.title("Account and body data"), BorderLayout.NORTH);
        bodyCard.add(bodyForm, BorderLayout.CENTER);

        JPanel prefCard = Ui.card(new BorderLayout(0, 10));
        JPanel prefHead = new JPanel(new BorderLayout(0, 2));
        prefHead.setOpaque(false);
        prefHead.add(Ui.title("Food preferences"), BorderLayout.NORTH);
        prefHead.add(Ui.small("Ctrl + click to select several. Used to exclude unsafe or disliked foods."),
                BorderLayout.CENTER);

        styleList(allergenList);
        styleList(dislikeList);
        JPanel lists = new JPanel(new GridLayout(1, 2, 12, 0));
        lists.setOpaque(false);
        lists.add(titled("Allergens", allergenList));
        lists.add(titled("Foods you dislike", dislikeList));
        prefCard.add(prefHead, BorderLayout.NORTH);
        prefCard.add(lists, BorderLayout.CENTER);

        Ui.Column cards = new Ui.Column();
        cards.add(stacked(bodyCard));
        cards.add(Ui.spacer(12));
        cards.add(stacked(prefCard));
        root.add(Ui.scroll(cards), BorderLayout.CENTER);

        JPanel actions = new JPanel(new BorderLayout(12, 0));
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(12, 0, 0, 0));
        actions.add(statusLabel, BorderLayout.CENTER);
        actions.add(saveButton, BorderLayout.EAST);
        root.add(actions, BorderLayout.SOUTH);

        add(root);

        saveButton.addActionListener(e -> save());
        loadLookups();
    }

    /** Wraps a card so the vertical stack keeps it at its natural height. */
    private static JPanel stacked(JPanel card) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.NORTH);
        java.awt.Dimension preferred = wrapper.getPreferredSize();
        wrapper.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, preferred.height));
        return wrapper;
    }

    private static void styleList(JList<String> list) {
        list.setFont(Ui.BASE);
        list.setForeground(Ui.TEXT);
        list.setBackground(Ui.CARD_2);
        list.setSelectionBackground(Ui.ACCENT_SOFT);
        list.setSelectionForeground(Ui.TEXT);
        list.setFixedCellHeight(26);
        list.setBorder(new EmptyBorder(6, 8, 6, 8));
    }

    private static JPanel titled(String title, JList<String> list) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        panel.add(Ui.small(title.toUpperCase()), BorderLayout.NORTH);
        JScrollPane scrollPane = Ui.scroll(list);
        scrollPane.setPreferredSize(new Dimension(200, 150));
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void loadLookups() {
        try {
            FoodDAO foodDAO = new FoodDAO();
            allergens = foodDAO.allergens();
            allergenList.setListData(allergens.values().toArray(new String[0]));
            foods = foodDAO.findAll();
            String[] names = new String[foods.size()];
            for (int i = 0; i < foods.size(); i++) {
                names[i] = foods.get(i).getName();
            }
            dislikeList.setListData(names);
        } catch (SQLException ex) {
            Ui.setStatus(statusLabel, "Could not load allergens and foods.", true);
            showError("Could not load allergens and foods:\n" + ex.getMessage());
        }
    }

    private void save() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (name.isEmpty() || email.isEmpty() || password.length() < 4) {
            Ui.setStatus(statusLabel, "Fill in the name, the email and a password of at least 4 characters.", true);
            return;
        }

        try {
            User user = new User();
            user.setFullName(name);
            user.setEmail(email);
            user.setPasswordHash(password);          // hashed by UserDAO.register

            FitnessProfile profile = new FitnessProfile();
            profile.setAge(parseInt(ageField.getText(), "age"));
            profile.setGender((String) genderBox.getSelectedItem());
            profile.setHeightCm(parseDouble(heightField.getText(), "height"));
            profile.setCurrentWeightKg(parseDouble(weightField.getText(), "weight"));
            profile.setActivityLevel((String) activityBox.getSelectedItem());
            profile.setExperienceLevel((String) levelBox.getSelectedItem());
            profile.setGoal((String) goalBox.getSelectedItem());
            profile.setAvailableDays(parseInt(daysField.getText(), "available days"));

            UserDAO userDAO = new UserDAO();
            if (userDAO.emailExists(email)) {
                Ui.setStatus(statusLabel, "This email is already registered.", true);
                return;
            }
            int userId  = userDAO.register(user, profile);

            try {
                FoodDAO foodDAO = new FoodDAO();
                foodDAO.saveAllergens(userId, selectedAllergenIds());
                foodDAO.saveDislikes(userId, selectedDislikeIds());

                ProfileDAO profileDAO = new ProfileDAO();
                for (String item : equipmentField.getText().split(",")) {
                    if (!item.trim().isEmpty()) {
                        profileDAO.addEquipment(userId, item.trim());
                    }
                }
                if (profile.getCurrentWeightKg() != null) {
                    new LogDAO().insertWeight(userId, profile.getCurrentWeightKg(), LocalDateTime.now());
                }
            } catch (SQLException ex) {
                Ui.setStatus(statusLabel,
                        "Account created (user id " + userId + "), but some preferences could not be saved.", true);
                showError("The account was created, but saving the preferences failed:\n" + ex.getMessage());
                return;
            }


            Ui.setStatus(statusLabel, "Account created (user id " + userId + "). You can log in now.", false);
            JOptionPane.showMessageDialog(this, "Account created (user id " + userId + "). You can log in now.",
                    "Registration", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (NumberFormatException ex) {
            Ui.setStatus(statusLabel, ex.getMessage(), true);
        } catch (SQLException ex) {
            Ui.setStatus(statusLabel, "Database error.", true);
            showError("Database error:\n" + ex.getMessage());
        }
    }

    private List<Integer> selectedAllergenIds() {
        List<Integer> ids = new ArrayList<>();
        List<Integer> keys = new ArrayList<>(allergens.keySet());
        for (int index : allergenList.getSelectedIndices()) {
            ids.add(keys.get(index));
        }
        return ids;
    }

    private List<Integer> selectedDislikeIds() {
        List<Integer> ids = new ArrayList<>();
        for (int index : dislikeList.getSelectedIndices()) {
            ids.add(foods.get(index).getFoodId());
        }
        return ids;
    }

    private static Integer parseInt(String text, String field) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(text.trim());
        } catch (NumberFormatException e) {
            throw new NumberFormatException("The " + field + " must be a whole number.");
        }
    }

    private static Double parseDouble(String text, String field) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.valueOf(text.trim());
        } catch (NumberFormatException e) {
            throw new NumberFormatException("The " + field + " must be a number, for example 78.5");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Registration", JOptionPane.ERROR_MESSAGE);
    }
}
