# Sliding Window — Problem Walkthrough

For each problem, identify the window form, define the state, state the validity or qualifying condition, and decide exactly when the answer is safe to update.

Indices start at `0`. Windows use inclusive boundaries `[left, right]`, so their size is `right - left + 1`. Pseudocode follows the repository Java implementations.

## 1. Maximum Sum Subarray of Size K

**Problem:** Given an integer array `nums` and an integer `k`, return the largest sum among all contiguous subarrays containing exactly `k` elements.

Example:

```text
nums = [2, 1, 5, 1, 3, 2]
k = 3
answer = 9  # [5, 1, 3]
```

This is a fixed-size window. `windowSum` stores the sum of the current range. Add the incoming value first; if the window becomes larger than `k`, remove the outgoing left value and advance `left`. Evaluate only when the restored window has size exactly `k`.

**Invariant:** At every evaluation point, `[left, right]` contains exactly `k` elements, `windowSum` equals their sum, and `maxSum` is the largest valid sum evaluated so far.

**Pseudocode:**

```text
function maxSumSubarrayOfSizeK(nums, k):
    left = 0
    windowSum = 0
    maxSum = -infinity

    for right from 0 to length(nums) - 1:
        windowSum += nums[right]

        if right - left + 1 > k:
            windowSum -= nums[left]
            left++

        if right - left + 1 == k:
            maxSum = max(maxSum, windowSum)

    return maxSum
```

**Java implementation:** [MaxSumSubarrayOfSizeK.java](MaxSumSubarrayOfSizeK.java).

**Complexity:** `O(n)` time and `O(1)` extra space.

**Strong articulation:** “I maintain the sum of one size-`k` window, adding the incoming value and removing the outgoing value instead of recomputing each overlapping sum.”

## 2. Maximum Average Subarray I

**Problem:** Given an integer array `nums` and an integer `k`, return the maximum average among all contiguous subarrays containing exactly `k` elements.

Example:

```text
nums = [1, 12, -5, -6, 50, 3]
k = 4
answer = 12.75  # [12, -5, -6, 50]
```

Every valid candidate has the same positive denominator `k`, so maximizing the average is equivalent to maximizing the size-`k` sum. Divide only after the best sum is known.

**Invariant:** At every evaluation point, `[left, right]` has exactly `k` elements, `windowSum` equals their sum, and `maxSum` is the largest valid window sum evaluated so far.

**Pseudocode:**

```text
function findMaxAverage(nums, k):
    left = 0
    windowSum = 0
    maxSum = -infinity

    for right from 0 to length(nums) - 1:
        windowSum += nums[right]

        if right - left + 1 > k:
            windowSum -= nums[left]
            left++

        if right - left + 1 == k:
            maxSum = max(maxSum, windowSum)

    return (double) maxSum / k
```

**Java implementation:** [MaximumAverageSubarray.java](MaximumAverageSubarray.java).

**Complexity:** `O(n)` time and `O(1)` extra space.

**Strong articulation:** “Because every candidate divides by the same `k`, I maximize the running size-`k` sum and divide once at the end.”

## 3. Maximum Number of Vowels in a Substring of Given Length

**Problem:** Given a string `s` and an integer `k`, return the maximum number of vowels in any substring of length exactly `k`.

Example:

```text
s = "abciiidef"
k = 3
answer = 3  # "iii"
```

This is a fixed-size count window. `vowelCount` stores the number of vowels currently inside `[left, right]`. When the window becomes oversized, remove the outgoing character's contribution and always move `left`, whether the outgoing character is a vowel or not.

**Invariant:** After expansion and any required shrinking, `vowelCount` equals the number of vowels in exactly the characters inside `[left, right]`.

**Pseudocode:**

