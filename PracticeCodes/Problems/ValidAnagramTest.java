import java.util.Arrays;

/**
 * Dependency-free regression tests; mentor-authored based on learner's
 * eight original examples plus adversarial frequency tests.
 * Run: javac ValidAnagram.java ValidAnagramTest.java
 *      java ValidAnagramTest
 */
public final class ValidAnagramTest {
    private static final ValidAnagram SOLVER = new ValidAnagram();
    private static int checks = 0;

    private static void check(String a, String b, boolean expected) {
        boolean actual = SOLVER.isAnagram(a, b);
        if (actual != expected) {
            throw new AssertionError("Input (" + a + ", " + b + ") expected "
                    + expected + ", received " + actual);
        }
        checks++;
    }

    private static boolean oracle(String a, String b) {
        if (a.length() != b.length()) return false;
        char[] x = a.toCharArray();
        char[] y = b.toCharArray();
        Arrays.sort(x);
        Arrays.sort(y);
        return Arrays.equals(x, y);
    }

    // All ordered strings of a given length over {a,b,c}.
    private static void enumerate(char[] chars, int index, String[] output, int[] pos) {
        if (index == chars.length) {
            output[pos[0]++] = new String(chars);
            return;
        }
        for (char c : new char[]{'a', 'b', 'c'}) {
            chars[index] = c;
            enumerate(chars, index + 1, output, pos);
        }
    }

    private static void exhaustive() {
        for (int length = 0; length <= 5; length++) {
            int size = 1;
            for (int i = 0; i < length; i++) size *= 3;
            String[] strings = new String[size];
            enumerate(new char[length], 0, strings, new int[]{0});
            for (String a : strings) {
                for (String b : strings) {
                    check(a, b, oracle(a, b));
                }
            }
        }
    }

    public static void main(String[] args) {
        // Learner's eight test cases.
        check("a", "ab", false);
        check("", "", true);
        check("", "a", false);
        check("abc", "cba", true);
        check("rat", "car", false);
        check("a", "a", true);
        check("ab", "ba", true);
        check("abc", "def", false);
        // Mentor-added counterexample to set-only equality.
        check("aab", "abb", false);
        // Other targeted duplicate / equal-length cases.
        check("aaab", "aaba", true);
        check("aaa", "aab", false);
        exhaustive();
        System.out.println("PASS: " + checks + " deterministic tests (including 66430 exhaustive pairs)");
    }
}
