# Sliding Window

Sliding Window maintains a meaningful contiguous range while its boundaries move forward. Instead of recomputing every overlapping range from scratch, it updates only the state affected when an element enters from the right or leaves from the left.

For problem definitions, examples, invariants and complete pseudocode, see [Problem Walkthrough](problem-walkthrough.md).

## 1. Core Mental Model

```text
Problem statement → Important clues → Choose window form
        ↓
Define [left, right] → Define window state → Define validity / qualification
        ↓
Expand right → Shrink left when required → Evaluate at the correct time
        ↓
Invariant → Time and space complexity
```

| Concept | Meaning | Sliding Window example |
| --- | --- | --- |
| Pattern | Reusable strategy for overlapping contiguous ranges | Sliding Window |
| Window | Current inclusive range | `nums[left...right]` |
| Window form | How size is controlled | Fixed size or variable size |
| Window state | Information summarizing the current range | `windowSum`, `zeroCount`, frequency map |
| Condition | When the window is valid, invalid or qualifying | `zeroCount <= k`, `sum >= target` |
| Result state | Best answer processed so far | `maxLength`, `minLength`, `maxSum` |
| Invariant | What remains true at a precise checkpoint | State exactly describes `[left, right]` |

For inclusive boundaries:

```text
window size = right - left + 1
```

## 2. Pattern Recognition Map

```text
                         SLIDING WINDOW
                               |
              +----------------+----------------+
              |                                 |
          FIXED SIZE                       VARIABLE SIZE
        exactly k items                   size depends on
              |                             a condition
      +-------+-------+               +---------+---------+
      |               |               |                   |
  aggregate        frequency       LONGEST VALID      MINIMUM QUALIFYING
  sum/count        comparison          |                   |
      |               |          shrink while          record while
 max sum/avg      permutation       invalid              valid
 max vowels           |               |                   |
                                    no repeat         sum >= target
                                    at most k         positive values
                                    at most 2 types
```

### Fast Decision Rules

| Recognition clue | Window form | Core rule |
| --- | --- | --- |
| Exactly `k` consecutive elements | Fixed | Expand, remove one when size exceeds `k`, evaluate at size `k` |
| Fixed-length substring with matching counts | Fixed + frequencies | Maintain exact counts for the current size-`k` window |
| Longest range satisfying “at most” / “without” | Variable, longest valid | Shrink while invalid; evaluate after validity is restored |
| Minimum range satisfying “at least” | Variable, minimum qualifying | While valid, record answer first, then shrink |
| Sum-based variable window with positive values | Variable | Positivity makes expansion/shrinking monotonic |
| Need membership only inside the window | Set | Add incoming; remove outgoing |
| Need multiplicity / number of distinct values | Frequency map | Increment incoming; decrement outgoing; remove zero-count keys |

`subarray` or `substring` alone does not prove Sliding Window. The condition must support incremental updates as elements enter and leave.

## 3. Variation Map