```text
function maxVowels(s, k):
    left = 0
    vowelCount = 0
    maxVowels = 0

    for right from 0 to length(s) - 1:
        if isVowel(s[right]):
            vowelCount++

        if right - left + 1 > k:
            if isVowel(s[left]):
                vowelCount--
            left++

        if right - left + 1 == k:
            maxVowels = max(maxVowels, vowelCount)

    return maxVowels
```

**Java implementation:** [MaximumNumberOfVowels.java](MaximumNumberOfVowels.java).

**Complexity:** `O(n)` time and `O(1)` extra space.

**Strong articulation:** “I keep a size-`k` window and update only the vowel count contributed by the incoming and outgoing characters.”

## 4. Minimum Size Subarray Sum

**Problem:** Given an array of positive integers `nums` and a positive integer `target`, return the minimum length of a contiguous subarray whose sum is at least `target`; return `0` if no such subarray exists.

Example:

```text
target = 7
nums = [2, 3, 1, 2, 4, 3]
answer = 2  # [4, 3]
```

This is a variable-size minimum qualifying window. Positivity is crucial: expanding cannot decrease the sum, and shrinking cannot increase it. Once the sum reaches the target, record the current valid length before removing the left value, and keep shrinking while the window still qualifies.

**Invariant:** Before each shrinking step, `[left, right]` has `windowSum >= target`, so its length is valid to evaluate. When the loop ends, `windowSum < target`, while `minLength` preserves the smallest qualifying length seen so far.

**Pseudocode:**

```text
function minSubArrayLen(target, nums):
    left = 0
    windowSum = 0
    minLength = infinity

    for right from 0 to length(nums) - 1:
        windowSum += nums[right]

        while windowSum >= target:
            minLength = min(minLength, right - left + 1)
            windowSum -= nums[left]
            left++

    if minLength == infinity:
        return 0
    return minLength
```

**Java implementation:** [MinimumSizeSubarraySum.java](MinimumSizeSubarraySum.java).

**Complexity:** `O(n)` time and `O(1)` extra space.

**Strong articulation:** “With positive values, once the sum qualifies I repeatedly record and shrink, because every smaller still-valid window is a better candidate.”

## 5. Longest Substring Without Repeating Characters

**Problem:** Given a string `s`, return the length of the longest substring containing no repeated character.

Example:

```text
s = "pwwkew"
answer = 3  # "wke" or "kew"
```

This is a variable-size longest valid window. A set is enough because only membership matters. Before adding the incoming character, remove characters from the left until that character is no longer already inside the window.

**Invariant:** After shrinking and adding the incoming character, every character in `[left, right]` is unique, and `windowCharacters` contains exactly those characters.

**Pseudocode:**

```text
function lengthOfLongestSubstring(s):
    windowCharacters = empty set
    left = 0
    maxLength = 0

    for right from 0 to length(s) - 1:
        incoming = s[right]

        while incoming in windowCharacters:
            windowCharacters.remove(s[left])
            left++

        windowCharacters.add(incoming)
        maxLength = max(maxLength, right - left + 1)

    return maxLength
```

**Java implementation:** [LongestSubstringWithoutRepeatingCharacters.java](LongestSubstringWithoutRepeatingCharacters.java).

**Complexity:** Expected `O(n)` time and `O(min(n, alphabet size))` extra space.

**Strong articulation:** “I expand with `right`, and when the incoming character is already present I shrink until uniqueness is restored, then update the longest valid length.”

## 6. Max Consecutive Ones III

**Problem:** Given a binary array `nums` and an integer `k`, return the longest contiguous subarray that can become all ones after flipping at most `k` zeroes.

Example:

```text
nums = [1, 1, 0, 0, 1, 1, 1]
k = 1
answer = 4  # [0, 1, 1, 1]
```

Reframe the requirement as: find the longest window containing at most `k` zeroes. `zeroCount` is the window state. The window becomes invalid only when `zeroCount > k`, not when it equals `k`.

**Invariant:** After the shrinking loop, `[left, right]` contains at most `k` zeroes, `zeroCount` exactly describes that window, and `maxLength` is the largest valid length evaluated so far.

