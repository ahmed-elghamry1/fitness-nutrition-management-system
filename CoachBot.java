// CoachBot.java
// A rule based coach: no machine learning and no network call. Every intent has a
// keyword set in a HashMap<String, String[]> (Arabic and English words), and a
// small ordered rule list picks the first intent that matches the sentence.
// The answers are built from the real data through the existing DAOs and
// services: NutritionTarget for calories and macros, the ACTIVE PlanAssignment +
// PlanCache for the current plans, SessionService for one workout session, and
// WeightLogService for the last weight and the trend.

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CoachBot {

    public static final String GREETING = "greeting";
    public static final String THANKS = "thanks";
    public static final String CALORIES = "calories";
    public static final String MACROS = "macros";
    public static final String WORKOUT = "workout";
    public static final String PLAN = "plan";
    public static final String WEIGHT = "weight";
    public static final String ASSESSMENT = "assessment";
    public static final String HELP = "help";
    public static final String UNKNOWN = "unknown";

    private static final String HELP_TEXT =
            "أقدر أساعدك في الحاجات دي:\n"
                    + "- سعراتك اليومية: اكتب سعراتي كام\n"
                    + "- الماكروز (بروتين / دهون / كارب): اكتب الماكروز\n"
                    + "- خطتك الحالية: اكتب خطتي\n"
                    + "- تمرين النهاردة: اكتب تمرين النهاردة\n"
                    + "- وزنك وآخر تغيير: اكتب وزني\n"
                    + "- التقييم (BMR و TDEE): اكتب التقييم";

    /**
     * intent -> keywords; the LinkedHashMap keeps them in the order they were added.
     */
    private final Map<String, String[]> keywords = new HashMap<>();
    private final List<String> rules = new ArrayList<>();

    private final AssessmentDAO assessmentDAO = new AssessmentDAO();
    private final ProfileDAO profileDAO = new ProfileDAO();
    private final AssignmentDAO assignmentDAO = new AssignmentDAO();
    private final PlanDAO planDAO = new PlanDAO();
    private final PlanCache planCache = new PlanCache();
    private final WeightLogService weightService = new WeightLogService();
    private final ExerciseDAO exerciseDAO = new ExerciseDAO();

    public CoachBot() {
        // the ordered rules: the first intent that matches wins
        add(GREETING, "اهلا", "اهلين", "السلام", "هاي", "هلا", "صباح", "مساء", "hello", "hi", "hey");
        add(THANKS, "شكرا", "متشكر", "تسلم", "thanks", "thank");
        add(CALORIES, "سعرات", "سعره", "كالوري", "كالوريز", "calorie", "calories", "kcal");
        add(MACROS, "ماكرو", "ماكروز", "بروتين", "كارب", "دهون", "protein", "carbs", "carb", "fat", "macro");
        add(WORKOUT, "تمرين", "تمارين", "النهارده", "النهاردة", "جيم", "workout", "session", "exercise");
        add(PLAN, "خطه", "خطت", "خطط", "برنامج", "plan", "plans");
        add(WEIGHT, "وزن", "وزني", "كيلو", "كجم", "weight", "weigh");
        add(ASSESSMENT, "تقييم", "bmr", "tdee", "assessment", "حساب");
        add(HELP, "مساعده", "مساعدة", "help", "بتعرف", "تعرف", "what");
    }

    private void add(String intent, String... words) {
        keywords.put(intent, words);
        rules.add(intent);
    }

    /**
     * The four chips under the chat field.
     */
    public static String[] suggestions() {
        return new String[]{"سعراتي كام?", "خطتي ايه", "تمرين النهاردة", "وزني", "مساعدة"};
    }

    /**
     * Which intent the sentence belongs to; UNKNOWN when nothing matches.
     */
    public String intentOf(String message) {
        String text = normalize(message);
        if (text.isEmpty()) {
            return UNKNOWN;
        }
        for (String intent : rules) {
            for (String keyword : keywords.get(intent)) {
                if (matches(text, normalize(keyword))) {
                    return intent;
                }
            }
        }
        return UNKNOWN;
    }

    /**
     * The answer for one sentence, read from the database.
     */
    public String reply(Session session, String message) {
        if (session == null || session.isAdmin()) {
            return "الشات ده لحساب المستخدم، الأدمن بيدير الخطط من شاشة Admin.";
        }
        String intent = intentOf(message);
        try {
            Exercise exercise = findExercise(message);
            if (exercise != null) {
                return describe(exercise);
            }
            if (GREETING.equals(intent)) {
                return "أهلاً يا " + firstName(session) + "، أنا الكوتش بتاعك.\n"
                        + "اسألني عن سعراتك، الماكروز، خطتك، تمرين النهاردة أو وزنك.";
            }
            if (THANKS.equals(intent)) {


                return "العفو. أي وقت تحتاج حاجة عن خطتك أو سعراتك أنا هنا.";
            }
            if (CALORIES.equals(intent)) {
                return calories(session);
            }
            if (MACROS.equals(intent)) {
                return macros(session);
            }
            if (WORKOUT.equals(intent)) {
                return workout(session);
            }
            if (PLAN.equals(intent)) {
                return plans(session);
            }
            if (WEIGHT.equals(intent)) {
                return weight(session);
            }
            if (ASSESSMENT.equals(intent)) {
                return assessment(session);
            }
            return HELP_TEXT;
        } catch (SQLException ex) {
            return "مش قادر أقرأ الداتابيز دلوقتي: " + ex.getMessage();
        }
    }

    // ---------------- the answers ----------------

    private String calories(Session session) throws SQLException {
        NutritionTarget target = assessmentDAO.find(session.getUserId());
        if (target == null) {
            return "لسه مفيش سعرات محسوبة. افتح Body assessment واضغط Calculate and save، "
                    + "وبعدها اسألني تاني.";
        }
        FitnessProfile profile = profileDAO.find(session.getUserId());
        StringBuilder text = new StringBuilder();
        text.append("سعراتك اليومية: ").append(kcal(target.getCalorieTarget())).append(" سعرة\n");
        text.append("BMR: ").append(kcal(target.getBmrKcal())).append("   -   TDEE: ")
                .append(kcal(target.getTdeeKcal())).append(" سعرة\n");
        if (profile != null && profile.getGoal() != null) {
            text.append("الهدف ").append(profile.getGoal()).append("، ومستوى النشاط ")
                    .append(profile.getActivityLevel()).append(".");
        }
        return text.toString();
    }

    private String macros(Session session) throws SQLException {
        NutritionTarget target = assessmentDAO.find(session.getUserId());
        if (target == null) {
            return "الماكروز بتتحسب مع التقييم. افتح Body assessment واضغط Calculate and save الأول.";
        }
        StringBuilder text = new StringBuilder();
        text.append("ماكروزك اليومية:\n");
        text.append("بروتين: ").append(kcal(target.getProteinG())).append(" جرام\n");
        text.append("دهون: ").append(kcal(target.getFatG())).append(" جرام\n");
        text.append("كارب: ").append(kcal(target.getCarbG())).append(" جرام");

        Integer planId = assignmentDAO.findActivePlanId(session.getUserId(), "NUTRITION");
        Plan plan = planId == null ? null : planCache.getPlan(planId);
        if (plan != null && plan.getDailyCalories() != null) {
            text.append("\nوخطة التغذية ").append(plan.getName()).append(" على ")
                    .append(kcal(plan.getDailyCalories())).append(" سعرة في ")
                    .append(plan.getMealsPerDay() == null ? "?" : plan.getMealsPerDay().toString())
                    .append(" وجبات.");
        }
        return text.toString();
    }

    private String workout(Session session) throws SQLException {
        Integer planId = assignmentDAO.findActivePlanId(session.getUserId(), "WORKOUT");
        if (planId == null) {
            return "مفيش خطة تمرين متعيّنة. افتح Recommendations، اختار WORKOUT واعمل Assign لخطة.";
        }
        Plan plan = planCache.getPlan(planId);
        if (plan == null) {
            return "خطة التمرين المتعيّنة مش موجودة في الداتابيز.";
        }
        List<WorkoutSession> sessions = planDAO.findSessions(planId);
        StringBuilder text = new StringBuilder();
        text.append("خطتك الحالية: ").append(plan.getName());
        if (plan.getExperienceLevel() != null) {
            text.append(" (").append(plan.getExperienceLevel()).append(")");
        }
        text.append("\n");
        if (plan.getTrainingDays() != null) {
            text.append("أيام التمرين في الأسبوع: ").append(plan.getTrainingDays()).append("\n");
        }
        text.append("عدد الجلسات: ").append(sessions.size()).append("\n");

        if (!sessions.isEmpty()) {
            WorkoutSession first = sessions.get(0);
            SessionService service = new SessionService();
            service.start(planDAO.findEntries(first.getSessionId()));
            text.append("الجلسة الأولى فيها ").append(service.remaining()).append(" تمرين\n");
            ExerciseEntry next = service.peekNext();
            if (next != null) {
                text.append("أول تمرين:\n");
                text.append(next.getExerciseName())
                        .append(" ").append(next.getSets()).append(" x ").append(next.getReps()).append("\n");
            }
        }
        text.append("افتح Workout session عشان تمشي التمارين واحدة واحدة.");
        return text.toString();
    }

    private String plans(Session session) throws SQLException {
        Integer workoutId = assignmentDAO.findActivePlanId(session.getUserId(), "WORKOUT");
        Integer nutritionId = assignmentDAO.findActivePlanId(session.getUserId(), "NUTRITION");
        if (workoutId == null && nutritionId == null) {
            return "مفيش خطة متعيّنة لسه. افتح Recommendations واعمل Assign لخطة تمرين أو تغذية.";
        }
        StringBuilder text = new StringBuilder("خططك الحالية:\n");
        Plan workout = workoutId == null ? null : planCache.getPlan(workoutId);
        Plan nutrition = nutritionId == null ? null : planCache.getPlan(nutritionId);
        text.append("تمرين: ").append(workout == null ? "مفيش" : workout.getName()).append("\n");
        text.append("تغذية: ").append(nutrition == null ? "مفيش" : nutrition.getName());
        if (nutrition != null && nutrition.getDailyCalories() != null) {
            text.append(" (").append(kcal(nutrition.getDailyCalories())).append(" سعرة)");
        }
        return text.toString();
    }

    private String weight(Session session) throws SQLException {
        weightService.load(session.getUserId());
        if (weightService.isEmpty()) {
            return "مفيش قياسات وزن مسجّلة. سجّلها من شاشة Weight progress وأنا أتابع التغيير معاك.";
        }
        StringBuilder text = new StringBuilder();
        text.append("آخر وزن: ").append(String.format(Locale.US, "%.1f", weightService.latest()))
                .append(" كجم");
        if (weightService.size() > 1) {
            text.append("\nأول قياس: ")
                    .append(String.format(Locale.US, "%.1f", weightService.first()))
                    .append(" كجم، والتغيير: ")
                    .append(String.format(Locale.US, "%+.1f", weightService.change())).append(" كجم");
        }
        text.append("\nعندك ").append(weightService.size()).append(" قياس مسجّل.");
        return text.toString();
    }

    private String assessment(Session session) throws SQLException {
        NutritionTarget target = assessmentDAO.find(session.getUserId());
        if (target == null) {
            return "لسه ما عملتش تقييم. افتح Body assessment واضغط Calculate and save.";
        }
        FitnessProfile profile = profileDAO.find(session.getUserId());
        StringBuilder text = new StringBuilder();
        text.append("تقييمك محسوب بتاريخ ").append(target.getComputedAt()).append(":\n");
        text.append("BMR: ").append(kcal(target.getBmrKcal())).append(" سعرة\n");
        text.append("TDEE: ").append(kcal(target.getTdeeKcal())).append(" سعرة\n");
        text.append("السعرات المستهدفة: ").append(kcal(target.getCalorieTarget())).append(" سعرة");
        if (profile != null && profile.getCurrentWeightKg() != null) {
            text.append("\nوزنك المسجّل في البروفايل: ")
                    .append(String.format(Locale.US, "%.1f", profile.getCurrentWeightKg())).append(" كجم");
        }
        return text.toString();
    }

    private Exercise findExercise(String message) throws SQLException {
        String text = normalize(message);
        if (text.isEmpty()) {
            return null;
        }
        for (Exercise exercise : exerciseDAO.findAll()) {
            if (mentions(text, exercise.getName()) || mentions(text, exercise.getNameAr())) {
                return exercise;
            }
        }
        return null;
    }

    public Exercise exerciseFor(String message) {
        try {
            return findExercise(message);
        } catch (SQLException ex) {
            return null;
        }
    }

    private static boolean mentions(String normalizedText, String name) {
        if (name == null) {
            return false;
        }
        String key = normalize(name);
        return key.length() >= 3 && normalizedText.contains(key);
    }

    private static String describe(Exercise exercise) {
        StringBuilder text = new StringBuilder();
        text.append(exercise.getName());
        if (exercise.getNameAr() != null && !exercise.getNameAr().isEmpty()) {
            text.append(" - ").append(exercise.getNameAr());
        }
        text.append("\n");
        if (exercise.getMuscleGroup() != null) {
            text.append("العضلة: ").append(exercise.getMuscleGroup());
            if (exercise.getEquipment() != null) {
                text.append("   الأداة: ").append(exercise.getEquipment());
            }
            text.append("\n\n");
        }
        text.append(exercise.getDescription() == null || exercise.getDescription().isEmpty()
                ? "مفيش وصف مسجل للتمرين ده."
                : exercise.getDescription());
        return text.toString();
    }

    // ---------------- text helpers ----------------

    /**
     * Lower case, no punctuation, and the Arabic letters unified to one shape.
     */
    static String normalize(String text) {
        if (text == null) {
            return "";
        }
        String lowered = text.toLowerCase(Locale.US).trim();
        StringBuilder clean = new StringBuilder();
        for (int i = 0; i < lowered.length(); i++) {
            char c = lowered.charAt(i);
            if (c == '\u0623' || c == '\u0625' || c == '\u0622') {   // أ إ آ
                clean.append('\u0627');                              // ا
            } else if (c == '\u0649') {                              // ى
                clean.append('\u064A');                              // ي
            } else if (c == '\u0629') {                              // ة
                clean.append('\u0647');                              // ه
            } else if (c == '\u0640') {                              // tatweel
                continue;
            } else if (Character.isLetterOrDigit(c) || c == ' ') {
                clean.append(c);
            } else {
                clean.append(' ');
            }
        }
        return clean.toString().replaceAll(" +", " ").trim();
    }

    /**
     * Arabic keywords match inside the word, Latin ones only as a whole word.
     */
    private static boolean matches(String text, String keyword) {
        if (keyword.isEmpty()) {
            return false;
        }
        if (keyword.charAt(0) < 128) {
            for (String word : text.split(" ")) {
                if (word.equals(keyword)) {
                    return true;
                }
            }
            return false;
        }
        return text.contains(keyword);
    }

    private static String firstName(Session session) {
        String name = session.getDisplayName();
        if (name == null || name.trim().isEmpty()) {
            return "صديقي";
        }
        return name.trim().split(" ")[0];
    }

    private static String kcal(double value) {
        return String.format(Locale.US, "%.0f", value);
    }
}
