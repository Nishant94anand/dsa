import java.util.Arrays;

/**
 * Mentor-authored, dependency-free regression/differential harness.
 * These tests validate the learner's TwoSum without changing its source.
 * Run: javac TwoSum.java TwoSumTest.java && java TwoSumTest
 */
public final class TwoSumTest {
    private static final TwoSum SOLVER = new TwoSum();
    private static long checks;

    private static boolean hasPair(int[] nums, int target) {
        for (int i = 0; i < nums.length; i++) {
            for (int j = i + 1; j < nums.length; j++) {
                if ((long) nums[i] + nums[j] == target) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void check(int[] input, int target) {
        int[] original = input.clone();
        boolean exists = hasPair(input, target);
        int[] indices = SOLVER.twoSum(input, target);

        if (!Arrays.equals(input, original)) {
            throw new AssertionError("input modified: " + Arrays.toString(original));
        }
        if (indices == null) {
            throw new AssertionError("null result: " + Arrays.toString(input));
        }
        if (indices.length == 0) {
            if (exists) {
                throw new AssertionError("missed pair: " + Arrays.toString(input) + ", target=" + target);
            }
        } else if (indices.length != 2 || !exists
                || indices[0] < 0 || indices[0] >= input.length
                || indices[1] < 0 || indices[1] >= input.length
                || indices[0] == indices[1]
                || (long) input[indices[0]] + input[indices[1]] != target) {
            throw new AssertionError("invalid pair: " + Arrays.toString(input)
                    + ", target=" + target + ", indices=" + Arrays.toString(indices));
        }
        checks++;
    }

    private static void enumerate(int[] nums, int offset, int[] alphabet, int[] targets) {
        if (offset == nums.length) {
            for (int target : targets) check(nums, target);
            return;
        }
        for (int x : alphabet) {
            nums[offset] = x;
            enumerate(nums, offset + 1, alphabet, targets);
        }
    }

    public static void main(String[] args) {
        check(new int[]{2, 7, 11, 15}, 9);
        check(new int[]{3, 3}, 6);
        check(new int[]{1, 2}, 5);
        check(new int[]{3, 2, 3}, 6);
        check(new int[]{1, 3, 4}, 5);
        check(new int[]{Integer.MAX_VALUE, 1}, Integer.MIN_VALUE);
        check(new int[]{Integer.MIN_VALUE, 0}, Integer.MIN_VALUE);
        check(new int[]{-1, 3}, 2);
        check(new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE}, -1);
        check(new int[]{Integer.MAX_VALUE, -1}, Integer.MAX_VALUE - 1);
        check(new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE}, 0);
        check(new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE}, -2);

        int[] alphabet = {Integer.MIN_VALUE, Integer.MAX_VALUE, -2, -1, 0, 1, 2};
        int[] targets = {Integer.MIN_VALUE, Integer.MIN_VALUE + 1, Integer.MAX_VALUE,
                Integer.MAX_VALUE - 1, -3, -2, -1, 0, 1, 2, 3};
        for (int n = 0; n <= 5; n++) {
            enumerate(new int[n], 0, alphabet, targets);
        }
        System.out.println("PASS: " + checks + " deterministic checks (mathematical sums + input preservation)");
    }
}
