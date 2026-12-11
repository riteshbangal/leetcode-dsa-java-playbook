# Prefix Sum

Prefix Sum turns repeated work over contiguous ranges into reusable cumulative state. Build information while scanning once, then answer a range query or compare the current cumulative state with earlier states.

For problem definitions, examples, invariants and complete pseudocode, see [Problem Walkthrough](problem-walkthrough.md).

## 1. Core Mental Model

```text
Problem statement → Important clues → Define cumulative state
        ↓
Derive the relationship between boundaries
        ↓
Choose storage → Initialize empty prefix → Lookup / update
        ↓
Invariant → Algorithm → Time and space complexity
```

| Concept | Meaning | Prefix Sum example |
| --- | --- | --- |
| Pattern | Reusable strategy for cumulative range information | Prefix Sum |
| Prefix definition | Exactly what a cumulative value represents | `prefix[p]` is the sum of the first `p` elements |
| Current state | Cumulative information at the current position | `prefixSum`, `leftSum`, `balance`, remainder |
| Earlier state | Boundary information needed to identify a valid range | `currentPrefix - k` |
| Stored information | What must be remembered about earlier states | Prefix array, frequency, earliest index |
| Result state | Answer accumulated so far | Count, maximum length, matching index |
| Invariant | What is guaranteed at a precise checkpoint | Map contains frequencies of strictly earlier prefixes before recording the current prefix |

### Leading-zero convention

For an array of length `n`, allocate `n + 1` prefix entries.

```text
prefix[0] = 0
prefix[i + 1] = prefix[i] + nums[i]

prefix[p] = sum of the first p elements
          = sum of nums[0..p - 1]

nums:       [ 2, -1,  3,  4]
index:        0   1   2   3
prefix:  [0,  2,  1,  4,  8]
position: 0   1   2   3   4
```

For an inclusive range:

```text
sum(left..right) = prefix[right + 1] - prefix[left]
```

The subtraction cancels all elements before `left`. When `left == 0`, the empty prefix is zero, so no special branch is needed.

## 2. Pattern Recognition Map

```text
                           PREFIX SUM
                                |
         +----------------------+----------------------+
         |                      |                      |
    RANGE QUERIES          RUNNING TOTAL          HISTORICAL STATE
     immutable array       left/right balance      compare prefixes
         |                      |                      |
    prefix array          total + leftSum       +------+------+
                                                |             |
                                             COUNT       MAX LENGTH
                                                |             |
                                            frequency    earliest index
                                                |             |
                                         exact sum /     same transformed
                                         equal remainder      balance
```

### Fast Decision Rules

| Recognition clue | State / approach | Core decision |
| --- | --- | --- |
| Many immutable range-sum queries | Leading-zero prefix array | Subtract two prefix positions |
| Left and right sums must balance at a pivot | Total sum + running left sum | Derive the right sum without a full prefix array |
| Count subarrays with exact sum `k` | Running prefix + frequency map | Count earlier occurrences of `currentPrefix - k` |
| Longest range with equal counts of two categories | Transformed running balance + earliest-index map | Equal balances enclose a zero-sum range |
| Count subarrays with sum divisible by `k` | Running sum + normalized remainder frequencies | Equal remainders enclose a divisible sum |

### Prefix Sum vs. Sliding Window

| Prefix Sum | Sliding Window |
| --- | --- |
| Compares cumulative state at different boundaries | Maintains one active contiguous range |
| Can remember many earlier boundaries | Updates state as elements enter and leave |
| Handles exact-sum counting even with negative values | Often requires a predictable validity change when a boundary moves |
| Useful for range queries, counts and balances | Useful for fixed-size or monotonic grow/shrink windows |

The word “subarray” alone does not determine the pattern. Negative values can invalidate the usual sum-based sliding-window rule because expanding or shrinking no longer changes the sum in a predictable direction. Multiple possible ranges alone do not rule out Sliding Window.

## 3. Variation Map

