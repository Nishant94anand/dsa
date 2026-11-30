import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * LeetCode Q15 - 3Sum
 * ----------------------------------------
 * Overview:
 *   Return all unique zero-sum value triplets from distinct indices.
 *   Non-null input, full int domain; sorting may mutate input.
 * Example:
 *   [-1,0,1,2,-1,-4] => [[-1,-1,2],[-1,0,1]]
 * Approach:
 *   Sort once, fix each distinct first value, then search the suffix
 *   with two pointers. Skip duplicate left values; on a match advance
 *   left. Promote before addition to preserve mathematical comparisons.
 * Complexity:
 *   Time: O(n^2) worst case; scan auxiliary space O(1), plus sorting
 *   workspace and O(k) result storage for k distinct triplets.
 * Attribution:
 *   Learner-written sorted scan and duplicate policy; learner proposed
 *   removing target, mentor supplied the overflow-safe long expression.
 *   Original LeetCode acceptance reported by learner; extended contract
 *   covered by the separate mentor-authored regression harness.
 */
public class ThreeSum {
    public static List<List<Integer>> threeSum(int[] nums) {
        List<List<Integer>> response = new ArrayList<>();
        if (nums.length < 3) {
            return response;
        }
        Arrays.sort(nums);
        if (nums[0] > 0 || nums[nums.length - 1] < 0) {
            return response;
        }
        for (int i = 0; i < nums.length - 2; ++i) {
            if (i > 0 && nums[i] == nums[i - 1]) {
                continue;
            }
            int num1 = nums[i];
            int left = i + 1;
            int right = nums.length - 1;
            while (left < right) {
                if (left - i > 1 && nums[left] == nums[left - 1]) {
                    left++;
                    continue;
                }
                int num2 = nums[left];
                int num3 = nums[right];
                long sum = (long) num1 + num2 + num3;
                if (sum < 0) {
                    left++;
                } else if (sum > 0) {
                    right--;
                } else {
                    response.add(List.of(num1, num2, num3));
                    left++;
                }
            }
        }
        return response;
    }
}
