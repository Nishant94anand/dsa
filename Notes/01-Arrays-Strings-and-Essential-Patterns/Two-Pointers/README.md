# DSA-1.02 — Two Pointers

> **Phase:** 1 — Arrays, Strings and Essential Patterns  
> **Status:** **COMPLETED** — learner explicitly authorized completion on **2026-11-30**.  
> **Language:** Java; JDK 21 used for the new 3Sum regression suite.  
> **Prerequisites:** [Arrays, Strings and Hashing](../Arrays-Strings-and-Hashing/README.md), complexity, Java arrays and correctness invariants.  
> **Scope:** Opposite and same-direction traversal, sorted pair search, palindrome checks, stable in-place compaction and partitioning, maximum container, 3Sum, duplicate handling and safe arithmetic.

**Navigation:** [Syllabus](../../../Curriculum/SYLLABUS.md#two-pointers-dsa-102) · [Chapter index](../../../ProgressTracker/CONTENTS.md) · [Daily Log](../../../ProgressTracker/DAILY_LOG.md) · [Supplementary practice tracker](https://github.com/Nishant94anand/leetcode/blob/main/LeetCodeQuestions/LeetCode_TODO.md)

## 1. Objectives and intuition

Two pointers is a problem-solving technique, not a special data structure. Two indices (or references) maintain meaningful boundaries in a sequence. The optimization comes from proving that a move either eliminates candidates that cannot improve/satisfy the answer or safely builds a correct result without revisiting unread data. Merely using two index variables is not sufficient.

Imagine searching a sorted price list in a shop in Gaya for two items totaling a fixed budget: if the cheapest remaining item plus the most expensive exceeds the budget, the most expensive cannot pair with any remaining item. This analogy maps exactly to sorted pair search, not to arbitrary unsorted pair search or every optimization problem.

By the end, be able to:
- Define pointer responsibilities and loop invariants before writing Java.
- Prove why one endpoint can be discarded; distinguish monotonic ordering from a geometric bound.
- Compact and partition an array stably in O(n) time without allocating a second array.
- Generate unique 3Sum triplets, including repeated values at distinct indices.
- Account for mutation, Java arithmetic, sorting workspace, output size and micro-optimization trade-offs.

## 2. Pattern taxonomy and selection

| Pattern | Pointer meaning | Typical applications | Key guarantee |
|---|---|---|---|
| Opposite ends | Left/right delimit remaining candidates | Sorted Two Sum, palindrome, container | An endpoint can be discarded or a symmetric pair checked |
| Same direction | Read explores; write builds prefix | Remove Duplicates, Move Zeroes, filtering | Write never passes read; processed output invariant |
| Fixed anchor + opposite ends | Anchor chooses first value; other pointers search suffix | 3Sum | Sorted pair elimination within each distinct anchor |
| Related patterns | Window boundaries, or different traversal rates | Sliding window; linked-list fast/slow | Different invariant; covered separately later |

Two pointers does **not** inherently imply O(n): a single monotone scan is O(n), but restarting it for each anchor is O(n²). Nor does it inherently require sorted input: sorting is needed for *sum-based endpoint elimination*, not for palindrome or geometric elimination.

~~~mermaid
flowchart TD
    A["Clarify output and mutation contract"] --> B{"Can a pointer move be proved safe?"}
    B -->|Sorted sum| C["Opposite ends: eliminate by sum"]
    B -->|Symmetry or bound| D["Opposite ends: compare or eliminate by bound"]
    B -->|Stable compaction| E["Read/write: maintain correct prefix"]
    B -->|No useful invariant| F["Consider hashing, sorting, or another pattern"]
~~~

## 3. Opposite ends — sorted pair search

For non-decreasing array a, target t, initialize L=0, R=n-1. Compare the mathematical sum a[L]+a[R] with t. If equal, a distinct-index pair exists. If greater, decrement R. If smaller, increment L.

![Sorted pair elimination: target 12, discard 13 safely, then match 2 and 10](assets/sorted-pair-elimination.svg)

**Proof:** If a[L]+a[R]>t, every remaining i in [L,R) satisfies a[i]>=a[L]. Therefore a[i]+a[R]>=a[L]+a[R]>t. No pair with R can work. The symmetric proof uses a[j]<=a[R] when the sum is too small. The invariant is that any still-possible answer lies inside the active range. Stop when L>=R, since an element cannot pair with itself.

| L | R | Values | Sum | Action (target 12) |
|---:|---:|---|---:|---|
| 0 | 5 | 2,13 | 15 | R-- |
| 0 | 4 | 2,10 | 12 | Match |

Reference Java fragment for already sorted input (indices are zero-based; no match returns an empty array):

~~~java
int l = 0, r = nums.length - 1;
while (l < r) {
    long sum = (long) nums[l] + nums[r];
    if (sum == target) return new int[]{l, r};
    if (sum < target) l++;
    else r--;
}
return new int[0];
~~~

One monotone scan costs O(n) time and O(1) auxiliary space. A returned index pair has constant size.

**Why unsorted endpoint scanning fails:** For [9,2,8,3,-1,4] and target 5, the initial sum 13 exceeds 5, but discarding the rightmost 4 or moving the left endpoint has no monotonic guarantee. An even simpler counterexample is [3,1,2] with target 3: discarding 2 because 3+2 is too large misses 1+2.

## 4. Sorting versus hashing — engineering choice

| Requirement | Preferred candidate | Cost |
|---|---|---|
| Already sorted; one pair | Two pointers | O(n) time, O(1) scan space |
| Unsorted; immutable input and original indices | One-pass HashMap | Expected O(n) time, O(n) space |
| Unsorted; values only, mutation allowed, many pair scans | Sort once then scan | O(n log n) preprocessing, O(n) per scan |
| Unsorted; original indices with sorting | Sort copied value-index records | O(n log n) time, O(n) representation space |

A simple value-to-index map built before sorting may overwrite duplicate indices: [8,3,7,3,11] with target 6 requires two distinct occurrences of 3. Use value/index records or a map to lists of indices if that design is required. The one-pass Two Sum map avoids this by looking up the complement before inserting the current position.

~~~java
record IndexedValue(int value, int originalIndex) {}
// On an IndexedValue[] copy:
Arrays.sort(records, Comparator.comparingInt(IndexedValue::value));
~~~

Never use subtraction in a comparator if it can overflow. The decision also depends on actual API constraints, memory, and whether preprocessing can be amortized across queries.

## 5. Same-direction pointers — safe compaction

For a next-free-position write pointer, the invariant at the start of each iteration is 0 <= write <= read <= n. The prefix [0,write) contains all accepted values from the original processed prefix in their required order. The unread suffix [read,n) is untouched. Accepting a value writes at write and advances it; read always advances. Rejecting a value advances only read. This preserves both memory safety and output correctness.

Write can move as fast as read, never faster. If write==read, a write is a redundant self-write; if write<read, it affects processed input only. This is the common structure for stable filtering.

### Remove Duplicates from Sorted Array (LC 26)

Contract: non-null sorted array, empty allowed; mutate prefix, return unique count k. The suffix is unspecified; Java array length is fixed. Equal values are contiguous, so comparing with the last accepted value is sufficient.

The learner uses write as the **last accepted index**, not next free position. After accepting the first element, read starts at 1 and write at 0. On a new distinct value, use nums[++write]=nums[read]. Return write+1; empty and singleton return their length.

| Current read | Value | Last accepted | Action | Valid prefix |
|---:|---:|---:|---|---|
| 1 | 1 | 1 | Skip | [1] |
| 2 | 2 | 1 | Write at 1 | [1,2] |
| 3 | 2 | 2 | Skip | [1,2] |
| 4 | 3 | 2 | Write at 2 | [1,2,3] |
| 5 | 4 | 3 | Write at 3 | [1,2,3,4] |
| 6 | 4 | 4 | Skip | [1,2,3,4] |

Input [1,1,2,2,3,4,4] returns 4. For n>=2 the saved method performs k-1 accepted writes, including self-writes. O(n) time, O(1) auxiliary space. Unsorted [1,2,1] is a counterexample to using the same algorithm for global deduplication.

### Move Zeroes (LC 283)

Contract: non-null array, empty allowed, no sorting, preserve order and multiplicity of non-zero values, modify the entire array; return void.

**Two-pass:** compact all non-zero values to [0,write), then fill [write,n) with zero. Unlike Remove Duplicates, the suffix is part of the output. The first pass preserves order and never overwrites unread data; the second is safe because all input has been consumed.

**Single-pass:** when a non-zero element is accepted, write it at write and clear its old read position only if read!=write. Then advance write. Zero input advances read alone. The stronger invariant is:
- [0,write) consists of ordered non-zero values already encountered.
- [write,read) consists only of zeroes.
- [read,n) remains unread.

![Three regions of the single-pass read/write invariant](assets/read-write-compaction.svg)

For [1,0,2,0,3,4], the single-pass states after each non-zero move are [1,2,0,0,3,4], [1,2,3,0,0,4], [1,2,3,4,0,0]. A self-write when read==write must never be followed by clearing the same index. The accepted code retains a self-write; a reference optimization moves both assignments inside the already-required read!=write check but keeps write++ outside that inner check. Combining the acceptance and physical-movement conditions while advancing write only on movement is incorrect: [1,0,2] would lose 1.

| Variant | Loop iterations (n>=2) | Source-level writes | Extra space |
|---|---:|---:|---:|
| Two-pass | n+z | n | O(1) |
| Saved single-pass | n | k+m | O(1) |
| Single-pass avoiding self-writes (reference) | n | 2m | O(1) |

Here k is the count of non-zeroes, z=n-k, and m is the count of non-zeroes after the first zero. The two-pass code is simpler in some contexts; single-pass does not guarantee fewer writes than two-pass. [0,1,2,3,4] needs 8 writes in either single-pass variant versus 5 in two-pass. All variants are O(n). Source operation counts are not measured CPU time.

## 6. Palindrome checking — opposite ends, symmetry

For a non-null String with exact UTF-16 code-unit comparison, start at the ends and compare symmetrically. On mismatch return false; on equality move both endpoints inward. The invariant is that all symmetric pairs outside the current interval match. When L>=R, every required pair was checked.

~~~java
boolean isPalindrome(String s) {
    int l = 0, r = s.length() - 1;
    while (l < r) {
        if (s.charAt(l) != s.charAt(r)) return false;
        l++;
        r--;
    }
    return true;
}
~~~

MADAM: M=M, A=A, then meet at D. ABBA: A=A, B=B, then cross. Empty and singleton naturally return true; AB mismatches immediately. O(n) worst-case time, O(1) best-case time, O(1) auxiliary space.

Valid Palindrome variations ignore punctuation and case: skip non-alphanumeric characters independently, guard bounds before accessing either endpoint, and compare normalized characters. Java APIs: Character.isLetterOrDigit, Character.toLowerCase, String.charAt. These are not a full Unicode grapheme or locale-aware normalization contract; clarify code units, code points, case folding and normalization if relevant. A reversed String copy uses O(n) extra storage. The learner explained the basic algorithm independently; the reference snippet is mentor-written and no fresh palindrome solution is claimed in this chapter.

## 7. Container With Most Water (LC 11) — geometric elimination

Each value is a vertical wall height; for i<j, area = min(h[i],h[j])*(j-i). Other walls do not determine the capacity in this problem model. This is not Trapping Rain Water.

Brute force evaluates n(n-1)/2 pairs, O(n²). The optimized method begins with the widest container, updates best, and discards the shorter wall.

![Geometric upper bound when the left wall is shorter](assets/container-elimination.svg)

**Proof:** If h[L]<=h[R], the current area equals h[L]*(R-L). For any intermediate j, min(h[L],h[j])<=h[L] and j-L<R-L. Non-negative heights imply A(L,j)<=A(L,R). The recorded best already dominates every candidate involving L, so discard L. The symmetric argument handles a shorter R. Global invariant: every eliminated pair is bounded by the best recorded area; any better pair must remain in the active interval.

| L | R | Height limit | Width | Area | Best | Move |
|---:|---:|---:|---:|---:|---:|---|
| 0 | 8 | 1 | 8 | 8 | 8 | L++ |
| 1 | 8 | 7 | 7 | 49 | 49 | R-- |
| 1 | 7 | 3 | 6 | 18 | 49 | R-- |
| 1 | 6 | 8 | 5 | 40 | 49 | R-- (tie) |
| 1 | 5 | 4 | 4 | 16 | 49 | R-- |
| 1 | 4 | 5 | 3 | 15 | 49 | R-- |
| 1 | 3 | 2 | 2 | 4 | 49 | R-- |
| 1 | 2 | 6 | 1 | 6 | 49 | R-- |

Input [1,8,6,2,5,4,8,3,7] yields 49. If heights tie, both endpoints can be discarded after recording the area: each remaining pairing with either endpoint has height at most H and narrower width. The saved learner implementation moves only right on ties; both policies are correct. Double movement reduces iterations for equal endpoints but adds a comparison; worst case remains O(n).

Contract: non-negative heights, non-null, maximum mathematical area fits int. Empty/singleton return 0. Official bound (100000 walls, height <=10000) yields 999990000, safely in int. For arbitrary heights without fit guarantee, change return type to long and multiply as (long) height * width. Input must remain unchanged.

## 8. 3Sum (LC 15) — reduce to a sorted pair scan

Find all distinct value triplets whose mathematical sum is zero, using distinct indices. Values may repeat inside a triplet if sufficient occurrences exist. Input non-null, empty allowed, full int domain in this practice, mutation allowed, output order irrelevant.

Approaches:
- Three nested loops: O(n³), with canonical triplet deduplication.
- Fix one value and use a suffix HashSet: expected O(n²), O(n) per-anchor working set, plus any global deduplication/result costs.
- Sort once and fix each distinct first value; search suffix with opposite ends. O(n²) worst-case time; no separate deduplication set needed. Sorting's O(n log n) cost is dominated. Without sorting or another invariant, pure endpoint movements cannot safely eliminate candidates. Frequency-map alternatives are possible but require multiplicity and uniqueness rules; do not claim hashing inherently cannot solve the problem.

The learner's preferred sorted scan:
1. Return empty for n<3. Sort in place. Return early if all strictly positive or all strictly negative.
2. For each i up to n-3, skip if i>0 and nums[i]==nums[i-1].
3. Set L=i+1, R=n-1; skip a repeated left value only when L>i+1.
4. Compute mathematical sum of three selected values. Negative → L++; positive → R--; zero → add triplet and L++.
5. Return all triplets; no output HashSet is required.

![3Sum anchor and distinct left values, two successful matches](assets/three-sum-duplicates.svg)

Dry run: sorted [-4,-1,-1,0,1,2]. Anchor -4: sum remains negative even with largest partner, no result. Anchor -1 at i=1: L=2, R=5 gives [-1,-1,2]. L=3 gives positive sum, R-- to index 4 gives [-1,0,1]. Next i=2 repeats the anchor and is skipped. Later anchors cannot yield a new match.

**Completeness of duplicate policy:** With a fixed anchor, smaller right values cannot rescue a sum that is already too small; larger left values cannot rescue a sum already too large for a discarded right endpoint. Each processed distinct left value is either matched once or proved impossible with the remaining right candidates. Previously eliminated right values cannot work with later equal or larger left values. Skipping repetitions of a processed left value therefore loses no distinct value triplet. A fixed (a,b) determines at most one c=-a-b, so moving only left after a match is sufficient. The first left value is allowed to equal the anchor: [-1,-1,2] needs this. Skipping repeated anchors is safe because the first occurrence has the broadest suffix and can realize every later repeated-anchor triplet. A triplet's sorted representation uniquely determines its anchor and second value.

A conventional variant moves both pointers after a match and skips duplicates on both sides. It is also correct; it may reduce comparisons on some distributions. The saved version intentionally preserves learner logic. Breaking the outer loop when nums[i]>0 is a valid optional improvement, not applied.

~~~java
long sum = (long) num1 + num2 + num3;
if (sum < 0) left++;
else if (sum > 0) right--;
else {
    response.add(List.of(num1, num2, num3));
    left++;
}
~~~

## 9. Arithmetic and Java API decisions

Java evaluates int+int in int before assignment to long. Cast the first operand before arithmetic. Addition associates left-to-right.

| Expression for int a,b,c | Safe for full int domain? |
|---|---|
| int sum=a+b+c | No |
| long sum=a+b+c | No |
| long sum=(long)(a+b+c) | No |
| long sum=a+b+(long)c | Not guaranteed |
| long sum=(long)a+b+c | Yes |
| long target=-(long)a | Yes |
| long target=(long)-a | No for MIN_VALUE |

Negating Integer.MIN_VALUE in int wraps to itself. The triple [MIN,MIN,0] mathematically sums to -4294967296 but int wraps to zero; [MAX,MAX,2] also wraps to zero. Full int-domain triple sums fit long (minimum -6442450944, maximum 6442450941). Direct long sum avoids separate target negation.

Relevant Java tools:
- Arrays.sort(int[]) mutates; when input is immutable by contract, use Arrays.copyOf or clone before sorting. Copy adds O(n) memory.
- Arrays.sort primitive vs object implementation and workspace differ; do not claim universal O(1) sorting auxiliary space. Check JDK/version and input assumptions for exact guarantees.
- Math.min/Math.max express bounds clearly; multiplication needs promotion before multiplication when overflow is possible.
- ArrayList<List<Integer>> is a mutable outer result; List.of creates immutable inner triplet lists and boxes int values. Use mutable lists if the API requires mutable entries.
- String.charAt accesses UTF-16 code units. StringBuilder.reverse on a copied String is an alternative, not O(1) auxiliary space.

3Sum O(n²) worst-case time, O(1) scan working storage plus actual sorting workspace, O(k) returned triplet storage (k can be O(n²)). Separate result memory from auxiliary space. A read-only input contract adds copy storage. Output-sensitive accounting is important for large result sets.

## 10. Test design — contract first, oracle second

| Problem | Representative cases | Expected |
|---|---|---|
| Remove Duplicates | [], [1,1], [1,2,3], [MIN,MIN,0,MAX,MAX] | k=0,1,3,3; verify prefix |
| Move Zeroes | [], [0], [0,0,1], [2,0,2,0,1,2] | [], [0], [1,0,0], [2,2,1,2,0,0] |
| Container | [], [1], [10,10,10], [0,10,10,0] | 0,0,20,10 |
| Container | [1,0,2,0,3,0,0,4], [MAX,MAX] | 10, MAX |
| Palindrome | empty, A, ABBA, AB, MADAM | true,true,true,false,true |
| 3Sum | [0,0,0,0], [0,0,1], [-1,-1,2,2] | [[0,0,0]], [], [[-1,-1,2]] |
| 3Sum | [MIN,5,MAX,3,-1,1,0] | [[MIN,1,MAX],[-1,0,1]] |
| 3Sum | [8,9,1,-5,-4,-3,-9] | [[-9,1,8],[-5,-4,9],[-5,-3,8]] |
| 3Sum | [MIN,MIN,0], [MAX,MAX,2] | [], [] |

MIN/MAX mean Integer.MIN_VALUE/Integer.MAX_VALUE. Null is excluded by the live practice contracts. Verify whole mutated array for Move Zeroes; prefix and k for Remove Duplicates; input unchanged for Container. For 3Sum verify each triplet is drawn from the input with valid multiplicity, mathematical sum, uniqueness, and completeness against a cubic oracle. Do not merely compare sets and overlook duplicate output rows.

An earlier mentor review incorrectly included a triplet with 7, a value absent from the learner's fifth 3Sum case. That was corrected: the learner's three triplets are exactly the answer. The new harness independently checks each manual expected fixture against a brute-force oracle before evaluating the optimized solution. It also enumerates all arrays of lengths 0–7 over {-2,-1,0,1,2}, and lengths 0–5 over {MIN,MIN+1,-1,0,1,MAX-1,MAX}.

## 11. Performance and Principal/Architect follow-ups

Algorithmic improvement (quadratic to linear, cubic to quadratic) is usually more consequential than eliminating a self-write. Separate source-level operation counts from observed CPU behavior. Branch prediction, store buffers, cache locality, dirty lines, JIT optimizations and input distribution affect runtime. An extra branch is not always cheaper or more expensive than a store. Benchmark with JMH and representative sizes/distributions when performance matters; ensure mutable test inputs are reset outside measured work or the benchmark changes its own workload.

For a read-only API choose a copy or different representation; never silently mutate. For extremely large arrays consider memory budgets, boxing and result cardinality. For streaming inputs, opposite-end scans need access to both ends; not every array algorithm transfers to a stream. A stable in-place partition for arbitrary predicates may need a different algorithm if the rejected items themselves must also preserve identity/order; Move Zeroes is special because all rejected values are identical. For parallel writes, do not assume the sequential invariant survives unsynchronized partitioning.

~~~mermaid
flowchart LR
    A["Clarify contract"] --> B["State invariant"]
    B --> C["Prove movement"]
    C --> D["Check boundaries and arithmetic"]
    D --> E["Run oracle and edge tests"]
    E --> F["Explain time, memory and trade-offs"]
~~~

## 12. Common mistakes

| Mistake | Correction |
|---|---|
| Move a pointer on unsorted pair sums as if sorted | Establish monotonic ordering or a separate valid bound |
| Compare write index and read index without defining write | Last accepted index and next free position have different initialization/return rules |
| Treat duplicate removal as shrinking a Java array | Return prefix length; suffix is unspecified |
| Clear a self-moved non-zero element | Clear only when source and destination differ |
| Advance write only on physical movement | Every accepted element advances write |
| Move the taller container wall without a proof | Shorter wall is bounded by current width and height |
| Calculate area from taller height or number of walls | Use min height and index difference |
| Skip first left in 3Sum because it equals anchor | Allow repeated values at distinct indices |
| Negate MIN or cast after adding | Promote before arithmetic |
| Count output memory as O(1) | Include actual number of triplets |
| Trust a manually guessed expected result | Verify with an independent oracle |
| Equate LeetCode acceptance with arbitrary contracts | Validate extended contract separately |

## 13. Solved Practice Questions

Only real committed live-session code is listed. Links point to standalone Java implementations and separate mentor-authored test harnesses.

| Problem | Pattern | Java solution | Tests | Solving mode |
|---|---|---|---|---|
| LC 26 Remove Duplicates from Sorted Array | Stable compaction | [Solution](../../../PracticeCodes/Problems/RemoveDuplicatesFromSortedArray.java) | [Tests](../../../PracticeCodes/Problems/RemoveDuplicatesFromSortedArrayTest.java) | Independent implementation after teaching; minor initialization refinement |
| LC 283 Move Zeroes | Stable partitioning | [Solution](../../../PracticeCodes/Problems/MoveZeroes.java) | [Tests](../../../PracticeCodes/Problems/MoveZeroesTest.java) | Independent two-pass; hint-assisted single-pass |
| LC 11 Container With Most Water | Geometric bound | [Solution](../../../PracticeCodes/Problems/ContainerWithMostWater.java) | [Tests](../../../PracticeCodes/Problems/ContainerWithMostWaterTest.java) | Learner-written; proof discussion and tie follow-up |
| LC 15 3Sum | Sorted anchor + two pointers | [Solution](../../../PracticeCodes/Problems/ThreeSum.java) | [Tests](../../../PracticeCodes/Problems/ThreeSumTest.java) | Learner-written; mentor-assisted overflow correction |

Historical regression counts from Daily Log (not new executions in this completion): Remove Duplicates 6,445; Move Zeroes 97,668 input cases / 195,336 implementation checks; Container 97,670. **Newly executed at completion:** 3Sum JDK 21, 117,279 deterministic checks = 15 targeted + 97,656 normal-range + 19,608 boundary-domain arrays. Published 3Sum source and harness hashes match tested local files. Run the harnesses from PracticeCodes/Problems using javac and java as documented in each source. The basic palindrome explanation is conceptual evidence, not an additional committed solution.

## 14. Additional LeetCode Practice — optional revision

These are existing Essential 100 tracker entries, not new homework assignments. The official problem URLs below are the existing tracked links. The separate repository's solved Contents and TODO can differ; no statuses are changed here. Use the [existing practice tracker](https://github.com/Nishant94anand/leetcode/blob/main/LeetCodeQuestions/LeetCode_TODO.md).

| Problem | Why | Official link | Status in this lesson |
|---|---|---|---|
| Valid Palindrome | Skip punctuation, case-insensitive comparison | [LC 125](https://leetcode.com/problems/valid-palindrome/) | Revisit; separate repository has a solution entry; not fresh live code |
| Valid Palindrome II | One allowed deletion and branching at a mismatch | [Problem](https://leetcode.com/problems/valid-palindrome-ii/) | Existing tracked item; optional |
| 3Sum Closest | Closest-value objective and safe pointer movement | [Problem](https://leetcode.com/problems/3sum-closest/) | Existing tracked item; optional |
| Sort Colors | In-place partitioning with three regions | [Problem](https://leetcode.com/problems/sort-colors/) | Existing tracked item; optional |

## 15. Revision questions (attempt before opening answers)

1. Prove why R-- is safe when a sorted pair sum exceeds the target.
2. Why is sorting not required for Container With Most Water?
3. State the read/write invariant for next-free and last-accepted conventions.
4. Why does Move Zeroes require a suffix guarantee but Remove Duplicates does not?
5. Why does the single-pass Move Zeroes code need to guard clearing read?
6. Can both container pointers move on equal height? Why?
7. Why does a one-sided duplicate skip suffice in the saved 3Sum?
8. Why does long sum=a+b+c still overflow for int operands?
9. What is the impact of immutable input and original-index requirements?
10. How do you compare two valid in-place implementations with equal Big-O?
11. Why does exact palindrome checking need at most floor(n/2) pair comparisons?
12. What is 3Sum's working versus result space?

<details>
<summary>Concept answer key</summary>

1. Every remaining partner of R is >=a[L]; even the smallest pair is too large. The symmetric argument removes L if too small.
2. Keeping the shorter endpoint caps effective height; inward movement reduces width. The current area dominates all other remaining pairs with that endpoint.
3. Next-free: [0,write) valid, write<=read. Last-accepted: [0,write] valid once the first element is accepted; unique count=write+1. Neither overwrites unread input.
4. Remove Duplicates returns a logical length and only prefix matters. Move Zeroes transforms the whole array and all rejected values must be zeroes at the end.
5. If read==write, clearing read would destroy the accepted element. Acceptance advances write regardless of physical movement.
6. Both equal endpoints are limiting heights; the narrower pair with either cannot exceed the recorded area.
7. The sorted anchor and left value uniquely determine a third value. A left value is processed fully before skipping repeats, and discarded right values cannot become useful for a nondecreasing left value. Skip only repeated processed values, not the first candidate equal to the anchor.
8. Java evaluates int additions first. Cast the first operand before addition; a long destination cannot recover overflowed bits.
9. Copying adds O(n) space; original indices need representation such as value-index records. For unsorted immutable one-pair search, a one-pass HashMap is generally the simpler expected-linear choice.
10. Count operations for understanding but use representative benchmarks to establish runtime. Preserve correctness, simplicity, and API semantics.
11. Each successful comparison removes two positions; the middle character in odd-length strings compares with itself trivially.
12. O(1) pointer working state plus actual sorting workspace (and copy if required); O(k) returned entries, worst-case O(n²).

</details>

## 16. Interview recall sheet

**Recognize:** sorted pair / symmetry / endpoint bound → opposite ends; stable filtering → read/write; unique triples → sorted anchor + opposite ends.

**Explain:** what each pointer means → invariant → why movement is safe → termination → Java contract → test edge cases → time, space, trade-offs.

**Complexity:** one monotone scan O(n)/O(1); 3Sum O(n²) worst case plus sort workspace/output; hashing expected O(1) per bounded-key operation, not guaranteed universally.

**Avoid:** same-index reuse, premature duplicate skip, wrong write initialization, self-clearing, input mutation without permission, int overflow, fake expected outputs.

## 17. Completion assessment and next checkpoint

Learner explicitly approved full chapter completion, including saving corrected 3Sum, notes and assets, on 2026-11-30.

Demonstrated: independent read/write implementations, stable partitioning transfer, correct container endpoint reasoning, conceptual palindrome explanation, learner-written unique 3Sum scan, willingness to compare alternatives and design tests. Mentor assistance: single-pass Move Zeroes variation, formal proofs, test fixtures and 3Sum long arithmetic. No independent timed mock or mastery rating has been established. Priority revision: verify expected outputs against an oracle and independently recognize safe arithmetic and elimination invariants under changed constraints.

**Outcome:** syllabus coverage and practical evidence support a completed learning/documentation milestone. Next chapter: **[DSA-1.03 — Sliding Window](../../../Curriculum/SYLLABUS.md#sliding-window-dsa-103)**, beginning with fixed-size running-sum windows, then variable-length expand/shrink invariants and failure cases.

**Tracker caveat:** ProgressTracker/PROGRESS.md does not exist; completion is reflected in this note, Contents and Daily Log. No separate rating or tracker is fabricated.

### Original visual assets

Four original, editable SVGs in [assets](assets/) accompany this note: sorted-pair elimination, read/write compaction, container bound, 3Sum duplicate handling. The diagrams are original study material, not reproduced problem illustrations.
