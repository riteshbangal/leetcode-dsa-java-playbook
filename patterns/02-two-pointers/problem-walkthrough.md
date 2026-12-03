# Two Pointers — Problem Walkthrough

For each problem, define the pointer roles and the invariant, then explain why the next movement safely discards candidates or preserves the result.

Indices start at `0`. Pseudocode follows the repository Java implementations; `widen` means promote to a sufficiently wide integer before arithmetic. Extra space excludes required output unless stated otherwise.

## 1. Sorted Two Sum — Pair Existence

**Problem:** Given a nondecreasing integer array `nums` and a target, return `true` if two distinct indices contain values whose sum equals the target; otherwise return `false`.

Example:

```text
nums = [1, 3, 4, 6, 8, 10]
target = 14
answer = true  # 4 + 10
```

Opposite-direction pointers: `left` and `right` bound the remaining candidates. If even the largest available partner makes the sum too small, discard `left`; if even the smallest partner makes it too large, discard `right`. Unlike LeetCode 167, this repository exercise returns existence, not indices.

**Invariant:** Any valid pair not yet found must have both indices inside `[left, right]`.

**Pseudocode:**

```text
function hasPairWithSum(nums, target):
    left = 0
    right = length(nums) - 1
    while left < right:
        sum = widen(nums[left]) + nums[right]
        if sum < target:
            left++
        else if sum > target:
            right--
        else:
            return true
    return false
```

**Java implementation:** [SortedTwoSum.java](SortedTwoSum.java).

**Complexity:** `O(n)` time and `O(1)` extra space.

**Strong articulation:** “I use sorted order to eliminate the smaller endpoint when the sum is too small, or the larger endpoint when it is too large.”

## 2. Basic Palindrome Check

**Problem:** Given a lowercase string `s`, return whether it reads the same forward and backward. Compare characters exactly; no case conversion or filtering is required.

Example:

```text
s = "racecar" -> true
s = "abba"    -> true
s = "abca"    -> false
s = ""        -> true
```

Compare mirrored positions using opposite-direction pointers. Sorting or frequency counting cannot establish the original order. This is the basic variant, not the full normalization contract of LeetCode 125.

**Invariant:** All mirrored pairs outside `[left, right]` have already been confirmed equal.

**Pseudocode:**

```text
function isPalindrome(s):
    left = 0
    right = length(s) - 1
    while left < right:
        if s[left] != s[right]:
            return false
        left++
        right--
    return true
```

**Java implementation:** [ValidPalindrome.java](ValidPalindrome.java).

**Complexity:** `O(n)` time and `O(1)` extra space.

**Strong articulation:** “I compare mirrored characters and move both pointers inward, returning false at the first mismatch.”

## 3. Remove Element — Stable In-Place Compaction

**Problem:** Given an integer array and a value `val`, remove all occurrences of `val` in place, preserving the relative order of retained values. Return `k`, the number of retained elements; only the first `k` positions matter.

Example:

```text
nums = [5, 1, 5, 4]
val = 5
k = 2
valid prefix = [1, 4]
```

Same-direction pointers: the for-each loop implicitly advances the read position; `slow` is the only explicit index, representing the next write position and retained count. The write position never overtakes the read position, so unread elements are safe. Write the retained value before advancing `slow`. This stable variant is stronger than the order-independent LeetCode 27 requirement.

**Invariant:** Before processing each value, `nums[0 ... slow-1]` contains exactly the retained values from the original processed prefix, in their original order.

**Pseudocode:**

```text
function removeElement(nums, val):
    slow = 0
    for each num in nums:
        if num != val:
            nums[slow] = num
            slow++
    return slow
```

**Java implementation:** [RemoveElement.java](RemoveElement.java).

**Complexity:** `O(n)` time and `O(1)` extra space.

**Strong articulation:** “I scan every value and write only retained elements into the valid prefix; the next write position is the final count.”

## 4. Remove Duplicates from Sorted Array

**Problem:** Given a nondecreasing integer array, keep exactly one copy of every distinct value in place. Return the number `k` of unique values, which must occupy the first `k` positions in sorted order.

Example:

```text
nums = [0, 0, 1, 1, 1, 2, 2, 3, 3, 4]
k = 5
valid prefix = [0, 1, 2, 3, 4]
```

Sorted order makes duplicates adjacent. With `slow` as the next write position, compare each candidate against the last retained value at `slow - 1`. Handle the empty array first.

| Meaning of `slow` | Start (nonempty) | Compare | Return |
| --- | --- | --- | --- |
| Next write position (used here) | `1` | `nums[slow - 1]` | `slow` |
| Last retained index | `0` | `nums[slow]` | `slow + 1` |

**Invariant:** Before processing `fast`, the prefix ending just before `slow` contains exactly the distinct values from the original processed prefix, in sorted order.

