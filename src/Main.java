import java.util.*;

public class PlagiarismDetector {

    // n-gram → set of document IDs
    private HashMap<String, Set<String>> index = new HashMap<>();

    private int N = 3; // n-gram size (can use 5 or 7 for better accuracy)

    // Add document to database
    public void addDocument(String docId, String text) {
        List<String> ngrams = generateNGrams(text);

        for (String gram : ngrams) {
            index.putIfAbsent(gram, new HashSet<>());
            index.get(gram).add(docId);
        }
    }

    // Analyze new document
    public void analyzeDocument(String docId, String text) {
        List<String> ngrams = generateNGrams(text);

        HashMap<String, Integer> matchCount = new HashMap<>();

        // Count matches
        for (String gram : ngrams) {
            if (index.containsKey(gram)) {
                for (String existingDoc : index.get(gram)) {
                    matchCount.put(existingDoc,
                            matchCount.getOrDefault(existingDoc, 0) + 1);
                }
            }
        }

        // Show results
        for (String doc : matchCount.keySet()) {
            int matches = matchCount.get(doc);
            double similarity = (matches * 100.0) / ngrams.size();

            System.out.println("Compared with: " + doc);
            System.out.println("Matching n-grams: " + matches);
            System.out.println("Similarity: " + similarity + "%");

            if (similarity > 50) {
                System.out.println("⚠️ PLAGIARISM DETECTED");
            }
            System.out.println();
        }
    }

    // Generate n-grams
    private List<String> generateNGrams(String text) {
        List<String> result = new ArrayList<>();
        String[] words = text.toLowerCase().split("\\s+");

        for (int i = 0; i <= words.length - N; i++) {
            StringBuilder gram = new StringBuilder();
            for (int j = 0; j < N; j++) {
                gram.append(words[i + j]).append(" ");
            }
            result.add(gram.toString().trim());
        }

        return result;
    }

    // Main method
    public static void main(String[] args) {
        PlagiarismDetector detector = new PlagiarismDetector();

        // Existing documents
        detector.addDocument("essay_089", "this is a sample essay for testing plagiarism detection system");
        detector.addDocument("essay_092", "this is a sample essay for testing plagiarism detection system with extra content");

        // New document
        String newDoc = "this is a sample essay for testing plagiarism detection";

        detector.analyzeDocument("essay_123", newDoc);
    }
}