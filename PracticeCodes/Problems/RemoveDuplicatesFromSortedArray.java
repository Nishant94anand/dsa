/**
 * LeetCode Q26 - Remove Duplicates from Sorted Array
 * ----------------------------------------
 * Overview:
 *   Compact a non-null sorted int array in place, retaining one copy of each
 *   distinct value in order. Return the valid prefix length; the suffix is
 *   unspecified. This practice version also accepts an empty array.
 * Example:
 *   [1, 1, 2, 2, 3] => k = 3, valid prefix [1, 2, 3]
 * Approach:
 *   Read scans forward; write tracks the last accepted unique element.
 *   On a different value, advance write and copy the current element.
 *   The accepted prefix is unique and sorted; write never passes read.
 * Complexity:
 *   Time: O(n).
 *   Auxiliary space: O(1).
 * Attribution:
 *   Learner-written in DSA-1.02 after concept teaching; reviewed with a
 *   mentor-suggested read = 1 initialization to skip the first self-comparison.
 */
public class RemoveDuplicatesFromSortedArray {
    public int removeDuplicates(int[] nums) {
        if (nums.length < 2) {
            return nums.length;
        }

        int read = 1, write = 0;

        while (read < nums.length) {
            if (nums[read] != nums[write]) {
                nums[++write] = nums[read];
            }
            read++;
        }

        return write + 1;
    }
}
