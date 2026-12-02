# Two Pointers

Two Pointers is a strategy for coordinating positions in one or more sequences so that each movement safely eliminates candidates or builds a correct result. Sorting is useful when comparisons determine direction; it is not required for positional symmetry or stable compaction.

For problem definitions, examples, invariants and complete pseudocode, see [Problem Walkthrough](problem-walkthrough.md).

## 1. Core Mental Model

```text
Problem statement → Important clues → Choose pointer form
        ↓
Define pointer roles → Invariant → Prove safe movement
        ↓
Handle boundaries / duplicates → Algorithm → Java implementation
        ↓
Time and space complexity
```

| Concept | Meaning | Example |
| --- | --- | --- |
| Pattern | Reusable strategy | Two Pointers |
| Pointer | Index with a precise responsibility | `left`, `right`, `slow`, `fast`, `write` |
| Invariant | What remains true throughout the algorithm | Any valid remaining pair is inside the search interval |
| Movement rule | Which position changes and why | Sum too small → `left++` because no remaining partner can make that endpoint work |
| Algorithm | Complete problem-specific steps | Sort, fix anchor, scan, skip duplicates |

## 2. Pattern Recognition Map

```text
                      TWO POINTERS
                           |
       +-------------------+-------------------+
       |                   |                   |
   OPPOSITE             SAME DIRECTION      ACROSS ARRAYS
   left / right         slow / fast         first / second
       |                   |                   |
   Sorted pair          Stable compaction   Merge / compare
   Palindrome           Unique prefix       sorted sequences
   Endpoint optimum     Move zeroes             |
   Sorted squares                           write from end
       |
   Need three values?
       |
   Sort + anchor + left/right
```

### Fast Decision Rules

| Recognition clue | Pointer form | Core decision |
| --- | --- | --- |
| Sorted pair; sum must meet a target | Opposite direction | Too small → left; too large → right |
| Mirrored positions must match | Opposite direction | Match → move both; mismatch → fail or check allowed skip |
| Choose best endpoint pair | Opposite direction | Discard boundary only when its alternatives cannot improve the answer |
| In-place retention / unique prefix / stable order | Same direction | Read every value; write accepted values |
| Largest remaining value comes from an endpoint | Opposite direction + output index | Write larger candidate from the end |
| Merge two sorted sequences in existing suffix space | Across arrays + output index | Write largest remaining value from the end |
| Three values form a target | Sort + fixed anchor + opposite direction | Solve remaining pair problem for each anchor |

## 3. Variation Map