| Variation | Recognition clue | State / key logic | Problem |
| --- | --- | --- | --- |
| Repeated range queries | Immutable array, inclusive range sums | Full prefix array; `prefix[right + 1] - prefix[left]` | [Range Sum Query — Immutable](problem-walkthrough.md#1-range-sum-query--immutable-leetcode-303) |
| Left/right balance | First index with equal sums on both sides | `totalSum`, `leftSum`; derive right sum excluding pivot | [Find Pivot Index](problem-walkthrough.md#2-find-pivot-index-leetcode-724) |
| Exact-sum counting | Count all contiguous ranges totaling `k` | Frequency map; lookup `currentPrefix - k` | [Subarray Sum Equals K](problem-walkthrough.md#3-subarray-sum-equals-k-leetcode-560) |
| Exact-sum enumeration (alternative) | Check every possible nonempty range | Prefix array; two boundary loops | [Prefix-array alternative](problem-walkthrough.md#3-subarray-sum-equals-k-leetcode-560) |
| Longest balanced range | Equal number of zeroes and ones | Transform 0 to -1; store earliest index of each balance | [Contiguous Array](problem-walkthrough.md#4-contiguous-array-leetcode-525) |
| Divisible-sum counting | Count ranges whose sum is divisible by `k` | Frequency map of normalized remainders | [Subarray Sums Divisible by K](problem-walkthrough.md#5-subarray-sums-divisible-by-k-leetcode-974) |

### Frequency map versus earliest-index map

| Objective | Map meaning | Initialization | Why |
| --- | --- | --- | --- |
| Count valid subarrays | Cumulative state → number of earlier occurrences | `{0: 1}` | Every matching occurrence gives a distinct left boundary; the empty prefix occurs once |
| Maximize length | Cumulative state → earliest ending index | `{0: -1}` | Earliest boundary gives the greatest distance; index -1 represents the empty prefix |

For counting, add the entire matching frequency to the result, not just one. For longest length, never overwrite the first index.

## 4. Common Invariant

> At the relevant checkpoint, the cumulative state represents exactly the processed prefix, and any historical-state map contains the information required about earlier boundaries.

| Variation | Invariant / checkpoint |
| --- | --- |
| Prefix array | After processing `nums[i]`, `prefix[i + 1]` equals the sum of `nums[0..i]`. |
| Pivot index | Before processing `i`, `leftSum` equals the sum strictly before `i`. |
| Exact-sum counting | After consuming the current value but before recording its prefix, the frequency map contains all strictly earlier prefix occurrences. |
| Longest balanced range | After processing `i`, the map retains the earliest ending index of every encountered balance, and `maxLength` is the best length so far. |
| Divisible-sum counting | Before recording the current remainder, the map contains frequencies of all earlier normalized prefix remainders. |

### Why the lookup works

| Requirement | Relationship | Earlier state needed |
| --- | --- | --- |
| Range sum equals `k` | `currentPrefix - earlierPrefix = k` | `currentPrefix - k` |
| Equal zeroes and ones | Transformed range sum is zero | Same cumulative balance |
| Range sum divisible by positive `k` | `(currentPrefix - earlierPrefix) % k == 0` | Same normalized remainder |
| Equal sums around a pivot | `totalSum = leftSum + nums[i] + rightSum` | No historical map needed |

### Update order

```text
consume current value
→ derive cumulative state
→ look up matching earlier state
→ update answer
→ record current state for future iterations
```

For frequency counting, lookup-before-insertion prevents matching the current boundary with itself (especially when `k == 0` for exact-sum counting). For Pivot Index, evaluate before adding the pivot to `leftSum`.

## 5. Java Tools and Reusable Idioms

### Leading-zero prefix array

```java
int[] prefix = new int[nums.length + 1];
for (int i = 0; i < nums.length; i++) {
    prefix[i + 1] = prefix[i] + nums[i];
}
// Inclusive query
int rangeSum = prefix[right + 1] - prefix[left];
```

### Running prefix for pivot index

```java
int totalSum = 0;
for (int num : nums) totalSum += num;

int leftSum = 0;
for (int i = 0; i < nums.length; i++) {
    int rightSum = totalSum - leftSum - nums[i];
    if (leftSum == rightSum) return i;
    leftSum += nums[i];
}
return -1;
```

### Frequency counting

```java
Map<Integer, Integer> freq = new HashMap<>();
freq.put(0, 1);
int prefixSum = 0, count = 0;

for (int num : nums) {
    prefixSum += num;
    count += freq.getOrDefault(prefixSum - k, 0);
    freq.put(prefixSum, freq.getOrDefault(prefixSum, 0) + 1);
}
return count;
```

### Earliest-index lookup

```java
Map<Integer, Integer> first = new HashMap<>();
first.put(0, -1);
int balance = 0, maxLength = 0;

for (int i = 0; i < nums.length; i++) {
    balance += nums[i] == 0 ? -1 : 1;
    if (first.containsKey(balance)) {
        maxLength = Math.max(maxLength, i - first.get(balance));
    } else {
        first.put(balance, i);
    }
}
return maxLength;
```

### Common Java idioms

| Purpose | Java idiom |
| --- | --- |
| Empty prefix array entry | `new int[n + 1]` (zero-initialized) |
| Frequency seed | `freq.put(0, 1)` |
| Earliest-index seed | `first.put(0, -1)` |
| Count matching earlier states | `count += freq.getOrDefault(needed, 0)` |
| Record current occurrence | `freq.put(state, freq.getOrDefault(state, 0) + 1)` |
| Preserve earliest index | `first.putIfAbsent(state, i)` |
| Transform binary value | `nums[i] == 0 ? -1 : 1` |
| Normalize remainder (positive `k`) | `Math.floorMod(sumSoFar, k)` or add `k` if `sumSoFar % k` is negative |
| Avoid cumulative integer overflow | Use `long` for sums and appropriate map key types when constraints require it |

## 6. Complexity

| Scenario | Time | Auxiliary working space |
| --- | --- | --- |
| Build prefix array | `O(n)` | `O(n)` |
| One range query after preprocessing | `O(1)` | `O(1)` additional |
| `q` queries including preprocessing | `O(n + q)` | `O(n)` |
| Pivot index using prefix array | `O(n)` | `O(n)` |
| Pivot index using running totals | `O(n)` | `O(1)` |
| Count exact-sum ranges using prefix array + enumeration | `O(n²)` | `O(n)` |
| Exact sum or longest balance with hash map | Expected `O(n)` | `O(n)` |
| Divisible sums with remainder frequency map | Expected `O(n)` | `O(min(n + 1, k))` for positive `k` |

### Complexity Memory Rules

- Separate preprocessing from per-query cost. Direct summation for `q` queries can cost `O(nq)`; preprocessing reduces this to `O(n + q)`.
- A constant number of linear scans is `O(n)`, not `O(n²)`.
- An `O(1)` range-sum calculation does not make enumeration of all `n(n + 1)/2` nonempty ranges linear.
- A prefix array or a historical-state map that grows with input size is not constant space.
- Use only a running sum when earlier prefixes do not need to be retained.
- Hash operations are expected `O(1)`; complexity depends on the number of states stored.

## 7. Common Mistakes

| Mistake | Correct approach |
| --- | --- |
| Mixing prefix positions and array indices | `prefix[p]` contains the first `p` elements, ending at index `p - 1`. |
| Allocating only `n` entries with the leading-zero convention | Allocate `n + 1` entries. |
| Using `prefix[right] - prefix[left]` for an inclusive range | Use `prefix[right + 1] - prefix[left]`. |
| Forgetting the empty prefix | Seed the array or map according to its meaning. |
| Including the pivot itself in the left or right sum | Compare both sides before updating `leftSum`. |
| Using a full prefix array when a running total is enough | For pivot index, use total sum and running left sum. |
| Using a set to count all valid ranges | Store frequencies; duplicate states represent distinct boundaries. |
| Recording the current prefix before counting matches | Count strictly earlier matches first. |
| Updating the count with only one match | Add the full matching frequency; update the state frequency separately. |
| Storing frequencies for a longest-range objective | Preserve earliest indices instead. |
| Overwriting an earlier index | Keep the first occurrence of every balance. |
| Treating zero as contributing nothing in Contiguous Array | Transform zero to -1 and one to +1. |
| Comparing negative Java remainders without normalization | Normalize into `[0, k - 1]` for positive `k`. |
| Assuming Sliding Window fails because many ranges exist | Identify the lack of a safe monotonic movement rule or the need for historical boundaries. |
| Confusing an invariant with the goal | Define exactly what the state represents and when it is guaranteed. |
| Ignoring cumulative overflow | Widen sums and counts if the input constraints require it. |

## 8. Revision Checklist

- [ ] Can I identify why cumulative state is useful instead of just noticing “subarray”?
- [ ] Can I define the prefix position precisely and derive the inclusive range formula?
- [ ] Can I explain why the leading zero eliminates a special case for `left == 0`?
- [ ] Can I decide between a full prefix array and a running sum?
- [ ] Can I derive the earlier state required for an exact sum, equal balance or divisible sum?
- [ ] Can I choose between frequency and earliest-index maps?
- [ ] Can I explain the empty-prefix seeds `{0: 1}` and `{0: -1}`?
- [ ] Can I justify lookup-before-insertion and the pivot update order?
- [ ] Can I explain why negative values may invalidate a sum-based sliding window?
- [ ] Can I derive complete pseudocode independently?
- [ ] Can I separate preprocessing, query, total time and auxiliary space?
- [ ] Can I explain the approach in one or two concise interview sentences?
