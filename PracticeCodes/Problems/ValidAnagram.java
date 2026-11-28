/**
 * LeetCode Q242 - Valid Anagram
 * ----------------------------------------
 * Overview:
 *   Determine whether two non-null lowercase English strings have identical
 *   character frequencies, regardless of order.
 * Example:
 *   s = "aabbc", t = "ababc" => true
 * Approach:
 *   Reject different lengths; count each character from s and subtract
 *   each matching-position character from t in a single int[26].
 *   All counts must finish at zero.
 * Complexity:
 *   Time: O(n), where n is the string length.
 *   Auxiliary space: O(1), since the alphabet size is fixed at 26.
 * Attribution:
 *   Fresh learner-written method in DSA-1.01, reviewed without algorithmic hints.
 *   Tests are in the separate mentor-authored ValidAnagramTest.java.
 */
public class ValidAnagram {
    public boolean isAnagram(String s, String t) {
        if (s.length() != t.length()) {
            return false;
        }
        int[] count = new int[26];
        for (int i = 0; i < s.length(); i++) {
            count[s.charAt(i) - 'a']++;
            count[t.charAt(i) - 'a']--;
        }
        for (int c : count) {
            if (c != 0) {
                return false;
            }
        }
        return true;
    }
}
