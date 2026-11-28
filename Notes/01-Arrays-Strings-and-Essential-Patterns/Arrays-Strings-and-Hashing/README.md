# DSA-1.01 — Arrays, Strings and Hashing

> **Phase:** 1 — Arrays, Strings and Essential Patterns  
> **Status:** **COMPLETED** — learner explicitly authorized full chapter completion on **2026-11-28**  
> **Language:** Java (JDK 21 used for published regression checks)  
> **Prerequisites:** [Algorithmic Thinking and Complexity](../../00-Foundations/Algorithmic-Thinking-and-Complexity/README.md), [Java for DSA Interviews](../../00-Foundations/Java-for-DSA-Interviews/README.md), [Correctness, Testing and Interview Coding](../../00-Foundations/Correctness-Testing-and-Interview-Coding/README.md)  
> **Scope:** Interview-ready array and string processing; hash sets and maps; index lookup; frequencies; anagram grouping; sorting versus hashing; input-mutation and Java API contracts; practical principal-level follow-ups.

**Navigation:** [Canonical syllabus](../../../Curriculum/SYLLABUS.md#arrays-strings-and-hashing-dsa-101) · [Chapter index](../../../ProgressTracker/CONTENTS.md) · [Learning history](../../../ProgressTracker/DAILY_LOG.md) · [Supplementary LeetCode practice tracker](https://github.com/Nishant94anand/leetcode/blob/main/LeetCodeQuestions/LeetCode_TODO.md)

**How to read:** First understand Sections 1–9; then study the Java reference and edge-case matrix; use the interview recall and self-check at the end. Notes deliberately contain **more reference detail than was individually tested live**. Successful completion records a well-reviewed lesson, not a guaranteed independent timed interview performance.

---

## 1. Why arrays, strings, and hashing are foundational

A market shop can receive a daily stream of purchases: an array gives indexed event access; a set answers whether a product appeared; a frequency map counts how often a product appears; a value-to-index map remembers where something was first seen. These are **different questions**, even if all use the same input array.

| Needed operation | Representation to consider | Typical cost |
|---|---|---|
| Read / update item at known position | Array | O(1) |
| Scan all items | Array/string traversal | O(n) |
| Have we seen value x? | HashSet | Expected O(1) per query |
| Where did we see x? | HashMap from value to index | Expected O(1) per query |
| How many times did x appear? | Frequency array / HashMap | O(1) indexed count, or expected O(1) map update |
| Group equivalent items | HashMap from canonical key to List | Expected O(1) grouping lookup per item, excluding key construction |
| Need sorted values / ordered output | Sorting or ordered collection | Sorting O(n log n); sorted map typically O(log n) operations |

**First interview question:** what information must survive? A set forgets multiplicity and indices; a frequency table forgets original positions; a sorted copy changes positional correspondence; a map to indices retains positions.

### Pattern-selection flow

~~~mermaid
flowchart TD
 A["Given an array or string"] --> B{"What must the answer remember?"}
 B -- "Original positions" --> C["Value → index HashMap"]
 B -- "Only membership" --> D["HashSet / boolean array"]
 B -- "How many occurrences" --> E{"Small known character/value domain?"}
 E -- Yes --> F["Primitive frequency array"]
 E -- No --> G["HashMap<Value, Integer>"]
 B -- "Group by equivalence" --> H["Canonical key → List"]
 B -- "Sorted order / comparison" --> I["Sort a copy, or choose ordered structure"]
~~~

This is a first-pass decision, not a blanket guarantee that hashing always beats sorting. Constraints, determinism, hash-key size and allowed mutation affect the choice.

---

## 2. Arrays: indexing, scanning, aliasing, and copying

An array stores a fixed number of elements, with **zero-based indexing**. For an <code>int[] nums</code> of length n, legal positions are 0 through n−1; <code>nums[i]</code> is O(1). A full traversal takes O(n). Primitive values are stored directly in primitive arrays; an array of objects stores references.

~~~java
int[] nums = {7, 2, 9};
int first = nums[0];          // 7
nums[1] = 5;                  // modifies original array
int[] alias = nums;           // NOT an independent copy
alias[0] = 3;                 // nums[0] is now 3
int[] copy = nums.clone();    // new array, O(n) copy
Arrays.sort(copy);            // sorts the copy; preserves nums
~~~

### Mutating versus preserving caller input

![Illustration of Java array mutation, clone, and String character copies](assets/java-mutation-and-copies.svg)

- <code>Arrays.sort(nums)</code> modifies the provided array. If the problem forbids input changes, clone first. For primitive arrays, <code>clone()</code> produces an independent element copy.
- <code>Arrays.copyOf(nums, nums.length)</code> also creates a new array; changing the returned array does not mutate <code>nums</code>.
- An object-array clone is **shallow**: references to mutable objects are shared.
- Swaps and two-pointer writes can achieve O(1) auxiliary space when in-place mutation is allowed; shifting an element may cost O(n).
- <code>Arrays.equals(a,b)</code> checks array contents; <code>a == b</code> checks reference identity.
- Java arrays have fixed <code>length</code> (a field). <code>String.length()</code> is a method and <code>List.size()</code> is a method.

### ArrayList is not the same as an array

An <code>ArrayList<T></code> is a dynamically resized array-backed list. <code>get(i)</code> is O(1); adding at the end is **amortized** O(1); insertion or removal from the front/middle shifts elements O(n). It cannot store primitive <code>int</code> elements without boxing to <code>Integer</code>. <code>List<Integer></code> has reference/boxing overhead, especially in large data-heavy loops.

### Index versus value is a contract choice

For Two Sum, the answer needs **original indices**, not merely values. Sorting the input values may enable two pointers, but destroys direct correspondence to the original positions unless pairs of (value, original index) are maintained. Hashing values to prior indices solves that requirement directly.

---

## 3. Strings and character representations in Java

A Java <code>String</code> is immutable. Constructing a modified result creates another string; repeated <code>result = result + character</code> in a growing loop can cause repeated copying and may lead to O(n²) total work. A <code>StringBuilder</code> supports efficient sequential appends; <code>toString()</code> produces a separate immutable string.

~~~java
String word = "eat";
int m = word.length();
char first = word.charAt(0);
char[] chars = word.toCharArray();    // allocates an O(m) char[] copy
Arrays.sort(chars);                  // word itself remains unchanged
String sortedKey = new String(chars);

StringBuilder sb = new StringBuilder();
sb.append('a').append(1).append('#');
String key = sb.toString();          // "a1#"
~~~

**Important Java detail:** <code>String.length()</code> and <code>charAt(i)</code> operate in **UTF-16 code units**, not necessarily user-perceived characters. For the lowercase ASCII contract of our two anagram exercises, each character is exactly one <code>char</code> and <code>ch - 'a'</code> is a safe index from 0 to 25.

For arbitrary Unicode, refer to Section 12: code points may require <code>codePoints()</code>, and human-perceived grapheme clusters/normalization are separate semantic questions.

### Array and string cost reference

| Operation | Cost | Gotcha |
|---|---|---|
| <code>arr[i]</code>, <code>s.charAt(i)</code> | O(1) | UTF-16 unit, not guaranteed one Unicode character |
| <code>arr.clone()</code> / <code>Arrays.copyOf</code> | O(n) time/space | Object arrays make shallow copies |
| <code>Arrays.sort(int[])</code> | O(n log n) | Mutates the array |
| <code>s.toCharArray()</code> | O(m) time/space | Allocates each call |
| <code>new String(char[])</code> | O(m) | New String representation |
| <code>StringBuilder.append</code> | Amortized O(1) per character; numeric conversion proportional to digits | Builder may resize backing storage |
| <code>sb.toString()</code> | O(k) for k-character result | New immutable result; avoid unnecessary repetition |
| <code>s.equals(t)</code> | Up to O(m) | Content equality, not <code>==</code> |

---

## 4. HashSet and HashMap: what hashing actually promises

A hash map associates a **key** with a **value**. A hash set tracks keys only. Both normally provide expected O(1) membership or lookup **once key-hashing and equality costs are included**; worst cases and collisions matter. Java <code>HashMap</code> has no guaranteed iteration order. Neither class is inherently thread-safe.

| Need | Java declaration | Typical operation |
|---|---|---|
| Membership | <code>Set<Integer> seen = new HashSet&lt;&gt;();</code> | <code>seen.add(x)</code>, <code>seen.contains(x)</code> |
| Value to original index | <code>Map<Integer,Integer> index = new HashMap&lt;&gt;();</code> | <code>index.get(x)</code>, <code>index.put(x,i)</code> |
| Value to count | <code>Map<Character,Integer> freq = new HashMap&lt;&gt;();</code> | <code>freq.merge(ch,1,Integer::sum)</code> |
| Signature to group | <code>Map<String,List<String>> groups = new HashMap&lt;&gt;();</code> | <code>groups.computeIfAbsent(k, x -&gt; new ArrayList&lt;&gt;()).add(word)</code> |

### Key correctness and equality

A hash key requires stable <code>hashCode()</code> and content-sensitive <code>equals()</code>. If two keys are equal, they must have the same hash. A mutable object whose key fields change **after insertion** can make the entry effectively unfindable.

- <code>String</code> is immutable and implements value-based equality/hash: excellent group key.
- <code>int[]</code> does **not** override object equality for contents. Two distinct arrays with the same 26 counts will not normally match as <code>HashMap<int[],...></code> keys. Convert to a canonical String or use a dedicated immutable key with proper equals/hash.
- <code>String.hashCode()</code> computation on a new nontrivial key takes time proportional to key length; modern Java caches computed hash state. Hence "HashMap access O(1)" does **not** eliminate constructing and hashing the string key.
- Keys can be stored in insertion order with <code>LinkedHashMap</code>; ordered-by-key iteration with <code>TreeMap</code> is different (typically O(log g) per map operation).
- <code>computeIfAbsent</code> simplifies group initialization; it is not automatically appropriate for recursive updates inside the same map-computation lambda.

### Membership, index, and frequency are not interchangeable

Consider <code>[4,4,7]</code>. A set becomes <code>{4,7}</code>, losing the fact that there are two 4s. A value-to-index map might retain only one of the two positions if repeated updates overwrite the prior index. A count array/map preserves multiplicity but cannot return the two original indices by itself. Choose the structure for the **requested output**, not just for asymptotic speed.

---

## 5. Pattern A — Complement lookup: Two Sum

**Contract used during this chapter:** Given non-null <code>int[] nums</code> and an <code>int target</code>, return indices of any **two distinct** elements whose *mathematical* sum equals the target, or an empty array when none exist. Preserve input. Full signed 32-bit values are permitted. This is a strengthened exercise contract; use the actual online-judge guarantees when coding its original version.

### Baseline and optimized idea

- **Brute force:** for every <code>i</code>, test every <code>j &gt; i</code>. Time O(n²), auxiliary O(1).
- **Sorting + two pointers:** O(n log n), with the added requirement to recover original indices. Sorting a copy or retaining index-value pairs avoids mutation.
- **Single-pass HashMap:** for each current value <code>x</code> at index i, look for <code>target - x</code> **among earlier values**, then store <code>x → i</code>. Expected O(n) time and O(n) auxiliary space.

![Indexed Two Sum dry-run with complement search and HashMap invariant](assets/two-sum-complement-timeline.svg)

### Dry-run

| i | Value | Required complement | Map before lookup | Decision |
|---:|---:|---:|---|---|
| 0 | 2 | 7 | {} | Missing; insert 2 → 0 |
| 1 | 7 | 2 | {2 → 0} | Found; return indices 0 and 1 |

The map invariant is: **at the beginning of iteration i, map entries identify occurrences from indices strictly below i**. Lookup **before** insertion ensures the same element is never paired with itself. For <code>[3,3]</code>, target 6, the first 3 is inserted at index 0; the second finds it at index 1. Using a HashSet alone would not preserve the needed index.

### Why the algorithm is correct

If a pair (j,i) exists with j &lt; i, when the later element i is processed, the earlier value has already been observed. Hash lookup for its required complement finds an earlier matching index, unless another earlier occurrence of the same value replaced the stored index; that replacement is **also** a valid earlier occurrence. If a match is returned, its indices are distinct due to lookup-first, and its values satisfy the sum contract. If the scan ends without a hit, there was no pair of earlier/later indices satisfying the contract.

### Java integer arithmetic: the targeted deep dive

Java <code>int</code> subtraction **wraps** on overflow. Without guarding, <code>target - num</code> may be a different int than the mathematical complement. For example, with nums <code>[Integer.MAX_VALUE, 1]</code> and target <code>Integer.MIN_VALUE</code>, ordinary int addition wraps into a false match.

**Simple robust variation:**

~~~java
long complement = (long) target - num;
if (complement >= Integer.MIN_VALUE && complement <= Integer.MAX_VALUE) {
    Integer prior = seen.get((int) complement);
    if (prior != null) {
        // return distinct indices
    }
}
~~~

**Learner's published int-only method:** check before subtracting. Underflow when <code>num &gt; 0</code> and <code>target &lt; Integer.MIN_VALUE + num</code>; overflow when <code>num &lt; 0</code> and <code>target &gt; Integer.MAX_VALUE + num</code>. The guard-side additions are safe because the respective num sign restricts them to the integer range.

~~~java
boolean underflow = num > 0 && target < Integer.MIN_VALUE + num;
boolean overflow = num < 0 && target > Integer.MAX_VALUE + num;
if (!underflow && !overflow) {
    int complement = target - num;  // now safe
    // lookup; if absent, record the current value and original index
}
~~~

**Subtle proof about skipping insertion:** If the mathematical complement of a particular current int value is outside the int range, **no other int can pair with this value for the fixed target**. Thus the learner's implementation may safely skip storing that value entirely. It is **not** necessary to insert it for possible later partners. Earlier discussion briefly suggested otherwise; this is the correct argument.

### Original practice, tests, and complexity

- [TwoSum.java — reviewed learner solution](../../../PracticeCodes/Problems/TwoSum.java) preserves the actual int-only guard algorithm.
- [TwoSumTest.java — mentor-authored regression/oracle checks](../../../PracticeCodes/Problems/TwoSumTest.java).
- **Expected time:** O(n), assuming ordinary expected-cost HashMap operations; **auxiliary memory:** O(n) for indexed values.
- Test empty input, duplicates <code>[3,3]</code>, no solution, negative numbers, negative target, integer MIN/MAX, and preservation of the caller array.

---

## 6. Pattern B — Frequency counting: Valid Anagram

Two words are anagrams **iff** every character occurs the same number of times, under the specified character domain and equality semantics. Character **set** equality is not sufficient: <code>"aab"</code> and <code>"abb"</code> contain the same distinct letters but have different counts.

For lowercase English letters, map character to index using <code>ch - 'a'</code> and store 26 counters.

~~~java
int[] difference = new int[26];
for (int i = 0; i < s.length(); i++) {
    difference[s.charAt(i) - 'a']++;
    difference[t.charAt(i) - 'a']--;
}
// Anagrams exactly when every difference slot is zero.
~~~

First reject unequal lengths: it is a necessary condition and avoids scanning impossible cases.

### Correctness invariant and dry-run

After processing the first i character positions of **each** word, for every letter c:

**difference[c] = occurrences of c in the processed prefix of s − occurrences of c in the processed prefix of t.**

For <code>s="aab"</code>, <code>t="aba"</code>:

| Position processed | s char | t char | Difference (a,b) |
|---:|---|---|---|
| Initially | — | — | (0,0) |
| 0 | a | a | (0,0) |
| 1 | a | b | (+1,−1) |
| 2 | b | a | (0,0) |

All 26 counters zero at the end → every letter count agrees. Any nonzero count → not anagrams.

**Time:** O(m+26) = O(m) for equal-length words; **auxiliary space:** O(26) = O(1). Input Strings are immutable.

### Alternative designs

- **Sort both copied character arrays:** O(m log m) time and O(m) additional storage for the copies. Useful when character domain is broad or simplicity dominates.
- **HashMap<Character,Integer> or Map<Integer,Integer>:** count any relevant character domain rather than hard-coding 26; map entry and boxing overhead are greater.
- **Boolean array / HashSet:** only tracks existence, not multiplicity; incorrect for general anagrams.

**Saved evidence:** [ValidAnagram.java](../../../PracticeCodes/Problems/ValidAnagram.java) · [ValidAnagramTest.java](../../../PracticeCodes/Problems/ValidAnagramTest.java). The learner independently wrote the signed-counter method and supplied eight meaningful tests.

---

## 7. Pattern C — Canonical signatures: Group Anagrams

Grouping requires a representation that is **identical for equivalent words and distinct for non-equivalent words**. A canonical signature is a deterministic identifier for the character-frequency multiset. Store it as the key of a map whose value is a list of original strings.

![Original diagram showing words grouped by their sparse frequency signatures](assets/anagram-signature-groups.svg)

### Canonical key strategies

| Strategy | Example for "eat" | Per-word work | Trade-off |
|---|---|---|---|
| Sorted characters | <code>"aet"</code> | O(m log m) sort + O(m) copy | Broad domain, straightforward, more sorting |
| Dense 26-counter serialization | <code>"1#0#0#0#1#...#1#"</code> | O(m+26+key length) | Simple invariant; emits many zeros |
| **Sparse 26-counter serialization** (learner's approach) | <code>"a1#e1#t1#"</code> | O(m+26+key length) | Short keys for few distinct letters; slightly more format logic |

For sparse keys, scan frequencies in **alphabetical order** and include each nonzero character with its integer count and separator. Thus <code>"eat"</code>, <code>"tea"</code>, <code>"ate"</code> all yield <code>"a1#e1#t1#"</code>. <code>"aab"</code> yields <code>"a2#b1#"</code>, distinct from <code>"abb"</code> → <code>"a1#b2#"</code>.

**Encoding correctness:** naive bare count concatenation may collide: counts [1,11,...] and [11,1,...] can create the same digits when boundaries are omitted. Letter-count pairs scanned in fixed order avoid this; the learner's <code>#</code> delimiters make boundaries especially readable. Under an exclusively lowercase-letter plus decimal-digit alphabet, letters already delimit counts, so separators are not mathematically mandatory—but retaining them is clear and safe.

**Empty-string case:** the all-zero frequency vector produces the empty key <code>""</code>; every empty input string joins the same group. Duplicate input strings remain duplicate entries in their group.

### Group-building flow

~~~mermaid
flowchart TD
 A["Read next input word"] --> B["Build 26-entry frequency array"]
 B --> C["Scan a..z in fixed order"]
 C --> D["Append only nonzero letter + count + delimiter"]
 D --> E{"Signature already a key?"}
 E -- Yes --> F["Append word to existing list"]
 E -- No --> G["Create list, append word"]
 F --> H{"More words?"}
 G --> H
 H -- Yes --> A
 H -- No --> I["Return lists of groups"]
~~~

### Java map idiom

~~~java
Map<String, List<String>> groups = new HashMap<>();
for (String word : strs) {
    String signature = /* deterministic frequency-based key */;
    groups.computeIfAbsent(signature, k -> new ArrayList<>()).add(word);
}
return new ArrayList<>(groups.values());
~~~

This code is **illustrative API usage**, not a replacement for the learner-written solution. The actual submitted version uses three helper methods and an explicit loop to copy map values into the result. Both return a **new outer list**, whose elements reference existing inner lists (a **shallow collection copy**, not deep copies).

### Complexity: an important distinction

Let n be the number of words, m the maximum word length, L the sum of all word lengths, and K the total number of serialized signature characters.

- **Frequency counting:** O(L).
- **Scanning frequency slots:** O(26n).
- **Building and hashing keys:** O(K) expected total; hash and equality are not free for strings.
- **Grouping map/list operations:** expected O(n), apart from key creation/comparison.
- **Total expected time:** O(L + 26n + K); commonly summarized as O(n(m+26)), often O(nm) when m≥1 under fixed alphabet/input limits.
- **Stored signatures + result references:** O(K + n); with fixed bounded word length, this is O(n), excluding the actual input string contents.
- **Transient work buffers:** one 26-entry count array and a builder, **plus O(m) additional char[] in the learner's <code>str.toCharArray()</code> implementation**. Overall peak memory is more accurately O(n + K + m) when counting this transient copy; replacing that loop with <code>charAt(i)</code> avoids the O(m) temporary array.
- For unbounded word lengths, decimal counts add at most O(log(m+1)) digits each. One word's key has at most 26 letter-count entries; K = O(n log(m+1)) with a fixed alphabet. Input strings and returned word references are accounted for separately.

**Do not claim that "sparse key" always beats "dense key":** a one-letter 100-character word uses compact <code>"a100#"</code> while a word containing all 26 letters needs 26 letter tags. The deciding property is **number of distinct letters and lengths of their counts**, not just total word length.

**Saved evidence:** [GroupAnagrams.java](../../../PracticeCodes/Problems/GroupAnagrams.java) · [GroupAnagramsTest.java](../../../PracticeCodes/Problems/GroupAnagramsTest.java). The learner chose and implemented sparse signatures; the mentor helped discuss representation guarantees and API trade-offs.

---

## 8. Java API reference — practical choices and pitfalls

| API | Use | Complexity / important behavior |
|---|---|---|
| <code>Map.put(k,v)</code> | Store/replace entry | Expected O(1) for typical hash key; overwrites same key |
| <code>Map.get(k)</code> | Retrieve value | Returns null when absent; also null for a present key mapped to null |
| <code>Map.containsKey(k)</code> | Check key existence | Useful to disambiguate nullable map values |
| <code>Map.getOrDefault(k,0)</code> | Read missing count as zero | No insertion performed |
| <code>Map.merge(k,1,Integer::sum)</code> | Increment frequency | Boxing and callback overhead compared with primitive array |
| <code>Map.computeIfAbsent(k, factory)</code> | Create list on first key use | Factory runs when key lacks a non-null value; do not put unrelated mutations of the same map inside factory |
| <code>Map.values()</code> | View all groups | Backed by map; iteration order not guaranteed for HashMap |
| <code>new ArrayList&lt;&gt;(map.values())</code> | Materialize outer return list | O(g) copying of g list references, **not** inner list copies |
| <code>Set.add(x)</code> | Insert distinct value | Returns false if already present |
| <code>Set.contains(x)</code> | Test membership | Does not give index/count |
| <code>Arrays.sort(arr)</code> | Sort ascending in place | Mutation! copy before sorting when necessary |
| <code>Arrays.equals(a,b)</code> | Compare array contents | Primitive array element equality; unlike <code>a == b</code> |
| <code>Arrays.toString(freq)</code> | Easy unambiguous signature string | Includes brackets/commas/spaces, not minimal key; O(26 + digits) |
| <code>String.charAt(i)</code> | Read UTF-16 unit without array allocation | Fast for ASCII contracts |
| <code>String.toCharArray()</code> | Mutable char copy | O(m) allocation; avoid when only counting |
| <code>StringBuilder.append(...)</code> | Incrementally build signature | Mutable builder, convert to String for immutable map key |
| <code>HashMap</code> | Expected fast un-ordered lookup | No stable iteration ordering contract |
| <code>LinkedHashMap</code> | Preserve first-key encounter order | Typically similar expected hash costs with extra links |
| <code>TreeMap</code> | Sort groups by signature key | O(log g) operations and comparator ordering, not insertion order |

### A code-quality review example

Two common count-map variants:

~~~java
freq.put(ch, freq.getOrDefault(ch, 0) + 1);
// or:
freq.merge(ch, 1, Integer::sum);
~~~

For a fixed lowercase alphabet, prefer an <code>int[26]</code> when counts alone are needed: no per-character key objects, map nodes, or boxing. For unpredictable character domains, use a map despite overhead.

### HashMap answer-order concerns

A typical interview answer to “must groups preserve their first appearance?” is: **switch to LinkedHashMap** and keep inserting groups in encounter order. To require each group internally sorted, sort each list (with added cost). To sort groups by an externally defined category, sort the outer result by a comparator. HashMap's accidental iteration order on a particular JDK/input is **not** a contract.

---

## 9. Correctness and complexity comparison at a glance

| Problem/pattern | Core invariant | Expected time | Auxiliary memory |
|---|---|---|---|
| Linear array scan | All indices before i have been examined | O(n) | O(1) |
| Membership with HashSet | Seen set represents processed prefix | O(n) | O(u), u distinct values |
| Two Sum HashMap | Stored indices are strictly earlier than current i | O(n) | O(n) |
| Valid Anagram counters | Difference = prefix counts in s − prefix counts in t | O(m+26) | O(26) |
| Group Anagrams sparse signatures | Same key iff equal lowercase-letter frequencies | O(L + 26n + K) | O(n + K + m) in saved code, counting its temporary char[] |
| Sort-based anagram | Sorted character sequences equal iff multisets equal | O(m log m) | O(m) for copies |
| Sort-based group anagrams | Sorted word is group key | O(Σ |word| log |word|) | O(nm) upper-bound storage including keys/copies |

These are **typical / expected** hashing costs. Extreme collision distributions, expensive key comparisons and large output materialization can change observed runtime. In space analysis always specify whether returned answer references are included.

---

## 10. Test design: contract partitions, high-risk boundaries, independent oracle

The learner designed meaningful tests before code publication. A strong interview test set combines:

1. **Structural inputs:** empty array, empty string, singleton, many elements.
2. **Correct answer and negative:** target exists / no pair; anagram / not anagram; shared-group / unrelated-group.
3. **Duplicates and counts:** same numeric value twice; repeated identical words; identical character set but distinct frequencies.
4. **Ordering:** reordered anagram characters; shuffled input order; group-order independence.
5. **Boundaries:** signed int MIN/MAX; 100 repeated identical letters; all 26 lowercase letters.
6. **Mutation contract:** original numeric array and original string array remain unchanged.

### Representative test matrix

| Exercise | Input | Expected property | Bug caught |
|---|---|---|---|
| Two Sum | [3,3], target=6 | distinct pair indices | Looking up after insertion / same-index reuse |
| Two Sum | [1,2], target=9 | empty int[] | Returning default [0,0] |
| Two Sum | [-1,3], target=2 | valid pair | Wrong guard <code>complement &gt; target</code> |
| Two Sum | [MAX_INT,1], target=MIN_INT | no mathematical pair | int wrap-around false positive |
| Valid Anagram | "", "" | true | Mishandled empty inputs |
| Valid Anagram | "aab", "abb" | false | Set equality mistaken for frequency equality |
| Valid Anagram | "abc", "cba" | true | Incorrect position-sensitive equality |
| Group Anagrams | [] | [] | Empty outer return |
| Group Anagrams | ["", "", "a"] | empty words grouped, "a" separate | Empty signature |
| Group Anagrams | ["aab","abb","aba"] | two groups | Encoding / multiplicity collision |
| Group Anagrams | ["a" repeated 100, same word] | one group | Count formatting, long repetition |
| Group Anagrams | words in arbitrary order | identical groups regardless of outer order | Asserting raw HashMap iteration order |

**Oracle testing:** The saved Two Sum test uses an independent brute-force mathematical sum; Valid Anagram compares to sorted-character arrays; Group Anagrams compares to independently sorted-string keys. An oracle should be simpler and structurally different where possible, so it is less likely to reproduce the same mistake as the optimized algorithm.

### Tests actually published and recorded

| Solution | Test harness | Last recorded validation |
|---|---|---|
| [TwoSum.java](../../../PracticeCodes/Problems/TwoSum.java) | [TwoSumTest.java](../../../PracticeCodes/Problems/TwoSumTest.java) | 215,700 deterministic checks |
| [ValidAnagram.java](../../../PracticeCodes/Problems/ValidAnagram.java) | [ValidAnagramTest.java](../../../PracticeCodes/Problems/ValidAnagramTest.java) | 66,441 deterministic checks |
| [GroupAnagrams.java](../../../PracticeCodes/Problems/GroupAnagrams.java) | [GroupAnagramsTest.java](../../../PracticeCodes/Problems/GroupAnagramsTest.java) | 41,381 deterministic checks |

These are **mentor-authored test harnesses**, not a claim that the learner independently implemented the harness. Results were recorded at individual solution-publication checkpoints, not a performance benchmark.

From a shell in <code>PracticeCodes/Problems/</code> using JDK 21:

~~~bash
javac TwoSum.java TwoSumTest.java \
      ValidAnagram.java ValidAnagramTest.java \
      GroupAnagrams.java GroupAnagramsTest.java
java TwoSumTest
java ValidAnagramTest
java GroupAnagramsTest
~~~

---

## 11. Common mistakes, including observed learner corrections

**General mistakes**

- Treating HashSet membership as enough for an index-answer problem.
- Losing duplicates when a problem needs frequencies.
- Sorting caller's array without permission.
- Returning arbitrary uninitialized index arrays on no-answer cases.
- Assuming Java int subtraction is overflow-safe.
- Using a mutable or array-object reference as a content-key in HashMap.
- Assuming a HashMap iteration order is deterministic or insertion-sorted.
- Treating a String key's hashing cost as magically zero.
- Assuming a UTF-16 <code>char</code> equals every human-visible character.
- Creating <code>toCharArray()</code> copies when a read-only <code>charAt</code> traversal suffices.
- Building ambiguous concatenated count keys.

**Observed in this chapter, accurately attributed**

1. **Two Sum:** the learner corrected a preliminary no-match return of default two zeros to an empty array; later tried rejecting <code>complement &gt; target</code>, which fails for negative numbers. The final int-only upper/lower overflow guards were derived with mentor feedback and tested.
2. **Valid Anagram:** the learner independently wrote the optimal 26-slot signed-difference counting solution and supplied eight sound tests. A mentor-proposed <code>"aab"/"abb"</code> case strengthened frequency-versus-set coverage.
3. **Group Anagrams:** the learner independently proposed **sparse** signatures and wrote the multi-helper Java implementation. The submitted implementation was correct for lowercase strings; only a debug print was removed and the delimiter changed to primitive <code>char</code> at publication. The learner's deliberate byte-size optimization is useful, but not mandatory versus the simpler full-count key.

These are teaching observations, **not** claims of a fresh timed mock interview.

---

## 12. Principal/Architect follow-ups: change the requirements

### 12.1 Unicode is not "just a bigger int[26]"

With unrestricted Java String text, <code>charAt</code> exposes UTF-16 units. A character outside the Basic Multilingual Plane is encoded as a **surrogate pair**, so iterating chars may split a code point. If the contract asks for **Unicode code-point multiset** matching, iterate code points:

~~~java
Map<Integer, Integer> counts = new HashMap<>();
s.codePoints().forEach(cp -> counts.merge(cp, 1, Integer::sum));
t.codePoints().forEach(cp -> counts.merge(cp, -1, Integer::sum));
boolean same = counts.values().stream().allMatch(value -> value == 0);
~~~

This illustrative snippet assumes the contract specifies raw code-point equality. Code-point equality is **still not equivalent** to grapheme-cluster equality or linguistic equivalence. For example, an accented letter may appear as one precomposed code point or a base letter plus combining accent; decide whether normalization (e.g. <code>java.text.Normalizer</code>) is required. Case-folding and locale-aware comparison are further separate requirements.

**Engineering question:** define what “same characters” means *before* choosing a key representation.

### 12.2 Deterministic output

- Group order **unconstrained:** HashMap is fine; compare answers as multisets of groups.
- Groups ordered by **first encounter:** LinkedHashMap.
- Groups ordered by **signature:** TreeMap with documented comparator.
- Words inside groups required **lexicographically sorted:** sort each group and account for added time; current implementation preserves encounter order within groups, not alphabetical order.

### 12.3 Memory and allocation pressure

When grouping millions of short words, measure not only asymptotics but allocations from each word's <code>toCharArray()</code>, <code>int[26]</code>, <code>StringBuilder</code>, signature String, map entry and list growth. An indexed <code>charAt</code> pass avoids one copy. A dense primitive-key wrapper can reduce serialized key conversions but requires correct immutable equals/hash, which may be more complicated than it is worth. Optimize when actual constraints/measurements justify it.

### 12.4 Time-space and determinism trade-off

Hashing gives expected fast lookup but depends on key hashing/equality and collision distribution. Sorting makes order explicit at O(n log n) or O(m log m) cost and often simplifies comparison. Avoid saying "always use HashMap" without asking whether output order, memory limit, domain size or mutable input contracts change the decision.

### 12.5 Repeated queries or streaming

If many queries reuse the same data, preprocessing a membership/index/frequency structure once may be preferable to reconstructing it for each query. For streaming counts, update a map incrementally; for deletion, decrement/remove zero entries. A **fixed target** matters to the mathematical proof that a Two Sum value with out-of-int-range complement cannot ever pair with another int; changing the target later changes that reasoning.

---

## 13. Solved Practice Questions — verified committed Java

All three were **fresh solutions in this chapter**, distinct from older archival LeetCode code. Links below resolve to the actual Java source committed in the main DSA repository.

| Problem | Interview pattern | Java solution | Regression tests | Solving mode / attribution |
|---|---|---|---|---|
| LeetCode 1 — Two Sum | Complement lookup, value-to-index map, duplicates, overflow | [TwoSum.java](../../../PracticeCodes/Problems/TwoSum.java) | [TwoSumTest.java](../../../PracticeCodes/Problems/TwoSumTest.java) | Learner-written, **hint-assisted** for edge contracts and int bounds |
| LeetCode 242 — Valid Anagram | Fixed-domain frequency difference | [ValidAnagram.java](../../../PracticeCodes/Problems/ValidAnagram.java) | [ValidAnagramTest.java](../../../PracticeCodes/Problems/ValidAnagramTest.java) | Learner-written **independently** after teaching |
| LeetCode 49 — Group Anagrams | Canonical sparse signature and HashMap grouping | [GroupAnagrams.java](../../../PracticeCodes/Problems/GroupAnagrams.java) | [GroupAnagramsTest.java](../../../PracticeCodes/Problems/GroupAnagramsTest.java) | Learner-led design and code with mentor teaching/review |

**Important attribution:** the tests were composed by the mentor based on the learner's proposed cases and added adversarial/oracle cases. The Java implementations are genuinely learner-authored. Independent performance under timed interview constraints is **not assessed**.

---

## 14. Additional LeetCode Practice — separate from solved work

Optional future work is tracked in the **existing** [Essential 100 + Additional Practice TODO](https://github.com/Nishant94anand/leetcode/blob/main/LeetCodeQuestions/LeetCode_TODO.md), rather than duplicating the canonical DSA lesson solutions. Entries below were checked against that TODO and archived [Contents](https://github.com/Nishant94anand/leetcode/blob/main/Contents.md). They are suggestions/revision candidates, not newly claimed completions or mandatory closure tasks.

| LeetCode problem | Why / progression | Official link | Current tracker / status |
|---|---|---|---|
| Contains Duplicate (217) | Lightweight HashSet membership refresher | [Official problem](https://leetcode.com/problems/contains-duplicate/) | Existing Essential 100 **✅**; optional revisit only |
| Longest Substring Without Repeating Characters (3) | HashSet/map + upcoming sliding window | [Official problem](https://leetcode.com/problems/longest-substring-without-repeating-characters/) | Existing Essential 100 **✅**; revisit in DSA-1.03 |
| Subarray Sum Equals K (560) | Frequency HashMap over prefix sums | [Official problem](https://leetcode.com/problems/subarray-sum-equals-k/) | Existing Essential 100 **⏳**; schedule for DSA-1.04 |
| Longest Repeating Character Replacement (424) | Frequency counts + variable sliding window | [Official problem](https://leetcode.com/problems/longest-repeating-character-replacement/) | Existing Essential 100 **⏳**; schedule for DSA-1.03 |

No *new* extra-homework question is assigned by this note, and no separate LeetCode status is changed. **Exercise-specific code should be published to the LeetCode repository only upon learner approval after an actual fresh attempt.**

---

## 15. Concept revision questions — attempt before viewing the answer key

**R1.** Why can't a HashSet alone solve Two Sum when original indices are required?  
**R2.** Why must the single-pass Two Sum algorithm look up before inserting? Use [3,3] and target 6.  
**R3.** Which exact invariant proves Valid Anagram's single signed counter array correct?  
**R4.** Why is equality of distinct-character sets weaker than equality of character frequencies?  
**R5.** Why is using an <code>int[]</code> directly as a HashMap key for anagram grouping unsafe?  
**R6.** How can two different frequency vectors collide under naive decimal count concatenation?  
**R7.** Does a sparse signature always consume less memory than a dense one? What determines its size?  
**R8.** How does <code>toCharArray()</code> affect peak auxiliary space in the saved Group Anagrams implementation?  
**R9.** If the product requires groups in first-appearance order, what changes?  
**R10.** If strings may contain emoji or accented letters, which contract questions must be asked?  
**R11.** Does expected O(1) HashMap lookup mean any newly constructed String key is O(1) to hash?  
**R12.** Under the strict mathematical Two Sum contract, why may the learner skip storing an int whose complement is outside the int range?

### Answer key (concept explanations, not unattempted coding solutions)

**R1.** A set stores values/membership only. To return two indices, we need an index associated with a complement or another structure retaining positions.

**R2.** Lookup-first guarantees the retrieved position is from an earlier iteration, so current i cannot equal prior index. In [3,3], first 3 is stored, second finds it; inserting first and matching the same current position would violate distinct-index semantics.

**R3.** After each synchronized prefix, each slot equals count in processed s prefix minus count in processed t prefix. The final zero vector is equivalent to equal full-string frequency vectors.

**R4.** The words "aab" and "abb" have identical sets {a,b}, but counts of a and b differ; they are not anagrams.

**R5.** Java arrays use identity-based equals/hash by default, so equal contents in independently allocated arrays are not equal map keys. Use an immutable canonical String or a correctly implemented immutable key class.

**R6.** Without boundaries, vectors [1,11,...] and [11,1,...] both start with "111...". Explicit letter tags and/or delimiters fix ambiguity, and deterministic ordering removes permutation differences.

**R7.** No. Key length depends on the count of distinct letters and digit lengths of their counts. A single repeated letter produces a very compact key; all 26 distinct letters add 26 labels, potentially exceeding a dense count serialization.

**R8.** <code>String.toCharArray()</code> allocates a char array of length m for a word, even though counting needs read access only; it contributes O(m) transient memory, distinct from O(n+K) stored groups and keys.

**R9.** Use a <code>LinkedHashMap</code> to preserve insertion order for group keys, or record the order explicitly. HashMap order cannot be relied upon.

**R10.** Clarify code units vs code points vs grapheme clusters, normalization, case sensitivity and locale. Java <code>charAt</code> exposes UTF-16 units; <code>codePoints()</code> addresses code-point iteration only, not normalization/graphemes.

**R11.** No. Hashing a new k-character String may require O(k) work; map operations are only expected constant time **conditional on key hashing/equality costs being bounded/considered**. Signature construction costs are additional.

**R12.** A fixed target requires partner = target − num in mathematical arithmetic. If that partner is outside the Java int domain, no possible future int can equal it. Commutativity makes any valid later pairing impossible, so skipping that current value is safe.

---

## 16. One-page interview recall sheet

**Start by clarifying:** domain (int range / lowercase ASCII / Unicode), duplicates, positions vs values, missing-answer behavior, input mutation, ordering, expected data sizes.

**Choose by information:**
- Membership → HashSet.
- Original position → HashMap<Value, Index>.
- Small-domain counts → primitive frequency array.
- Large/unbounded-domain counts → HashMap<Value, Count>.
- Equivalence grouping → canonical key + HashMap<Key, List>.
- Required stable order → LinkedHashMap / sorted output; do not assume HashMap order.

**Core invariants:**
- Two Sum: map contains only previously processed indices; lookup before insertion.
- Valid Anagram: count vector is processed-prefix frequency difference.
- Group Anagrams: same deterministic key iff equal domain-specific character frequency vectors.

**Ask about mutation:** arrays are mutable; Java Strings immutable. <code>Arrays.sort(nums)</code> mutates input; <code>toCharArray()</code> allocates.

**Remember traps:** duplicates, empty input, no match, int overflow, ambiguous key encoding, array-object map keys, String hashing overhead, output-group order, Unicode semantics.

**Cost shorthand:** Two Sum expected O(n)/O(n); Valid Anagram O(m)/O(1) for 26-letter domain; Group Anagrams expected O(L+26n+K) with grouping/serialization memory O(n+K) plus O(m) temporary char copy in the saved implementation.

**Explain before coding:** choose representation → state invariant → dry run tricky case → write Java → test duplicates/empties/boundaries → analyze time and memory → discuss one changed requirement.

---

## 17. Chapter completion assessment and next learning checkpoint

**Learner approval:** explicitly requested full chapter completion and publication on 2026-11-28.

**Demonstrated strengths:** fresh Java implementation of three representative patterns; confident use of HashMap, computeIfAbsent, frequency counting and StringBuilder; original sparse-signature design with appropriate memory reasoning; meaningful tests for all three problems; thoughtful duplicate and overflow discussions.

**Limits of the evidence:** Two Sum's overflow hardening involved mentor hints; the other two were written after explanation and reviewed, not under independent timed conditions. The Java API/Unicode/ordering discussion in this comprehensive note is partly **reference material**, not proof of live assessed competence. No numeric independent mastery score is assigned.

**High-priority later reinforcement:** (1) explain Unicode code points vs UTF-16 characters and normalization without conflating them; (2) re-evaluate allocation and deterministic ordering choices under changed product requirements. These are **revision prompts**, not blockers to documenting completion.

**Outcome:** The chapter's core interview patterns have sufficient evidence for **COMPLETED** as an approved learning/documentation milestone. The next syllabus chapter is **[DSA-1.02 — Two Pointers](../../../Curriculum/SYLLABUS.md#two-pointers-dsa-102)**. The precise cross-chat checkpoint is recorded in the [Daily Log](../../../ProgressTracker/DAILY_LOG.md).

**Tracker caveat:** At publication, <code>ProgressTracker/PROGRESS.md</code> did not exist. Completion is therefore reflected in this note, the chapter index and Daily Log, **not** in a nonexistent numeric-rating tracker.

---

### Source of truth and original visuals

This chapter is an original study artifact written for DSA Learning Lab. Figures in the local [assets](assets/) folder are original SVG diagrams; no outside images or problem-statement reproductions are embedded. All solved-code and test links refer to source files verified in the main DSA repository; optional homework belongs to the separate LeetCode tracker.
