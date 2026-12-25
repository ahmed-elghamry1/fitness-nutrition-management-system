// Admin screen: create a plan (with its subtype row), then add workout sessions
// and exercises, or meals and foods. Only an admin session can open this window.

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class AdminFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Session session;
    private final PlanDAO planDAO = new PlanDAO();
    private final ExerciseDAO exerciseDAO = new ExerciseDAO();
    private final FoodDAO foodDAO = new FoodDAO();
    private final List<Exercise> exercises = new ArrayList<>();
    private final List<Food> foods = new ArrayList<>();

    private final JTextField planNameField = Ui.field("Plan name");
    private final JTextField planDescField = Ui.field("Short description");
    private final JComboBox<String> planTypeBox = Ui.combo(new String[]{"WORKOUT", "NUTRITION"});
    private final JComboBox<String> levelBox = Ui.combo(FitnessProfile.EXPERIENCE_LEVELS);
    private final JComboBox<String> goalBox = Ui.combo(FitnessProfile.GOALS);
    private final JTextField trainingDaysField = Ui.field("3");
    private final JTextField caloriesField = Ui.field("2200");
    private final JTextField proteinField = Ui.field("150");
    private final JTextField fatField = Ui.field("70");
    private final JTextField carbField = Ui.field("240");
    private final JTextField mealsField = Ui.field("3");

    private final JTextField sessionPlanIdField = Ui.field("plan id");
    private final JTextField mealPlanIdField = Ui.field("plan id");
    private final JTextField sessionNumberField = Ui.field("1");
    private final JTextField sessionIdField = Ui.field("session id");
    private final JComboBox<String> exerciseBox = Ui.combo(new String[0]);
    private final JTextField orderField = Ui.field("1");
    private final JTextField setsField = Ui.field("3");
    private final JTextField repsField = Ui.field("10");
    private final JTextField restField = Ui.field("60");

    private final JTextField mealNumberField = Ui.field("1");
    private final JTextField mealNameField = Ui.field("Breakfast");
    private final JTextField mealIdField = Ui.field("meal id");
    private final JComboBox<String> foodBox = Ui.combo(new String[0]);
    private final JTextField gramsField = Ui.field("100");

    private final JTextField exerciseNameField = Ui.field("e.g. Plank");
    private final JTextField exerciseDescField = Ui.field("How to do it");
    private final JTextField exerciseNameArField = Ui.field("الاسم بالعربي");
    private final JTextField equipmentField = Ui.field("Barbell");
    private final JComboBox<String> muscleGroupBox = Ui.combo(new String[]{
            "CHEST", "BACK", "SHOULDERS", "BICEPS", "TRICEPS", "LEGS", "ABS", "FULL_BODY"});

    private final JComboBox<String> categoryBox = Ui.combo(new String[]{
            "STRENGTH", "CARDIO", "FLEXIBILITY"});

    private final JTextField foodNameField = Ui.field("e.g. Greek Yogurt");
    private final JTextField foodKcalField = Ui.field("97");
    private final JTextField foodProteinField = Ui.field("9");
    private final JTextField foodCarbsField = Ui.field("4");
    private final JTextField foodFatField = Ui.field("5");
    private final JTextField foodServingField = Ui.field("170");



    private final JTextArea logArea = Ui.textArea(8, 70);

    public AdminFrame(Session session) {
        this.session = session;

        setTitle("Fitness & Nutrition - Admin");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1160, 820);
        setLocationRelativeTo(null);

        Ui.Shell root = Ui.shell("Plan management",
                "Create a plan, then its sessions and exercises or its meals and foods",
                Ui.NAV_ADMIN, session);

        Ui.Column cards = new Ui.Column();
        cards.add(stacked(buildPlanPanel()));
        cards.add(Ui.spacer(12));
        cards.add(stacked(buildSessionPanel()));
        cards.add(Ui.spacer(12));
        cards.add(stacked(buildEntryPanel()));
        cards.add(Ui.spacer(12));
        cards.add(stacked(buildMealPanel()));
        cards.add(Ui.spacer(12));
        cards.add(stacked(buildMealItemPanel()));
        cards.add(Ui.spacer(12));
        cards.add(stacked(buildExerciseCataloguePanel()));
        cards.add(Ui.spacer(12));
        cards.add(stacked(buildFoodCataloguePanel()));
        root.body().add(Ui.scroll(cards), BorderLayout.CENTER);

        JPanel logCard = Ui.card(new BorderLayout(0, 6));
        logCard.setPreferredSize(new Dimension(0, 190));
        logCard.add(Ui.title("Activity"), BorderLayout.NORTH);
        logCard.add(Ui.scroll(logArea), BorderLayout.CENTER);
        root.body().add(logCard, BorderLayout.SOUTH);

        add(root);
        loadLookups();
        log("Signed in as admin id " + session.getAdminId() + " (" + session.getLoginName() + ")");
        log("Order: create the plan, then a session and its exercises (workout) or meals and foods (nutrition).");
    }

    private JPanel buildPlanPanel() {
        JPanel card = Ui.card(new BorderLayout(0, 10));
        card.add(section("1", "New plan   |   dbo.[Plan] + WorkoutPlan / NutritionPlan"), BorderLayout.NORTH);

        JPanel row1 = new JPanel(new GridLayout(1, 3, 10, 0));
        row1.setOpaque(false);
        row1.add(labelled("NAME", planNameField));
        row1.add(labelled("TYPE", planTypeBox));
        row1.add(labelled("DESCRIPTION", planDescField));

        JPanel row2 = new JPanel(new GridLayout(2, 3, 10, 10));
        row2.setOpaque(false);
        row2.add(labelled("LEVEL", levelBox));
        row2.add(labelled("GOAL", goalBox));
        row2.add(labelled("TRAINING DAYS", trainingDaysField));
        row2.add(labelled("KCAL", caloriesField));
        row2.add(labelled("PROTEIN G", proteinField));
        row2.add(labelled("MEALS", mealsField));

        JPanel rows = new JPanel(new java.awt.GridBagLayout());
        rows.setOpaque(false);
        java.awt.GridBagConstraints rowConstraints = new java.awt.GridBagConstraints();
        rowConstraints.gridx = 0;
        rowConstraints.weightx = 1;
        rowConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        rowConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        rowConstraints.gridy = 0;
        rows.add(row1, rowConstraints);
        rowConstraints.gridy = 1;
        rowConstraints.insets = new java.awt.Insets(0, 0, 0, 0);
        rows.add(row2, rowConstraints);
        JPanel rowsWrapper = new JPanel(new BorderLayout());
        rowsWrapper.setOpaque(false);
        rowsWrapper.add(rows, BorderLayout.NORTH);
        card.add(rowsWrapper, BorderLayout.CENTER);

        JButton createButton = Ui.primary("Create plan");
        createButton.addActionListener(e -> createPlan());
        JPanel action = new JPanel(new BorderLayout());
        action.setOpaque(false);
        action.add(createButton, BorderLayout.EAST);
        card.add(action, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildSessionPanel() {
        JPanel card = Ui.card(new BorderLayout(0, 10));
        card.add(section("2", "Add a workout session to a plan   |   dbo.WorkoutSession"), BorderLayout.NORTH);
        JPanel row = new JPanel(new GridLayout(1, 2, 10, 0));
        row.setOpaque(false);
        row.add(labelled("PLAN ID", sessionPlanIdField));
        row.add(labelled("SESSION NUMBER", sessionNumberField));
        JButton addSessionButton = Ui.secondary("Add session");
        addSessionButton.addActionListener(e -> addSession());
        card.add(withAction(row, addSessionButton), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildEntryPanel() {
        JPanel card = Ui.card(new BorderLayout(0, 10));
        card.add(section("3", "Add an exercise to a session   |   dbo.ExerciseEntry"), BorderLayout.NORTH);
        JPanel row = new JPanel(new GridLayout(1, 6, 10, 0));
        row.setOpaque(false);
        row.add(labelled("SESSION ID", sessionIdField));
        row.add(labelled("EXERCISE", exerciseBox));
        row.add(labelled("ORDER", orderField));
        row.add(labelled("SETS", setsField));
        row.add(labelled("REPS", repsField));
        row.add(labelled("REST (S)", restField));
        JButton addEntryButton = Ui.secondary("Add exercise");
        addEntryButton.addActionListener(e -> addEntry());
        card.add(withAction(row, addEntryButton), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildMealPanel() {
        JPanel card = Ui.card(new BorderLayout(0, 10));
        card.add(section("4", "Add a meal to a nutrition plan   |   dbo.Meal"), BorderLayout.NORTH);
        JPanel row = new JPanel(new GridLayout(1, 3, 10, 0));
        row.setOpaque(false);
        row.add(labelled("PLAN ID", mealPlanIdField));
        row.add(labelled("MEAL NUMBER", mealNumberField));
        row.add(labelled("MEAL NAME", mealNameField));
        JButton addMealButton = Ui.secondary("Add meal");
        addMealButton.addActionListener(e -> addMeal());
        card.add(withAction(row, addMealButton), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildMealItemPanel() {
        JPanel card = Ui.card(new BorderLayout(0, 10));
        card.add(section("5", "Add a food to a meal   |   dbo.MealItem"), BorderLayout.NORTH);
        JPanel row = new JPanel(new GridLayout(1, 3, 10, 0));
        row.setOpaque(false);
        row.add(labelled("MEAL ID", mealIdField));
        row.add(labelled("FOOD", foodBox));
        row.add(labelled("GRAMS", gramsField));
        JButton addItemButton = Ui.secondary("Add food");
        addItemButton.addActionListener(e -> addMealItem());
        card.add(withAction(row, addItemButton), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildExerciseCataloguePanel() {
        JPanel card = Ui.card(new BorderLayout(0, 10));
        card.add(section("6", "Add an exercise to the catalogue   |   dbo.Exercise"), BorderLayout.NORTH);
        JPanel row = new JPanel(new GridLayout(1, 6, 10, 0));
        row.setOpaque(false);
        row.add(labelled("NAME (EN)", exerciseNameField));
        row.add(labelled("NAME (AR)", exerciseNameArField));
        row.add(labelled("MUSCLE", muscleGroupBox));
        row.add(labelled("CATEGORY", categoryBox));
        row.add(labelled("EQUIPMENT", equipmentField));
        row.add(labelled("DESCRIPTION", exerciseDescField));
        JButton addButton = Ui.secondary("Add exercise");
        addButton.addActionListener(e -> addExerciseToCatalogue());
        card.add(withAction(row, addButton), BorderLayout.CENTER);
        return card;
    }
    private JPanel buildFoodCataloguePanel() {
        JPanel card = Ui.card(new BorderLayout(0, 10));
        card.add(section("7", "Add a food to the catalogue   |   dbo.Food"), BorderLayout.NORTH);
        JPanel row = new JPanel(new GridLayout(1, 6, 10, 0));
        row.setOpaque(false);
        row.add(labelled("NAME", foodNameField));
        row.add(labelled("KCAL /100G", foodKcalField));
        row.add(labelled("PROTEIN", foodProteinField));
        row.add(labelled("CARBS", foodCarbsField));
        row.add(labelled("FAT", foodFatField));
        row.add(labelled("SERVING G", foodServingField));
        JButton addButton = Ui.secondary("Add food to catalogue");
        addButton.addActionListener(e -> addFoodToCatalogue());
        card.add(withAction(row, addButton), BorderLayout.CENTER);
        return card;
    }



    /** Fields in the middle, the action button on the right at its natural width. */
    private static JPanel withAction(JPanel fields, JButton button) {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setOpaque(false);
        panel.add(fields, BorderLayout.CENTER);
        JPanel action = new JPanel(new BorderLayout());
        action.setOpaque(false);
        action.add(button, BorderLayout.SOUTH);
        panel.add(action, BorderLayout.EAST);
        return panel;
    }

    /** Wraps a card so the vertical stack keeps it at its natural height. */
    private static JPanel stacked(JPanel card) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(card, BorderLayout.NORTH);
        Dimension preferred = wrapper.getPreferredSize();
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
        return wrapper;
    }

    private static JPanel section(String number, String title) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        panel.add(Ui.badge(number, Ui.ACCENT), BorderLayout.WEST);
        panel.add(Ui.title(title), BorderLayout.CENTER);
        return panel;
    }

    private static JPanel labelled(String caption, java.awt.Component field) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        if (!caption.trim().isEmpty()) {
            panel.add(Ui.caption(caption), BorderLayout.NORTH);
        }
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void loadLookups() {
        try {
            exercises.clear();
            exerciseBox.removeAllItems();
            for (Exercise exercise : new ExerciseDAO().findAll()) {
                exercises.add(exercise);
                exerciseBox.addItem(exercise.getName());
            }
            foods.clear();
            foodBox.removeAllItems();
            for (Food food : new FoodDAO().findAll()) {
                foods.add(food);
                foodBox.addItem(food.getName());
            }
        } catch (SQLException ex) {
            log("Could not load exercises/foods: " + ex.getMessage());
        }
    }

    private void createPlan() {
        if (planNameField.getText().trim().isEmpty()) {
            log("The plan needs a name.");
            return;
        }
        boolean workout = "WORKOUT".equals(planTypeBox.getSelectedItem());

        int trainingDays = 0;
        int meals = 0;
        double calories = 0;
        double protein = 0;
        double fat = 0;
        double carbs = 0;

        try {
            if (workout) {
                trainingDays = Integer.parseInt(trainingDaysField.getText().trim());
            } else {
                calories = Double.parseDouble(caloriesField.getText().trim());
                protein = Double.parseDouble(proteinField.getText().trim());
                fat = Double.parseDouble(fatField.getText().trim());
                carbs = Double.parseDouble(carbField.getText().trim());
                meals = Integer.parseInt(mealsField.getText().trim());
            }
        } catch (NumberFormatException ex) {
            log(workout
                    ? "Training days must be a number."
                    : "Calories, protein, fat, carbs and meals must be numbers.");
            return;
        }
        try {
            Plan plan = new Plan();
            plan.setName(planNameField.getText().trim());
            plan.setDescription(planDescField.getText().trim());
            plan.setPlanType((String) planTypeBox.getSelectedItem());
            plan.setCreatedByAdminId(session.getAdminId());
            int planId = planDAO.insertPlan(plan);

            if (plan.isWorkout()) {
                planDAO.insertWorkoutPlan(planId, (String) levelBox.getSelectedItem(),
                        (String) goalBox.getSelectedItem(), trainingDays);
            } else {
                planDAO.insertNutritionPlan(planId, (String) goalBox.getSelectedItem(),
                        calories, protein, fat, carbs, meals);
            }
            sessionPlanIdField.setText(String.valueOf(planId));
            mealPlanIdField.setText(String.valueOf(planId));
            log("Created plan #" + planId + " \"" + plan.getName() + "\" (" + plan.getPlanType() + ")");
        } catch (SQLException ex) {
            log("Could not create the plan: " + ex.getMessage());
        }
    }


    private void addSession() {
        try {
            int planId = Integer.parseInt(sessionPlanIdField.getText().trim());
            int sessionNumber = Integer.parseInt(sessionNumberField.getText().trim());
            int sessionId = planDAO.insertSession(planId, sessionNumber);
            sessionIdField.setText(String.valueOf(sessionId));
            log("Created session #" + sessionId + " (session " + sessionNumber + ") in plan #" + planId);
        } catch (NumberFormatException ex) {
            log("Plan id and session number must be numbers.");
        } catch (SQLException ex) {
            log("Could not add the session: " + ex.getMessage());
        }
    }

    private void addEntry() {
        int index = exerciseBox.getSelectedIndex();
        if (index < 0 || index >= exercises.size()) {
            log("Pick an exercise first.");
            return;
        }
        try {
            int sessionId = Integer.parseInt(sessionIdField.getText().trim());
            int order = Integer.parseInt(orderField.getText().trim());
            int sets = Integer.parseInt(setsField.getText().trim());
            int reps = Integer.parseInt(repsField.getText().trim());
            int rest = Integer.parseInt(restField.getText().trim());
            planDAO.insertEntry(sessionId, exercises.get(index).getExerciseId(), order, sets, reps, rest);
            orderField.setText(String.valueOf(order + 1));
            log("Added " + exercises.get(index).getName() + " to session #" + sessionId);
        } catch (NumberFormatException ex) {
            log("Session id, order, sets, reps and rest must be numbers.");
        } catch (SQLException ex) {
            log("Could not add the exercise: " + ex.getMessage());
        }
    }

    private void addMeal() {
        try {
            int planId = Integer.parseInt(mealPlanIdField.getText().trim());
            int mealNumber = Integer.parseInt(mealNumberField.getText().trim());
            int mealId = planDAO.insertMeal(planId, mealNumber, mealNameField.getText().trim());
            mealIdField.setText(String.valueOf(mealId));
            log("Created meal #" + mealId + " (" + mealNameField.getText().trim() + ") in plan #" + planId);
        } catch (NumberFormatException ex) {
            log("Plan id and meal number must be numbers.");
        } catch (SQLException ex) {
            log("Could not add the meal: " + ex.getMessage());
        }
    }

    private void addMealItem() {
        int index = foodBox.getSelectedIndex();
        if (index < 0 || index >= foods.size()) {
            log("Pick a food first.");
            return;
        }
        try {
            int mealId = Integer.parseInt(mealIdField.getText().trim());
            double grams = Double.parseDouble(gramsField.getText().trim());
            planDAO.insertMealItem(mealId, foods.get(index).getFoodId(), grams);
            log("Added " + foods.get(index).getName() + " (" + grams + " g) to meal #" + mealId);
        } catch (NumberFormatException ex) {
            log("Meal id and grams must be numbers.");
        } catch (SQLException ex) {
            log("Could not add the food: " + ex.getMessage());
        }
    }

    private void log(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }
    private void addExerciseToCatalogue() {
        String name = exerciseNameField.getText().trim();
        String equipment = equipmentField.getText().trim();
        if (name.isEmpty() || equipment.isEmpty()) {
            log("Exercise name and equipment are required.");
            return;
        }
        Exercise exercise = new Exercise();
        exercise.setName(name);
        exercise.setNameAr(exerciseNameArField.getText().trim());
        exercise.setDescription(exerciseDescField.getText().trim());
        exercise.setMuscleGroup((String) muscleGroupBox.getSelectedItem());
        exercise.setCategory((String) categoryBox.getSelectedItem());
        exercise.setEquipment(equipment);
        try {
            int id = exerciseDAO.insert(exercise);
            log("Created exercise #" + id + " \"" + name + "\"");
            exerciseNameField.setText("");
            exerciseNameArField.setText("");
            exerciseDescField.setText("");
            loadLookups();
        } catch (SQLException e) {
            log("Could not add the exercise: " + e.getMessage());
        }

    }
    private void addFoodToCatalogue() {
        String name = foodNameField.getText().trim();
        if (name.isEmpty()) {
            log("Food name is required.");
            return;
        }
        Food food = new Food();
        food.setName(name);
        try {
            food.setKcalPer100g(Double.parseDouble(foodKcalField.getText().trim()));
            food.setProteinPer100g(Double.parseDouble(foodProteinField.getText().trim()));
            food.setCarbsPer100g(Double.parseDouble(foodCarbsField.getText().trim()));
            food.setFatPer100g(Double.parseDouble(foodFatField.getText().trim()));
            food.setServingGrams(Double.parseDouble(foodServingField.getText().trim()));
        } catch (NumberFormatException e) {
            log("Calories, protein, carbs, fat and serving must be numbers.");
            return;
        }
        try {
            int id = foodDAO.insert(food);
            log("Created food #" + id + " \"" + name + "\"");
            foodNameField.setText("");
            loadLookups();
        } catch (SQLException e) {
            log("Could not add the food: " + e.getMessage());
        }
    }

}
