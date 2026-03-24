import java.util.*;

class Event {
    String url;
    String userId;
    String source;

    Event(String url, String userId, String source) {
        this.url = url;
        this.userId = userId;
        this.source = source;
    }
}

public class RealTimeAnalytics {

    // Total page views
    private Map<String, Integer> pageViews = new HashMap<>();

    // Unique visitors per page
    private Map<String, Set<String>> uniqueVisitors = new HashMap<>();

    // Traffic source count
    private Map<String, Integer> trafficSources = new HashMap<>();

    // 🔹 Process incoming event
    public void processEvent(Event event) {

        // 1. Count page views
        pageViews.put(event.url,
                pageViews.getOrDefault(event.url, 0) + 1);

        // 2. Track unique users
        uniqueVisitors
                .computeIfAbsent(event.url, k -> new HashSet<>())
                .add(event.userId);

        // 3. Count traffic source
        trafficSources.put(event.source,
                trafficSources.getOrDefault(event.source, 0) + 1);
    }

    // 🔹 Get Top 10 Pages
    public List<Map.Entry<String, Integer>> getTopPages() {

        PriorityQueue<Map.Entry<String, Integer>> minHeap =
                new PriorityQueue<>(Map.Entry.comparingByValue());

        for (Map.Entry<String, Integer> entry : pageViews.entrySet()) {
            minHeap.offer(entry);
            if (minHeap.size() > 10) {
                minHeap.poll(); // remove smallest
            }
        }

        List<Map.Entry<String, Integer>> result = new ArrayList<>(minHeap);
        result.sort((a, b) -> b.getValue() - a.getValue()); // descending

        return result;
    }

    // 🔹 Display dashboard
    public void getDashboard() {

        System.out.println("Top Pages:");

        List<Map.Entry<String, Integer>> topPages = getTopPages();

        int rank = 1;
        for (Map.Entry<String, Integer> entry : topPages) {

            String url = entry.getKey();
            int views = entry.getValue();
            int unique = uniqueVisitors.get(url).size();

            System.out.println(rank + ". " + url +
                    " - " + views + " views (" + unique + " unique)");

            rank++;
        }

        System.out.println("\nTraffic Sources:");
        for (Map.Entry<String, Integer> entry : trafficSources.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }

    // 🔹 Simulate real-time processing
    public static void main(String[] args) throws InterruptedException {

        RealTimeAnalytics analytics = new RealTimeAnalytics();

        // Simulated events
        analytics.processEvent(new Event("/article/breaking-news", "user1", "google"));
        analytics.processEvent(new Event("/article/breaking-news", "user2", "facebook"));
        analytics.processEvent(new Event("/sports/championship", "user3", "direct"));
        analytics.processEvent(new Event("/article/breaking-news", "user1", "google")); // repeat user

        // Simulate dashboard refresh every 5 sec
        while (true) {
            System.out.println("\n--- DASHBOARD ---");
            analytics.getDashboard();

            Thread.sleep(5000); // 5 seconds
        }
    }
}