**Pseudocode:**

```text
function removeDuplicates(nums):
    if length(nums) == 0:
        return 0
    slow = 1
    for fast from 1 to length(nums) - 1:
        if nums[fast] != nums[slow - 1]:
            nums[slow] = nums[fast]
            slow++
    return slow
```

**Java implementation:** [RemoveDuplicatesSortedArray.java](RemoveDuplicatesSortedArray.java).

**Complexity:** `O(n)` time and `O(1)` extra space.

**Strong articulation:** “I compare each candidate with the last retained value, writing only new values and returning the unique prefix length.”

## 5. Move Zeroes

**Problem:** Move every zero in an integer array to the end in place while preserving the original relative order of all nonzero elements. The method does not return a new array.

Example:

```text
nums = [0, 1, 0, 3, 12]
nums becomes [1, 3, 12, 0, 0]
```

Compact nonzero values with a read and write pointer, then fill the remaining suffix with zeros. Swapping with the opposite end could change nonzero order.

**Invariant:** During compaction, the prefix before `slow` contains exactly the nonzero values from the original processed prefix in order. During filling, positions already filled in the remaining suffix are zero.

**Pseudocode:**

```text
function moveZeroes(nums):
    slow = 0
    for fast from 0 to length(nums) - 1:
        if nums[fast] != 0:
            nums[slow] = nums[fast]
            slow++
    while slow < length(nums):
        nums[slow] = 0
        slow++
```

**Java implementation:** [MoveZeroes.java](MoveZeroes.java).

**Complexity:** `O(n)` time (two sequential linear phases) and `O(1)` extra space.

**Strong articulation:** “I compact nonzero values without changing their order, then fill the remaining positions with zeros.”

## 6. Squares of a Sorted Array

**Problem:** Given a nondecreasing integer array `nums`, return a new nondecreasing array of the squared values. Assume each square fits in a Java `int`, as required by the existing implementation.

Example:

```text
nums = [-4, -1, 0, 3, 10]
answer = [0, 1, 9, 16, 100]
```

The largest remaining square must come from an endpoint because the original array is sorted. Use `left`, `right` and a descending output index `write`. Consume only the larger endpoint; use `left <= right` to include the middle value. Java `^` is XOR, not exponentiation.

**Invariant:** All positions after `write` hold the largest already-selected squares in their correct final positions; `[left, right]` contains exactly the unconsumed values.

**Pseudocode:**

```text
function sortedSquares(nums):
    result = new array of length(nums)
    left = 0
    right = length(nums) - 1
    write = right
    while left <= right:
        a = nums[left] * nums[left]
        b = nums[right] * nums[right]
        if a > b:
            result[write] = a
            left++
        else:
            result[write] = b
            right--
        write--
    return result
```

**Java implementation:** [SortedSquares.java](SortedSquares.java).

**Complexity:** `O(n)` time, `O(n)` required output space and `O(1)` auxiliary working space.

**Strong articulation:** “I select the larger endpoint square and fill the result from right to left until all values are consumed.”

## 7. Merge Sorted Array

**Problem:** Given two nondecreasing arrays, merge the first `m` valid values of `nums1` and the `n` values of `nums2` into `nums1` in place. `nums1` has length `m + n`, with its final `n` positions reserved as workspace.

Example:

```text
nums1 = [1, 2, 3, 0, 0, 0], m = 3
nums2 = [2, 5, 6],          n = 3
nums1 becomes [1, 2, 2, 3, 5, 6]
```

Use one pointer per input and a write pointer. Start from the end so unprocessed values in `nums1` are never overwritten. If `nums2` is exhausted, remaining `nums1` values are already positioned.

**Invariant:** Positions after `write` contain the largest merged values in their correct final positions; the unconsumed input prefixes are still available.

**Pseudocode:**

```text
function merge(nums1, m, nums2, n):
    first = m - 1
    second = n - 1
    write = m + n - 1
    while first >= 0 and second >= 0:
        if nums1[first] > nums2[second]:
            nums1[write] = nums1[first]
            first--
        else:
            nums1[write] = nums2[second]
            second--
        write--
    while second >= 0:
        nums1[write] = nums2[second]
        second--
        write--
```

**Java implementation:** [MergeSortedArray.java](MergeSortedArray.java).

**Complexity:** `O(m + n)` worst-case time and `O(1)` extra space.

**Strong articulation:** “I merge the largest remaining values into the available suffix, avoiding overwrites of unprocessed input.”

## 8. Valid Palindrome II

**Problem:** Given a string `s`, return whether it can become a palindrome after deleting at most one character. No deletion is required when the input is already a palindrome.

Example:

```text
s = "aba"   -> true
s = "abca"  -> true  # delete b or c
s = "deeee" -> true  # delete d
s = "abc"   -> false
```

