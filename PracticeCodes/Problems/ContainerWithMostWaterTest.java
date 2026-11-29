import java.util.Arrays;

/**
 * Mentor-authored dependency-free regression tests.
 * Run: javac ContainerWithMostWater.java ContainerWithMostWaterTest.java
 *      java ContainerWithMostWaterTest
 */
public final class ContainerWithMostWaterTest {
    private static final ContainerWithMostWater SOLVER = new ContainerWithMostWater();
    private static int checks;

    private static void check(int[] input, int expected) {
        int[] before = input.clone();
        int actual = SOLVER.maxArea(input);
        if (actual != expected || !Arrays.equals(before, input)) {
            throw new AssertionError("Input=" + Arrays.toString(before)
                    + " expected=" + expected + " actual=" + actual
                    + " after=" + Arrays.toString(input));
        }
        checks++;
    }

    private static int oracle(int[] heights) {
        long best = 0;
        for (int i = 0; i < heights.length; i++) {
            for (int j = i + 1; j < heights.length; j++) {
                best = Math.max(best, (long) Math.min(heights[i], heights[j]) * (j - i));
            }
        }
        return Math.toIntExact(best);
    }

    private static void enumerate(int[] input, int pos) {
        if (pos == input.length) {
            check(input, oracle(input));
            return;
        }
        for (int h = 0; h <= 4; h++) {
            input[pos] = h;
            enumerate(input, pos + 1);
        }
    }

    public static void main(String[] args) {
        // Six learner cases, with the corrected equal-height expectation.
        check(new int[]{}, 0);
        check(new int[]{1}, 0);
        check(new int[]{0,0,0,0}, 0);
        check(new int[]{10,10,10}, 20);
        check(new int[]{1,0,2,0,3,0,0,4}, 10);
        check(new int[]{Integer.MAX_VALUE,Integer.MAX_VALUE}, Integer.MAX_VALUE);
        // Six mentor cases.
        check(new int[]{2,7}, 2);
        check(new int[]{1,2,3,4,5}, 6);
        check(new int[]{5,4,3,2,1}, 6);
        check(new int[]{5,0,0,0,5}, 20);
        check(new int[]{0,10,10,0}, 10);
        check(new int[]{1,8,6,2,5,4,8,3,7}, 49);
        // Additional tie and maximum LeetCode constraint checks.
        check(new int[]{5,8,10,9,5}, 20);
        int[] large = new int[100000];
        Arrays.fill(large, 10000);
        check(large, 999990000);
        for (int n = 0; n <= 7; n++) {
            enumerate(new int[n], 0);
        }
        System.out.println("PASS: " + checks + " deterministic checks (area and input preservation)");
    }
}
