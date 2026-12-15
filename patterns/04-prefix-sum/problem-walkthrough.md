# Prefix Sum — Problem Walkthrough

For each problem, define exactly what the prefix represents, derive the relationship between boundaries, and decide whether to retain a full prefix array, a running total, frequencies, or earliest indices.

Indices start at `0`. Prefix arrays use the leading-zero convention; hash operations are assumed to take expected `O(1)` time. Pseudocode follows the repository Java implementations unless an alternative is explicitly identified.

## 1. Range Sum Query — Immutable (LeetCode 303)

**Problem:** Given an immutable integer array `nums`, construct an object that supports repeated inclusive range-sum queries `sumRange(left, right)`.

Example:

```text
nums = [-2, 0, 3, -5, 2, -1]
sumRange(0, 2) = 1
sumRange(2, 5) = -1
sumRange(0, 5) = -3
```

Immutable array, range sums and repeated queries suggest preprocessing. Define `prefix[p]` as the sum of the first `p` elements, not the sum through array index `p`.

For `nums = [2, -1, 3, 4]`:

| Prefix position | Elements included | Prefix sum |
| ---: | --- | ---: |
| 0 | none | 0 |
| 1 | `nums[0]` | 2 |
| 2 | `nums[0..1]` | 1 |
| 3 | `nums[0..2]` | 4 |
| 4 | `nums[0..3]` | 8 |

To query indices 1 through 2, subtract `prefix[1]` from `prefix[3]`. The subtraction cancels everything before index 1. In general, use `prefix[right + 1] - prefix[left]`. The leading zero handles a range beginning at index 0 without a separate condition.

**Invariant:** After constructing `prefix[p]`, it equals the sum of exactly the first `p` elements, and all previously constructed prefix entries remain correct.

**Pseudocode:**

```text
class NumArray:
    prefix

    constructor(nums):
        prefix = new array of length(nums) + 1
        prefix[0] = 0

        for i from 1 to length(nums):
            prefix[i] = prefix[i - 1] + nums[i - 1]

    function sumRange(left, right):
        return prefix[right + 1] - prefix[left]
```

**Java implementation:** [NumArray.java](NumArray.java).

**Complexity:** `O(n)` preprocessing time and `O(n)` extra space. Each query costs `O(1)` time and `O(1)` additional space. For `q` queries, total time is `O(n + q)`, versus up to `O(nq)` for repeated direct summation.

**Strong articulation:** “I preprocess the sum of the first p elements for every boundary p, then subtract the prefix before left from the prefix through right to answer each inclusive query in constant time.”

## 2. Find Pivot Index (LeetCode 724)

**Problem:** Return the leftmost index where the sum of elements strictly to its left equals the sum of elements strictly to its right. Return `-1` if no such index exists. An empty side has sum zero.

Example:

```text
nums = [1, 7, 3, 6, 5, 6]
answer = 3

left of index 3:  1 + 7 + 3 = 11
right of index 3: 5 + 6     = 11
```

| Input | Answer | Reason |
| --- | ---: | --- |
| `[0, 0]` | 0 | Both indices qualify; choose the leftmost |
| `[0]` | 0 | Both sides are empty |
| `[5]` | 0 | The pivot itself is excluded |
| `[1, -1]` | -1 | Neither index balances |
| `[1, 0, 1]` | 1 | Both sides sum to 1 |

### Variation A — Full prefix array (valid alternative)

With the leading-zero convention, `prefix[i]` excludes the candidate pivot at index `i`, while `prefix[i + 1]` includes it. The total is `prefix[n]`.

```text
leftSum  = prefix[i]
rightSum = prefix[n] - prefix[i + 1]
```

**Invariant:** The completed prefix array contains every boundary sum; all earlier candidate indices have been ruled out before testing index `i`.

**Pseudocode:**

```text
function pivotIndex(nums):
    n = length(nums)
    prefix = new zero-initialized array of length n + 1

    for i from 0 to n - 1:
        prefix[i + 1] = prefix[i] + nums[i]

    for i from 0 to n - 1:
        leftSum = prefix[i]
        rightSum = prefix[n] - prefix[i + 1]

        if leftSum == rightSum:
            return i

    return -1
```

**Complexity:** `O(n)` time and `O(n)` extra space.

### Variation B — Running prefix sum (optimized)

The entire prefix array is unnecessary because the scan needs only the current left sum and the total sum.

```text
totalSum = leftSum + nums[i] + rightSum
rightSum = totalSum - leftSum - nums[i]
```

Calculate the right sum and compare before adding the current value to `leftSum`. Otherwise the pivot would incorrectly be included on the left.

**Invariant:** Before processing index `i`, `leftSum` equals the sum of all elements strictly before `i`, and every earlier index has failed the balance condition.

**Pseudocode:**

```text
function pivotIndex(nums):
    totalSum = 0

    for num in nums:
        totalSum += num

    leftSum = 0

    for i from 0 to length(nums) - 1:
        rightSum = totalSum - leftSum - nums[i]

        if leftSum == rightSum:
            return i

        leftSum += nums[i]

    return -1
```

