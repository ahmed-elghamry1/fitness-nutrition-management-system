//DS
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

public class WeightLogService {

    private final TreeMap<LocalDate, Double> history = new TreeMap<>();
    private final LogDAO logDAO = new LogDAO();

    /** Loads the weight records of one user into the tree (a later record of the same day wins). */
    public void load(int userId) throws SQLException {
        history.clear();
        for (WeightRecord record : logDAO.findWeights(userId)) {
            LocalDateTime at = record.getRecordedOn();
            history.put(at == null ? LocalDate.now() : at.toLocalDate(), record.getWeightKg());
        }
    }

    /** Stores one measurement in dbo.WeightRecord and in the tree. */
    public void add(int userId, LocalDate date, double weightKg) throws SQLException {
        logDAO.insertWeight(userId, weightKg, date.atTime(java.time.LocalTime.now().withNano(0)));
        history.put(date, weightKg);
    }

    /** Measurements between two dates, both included. */
    public NavigableMap<LocalDate, Double> between(LocalDate from, LocalDate to) {
        return history.subMap(from, true, to, true);
    }

    /** Everything from a start date until the newest record. */
    public NavigableMap<LocalDate, Double> since(LocalDate from) {
        return history.tailMap(from, true);
    }

    public Map<LocalDate, Double> all() { return history; }

    public boolean isEmpty() { return history.isEmpty(); }

    public double first() { return history.firstEntry().getValue(); }

    public double latest() { return history.lastEntry().getValue(); }

    public double change() { return latest() - first(); }

    public double changeIn(LocalDate from) {
        NavigableMap<LocalDate, Double> range = since(from);
        if (range.size() < 2) {
            return 0;
        }
        return range.lastEntry().getValue() - range.firstEntry().getValue();
    }

    public int size() { return history.size(); }
}