**Pseudocode:**

```text
function longestOnes(nums, k):
    left = 0
    zeroCount = 0
    maxLength = 0

    for right from 0 to length(nums) - 1:
        if nums[right] == 0:
            zeroCount++

        while zeroCount > k:
            if nums[left] == 0:
                zeroCount--
            left++

        maxLength = max(maxLength, right - left + 1)

    return maxLength
```

**Java implementation:** [MaxConsecutiveOnesIII.java](MaxConsecutiveOnesIII.java).

**Complexity:** `O(n)` time and `O(1)` extra space.

**Strong articulation:** “I treat `k` as a zero budget, expand freely, and shrink only when the current window contains more than `k` zeroes.”

## 7. Fruit Into Baskets

**Problem:** Given an integer array `fruits`, return the maximum number of fruits collectable from a contiguous range containing at most two distinct fruit types.

Example:

```text
fruits = [1, 2, 1, 2, 3]
answer = 4  # [1, 2, 1, 2]
```

This is a variable-size longest valid window. A frequency map is required instead of a set because when one occurrence leaves, the same fruit type may still remain elsewhere in the window. Remove a map key only when its frequency reaches zero.

**Invariant:** After shrinking, `frequencies` contains exactly the counts of the at-most-two fruit types inside `[left, right]`.

**Pseudocode:**

```text
function totalFruit(fruits):
    frequencies = empty map
    left = 0
    maxLength = 0

    for right from 0 to length(fruits) - 1:
        incoming = fruits[right]
        frequencies[incoming]++

        while size(frequencies) > 2:
            outgoing = fruits[left]
            frequencies[outgoing]--

            if frequencies[outgoing] == 0:
                remove outgoing from frequencies

            left++

        maxLength = max(maxLength, right - left + 1)

    return maxLength
```

**Java implementation:** [FruitIntoBaskets.java](FruitIntoBaskets.java).

**Complexity:** Expected `O(n)` time and `O(1)` extra space because a restored valid window contains at most two fruit types.

**Strong articulation:** “I maintain exact fruit frequencies, shrinking whenever a third type appears and removing a type only when its count becomes zero.”

## 8. Permutation in String

**Problem:** Given strings `s1` and `s2`, return `true` if `s2` contains a substring that is a permutation of `s1`.

Example:

```text
s1 = "ab"
s2 = "eidbaooo"
answer = true  # "ba"
```

A permutation must have the same length and the same character frequencies as `s1`, so this is a fixed-size frequency window of size `s1.length()`. Keep the target frequencies unchanged and mutate only the current-window frequencies.

**Invariant:** At every evaluation point, `[left, right]` contains exactly `s1.length()` characters and `windowFrequency` contains exactly their counts; `targetFrequency` remains unchanged.

**Pseudocode:**

```text
function checkInclusion(s1, s2):
    if length(s1) > length(s2):
        return false

    targetFrequency = frequency map of s1
    windowFrequency = empty map
    requiredSize = length(s1)
    left = 0

    for right from 0 to length(s2) - 1:
        incoming = s2[right]
        windowFrequency[incoming]++

        if right - left + 1 > requiredSize:
            outgoing = s2[left]
            windowFrequency[outgoing]--

            if windowFrequency[outgoing] == 0:
                remove outgoing from windowFrequency

            left++

        if right - left + 1 == requiredSize
           and targetFrequency == windowFrequency:
            return true

    return false
```

**Java implementation:** [PermutationInString.java](PermutationInString.java).

**Complexity:** With the repository's maps and a fixed lowercase-English alphabet, the effective time is `O(n)` and auxiliary space is `O(1)` with respect to input length. For a general unbounded character domain, describe map storage in terms of the number of distinct characters retained.

**Strong articulation:** “I slide a window whose size equals `s1`, maintain its exact frequencies, and return true when those frequencies equal the fixed target frequencies.”
