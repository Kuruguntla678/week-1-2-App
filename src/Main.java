import java.util.*;

class Video {
    String id;
    String content;

    public Video(String id, String content) {
        this.id = id;
        this.content = content;
    }
}

// LRU Cache using LinkedHashMap
class LRUCache<K, V> extends LinkedHashMap<K, V> {
    private int capacity;

    public LRUCache(int capacity) {
        super(capacity, 0.75f, true); // access-order
        this.capacity = capacity;
    }

    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > capacity;
    }
}

// Multi-Level Cache System
public class MultiLevelCache {

    // L1 (Memory)
    private LRUCache<String, Video> L1;

    // L2 (SSD simulated using HashMap)
    private LRUCache<String, Video> L2;

    // L3 (Database simulated)
    private Map<String, Video> L3;

    // Access count tracking
    private Map<String, Integer> accessCount;

    // Stats
    private int L1Hits = 0, L2Hits = 0, L3Hits = 0;
    private int totalRequests = 0;

    public MultiLevelCache() {
        L1 = new LRUCache<>(10000);
        L2 = new LRUCache<>(100000);
        L3 = new HashMap<>();
        accessCount = new HashMap<>();

        // Preload database
        for (int i = 1; i <= 200000; i++) {
            L3.put("video_" + i, new Video("video_" + i, "Content " + i));
        }
    }

    // Get Video
    public Video getVideo(String videoId) {
        totalRequests++;

        // L1 Check
        if (L1.containsKey(videoId)) {
            L1Hits++;
            System.out.println("L1 HIT (0.5ms)");
            return L1.get(videoId);
        }

        System.out.println("L1 MISS");

        // L2 Check
        if (L2.containsKey(videoId)) {
            L2Hits++;
            System.out.println("L2 HIT (5ms)");

            Video v = L2.get(videoId);
            promoteToL1(videoId, v);
            return v;
        }

        System.out.println("L2 MISS");

        // L3 Database
        if (L3.containsKey(videoId)) {
            L3Hits++;
            System.out.println("L3 HIT (150ms)");

            Video v = L3.get(videoId);
            L2.put(videoId, v); // Add to L2
            updateAccess(videoId);
            return v;
        }

        return null;
    }

    // Promote L2 → L1
    private void promoteToL1(String id, Video v) {
        updateAccess(id);

        if (accessCount.get(id) > 2) { // threshold
            L1.put(id, v);
            System.out.println("Promoted to L1");
        }
    }

    // Track access
    private void updateAccess(String id) {
        accessCount.put(id, accessCount.getOrDefault(id, 0) + 1);
    }

    // Invalidate cache
    public void invalidate(String videoId) {
        L1.remove(videoId);
        L2.remove(videoId);
        L3.remove(videoId);
        System.out.println("Cache invalidated for " + videoId);
    }

    // Statistics
    public void getStatistics() {
        double l1Rate = (L1Hits * 100.0) / totalRequests;
        double l2Rate = (L2Hits * 100.0) / totalRequests;
        double l3Rate = (L3Hits * 100.0) / totalRequests;

        System.out.println("\n--- Cache Stats ---");
        System.out.println("L1 Hit Rate: " + l1Rate + "%");
        System.out.println("L2 Hit Rate: " + l2Rate + "%");
        System.out.println("L3 Hit Rate: " + l3Rate + "%");
        System.out.println("Total Requests: " + totalRequests);
    }

    // Main Method
    public static void main(String[] args) {
        MultiLevelCache cache = new MultiLevelCache();

        cache.getVideo("video_123");
        cache.getVideo("video_123"); // should hit L1 after promotion

        cache.getVideo("video_99999");

        cache.invalidate("video_123");

        cache.getStatistics();
    }
}