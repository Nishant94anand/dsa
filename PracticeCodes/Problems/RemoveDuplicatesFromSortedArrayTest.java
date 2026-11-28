import java.util.Arrays;

/**
 * Dependency-free regression tests; mentor-authored using the learner's
 * seven examples, three additional targeted cases and a distinct-value oracle.
 * Run: javac RemoveDuplicatesFromSortedArray.java RemoveDuplicatesFromSortedArrayTest.java
 *      java RemoveDuplicatesFromSortedArrayTest
 */
public final class RemoveDuplicatesFromSortedArrayTest {
    private static final RemoveDuplicatesFromSortedArray SOLVER = new RemoveDuplicatesFromSortedArray();
    private static final int[] VALUES = {Integer.MIN_VALUE, -2, -1, 0, 1, 2, Integer.MAX_VALUE};
    private static int checks;

    private static void check(int[] input, int[] expected) {
        int[] actual = input.clone();
        int k = SOLVER.removeDuplicates(actual);
        if (k != expected.length || !Arrays.equals(Arrays.copyOf(actual, k), expected)) {
            throw new AssertionError("Input " + Arrays.toString(input)
                    + ", expected k=" + expected.length + " prefix=" + Arrays.toString(expected)
                    + ", actual k=" + k + " array=" + Arrays.toString(actual));
        }
        checks++;
    }

    // Enumerate every non-decreasing array of the requested length.
    private static void enumerate(int[] input, int pos, int minIndex) {
        if (pos == input.length) {
            check(input, Arrays.stream(input).distinct().toArray());
            return;
        }
        for (int i = minIndex; i < VALUES.length; i++) {
            input[pos] = VALUES[i];
            enumerate(input, pos + 1, i);
        }
    }

    public static void main(String[] args) {
        // Learner's seven cases.
        check(new int[]{}, new int[]{});
        check(new int[]{1}, new int[]{1});
        check(new int[]{1, 2}, new int[]{1, 2});
        check(new int[]{1, 1}, new int[]{1});
        check(new int[]{1, 1, 1, 2, 2, 3, 3, 3, 3, 4}, new int[]{1, 2, 3, 4});
        check(new int[]{1, 2, 3, 4, 5}, new int[]{1, 2, 3, 4, 5});
        check(new int[]{-1, -1, 2, 3, 3, 4}, new int[]{-1, 2, 3, 4});
        // Mentor-added cases.
        check(new int[]{5, 5, 5, 5, 5}, new int[]{5});
        check(new int[]{1, 2, 3, 3, 3}, new int[]{1, 2, 3});
        check(new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE, 0, Integer.MAX_VALUE, Integer.MAX_VALUE},
                new int[]{Integer.MIN_VALUE, 0, Integer.MAX_VALUE});
        for (int length = 0; length <= 8; length++) {
            enumerate(new int[length], 0, 0);
        }
        System.out.println("PASS: " + checks + " deterministic tests (count and valid prefix)");
    }
}
