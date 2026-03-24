import java.util.*;

public class UsernameChecker {

    private HashMap<String, Integer> users = new HashMap<>();

    private HashMap<String, Integer> attempts = new HashMap<>();

    private int userId = 1;

    public void registerUser(String username) {
        users.put(username, userId++);
    }

    public boolean checkAvailability(String username) {
        attempts.put(username, attempts.getOrDefault(username, 0) + 1);

        return !users.containsKey(username);
    }

    public List<String> suggestAlternatives(String username) {
        List<String> result = new ArrayList<>();

        for (int i = 1; i <= 3; i++) {
            String newName = username + i;
            if (!users.containsKey(newName)) {
                result.add(newName);
            }
        }

        return result;
    }

    public String getMostAttempted() {
        String maxUser = "";
        int max = 0;

        for (String key : attempts.keySet()) {
            if (attempts.get(key) > max) {
                max = attempts.get(key);
                maxUser = key;
            }
        }

        return maxUser + " (" + max + " attempts)";
    }

    // Main method
    public static void main(String[] args) {
        UsernameChecker uc = new UsernameChecker();

        uc.registerUser("john_doe");
        uc.registerUser("admin");

        System.out.println(uc.checkAvailability("john_doe"));   // false
        System.out.println(uc.checkAvailability("jane_smith")); // true

        System.out.println(uc.suggestAlternatives("john_doe"));

        uc.checkAvailability("admin");
        uc.checkAvailability("admin");
        uc.checkAvailability("admin");

        System.out.println(uc.getMostAttempted());
    }
}