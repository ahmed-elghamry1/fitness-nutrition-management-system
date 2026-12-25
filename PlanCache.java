//DS
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class PlanCache {

    private final Map<Integer, Plan> cache = new HashMap<>();
    private final PlanDAO planDAO = new PlanDAO();
    private int hits = 0;
    private int misses = 0;

    public Plan getPlan(int planId) throws SQLException {
        Plan cached = cache.get(planId);
        if (cached != null) {
            hits++;
            System.out.println("[PlanCache] HIT   plan " + planId);
            return cached;
        }
        misses++;
        System.out.println("[PlanCache] MISS  plan " + planId);
        Plan plan = planDAO.findById(planId);
        if (plan != null) {
            cache.put(planId, plan);
        }
        return plan;
    }

    public void invalidate(int planId) {
        cache.remove(planId);
        System.out.println("[PlanCache] invalidated plan " + planId);
    }

    public void clear() { cache.clear(); }

    public int getHits() { return hits; }
    public int getMisses() { return misses; }
    public int size() { return cache.size(); }

    public String stats() {
        return "cache entries: " + cache.size() + ", hits: " + hits + ", misses: " + misses;
    }
}
