import java.util.*;

public class FlashSaleManager {

    // productId -> stock
    private HashMap<String, Integer> stockMap = new HashMap<>();

    // productId -> waiting list (FIFO)
    private HashMap<String, Queue<Integer>> waitingList = new HashMap<>();

    // Add product
    public void addProduct(String productId, int stock) {
        stockMap.put(productId, stock);
        waitingList.put(productId, new LinkedList<>());
    }

    // Check stock
    public int checkStock(String productId) {
        return stockMap.getOrDefault(productId, 0);
    }

    // Purchase item (thread-safe)
    public synchronized String purchaseItem(String productId, int userId) {

        int stock = stockMap.getOrDefault(productId, 0);

        if (stock > 0) {
            stockMap.put(productId, stock - 1);
            return "Success! Remaining stock: " + (stock - 1);
        } else {
            Queue<Integer> queue = waitingList.get(productId);
            queue.add(userId);
            return "Out of stock. Added to waiting list. Position: " + queue.size();
        }
    }

    // Process waiting list when stock is refilled
    public void restock(String productId, int newStock) {
        stockMap.put(productId, stockMap.getOrDefault(productId, 0) + newStock);

        Queue<Integer> queue = waitingList.get(productId);

        while (stockMap.get(productId) > 0 && !queue.isEmpty()) {
            int user = queue.poll();
            stockMap.put(productId, stockMap.get(productId) - 1);
            System.out.println("User " + user + " from waiting list got the product.");
        }
    }

    // Main method
    public static void main(String[] args) {
        FlashSaleManager manager = new FlashSaleManager();

        manager.addProduct("IPHONE15_256GB", 3);

        System.out.println(manager.checkStock("IPHONE15_256GB"));

        System.out.println(manager.purchaseItem("IPHONE15_256GB", 101));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 102));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 103));

        // Out of stock now
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 104));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 105));

        // Restock
        manager.restock("IPHONE15_256GB", 2);
    }
}