| Variation | Recognition clue | Window state / key logic | Problem |
| --- | --- | --- | --- |
| Fixed aggregate | Exactly `k`, maximum sum | Running sum; evaluate at size `k` | [Maximum Sum Subarray of Size K](problem-walkthrough.md#1-maximum-sum-subarray-of-size-k) |
| Fixed derived metric | Exactly `k`, maximum average | Running sum; divide final best sum by `k` | [Maximum Average Subarray I](problem-walkthrough.md#2-maximum-average-subarray-i) |
| Fixed count | Exactly `k`, maximum vowels | Vowel count; add incoming and remove outgoing contribution | [Maximum Number of Vowels](problem-walkthrough.md#3-maximum-number-of-vowels-in-a-substring-of-given-length) |
| Minimum qualifying window | Minimum length, sum at least target, positive values | Running sum; record and shrink while qualifying | [Minimum Size Subarray Sum](problem-walkthrough.md#4-minimum-size-subarray-sum) |
| Longest valid membership window | Longest substring, no duplicates | Set of current characters; shrink until incoming duplicate is removed | [Longest Substring Without Repeating Characters](problem-walkthrough.md#5-longest-substring-without-repeating-characters) |
| Longest budget window | At most `k` zeroes | `zeroCount`; shrink while `zeroCount > k` | [Max Consecutive Ones III](problem-walkthrough.md#6-max-consecutive-ones-iii) |
| Longest bounded-distinct window | At most two distinct values | Frequency map; shrink while map size exceeds two | [Fruit Into Baskets](problem-walkthrough.md#7-fruit-into-baskets) |
| Fixed frequency match | Permutation/anagram substring | Target frequencies + current-window frequencies | [Permutation in String](problem-walkthrough.md#8-permutation-in-string) |

## 4. Common Invariant

> After expansion and any required shrinking, the maintained state must exactly describe the current window `[left, right]`.

| Variation | Invariant / checkpoint |
| --- | --- |
| Fixed-size aggregate | At evaluation, `[left, right]` has exactly `k` elements and the state equals their aggregate. |
| Longest valid window | After the shrinking loop, `[left, right]` is valid; the maintained state exactly describes it. |
| Minimum qualifying window | Before each shrinking step, `[left, right]` qualifies and its length is safe to evaluate. |
| Membership set | The set contains exactly the values/characters currently represented by the window. |
| Frequency map | The map contains exact frequencies for the current window; zero-count keys are absent. |
| Result state | The saved result is the best valid answer evaluated so far. |

### State must change symmetrically

```text
incoming element enters  → add its contribution
outgoing element leaves  → remove its contribution
```

For a sum:

```java
windowSum += nums[right];
windowSum -= nums[left];
```

For a zero count:

```java
if (nums[right] == 0) zeroCount++;
if (nums[left] == 0) zeroCount--;
```

Moving `left` without updating the corresponding state breaks the invariant.

### Answer timing

| Objective | Shrink while | Evaluate |
| --- | --- | --- |
| Fixed size | `size > k` | When `size == k` |
| Longest valid | Window is invalid | After validity is restored |
| Minimum qualifying | Window qualifies | Before each shrink |

## 5. Java Tools and Reusable Idioms

### Fixed-size window

```java
int left = 0;
int state = 0;

for (int right = 0; right < nums.length; right++) {
    state += contribution(nums[right]);

    if (right - left + 1 > k) {
        state -= contribution(nums[left]);
        left++;
    }

    if (right - left + 1 == k) {
        updateAnswer(state);
    }
}
```

### Variable-size longest valid window

```java
int left = 0;

for (int right = 0; right < nums.length; right++) {
    addIncoming(nums[right]);

    while (windowIsInvalid()) {
        removeOutgoing(nums[left]);
        left++;
    }

    maxLength = Math.max(maxLength, right - left + 1);
}
```

### Variable-size minimum qualifying window

```java
int left = 0;

for (int right = 0; right < nums.length; right++) {
    addIncoming(nums[right]);

    while (windowQualifies()) {
        minLength = Math.min(minLength, right - left + 1);
        removeOutgoing(nums[left]);
        left++;
    }
}
```

### Common Java idioms

| Purpose | Java idiom |
| --- | --- |
| Array length | `nums.length` |
| String length / indexing | `s.length()`, `s.charAt(i)` |
| Window size | `right - left + 1` |
| Best maximum / minimum | `Math.max(a, b)`, `Math.min(a, b)` |
| Membership | `set.contains(value)` |
| Frequency increment | `map.put(x, map.getOrDefault(x, 0) + 1)` |
| Remove zero-count key | `if (map.get(x) == 0) map.remove(x)` |
| Compare frequency maps | `target.equals(window)` |
| Vowel check | `"aeiou".indexOf(c) >= 0` |
| Safe maximum-sum initialization | `Integer.MIN_VALUE` |
| Safe minimum-length sentinel | `Integer.MAX_VALUE` |
| Correct average conversion | `(double) maxSum / k` |

Use a set when existence is enough. Use a map or frequency array when counts matter.

## 6. Complexity

If `right` moves forward at most `n` times and `left` also moves forward at most `n` times, the total pointer movement is linear even when a `while` loop is nested inside the outer loop.

```text
right moves at most n times
left moves at most n times
total pointer movements <= 2n
Time: O(n)
```

| Scenario | Time | Auxiliary working space |
| --- | --- | --- |
| Fixed window with numeric state | `O(n)` | `O(1)` |
| Variable window with numeric counters | `O(n)` | `O(1)` |
| Membership set that can grow with the window | Expected `O(n)` | `O(d)` |
| Frequency map with unrestricted distinct values | Expected `O(n)` | `O(d)` |
| Fruit Into Baskets | Expected `O(n)` | `O(1)` because the valid window holds at most two types |
| Fixed alphabet frequency arrays | `O(n)` | `O(1)` |

`d` is the maximum number of distinct values stored in the window state.

### Complexity Memory Rules

- Nested loops do not automatically mean `O(n²)`; count total pointer movement.
- Two sequential passes are `O(n)`, not `O(n²)`.
- A fixed number of counters is `O(1)` space.
- A set or map that can grow with input size is `O(n)` in the worst case.
- A constant-size alphabet array is `O(1)` space.
- Separate required output space from auxiliary working space.

## 7. Common Mistakes

| Mistake | Correct approach |
| --- | --- |
| Forgetting `+1` in window size | Use `right - left + 1` for inclusive boundaries. |
| Treating `left` / `right` as values instead of indices | Access boundary values with `nums[left]` / `nums[right]`. |
| Recomputing the whole window every time | Reuse state by adding incoming and removing outgoing contributions. |
| Shrinking a fixed window at `size == k` | Evaluate at size `k`; shrink only when size becomes greater than `k`. |
| Using `if` when several elements may need to leave | Use `while` when validity may require repeated shrinking. |
| Moving `left` without updating state | Remove the outgoing element's contribution before incrementing `left`. |
| Updating a longest answer while the window is invalid | Shrink until valid, then evaluate. |
| Updating a minimum answer after shrinking | Record every qualifying length before removing the left element. |
| Using `>= k` when “at most `k`” is allowed | Invalidity starts at `> k`. |
| Removing a map key before its frequency reaches zero | Decrement first; remove only at zero. |
| Mutating the target-frequency map | Keep target state fixed; mutate only the window state. |
| Initializing maximum sum to `0` with possible negative values | Use `Integer.MIN_VALUE` or the first valid window. |
| Initializing minimum length to `0` | Use a sentinel such as `Integer.MAX_VALUE`. |
| Casting after integer division | Use `(double) maxSum / k`. |
| Applying positive-sum shrinking logic when negatives are allowed | The monotonic argument no longer holds in general. |

## 8. Revision Checklist

- [ ] Can I identify why the problem needs a contiguous window rather than just noticing the word “subarray” or “substring”?
- [ ] Can I distinguish fixed-size, longest-valid and minimum-qualifying windows?
- [ ] Can I define `left`, `right` and the inclusive window-size formula?
- [ ] Can I state exactly what the window state represents?
- [ ] Can I describe what happens when an element enters and when one leaves?
- [ ] Can I write the exact invalid / qualifying condition, including `>`, `>=` or `==`?
- [ ] Can I explain why answer timing is correct?
- [ ] Can I state the invariant at the correct checkpoint?
- [ ] Can I justify `O(n)` despite a nested shrinking loop?
- [ ] Can I choose between a counter, set, frequency map or fixed array from the information the window must remember?
- [ ] Can I derive the pseudocode independently?
- [ ] Can I explain the approach in one or two concise interview sentences?
