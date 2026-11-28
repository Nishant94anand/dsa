import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mentor-authored, dependency-free tests for the learner's GroupAnagrams.
 * Covers all six learner-designed cases, four additional adversarial cases,
 * and exhaustive arrays up to length four over a small string dictionary.
 * Run: javac GroupAnagrams.java GroupAnagramsTest.java && java GroupAnagramsTest
 */
public final class GroupAnagramsTest {
    private static long checks;

    private static List<String> canonicalGroups(List<List<String>> groups) {
        List<String> sortedGroups = new ArrayList<>();
        for (List<String> group : groups) {
            List<String> sortedWords = new ArrayList<>(group);
            sortedWords.sort(String::compareTo);
            sortedGroups.add(String.join("|", sortedWords));
        }
        sortedGroups.sort(String::compareTo);
        return sortedGroups;
    }

    private static List<List<String>> independentlyGroup(String[] words) {
        Map<String, List<String>> grouped = new HashMap<>();
        for (String word : words) {
            char[] chars = word.toCharArray();
            Arrays.sort(chars);
            grouped.computeIfAbsent(new String(chars), key -> new ArrayList<>()).add(word);
        }
        return new ArrayList<>(grouped.values());
    }

    @SafeVarargs
    private static List<List<String>> expected(List<String>... groups) {
        return new ArrayList<>(Arrays.asList(groups));
    }

    private static void check(String[] words, List<List<String>> expected) {
        String[] original = words.clone();
        List<List<String>> actual = GroupAnagrams.groupAnagrams(words);
        if (!Arrays.equals(words, original)) {
            throw new AssertionError("Input mutated: " + Arrays.toString(original));
        }
        List<String> a = canonicalGroups(actual);
        List<String> e = canonicalGroups(expected);
        if (!a.equals(e)) {
            throw new AssertionError("Input " + Arrays.toString(words)
                    + " expected " + e + " but got " + a);
        }
        checks++;
    }

    private static void checkAgainstOracle(String[] words) {
        check(words, independentlyGroup(words));
    }

    private static void exhaustive(String[] dictionary, String[] words, int index) {
        if (index == words.length) {
            checkAgainstOracle(words);
            return;
        }
        for (String word : dictionary) {
            words[index] = word;
            exhaustive(dictionary, words, index + 1);
        }
    }

    public static void main(String[] args) {
        // Six learner-proposed tests. Outer group order is intentionally ignored.
        check(new String[]{}, expected());
        check(new String[]{"a"}, expected(Arrays.asList("a")));
        check(new String[]{"a", "a"}, expected(Arrays.asList("a", "a")));
        check(new String[]{"ab", "ba"}, expected(Arrays.asList("ab", "ba")));
        check(new String[]{"abc", "cba", "bac"},
                expected(Arrays.asList("abc", "cba", "bac")));
        check(new String[]{"rat", "tar", "art", "car"},
                expected(Arrays.asList("rat", "tar", "art"), Arrays.asList("car")));

        // Four mentor-added boundary/collision checks.
        check(new String[]{"", "", "a"}, expected(Arrays.asList("", ""), Arrays.asList("a")));
        check(new String[]{"aab", "abb", "aba"},
                expected(Arrays.asList("aab", "aba"), Arrays.asList("abb")));
        check(new String[]{"a".repeat(100), "a".repeat(100), "b".repeat(100)},
                expected(Arrays.asList("a".repeat(100), "a".repeat(100)),
                        Arrays.asList("b".repeat(100))));
        check(new String[]{"abcdefghijklmnopqrstuvwxyz", "zyxwvutsrqponmlkjihgfedcba"},
                expected(Arrays.asList("abcdefghijklmnopqrstuvwxyz", "zyxwvutsrqponmlkjihgfedcba")));

        String[] dictionary = {"", "a", "b", "ab", "ba", "aa", "bb",
                "aab", "aba", "abb", "bba", "abc", "bac", "cab"};
        for (int length = 0; length <= 4; length++) {
            exhaustive(dictionary, new String[length], 0);
        }
        System.out.println("PASS: " + checks + " deterministic tests (10 targeted + 41371 exhaustive arrays)");
    }
}