Compare mirrored characters normally. At the first mismatch, at least one of the mismatched characters must be removed (or an equivalent deletion can be moved to that boundary). Check both possible remaining ranges without allocating substrings. The helper does not permit further deletions.

**Invariant:** Before the first mismatch, all mirrored pairs outside `[left, right]` are equal and no deletion has been used.

**Pseudocode:**

```text
function validPalindrome(s):
    left = 0
    right = length(s) - 1
    while left < right:
        if s[left] != s[right]:
            return isPalindromeRange(s, left + 1, right)
                or isPalindromeRange(s, left, right - 1)
        left++
        right--
    return true

function isPalindromeRange(s, left, right):
    while left < right:
        if s[left] != s[right]:
            return false
        left++
        right--
    return true
```

**Java implementation:** [ValidPalindromeII.java](ValidPalindromeII.java).

**Complexity:** `O(n)` time (main scan plus at most two range scans) and `O(1)` extra space.

**Strong articulation:** “At the first mismatch, I test skipping either endpoint with a plain palindrome check, allowing no second deletion.”

## 9. Container With Most Water

**Problem:** Given nonnegative heights at unit-spaced indices, choose two distinct lines maximizing `(right - left) * min(height[left], height[right])`. Assume the maximum area fits in a Java `int`; return the maximum area.

Example:

```text
height = [1, 8, 6, 2, 5, 4, 8, 3, 7]
answer = 49  # indices 1 and 8: width 7, height 7
```

Begin at opposite endpoints for maximum width. After evaluating the area, move the shorter boundary: keeping it while decreasing width cannot improve that pair's area. If heights tie, either endpoint may move.

**Invariant:** `maxArea` is the largest area examined so far; any better unexplored pair must have both boundaries within `[left, right]`.

**Pseudocode:**

```text
function maxArea(height):
    left = 0
    right = length(height) - 1
    maxArea = 0
    while left < right:
        area = (right - left) * min(height[left], height[right])
        maxArea = max(maxArea, area)
        if height[left] < height[right]:
            left++
        else:
            right--
    return maxArea
```

**Java implementation:** [ContainerWithMostWater.java](ContainerWithMostWater.java).

**Complexity:** `O(n)` time and `O(1)` extra space.

**Strong articulation:** “I evaluate the current container and discard its shorter boundary because keeping it cannot improve area at a smaller width.”

## 10. 3Sum

**Problem:** Given an integer array `nums`, return all unique value triplets whose sum is zero, using three distinct indices. The order of triplets and their values in the returned result does not matter. Sorting the input in place is allowed in this implementation.

Example:

```text
nums = [-1, 0, 1, 2, -1, -4]
answer = [[-1, -1, 2], [-1, 0, 1]]
```

Sort, fix an anchor `i`, then search the suffix using opposite-direction pointers. Skip duplicate anchors and, after a match, move both pointers and skip duplicate endpoint values. Stop once the anchor is positive. Widen before summing to avoid overflow.

| Alternative | Time | Extra working space |
| --- | --- | --- |
| Three nested loops | `O(n³)` | Deduplication-dependent |
| Anchor + HashSet | Expected `O(n²)` | `O(n)` for lookup, plus deduplication if needed |
| Sort + Two Pointers | `O(n²)` | Sorting-dependent |

**Invariant:** For the current anchor, every valid value pair not already recorded must lie inside `[left, right]`; completed anchors and skipped duplicate values cannot add new unique triplets.

**Pseudocode:**

```text
function threeSum(nums):
    result = empty list
    if nums is null or length(nums) < 3:
        return result
    sort(nums)
    for i from 0 to length(nums) - 3:
        if nums[i] > 0:
            break
        if i > 0 and nums[i] == nums[i - 1]:
            continue
        left = i + 1
        right = length(nums) - 1
        while left < right:
            sum = widen(nums[i]) + nums[left] + nums[right]
            if sum < 0:
                left++
            else if sum > 0:
                right--
            else:
                result.add([nums[i], nums[left], nums[right]])
                left++
                right--
                while left < right and nums[left] == nums[left - 1]:
                    left++
                while left < right and nums[right] == nums[right + 1]:
                    right--
    return result
```

**Java implementation:** [ThreeSum.java](ThreeSum.java).

**Complexity:** `O(n²)` time (sorting plus at most `n` linear suffix scans). The scan itself uses `O(1)` working space; sorting auxiliary space depends on the Java implementation (often described as `O(log n)` stack space for in-place quicksort-style sorting, not an API guarantee). Returned triplets use `O(r)` space for `r` results.

**Strong articulation:** “I sort, fix each distinct anchor, and use a linear two-pointer search with duplicate skipping to emit each triplet once.”
