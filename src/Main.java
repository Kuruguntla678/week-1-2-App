import java.util.*;

class Transaction {
    int id;
    int amount;
    String merchant;
    String account;
    int time; // in minutes

    Transaction(int id, int amount, String merchant, String account, int time) {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.account = account;
        this.time = time;
    }
}

public class FinancialAnalytics {

    // 🔹 1. Classic Two-Sum
    public static List<int[]> twoSum(List<Transaction> txns, int target) {
        Map<Integer, Transaction> map = new HashMap<>();
        List<int[]> result = new ArrayList<>();

        for (Transaction t : txns) {
            int complement = target - t.amount;

            if (map.containsKey(complement)) {
                result.add(new int[]{map.get(complement).id, t.id});
            }
            map.put(t.amount, t);
        }
        return result;
    }

    // 🔹 2. Two-Sum with 1-hour window
    public static List<int[]> twoSumWithTime(List<Transaction> txns, int target) {
        List<int[]> result = new ArrayList<>();

        for (int i = 0; i < txns.size(); i++) {
            Map<Integer, Transaction> map = new HashMap<>();

            for (int j = i; j < txns.size(); j++) {
                if (txns.get(j).time - txns.get(i).time > 60) break;

                int complement = target - txns.get(j).amount;

                if (map.containsKey(complement)) {
                    result.add(new int[]{map.get(complement).id, txns.get(j).id});
                }

                map.put(txns.get(j).amount, txns.get(j));
            }
        }
        return result;
    }

    // 🔹 3. K-Sum
    public static List<List<Integer>> kSum(List<Transaction> txns, int k, int target) {
        List<List<Integer>> result = new ArrayList<>();
        kSumHelper(txns, k, target, 0, new ArrayList<>(), result);
        return result;
    }

    private static void kSumHelper(List<Transaction> txns, int k, int target,
                                   int start, List<Integer> current,
                                   List<List<Integer>> result) {

        if (k == 0 && target == 0) {
            result.add(new ArrayList<>(current));
            return;
        }

        if (k == 0 || target < 0) return;

        for (int i = start; i < txns.size(); i++) {
            current.add(txns.get(i).id);

            kSumHelper(txns, k - 1,
                    target - txns.get(i).amount,
                    i + 1, current, result);

            current.remove(current.size() - 1);
        }
    }

    // 🔹 4. Duplicate Detection
    public static List<String> detectDuplicates(List<Transaction> txns) {

        Map<String, Set<String>> map = new HashMap<>();
        List<String> result = new ArrayList<>();

        for (Transaction t : txns) {
            String key = t.amount + "-" + t.merchant;

            map.putIfAbsent(key, new HashSet<>());
            map.get(key).add(t.account);
        }

        for (String key : map.keySet()) {
            if (map.get(key).size() > 1) {
                result.add("Duplicate → " + key + " Accounts: " + map.get(key));
            }
        }

        return result;
    }

    // 🔹 MAIN METHOD
    public static void main(String[] args) {

        List<Transaction> txns = Arrays.asList(
                new Transaction(1, 500, "StoreA", "acc1", 600),
                new Transaction(2, 300, "StoreB", "acc2", 615),
                new Transaction(3, 200, "StoreC", "acc3", 630),
                new Transaction(4, 500, "StoreA", "acc4", 640)
        );

        int target = 500;

        // ✅ Two-Sum
        System.out.println("=== Two-Sum ===");
        for (int[] pair : twoSum(txns, target)) {
            System.out.println(pair[0] + ", " + pair[1]);
        }

        // ✅ Two-Sum with Time Window
        System.out.println("\n=== Two-Sum (1 Hour Window) ===");
        for (int[] pair : twoSumWithTime(txns, target)) {
            System.out.println(pair[0] + ", " + pair[1]);
        }

        // ✅ K-Sum
        System.out.println("\n=== K-Sum (k=3, target=1000) ===");
        List<List<Integer>> ksum = kSum(txns, 3, 1000);
        for (List<Integer> list : ksum) {
            System.out.println(list);
        }

        // ✅ Duplicate Detection
        System.out.println("\n=== Duplicate Transactions ===");
        List<String> duplicates = detectDuplicates(txns);
        for (String d : duplicates) {
            System.out.println(d);
        }
    }
}