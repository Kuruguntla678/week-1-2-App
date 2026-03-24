import java.util.*;

class DNSEntry {
    String ip;
    long expiryTime;

    DNSEntry(String ip, long ttlSeconds) {
        this.ip = ip;
        this.expiryTime = System.currentTimeMillis() + ttlSeconds * 1000;
    }

    boolean isExpired() {
        return System.currentTimeMillis() > expiryTime;
    }
}

public class DNSCache {

    private final int MAX_SIZE = 3;

    // LRU Cache using LinkedHashMap
    private LinkedHashMap<String, DNSEntry> cache =
            new LinkedHashMap<>(16, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
                    return size() > MAX_SIZE;
                }
            };

    private int hits = 0;
    private int misses = 0;

    // Resolve domain
    public String resolve(String domain) {

        // Check cache
        if (cache.containsKey(domain)) {
            DNSEntry entry = cache.get(domain);

            if (!entry.isExpired()) {
                hits++;
                return "Cache HIT → " + entry.ip;
            } else {
                cache.remove(domain);
                System.out.println("Cache EXPIRED for " + domain);
            }
        }

        // Cache miss → simulate DNS lookup
        misses++;
        String ip = queryUpstreamDNS(domain);

        // Store with TTL (example: 5 seconds)
        cache.put(domain, new DNSEntry(ip, 5));

        return "Cache MISS → " + ip;
    }

    // Fake DNS lookup
    private String queryUpstreamDNS(String domain) {
        return "192.168.1." + new Random().nextInt(255);
    }

    // Cache stats
    public void getStats() {
        int total = hits + misses;
        double hitRate = total == 0 ? 0 : (hits * 100.0 / total);

        System.out.println("Hits: " + hits);
        System.out.println("Misses: " + misses);
        System.out.println("Hit Rate: " + hitRate + "%");
    }

    // Main
    public static void main(String[] args) throws InterruptedException {
        DNSCache dns = new DNSCache();

        System.out.println(dns.resolve("google.com")); // MISS
        System.out.println(dns.resolve("google.com")); // HIT

        Thread.sleep(6000); // wait for TTL expiry

        System.out.println(dns.resolve("google.com")); // EXPIRED → MISS

        dns.getStats();
    }
}