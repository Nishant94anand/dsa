/**
 * LeetCode Q283 - Move Zeroes
 * ----------------------------------------
 * Overview:
 *   Move all zeroes to the end of a non-null array in place, preserving
 *   the relative order and multiplicity of non-zero values. Empty is allowed.
 * Example:
 *   [1, 0, 2, 0, 3] => [1, 2, 3, 0, 0]
 * Approach:
 *   Two-pass: compact non-zero values, then fill the suffix with zeroes.
 *   Single-pass: move accepted values forward and zero the old position
 *   when read and write differ. Preserve the learner's accepted version.
 * Complexity:
 *   Time: O(n) for both methods.
 *   Auxiliary space: O(1) for both methods.
 * Attribution:
 *   DSA-1.02: independent two-pass solution, hint-assisted single-pass
 *   solution (LeetCode acceptance reported by learner).
 */
public class MoveZeroes {
    public static void moveZeroesTwoPass(int[] nums) {
        if (nums.length < 2) {
            return;
        }

        int read = 0, write = 0;
        while (read < nums.length) {
            if (nums[read] != 0) {
                nums[write++] = nums[read];
            }
            read++;
        }

        while (write < nums.length) {
            nums[write++] = 0;
        }
    }

    // Interchange elements - single pass.
    public static void moveZeroes(int[] nums) {
        if (nums.length < 2) {
            return;
        }

        int read = 0, write = 0;
        while (read < nums.length) {
            if (nums[read] != 0) {
                nums[write] = nums[read];
                if (read != write) {
                    nums[read] = 0;
                }
                write++;
            }
            read++;
        }
    }
}