**Java implementation:** [FindPivotIndex.java](FindPivotIndex.java) (Variation B).

**Complexity:** `O(n)` time and `O(1)` extra space.

**Strong articulation:** “I calculate the total once, maintain the sum strictly to the left of the current pivot, and derive the right sum by excluding both the left sum and the pivot. Scanning left to right returns the first matching index.”

## 3. Subarray Sum Equals K (LeetCode 560)

**Problem:** Count all nonempty contiguous subarrays whose sum equals `k`. Different index ranges count separately, even if they contain identical values. The array may contain negative numbers.

Example:

```text
nums = [1, 1, 1]
k = 2
answer = 2  # ranges [0..1], [1..2]
```

### Variation A — Prefix array and range enumeration

A prefix array makes each individual range sum constant-time. However, we still need to test every possible pair of boundaries.

**Invariant:** During enumeration, `count` equals the number of qualifying ranges already tested; every range is tested exactly once.

**Pseudocode:**

```text
function subarraySum(nums, k):
    n = length(nums)
    prefix = new zero-initialized array of length n + 1

    for i from 0 to n - 1:
        prefix[i + 1] = prefix[i] + nums[i]

    count = 0
    for left from 0 to n - 1:
        for right from left to n - 1:
            if prefix[right + 1] - prefix[left] == k:
                count++

    return count
```

**Java implementation:** [SubarraySumEqualsKPrefixArray.java](SubarraySumEqualsKPrefixArray.java).

**Complexity:** `O(n²)` time and `O(n)` extra space. There are `n(n + 1)/2` nonempty candidate ranges despite constant-time individual queries.

### Variation B — Running prefix + frequency map (optimized)

A sum-based sliding window has no reliable grow/shrink direction when negative values are allowed. Instead of testing all earlier boundaries individually, derive the exact prefix value needed.

```text
currentPrefix - earlierPrefix = k
earlierPrefix = currentPrefix - k
```

The map stores frequencies, not just membership: every occurrence of the required earlier prefix represents a different valid left boundary. Seed `{0: 1}` because the empty prefix occurs once and enables ranges starting at index zero.

For `nums = [1, -1, 1]`, `k = 1`:

| Index | Value | Current prefix | Needed prefix | Matches added | Count | Map after update |
| ---: | ---: | ---: | ---: | ---: | ---: | --- |
| start | — | 0 | — | — | 0 | `{0=1}` |
| 0 | 1 | 1 | 0 | 1 | 1 | `{0=1, 1=1}` |
| 1 | -1 | 0 | -1 | 0 | 1 | `{0=2, 1=1}` |
| 2 | 1 | 1 | 0 | 2 | 3 | `{0=2, 1=2}` |

At index 2, two earlier zero prefixes produce two distinct ranges ending there. Count all matching frequencies, then record the current prefix. Reversing this order can incorrectly count an empty range when `k == 0`.

**Invariant:** After consuming the current element but before recording its prefix, the frequency map contains exactly the occurrences of all strictly earlier prefix boundaries.

**Pseudocode — Approach 1: Build prefix array separately, then use a frequency map:**

```text
function subarraySum(nums, k):

    n = nums.length
    prefix = new array of size n + 1
    prefix[0] = 0

    // Step 1: Construct prefix array
    for i = 0 to n - 1:
        prefix[i + 1] = prefix[i] + nums[i]

    // Step 2: Count matching earlier prefixes
    seen = empty map
    seen.put(0, 1)
    count = 0

    for i = 1 to n:
        currVal = prefix[i]
        need = currVal - k

        if seen.containsKey(need):
            count += seen.get(need)

        seen.put(currVal, seen.getOrDefault(currVal, 0) + 1)

    return count
```

Start the second loop at `1` because `prefix[0]` is already recorded through `seen.put(0, 1)`. Before processing prefix position `i`, the map contains frequencies of `prefix[0..i - 1]`. Both passes are linear: expected `O(n)` time and `O(n)` extra space for the prefix array and map.

**Pseudocode — Approach 2: Running prefix sum + frequency map (space refinement):**

The prefix array is unnecessary because the current prefix can be calculated incrementally. This removes the array allocation but retains `O(n)` auxiliary space for the map.

```text
function subarraySum(nums, k):
    freq = empty map
    freq[0] = 1
    prefixSum = 0
    count = 0

    for num in nums:
        prefixSum += num
        requiredVal = prefixSum - k

        count += freq.getOrDefault(requiredVal, 0)
        freq[prefixSum] = freq.getOrDefault(prefixSum, 0) + 1

    return count
```

The result update adds all earlier matches. The frequency update records one occurrence for future lookups. These are separate responsibilities.

**Java implementation:** [SubarraySumEqualsK.java](SubarraySumEqualsK.java) (Approach 2; Approach 1 is documented as pseudocode).

**Complexity:** Expected `O(n)` time and `O(n)` extra space.

