import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * LeetCode Q49 - Group Anagrams
 * ----------------------------------------
 * Overview:
 *   Group lowercase English words that have identical character frequencies.
 * Example:
 *   ["eat", "tea", "tan", "ate", "nat", "bat"]
 *      => [["eat", "tea", "ate"], ["tan", "nat"], ["bat"]]
 *      (outer group ordering is unspecified).
 * Approach:
 *   Build a sparse, alphabetical frequency signature (e.g. "a1#e1#t1#")
 *   for each word. Use that signature as a HashMap key and append each word
 *   to the corresponding group with computeIfAbsent.
 * Complexity:
 *   Time: O(n*m), where n is the number of words and m the maximum word length.
 *   Auxiliary space: O(n) for stored grouping references/signatures under the
 *   fixed 26-letter alphabet and bounded word length; O(n log(m+1)) as a
 *   conservative bound for unbounded decimal-encoded counts, excluding output.
 * Attribution:
 *   Fresh learner-written implementation. Only debug printing was removed
 *   and a boxed Character delimiter changed to primitive char on publication.
 */
public class GroupAnagrams {
    public static List<List<String>> groupAnagrams(String[] strs) {
        Map<String, List<String>> map = new HashMap<>();

        for (String str : strs) {
            String key = getKey(str);
            map.computeIfAbsent(key, k -> new ArrayList<>()).add(str);
        }

        List<List<String>> response = new ArrayList<>();

        for (List<String> list : map.values()) {
            response.add(list);
        }

        return response;
    }

    private static String getKey(String str) {
        int[] freq = getFrequencyArray(str);

        StringBuilder sb = new StringBuilder();
        char delimiter = '#';

        for (int i = 0; i < 26; ++i) {
            if (freq[i] > 0) {
                sb.append((char) ('a' + i)).append(freq[i]).append(delimiter);
            }
        }

        return sb.toString();
    }

    private static int[] getFrequencyArray(String str) {
        int[] freq = new int[26];

        // Populate frequency array.
        for (char ch : str.toCharArray()) {
            freq[ch - 'a']++;
        }

        return freq;
    }
}
