import java.util.HashMap;
import java.util.Map;

/**
 * LeetCode Q1 - Two Sum
 * ----------------------------------------
 * Overview:
 *   Return indices of two different array elements whose mathematical sum
 *   equals the target. Return an empty array if no such pair exists.
 * Example:
 *   nums = [3, 2, 3], target = 6 -> [2, 0] (either index order is valid).
 * Approach:
 *   Single-pass HashMap: look for the complement among previously seen
 *   values, then remember this value's index. Before subtracting ints,
 *   guard against underflow/overflow without using a wider numeric type.
 *   An out-of-range complement means this number cannot participate in any
 *   valid mathematical int pair, so skipping insertion is safe.
 * Complexity:
 *   Expected O(n) time and O(n) auxiliary space.
 * Origin:
 *   Fresh learner-written solution in DSA-1.01; reviewed with mentor hints
 *   for no-match behavior and signed 32-bit arithmetic boundaries.
 */
public class TwoSum {
    public int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> numToIndexMap = new HashMap<>();

        for (int i = 0; i < nums.length; ++i) {
            int num = nums[i];
            // Check wrap-arounds before calculating target - num.
            boolean overflow = (num < 0 && target > Integer.MAX_VALUE + num);
            boolean underflow = (num > 0 && target < Integer.MIN_VALUE + num);

            if (!overflow && !underflow) {
                int complementaryNum = target - num;

                // Lookup before insertion avoids reusing the same index,
                // including when the correct pair consists of two equal values.
                if (numToIndexMap.containsKey(complementaryNum)) {
                    int complementaryIndex = numToIndexMap.get(complementaryNum);
                    int[] resp = new int[2];
                    resp[0] = i;
                    resp[1] = complementaryIndex;
                    return resp;
                } else {
                    numToIndexMap.put(num, i);
                }
            }
        }

        return new int[0];
    }
}