**Strong articulation:** “I rearrange the range-sum equation to find the required earlier prefix, count every occurrence through a frequency map, and insert the current prefix only after the lookup.”

## 4. Contiguous Array (LeetCode 525)

**Problem:** Given a binary array, return the maximum length of a contiguous subarray containing equal numbers of zeroes and ones.

Example:

```text
nums = [0, 0, 1, 0, 1, 1]
answer = 6  # three zeroes and three ones
```

Treat zero as -1 and one as +1. Equal numbers of zeroes and ones now mean a transformed range sum of zero. Equal cumulative balances at two boundaries therefore identify a balanced range.

For maximum length, store the earliest ending index for each balance, not its frequency. If the current balance has already occurred at index `j`, the balanced subarray runs from `j + 1` through `i`, with length `i - j`. Seed `{0: -1}` because the empty prefix precedes index zero. Never overwrite an earlier index.

For `nums = [0, 0, 1, 1]`:

| Index | Value | Balance | Action | Maximum | Earliest-index map |
| ---: | ---: | ---: | --- | ---: | --- |
| start | — | 0 | initialize | 0 | `{0=-1}` |
| 0 | 0 | -1 | store first index | 0 | `{0=-1, -1=0}` |
| 1 | 0 | -2 | store first index | 0 | `{0=-1, -1=0, -2=1}` |
| 2 | 1 | -1 | length `2 - 0 = 2` | 2 | `{0=-1, -1=0, -2=1}` |
| 3 | 1 | 0 | length `3 - (-1) = 4` | 4 | `{0=-1, -1=0, -2=1}` |

**Invariant:** After processing index `i`, the map stores the earliest ending index of every encountered balance, and `maxLength` is the longest balanced range ending at or before `i`.

**Pseudocode:**

```text
function findMaxLength(nums):
    earliestIndex = empty map
    earliestIndex[0] = -1
    balance = 0
    maxLength = 0

    for i from 0 to length(nums) - 1:
        if nums[i] == 0:
            balance--
        else:
            balance++

        if balance in earliestIndex:
            maxLength = max(maxLength, i - earliestIndex[balance])
        else:
            earliestIndex[balance] = i

    return maxLength
```

**Java implementation:** [ContiguousArray.java](ContiguousArray.java).

**Complexity:** Expected `O(n)` time and `O(n)` extra space.

**Strong articulation:** “I transform the binary values into a running balance, then use repeated balances to identify zero-sum ranges. I retain the earliest index of each balance to maximize every candidate length.”

## 5. Subarray Sums Divisible by K (LeetCode 974)

**Problem:** Count all nonempty contiguous subarrays whose sum is divisible by a positive integer `k`.

Example:

```text
nums = [4, 5, 0, -2, -3, 1]
k = 5
answer = 7
```

The range between two prefixes has a sum divisible by `k` precisely when both prefixes have equal normalized remainders modulo `k`.

```text
(currentPrefix - earlierPrefix) % k == 0
```

Use a frequency map because every matching earlier remainder gives a distinct valid range. Java's remainder operator can return a negative value (for example, `-2 % 5 == -2`), so normalize to the interval `[0, k - 1]` by adding `k` to a negative remainder.

For `nums = [2, 3, 1, 4]`, `k = 5`:

| Index | Value | Sum so far | Remainder | Earlier matches | Count | Map after update |
| ---: | ---: | ---: | ---: | ---: | ---: | --- |
| start | — | 0 | 0 | — | 0 | `{0=1}` |
| 0 | 2 | 2 | 2 | 0 | 0 | `{0=1, 2=1}` |
| 1 | 3 | 5 | 0 | 1 | 1 | `{0=2, 2=1}` |
| 2 | 1 | 6 | 1 | 0 | 1 | `{0=2, 1=1, 2=1}` |
| 3 | 4 | 10 | 0 | 2 | 3 | `{0=3, 1=1, 2=1}` |

The three valid ranges are `[0..1]`, `[0..3]` and `[2..3]`.

**Invariant:** Before recording the current remainder, the frequency map contains exactly the normalized remainders of all earlier prefix boundaries.

**Pseudocode:**

```text
function subarraysDivByK(nums, k):
    remainderFrequency = empty map
    remainderFrequency[0] = 1
    sumSoFar = 0
    count = 0

    for num in nums:
        sumSoFar += num
        remainder = sumSoFar % k

        if remainder < 0:
            remainder += k

        count += remainderFrequency.getOrDefault(remainder, 0)
        remainderFrequency[remainder] =
            remainderFrequency.getOrDefault(remainder, 0) + 1

    return count
```

**Java implementation:** [SubarraySumsDivisibleByK.java](SubarraySumsDivisibleByK.java).

**Complexity:** Expected `O(n)` time and `O(min(n + 1, k))` extra space, since at most `k` distinct normalized remainders and `n + 1` prefix boundaries exist.

**Strong articulation:** “I compare normalized prefix remainders: equal remainders imply that the intervening sum is divisible by k. I count all earlier matches before recording the current remainder.”
