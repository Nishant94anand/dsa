/**
 * LeetCode Q11 - Container With Most Water
 * ----------------------------------------
 * Overview:
 *   Return the maximum area between two walls in a non-null array of
 *   non-negative heights. Empty and singleton arrays return zero.
 *   The mathematical maximum must fit in int; input is not modified.
 * Example:
 *   [1,8,6,2,5,4,8,3,7] => 49
 * Approach:
 *   Start at opposite ends, record min(height) * width, then discard
 *   the shorter endpoint (right on ties). No remaining pair involving
 *   that endpoint can exceed its current area.
 * Complexity:
 *   Time: O(n).
 *   Auxiliary space: O(1).
 * Attribution:
 *   Learner-written original DSA-1.02 implementation; reviewed after
 *   concept teaching. Equal-height double movement discussed separately.
 */
public class ContainerWithMostWater {
    public int maxArea(int[] heights) {
        int left = 0;
        int right = heights.length - 1;
        int maxArea = 0;
        while (left < right) {
            int height = Math.min(heights[left], heights[right]);
            int width = right - left;
            maxArea = Math.max(maxArea, height * width);
            if (heights[left] < heights[right]) {
                left++;
            } else {
                right--;
            }
        }
        return maxArea;
    }
}