| Variation | Recognition clue | Pointer roles / key logic | Problem |
| --- | --- | --- | --- |
| Sorted pair search | Two distinct indices, target sum | Boundaries; discard too-small/too-large endpoint | [Sorted Two Sum](problem-walkthrough.md#1-sorted-two-sum--pair-existence) |
| Mirrored comparison | Same sequence in reverse | Compare ends; move both on match | [Basic Palindrome](problem-walkthrough.md#2-basic-palindrome-check) |
| Stable compaction | Remove selected values in place | Fast reads; slow writes retained values | [Remove Element](problem-walkthrough.md#3-remove-element--stable-in-place-compaction) |
| Sorted deduplication | Adjacent duplicates; unique prefix | Compare candidate to last retained value | [Remove Duplicates](problem-walkthrough.md#4-remove-duplicates-from-sorted-array) |
| Stable partition | Nonzeros first, zeros last | Compact, then fill suffix | [Move Zeroes](problem-walkthrough.md#5-move-zeroes) |
| Sorted transformation | Largest square at an endpoint | Select larger square; fill output backwards | [Sorted Squares](problem-walkthrough.md#6-squares-of-a-sorted-array) |
| In-place merge | Two sorted inputs, spare capacity | Read from both ends; write largest remaining | [Merge Sorted Array](problem-walkthrough.md#7-merge-sorted-array) |
| One permitted deletion | Palindrome except one mismatch | Test both skip ranges once | [Valid Palindrome II](problem-walkthrough.md#8-valid-palindrome-ii) |
| Endpoint optimization | Max area from two lines | Record area; discard shorter boundary | [Container With Most Water](problem-walkthrough.md#9-container-with-most-water) |
| Fixed anchor + pair search | Unique triplets sum to zero | Sort; fix anchor; scan; deduplicate | [3Sum](problem-walkthrough.md#10-3sum) |

## 4. Common Invariant

> Before each iteration, the processed region or eliminated candidates are already accounted for; pointer movement preserves that correctness fact.

| Variation | Invariant |
| --- | --- |
| Shrinking pair search | Any valid remaining pair lies inside `[left, right]`. |
| Mirrored comparison | All mirrored pairs outside `[left, right]` have matched. |
| Stable compaction | The prefix before `slow` contains exactly the retained values from the original processed prefix in order. |
| Sorted unique prefix | The prefix before `slow` contains exactly the distinct processed values in sorted order. |
| Reverse output / merge | Positions after `write` hold the largest selected values in their final positions. |
| Endpoint optimization | The best examined value is saved; no discarded boundary can produce a better result. |
| Fixed anchor | Any new valid pair for this anchor remains within the two-pointer interval. |

### Why movement is safe

| Case | Reason |
| --- | --- |
| Sorted pair sum too small | Even the largest remaining partner is insufficient for the current left value. |
| Sorted pair sum too large | Even the smallest remaining partner is excessive for the current right value. |
| Palindrome match | The mirrored pair has been resolved. |
| Stable compaction | The next write position never overtakes unread input. |
| Container optimization | Keeping the shorter boundary while reducing width cannot increase area beyond the current area. |
| Merge from end | The largest remaining value belongs at the final unfilled position, which is safe workspace. |

## 5. Java Tools and Reusable Idioms

### Pointer roles and loop boundaries

| Role | Initialization | Loop / comparison | Return |
| --- | --- | --- | --- |
| Opposite boundaries | `left = 0; right = n - 1` | `left < right` for two distinct indices | Problem-specific |
| Consume all values (squares) | `left = 0; right = n - 1` | `left <= right` | Result array |
| Next write position | `slow = 0` | Read all values with `fast` | `slow` if count required |
| Unique prefix, nonempty array | `slow = 1` | Compare with `nums[slow - 1]` | `slow` |
| Last retained index, nonempty array (alternative) | `slow = 0` | Compare with `nums[slow]` | `slow + 1` |
| Merge inputs | `first = m - 1; second = n - 1` | Both indices nonnegative | Mutated input |
| Fixed anchor | `i = 0; left = i + 1; right = n - 1` | `i < n - 2` and `left < right` | Unique triplets |

Do not mix next-write and last-retained-index conventions.

### Opposite-direction pair search

```java
int left = 0, right = nums.length - 1;
while (left < right) {
    long sum = (long) nums[left] + nums[right];
    if (sum < target) left++;
    else if (sum > target) right--;
    else return true;
}
return false;
```

### Same-direction stable compaction

```java
int slow = 0;
for (int fast = 0; fast < nums.length; fast++) {
    if (shouldRetain(nums[fast])) {
        nums[slow] = nums[fast];
        slow++;
    }
}
return slow;
```

`shouldRetain` is a problem-specific predicate, e.g. `nums[fast] != val` for Remove Element.

### Merge from the end

```java
int first = m - 1, second = n - 1, write = m + n - 1;
while (first >= 0 && second >= 0) {
    if (nums1[first] > nums2[second])
        nums1[write--] = nums1[first--];
    else
        nums1[write--] = nums2[second--];
}
while (second >= 0)
    nums1[write--] = nums2[second--];
```

| Java idiom | Purpose |
| --- | --- |
| `s.charAt(i)` / `s.length()` | String indexing and bounds |
| `nums.length` | Array length |
| `(long) nums[left] + nums[right]` | Widen before adding to avoid overflow |
| `x * x` | Square (not `x ^ 2`); ensure the result fits the type |
| `Math.min(a, b)`, `Math.max(a, b)` | Limiting height / best answer |
| `Arrays.sort(nums)` | Create sorted order (mutates input) |
| `result.add(Arrays.asList(nums[i], nums[left], nums[right]))` | Record a triplet |

## 6. Complexity

| Scenario | Time | Auxiliary working space |
| --- | --- | --- |
| Opposite-direction scan | `O(n)` | `O(1)` |
| Stable compaction / two sequential passes | `O(n)` | `O(1)` |
| Sorted squares | `O(n)` | `O(1)` + required `O(n)` output |
| Merge two sorted arrays | `O(m + n)` | `O(1)` |
| Palindrome with at most one deletion | `O(n)` | `O(1)` |
| Sort + anchor + two-pointer search (3Sum) | `O(n²)` | Sorting-dependent + required `O(r)` output |

`n` and `m` are input lengths; `r` is the number of returned triplets. The 3Sum scan itself needs constant working space; Java sorting workspace depends on implementation.

### Complexity Memory Rules

- Both pointers move monotonically → at most a linear number of steps in one scan, not quadratic.
- Two sequential linear passes → `O(n)`, not `O(n²)`.
- One anchor loop with a fresh linear inner scan → `O(n²)`.
- Sorting unsorted input adds its own time and possible workspace; do not sort if the requirement already gives ordering or requires original order.
- A write pointer is just a variable. Distinguish required output space from working space.

## 7. Common Mistakes

| Mistake | Correct approach |
| --- | --- |
| Initializing right to length | Start at `length - 1`. |
| Confusing `left < right` with `left <= right` | Use strict inequality for distinct indices; include the middle when every item must be consumed. |
| Confusing pointer roles, conditions and invariants | State what is already guaranteed, not just what the pointers do. |
| Moving a boundary without a safety argument | Explain why all candidates discarded by the move cannot help. |
| Counting retained values without writing them | Write at slow, then increment. |
| Mixing next-write and last-retained conventions | Align initialization, comparison and return value. |
| Destroying relative order | Use stable forward compaction when order matters. |
| Overwriting input during merge | Write from the end and copy remaining second-array values. |
| Using XOR for squaring / ignoring overflow | Multiply; widen before arithmetic when required. |
| Stalling on equal endpoints | Ensure every loop iteration advances or terminates. |
| Allocating substrings for one-deletion palindrome | Check inclusive index ranges directly, with no second deletion. |
| Moving the taller container boundary | Move the shorter one; ties can move either. |
| Repeating 3Sum triplets | Skip duplicate anchors and endpoint values after a match. |
| Ignoring sort cost or output space | Account for both explicitly. |

## 8. Revision Checklist

- [ ] Can I identify the correct pointer form and explain why it applies?
- [ ] Can I define the responsibility of every pointer?
- [ ] Can I state the invariant and prove safe pointer movement?
- [ ] Do initialization, loop bounds and return values match the pointer convention?
- [ ] If compaction is in place, do I write before advancing the write index?
- [ ] Have I preserved required input order and used sorting only when appropriate?
- [ ] Have I handled empty inputs, single elements, equal values and duplicates?
- [ ] Have I covered the remaining input in merge, and the final middle value in sorted squares?
- [ ] Can I derive complete pseudocode independently and explain time, working space and output space separately?
- [ ] Can I explain the approach in one or two concise interview sentences?
