import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Mentor-authored, dependency-free regression harness.
 * Run: javac ThreeSum.java ThreeSumTest.java && java ThreeSumTest
 */
public final class ThreeSumTest {
    private static int checks;
    private static Set<List<Integer>> oracle(int[] a) {
        Set<List<Integer>> expected = new HashSet<>();
        for (int i = 0; i < a.length; i++) {
            for (int j = i + 1; j < a.length; j++) {
                for (int k = j + 1; k < a.length; k++) {
                    if ((long) a[i] + a[j] + a[k] == 0) {
                        int[] t = {a[i], a[j], a[k]};
                        Arrays.sort(t);
                        expected.add(List.of(t[0], t[1], t[2]));
                    }
                }
            }
        }
        return expected;
    }
    private static void check(int[] input, Set<List<Integer>> expected) {
        Set<List<Integer>> reference = oracle(input);
        if (!reference.equals(expected)) {
            throw new AssertionError("Incorrect fixture: " + Arrays.toString(input)
                    + " expected=" + expected + " oracle=" + reference);
        }
        int[] copy = input.clone();
        List<List<Integer>> result = ThreeSum.threeSum(copy);
        Set<List<Integer>> actual = new HashSet<>();
        for (List<Integer> t : result) {
            if (t.size() != 3 || t.get(0) > t.get(1) || t.get(1) > t.get(2)
                    || (long) t.get(0) + t.get(1) + t.get(2) != 0
                    || !actual.add(t)) {
                throw new AssertionError("Invalid or duplicate triplet: " + t
                        + " input=" + Arrays.toString(input));
            }
        }
        if (!actual.equals(expected)) {
            throw new AssertionError("Input=" + Arrays.toString(input)
                    + " expected=" + expected + " actual=" + actual);
        }
        int[] sorted = input.clone();
        Arrays.sort(sorted);
        if (copy.length >= 3 && !Arrays.equals(copy, sorted)) {
            throw new AssertionError("Unexpected mutation: " + Arrays.toString(copy));
        }
        checks++;
    }
    private static void enumerate(int[] a, int pos, int[] domain) {
        if (pos == a.length) {
            check(a, oracle(a));
            return;
        }
        for (int v : domain) {
            a[pos] = v;
            enumerate(a, pos + 1, domain);
        }
    }
    public static void main(String[] args) {
        int min = Integer.MIN_VALUE, max = Integer.MAX_VALUE;
        // Five learner fixtures; the fourth includes the additional valid triplet.
        check(new int[]{0,0,0}, Set.of(List.of(0,0,0)));
        check(new int[]{0,0,0,0}, Set.of(List.of(0,0,0)));
        check(new int[]{0,0,1}, Set.of());
        check(new int[]{min,5,max,3,-1,1,0}, Set.of(List.of(min,1,max), List.of(-1,0,1)));
        check(new int[]{8,9,1,-5,-4,-3,-9}, Set.of(List.of(-9,1,8), List.of(-5,-4,9), List.of(-5,-3,8)));
        // Ten mentor fixtures; no phantom values or modular-arithmetic matches.
        check(new int[]{}, Set.of());
        check(new int[]{0}, Set.of());
        check(new int[]{-1,1}, Set.of());
        check(new int[]{1,2,3,4}, Set.of());
        check(new int[]{-4,-3,-2,-1}, Set.of());
        check(new int[]{-1,-1,2,2}, Set.of(List.of(-1,-1,2)));
        check(new int[]{-1,-1,0,0,1,1}, Set.of(List.of(-1,0,1)));
        check(new int[]{-1,0,1,2,-1,-4}, Set.of(List.of(-1,-1,2), List.of(-1,0,1)));
        check(new int[]{min,min,0}, Set.of());
        check(new int[]{max,max,2}, Set.of());
        for (int n = 0; n <= 7; n++) enumerate(new int[n], 0, new int[]{-2,-1,0,1,2});
        for (int n = 0; n <= 5; n++) enumerate(new int[n], 0, new int[]{min,min+1,-1,0,1,max-1,max});
        System.out.println("PASS: " + checks + " deterministic checks (exact triplets, uniqueness, arithmetic and mutation)");
    }
}
