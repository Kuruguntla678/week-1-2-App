import java.util.*;

class TrieNode {
    Map<Character, TrieNode> children = new HashMap<>();
    List<String> words = new ArrayList<>(); // store words with this prefix
}

public class AutocompleteSystem {

    private TrieNode root;
    private Map<String, Integer> frequencyMap;

    public AutocompleteSystem() {
        root = new TrieNode();
        frequencyMap = new HashMap<>();
    }

    // Insert query into Trie
    public void insert(String query) {
        frequencyMap.put(query, frequencyMap.getOrDefault(query, 0) + 1);

        TrieNode node = root;
        for (char c : query.toCharArray()) {
            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);
            node.words.add(query); // store query for prefix
        }
    }

    // Search top 10 suggestions
    public List<String> search(String prefix) {
        TrieNode node = root;

        // Traverse Trie
        for (char c : prefix.toCharArray()) {
            if (!node.children.containsKey(c)) {
                return new ArrayList<>();
            }
            node = node.children.get(c);
        }

        List<String> results = node.words;

        // Sort by frequency (descending)
        results.sort((a, b) -> frequencyMap.get(b) - frequencyMap.get(a));

        // Return top 10
        return results.subList(0, Math.min(10, results.size()));
    }

    // Update frequency (when user searches)
    public void updateFrequency(String query) {
        insert(query); // reuse insert
    }

    public static void main(String[] args) {
        AutocompleteSystem system = new AutocompleteSystem();

        system.insert("java tutorial");
        system.insert("javascript");
        system.insert("java download");
        system.insert("java tutorial");
        system.insert("java tutorial");

        System.out.println(system.search("jav"));
    }
}