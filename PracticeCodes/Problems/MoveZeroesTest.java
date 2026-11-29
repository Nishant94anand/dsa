import java.util.Arrays;

/**
 * Mentor-authored dependency-free regression tests for both implementations.
 * Run: javac MoveZeroes.java MoveZeroesTest.java
 *      java MoveZeroesTest
 */
public final class MoveZeroesTest {
    private static final int[] VALUES = {Integer.MIN_VALUE, -1, 0, 1, Integer.MAX_VALUE};
    private static int cases;

    private static void check(int[] input, int[] expected) {
        int[] twoPass = input.clone();
        int[] singlePass = input.clone();
        MoveZeroes.moveZeroesTwoPass(twoPass);
        MoveZeroes.moveZeroes(singlePass);
        assertArray("two-pass", input, expected, twoPass);
        assertArray("single-pass", input, expected, singlePass);
        cases++;
    }

    private static void assertArray(String method, int[] input, int[] expected, int[] actual) {
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError(method + " input=" + Arrays.toString(input)
                    + " expected=" + Arrays.toString(expected)
                    + " actual=" + Arrays.toString(actual));
        }
    }

    private static void enumerate(int[] input, int pos) {
        if (pos == input.length) {
            // Independent out-of-place oracle: stable filter, then zero padding.
            int[] expected = Arrays.copyOf(Arrays.stream(input).filter(v -> v != 0).toArray(), input.length);
            check(input, expected);
            return;
        }
        for (int v : VALUES) {
            input[pos] = v;
            enumerate(input, pos + 1);
        }
    }

    public static void main(String[] args) {
        // Seven learner-designed cases.
        check(new int[]{}, new int[]{});
        check(new int[]{0}, new int[]{0});
        check(new int[]{1}, new int[]{1});
        check(new int[]{0,0,0,0}, new int[]{0,0,0,0});
        check(new int[]{1,0,2,0,3,0,0,4}, new int[]{1,2,3,4,0,0,0,0});
        check(new int[]{4,5,0,0,8,0,1,3,0}, new int[]{4,5,8,1,3,0,0,0,0});
        check(new int[]{Integer.MAX_VALUE,0,Integer.MIN_VALUE,0},
                new int[]{Integer.MAX_VALUE,Integer.MIN_VALUE,0,0});
        // Five mentor-added cases.
        check(new int[]{4,2,7,1}, new int[]{4,2,7,1});
        check(new int[]{0,0,1,2,3}, new int[]{1,2,3,0,0});
        check(new int[]{1,2,3,0,0}, new int[]{1,2,3,0,0});
        check(new int[]{0,-3,0,-1,2}, new int[]{-3,-1,2,0,0});
        check(new int[]{2,0,2,0,1,2}, new int[]{2,2,1,2,0,0});
        for (int n = 0; n <= 7; n++) {
            enumerate(new int[n], 0);
        }
        System.out.println("PASS: " + cases + " input cases, " + (2 * cases)
                + " implementation checks (full array equality)");
    }
}
