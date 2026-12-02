# Hashing — Problem Walkthrough

For each problem, identify what must be remembered: membership, frequency, index, or a grouping key. State what the set or map represents before deriving the algorithm.

Indices start at `0`; hash operations are assumed to take expected `O(1)` time. Links marked TODO point to existing Java stubs; the pseudocode documents the intended solution.

## 1. Contains Duplicate

**Problem:** Given an unsorted integer array, return `true` if any value appears at least twice.

Example:

```text
nums = [3, 6, 8, 6]
answer = true
```

A `HashSet` is sufficient because only membership matters.

**Invariant:** Before processing the current value, `seen` contains all distinct values from earlier positions.

**Pseudocode:**

```text
function containsDuplicate(nums):
    seen = empty set
    for x in nums:
        if x in seen:
            return true
        seen.add(x)
    return false
```

**Java implementation:** [ContainsDuplicate.java](ContainsDuplicate.java).

**Complexity:** Expected `O(n)` time and `O(n)` extra space.

**Strong articulation:** “I check the set before inserting each value, so a match proves an earlier occurrence.”

## 2. Two Sum — Unsorted Array, Return Indices

**Problem:** Given an unsorted integer array and a target, return the indices of two different elements whose sum equals the target.

Example:

```text
nums = [2, 7, 11, 15]
target = 9
answer = [0, 1]
```

For each value `x`, the required partner is `target - x`. Store indices because the output requires positions, not values.

**Invariant:** Before index `i`, `indexByValue` maps previously processed values to valid earlier indices.

**Pseudocode:**

```text
function twoSum(nums, target):
    indexByValue = empty map
    for i from 0 to length(nums) - 1:
        needed = target - nums[i]
        if needed in indexByValue:
            return [indexByValue[needed], i]
        indexByValue[nums[i]] = i
    return []    # If no pair exists; standard Two Sum guarantees a pair.
```

**Java implementation:** [TwoSum.java](TwoSum.java).

**Complexity:** Expected `O(n)` time and `O(n)` extra space.

**Strong articulation:** “I look up the complement before storing the current index, ensuring two distinct elements are used.”

## 3. Valid Anagram

**Problem:** Given two strings `s` and `t`, return `true` if they contain exactly the same characters with the same frequencies.

Example:

```text
s = "anagram", t = "nagaram"
answer = true

s = "aab", t = "abb"
answer = false
```

Equal sets of characters are not enough; the frequencies must also match.

**Invariant:** While scanning `t`, `freq[c]` equals the count of `c` in `s` minus its count in the processed prefix of `t`.

**Pseudocode:**

```text
function isAnagram(s, t):
    if length(s) != length(t):
        return false
    freq = empty map
    for c in s:
        freq[c] = freq.getOrDefault(c, 0) + 1
    for c in t:
        freq[c] = freq.getOrDefault(c, 0) - 1
        if freq[c] < 0:
            return false
    return true
```

**Java implementation:** [ValidAnagram.java](ValidAnagram.java).

**Complexity:** Expected `O(n)` time and `O(d)` extra space for equal-length strings of length `n`, where `d` is the number of distinct characters.

**Strong articulation:** “I count characters in the first string and consume those counts with the second. Equal lengths and no negative count prove an anagram.”

## 4. Unique Common Elements of Two Arrays

**Problem:** Return the distinct values present in both arrays, without requiring any particular output order.

Example:

```text
nums1 = [1, 2, 2, 4]
nums2 = [2, 2, 3, 4]
answer = [2, 4]
```

One set supports membership lookup; a second set prevents duplicate results.

**Invariant:** `set1` contains the distinct values of `nums1`, and `common` contains exactly the distinct shared values found in the processed prefix of `nums2`.

**Pseudocode:**

```text
function intersection(nums1, nums2):
    set1 = set of nums1
    common = empty set
    for x in nums2:
        if x in set1:
            common.add(x)
    return array(common)
```

**Java implementation:** [UniqueCommonElements.java](UniqueCommonElements.java).

**Complexity:** Expected `O(n + m)` time and `O(n + r)` extra space, excluding the returned array; `n` and `m` are input lengths and `r` is the number of distinct shared values.

**Strong articulation:** “I use one set for membership and another to collect each shared value only once.”

## 5. First / Last Occurrence Tracking

**Problem:** Given an unsorted string `s` and a target character, return its first and last indices using zero-based indexing. Return `-1` for each index if the target is absent.

Example:

```text
s = "abca"
target = 'a'
first = 0
last  = 3

target = 'z'
first = -1
last  = -1
```

### Variation A — Single target (linear scan)

No HashMap is needed when only one target is queried. Preserve the first matching index and update the last matching index whenever the target appears.

**Invariant:** After each processed prefix, `first` and `last` hold the earliest and latest matching indices, or `-1` if no match has been found.

**Pseudocode:**

```text
function firstAndLastOccurrence(s, target):
    first = -1
    last = -1

    for i from 0 to length(s) - 1:
        if s[i] == target:
            if first == -1:
                first = i
            last = i

    return [first, last]
```

**Complexity:** `O(n)` worst-case time and `O(1)` extra space.

**Strong articulation:** “For a single target, I scan once, preserve the first match and overwrite the last match.”

### Variation B — Multiple target queries (hashing)

If many queries use the same unchanged string, build two maps once and reuse them. For example, preprocessing `"abca"` gives `first = {a: 0, b: 1, c: 2}` and `last = {a: 3, b: 1, c: 2}`.

**Invariant:** After each processed prefix, `first` stores the earliest index of every seen character and `last` stores its latest index.

**Pseudocode:**

```text
function occurrenceMaps(s):
    first = empty map
    last = empty map

    for i from 0 to length(s) - 1:
        c = s[i]
        first.putIfAbsent(c, i)
        last[c] = i

    return (first, last)

function firstAndLastOccurrence(first, last, target):
    return [first.getOrDefault(target, -1),
            last.getOrDefault(target, -1)]

# Preprocess once, outside the query loop.
first, last = occurrenceMaps(s)

for target in queries:
    answer = firstAndLastOccurrence(first, last, target)
```

**Complexity:** Expected `O(n)` preprocessing time, expected `O(1)` time per query and `O(d)` extra space, where `d` is the number of distinct characters. For `q` queries, total expected time is `O(n + q)`, excluding storage for query outputs.

**Strong articulation:** “I use `putIfAbsent` for the first index and overwrite the last index. I build the maps once and reuse them for every query.”

**Java implementation:** [FirstLastOccurrenceTracking.java](FirstLastOccurrenceTracking.java) (TODO — existing stub). The current interface exposes separate single-target methods; the reusable maps above illustrate the multi-query variation.

## 6. First Unique Character in a String

**Problem:** Return the index of the first character whose total frequency is exactly one, or `-1` if none exists.

Example:

```text
s = "leetcode"
answer = 0

s = "aabb"
answer = -1
```

Count frequencies first, then scan the original string to preserve order. Hash map iteration order cannot establish the first index.

**Invariant:** During counting, `freq` holds exact prefix frequencies. During the second pass, all earlier indices have been ruled out as non-unique.

**Pseudocode:**

```text
function firstUniqChar(s):
    freq = empty map
    for c in s:
        freq[c] = freq.getOrDefault(c, 0) + 1
    for i from 0 to length(s) - 1:
        if freq[s[i]] == 1:
            return i
    return -1
```

**Java implementation:** [FirstUniqueCharacter.java](FirstUniqueCharacter.java).

**Complexity:** Expected `O(n)` time and `O(d)` extra space, where `d` is the number of distinct characters.

**Strong articulation:** “I count frequencies, then scan the original string to find the earliest character with frequency one.”

## 7. Longest Consecutive Sequence

**Problem:** Given an unsorted integer array, return the length of the longest sequence of consecutive values. Input positions do not matter.

Example:

```text
nums = [100, 4, 200, 1, 3, 2]
sequence = [1, 2, 3, 4]
answer = 4
```

A sequence starts at `x` only when `x - 1` is absent. Iterate over distinct set values to avoid recounting duplicate starts. Widen values before predecessor/successor arithmetic to avoid Java integer overflow.

**Invariant:** During expansion, every value from the start through `current` exists in the set; `best` stores the longest completed sequence.

**Pseudocode:**

```text
function longestConsecutive(nums):
    values = set of nums converted to wide integers
    best = 0
    for x in values:
        if x - 1 in values:
            continue
        current = x
        length = 1
        while current + 1 in values:
            current = current + 1
            length = length + 1
        best = max(best, length)
    return best
```

**Java implementation:** [LongestConsecutiveSequence.java](LongestConsecutiveSequence.java).

**Complexity:** Expected `O(n)` time and `O(n)` extra space. Each distinct value belongs to one run, so the total expansion work is linear.

**Strong articulation:** “I expand only from values without a predecessor, so each consecutive run is counted once.”

## 8. Group Anagrams — Grouping by Property

**Problem:** Group strings that are anagrams of each other. Group order is not required.

Example:

```text
strs = ["eat", "tea", "tan", "ate", "nat", "bat"]
answer = [["eat", "tea", "ate"], ["tan", "nat"], ["bat"]]
```

Sorting the characters creates a common signature: `eat`, `tea` and `ate` all become `aet`. Store the original words, not the signatures, in the groups.

**Invariant:** After each processed word, every key in `groups` represents one sorted signature and its list contains exactly the processed words with that signature.

**Pseudocode:**

```text
function groupAnagrams(strs):
    groups = empty map
    for word in strs:
        key = string(sort(characters(word)))
        if key not in groups:
            groups[key] = empty list
        groups[key].append(word)
    return list(groups.values())
```

**Java implementation:** [GroupAnagrams.java](GroupAnagrams.java).

**Complexity:** Expected `O(n · k · log(k + 1) + n)` time and `O(n · (k + 1))` space including keys and groups, where `n` is the number of words and `k` is the maximum word length.

**Strong articulation:** “I use sorted characters as the group key and append each original word to its matching group.”

**Improvement — frequency-based signature (lowercase English letters):**

Instead of sorting each word, count its characters in a fixed `int[26]` array. Anagrams have identical frequency vectors, so serialize the counts using `Arrays.toString(freq)` as the map key. Delimiters preserve the boundaries between counts; do not use `int[]` directly as a key because Java arrays use identity-based equality.

```java
private String generateKey(String str) {
    int[] freq = new int[26];
    for (int i = 0; i < str.length(); i++) {
        freq[str.charAt(i) - 'a']++;
    }
    return Arrays.toString(freq);
}
```

Replace `sortStr(word)` with `generateKey(word)`; the grouping logic remains unchanged.

| Approach | Expected time (for k >= 2) |
| --- | --- |
| Sorted signature (comparison-sorting bound) | `O(n · k log k)` |
| Fixed-alphabet frequency signature | `O(n · k)` |

More generally, frequency counting takes expected `O(n · (k + 1))` time, including empty words. With 26 fixed-size Java integer counters, the serialized keys have bounded length, so auxiliary key and map storage is `O(n)`; group lists also hold `O(n)` references to the original strings. The helper uses `O(1)` extra working space. The improvement eliminates sorting, rather than merely reducing constant overhead.

The linked Java file currently uses the sorted-signature approach with `computeIfAbsent` and `new ArrayList<>(groupMap.values())`; the frequency signature above is an optional optimization, not a change to that implementation.


## 9. Pair With Absolute Difference `k`

**Problem:** Return `true` if two distinct array positions contain values whose absolute difference is exactly `k`. A negative `k` cannot have a match.

Example:

```text
nums = [3, 1, 7, 5]
k = 2
answer = true
```

For current value `x`, either `x - k` or `x + k` can be a partner. Use wide integers for arithmetic, as the existing Java implementation does.

**Invariant:** Before processing `x`, `seen` contains all distinct values from earlier positions.

**Pseudocode:**

```text
function hasPairWithDifferenceK(nums, k):
    if k < 0:
        return false
    seen = empty set of wide integers
    for num in nums:
        x = widen(num)
        if x - k in seen or x + k in seen:
            return true
        seen.add(x)
    return false
```

**Java implementation:** [MatchingDifferenceByK.java](MatchingDifferenceByK.java).

**Complexity:** Expected `O(n)` time and `O(n)` extra space.

**Strong articulation:** “I check both possible partners before inserting the current value, which also handles `k = 0` correctly.”

## 10. First Value Whose Second Occurrence Is Encountered

**Problem:** Return the first value that becomes a duplicate while scanning from left to right. Return `-1` if none exists (the revision convention for this custom problem).

Example:

```text
nums = [7, 3, 5, 3, 9, 7]
answer = 3
```

The answer is determined by the earliest second occurrence, not by the earliest first occurrence.

**Invariant:** Before each iteration, `seen` contains all distinct earlier values; no duplicate has yet been encountered if the scan has continued.

**Pseudocode:**

```text
function firstDuplicateValue(nums):
    seen = empty set
    for x in nums:
        if x in seen:
            return x
        seen.add(x)
    return -1
```

**Java implementation:** [FirstDuplicateValue.java](FirstDuplicateValue.java).

**Complexity:** Expected `O(n)` time and `O(n)` extra space.

**Strong articulation:** “I scan left to right and return the first value already present in the set.”

## 11. First Value Whose Third Occurrence Is Encountered

**Problem:** Return the first value whose third occurrence is reached while scanning left to right. Return `-1` if none exists (the revision convention for this custom problem).

Example:

```text
nums = [4, 7, 4, 4, 7]
answer = 4
```

A set cannot distinguish between one, two or three occurrences; store a frequency per value. Increment before checking the threshold: checking for `3` before incrementing would detect the fourth occurrence.

**Invariant:** After processing each value, `freq` contains the exact counts in the processed prefix.

**Pseudocode:**

```text
function firstValueWithThirdOccurrence(nums):
    freq = empty map
    for num in nums:
        count = freq.getOrDefault(num, 0) + 1
        freq[num] = count
        if count == 3:
            return num
    return -1
```

**Java implementation:** [FirstThirdOccurrence.java](FirstThirdOccurrence.java).

**Complexity:** Expected `O(n)` time and `O(n)` extra space.

**Strong articulation:** “I increment each value's frequency and return immediately when a count reaches three.”

## 12. Contains Nearby Duplicate — Distance ≤ `k`

**Problem:** Given an integer array `nums` and an integer `k`, return `true` if two distinct indices `i` and `j` satisfy `nums[i] == nums[j]` and `abs(i - j) <= k`. Otherwise, return `false`.

Example:

```text
nums = [1, 2, 3, 1]
k = 3 -> true
k = 2 -> false

nums = [1, 2, 1, 1]
k = 3 -> true  (indices 0 and 2, distance 2)
k = 1 -> true  (indices 2 and 3, distance 1)
```

### Approach A — HashMap (latest index)

For each value, remember its latest index. The latest occurrence minimizes the distance to the current index. Check for an earlier match before updating the index.

**Invariant:** Before processing index `i`, the map stores the latest index of every previously encountered value.

**Pseudocode:**

```text
function containsNearbyDuplicate(nums, k):
    if k <= 0:
        return false

    map = empty map
    for i from 0 to length(nums) - 1:
        num = nums[i]

        if map.containsKey(num):
            previousIndex = map.get(num)
            if i - previousIndex <= k:
                return true

        map.put(num, i)

    return false
```

Use `<= k`, not `== k`. Use `put`, not `putIfAbsent`, because an earlier occurrence may be too far away while a more recent occurrence is close enough.

**Java implementation:** [ContainsNearbyDuplicate.java](ContainsNearbyDuplicate.java).

**Complexity:** Expected `O(n)` time and `O(d)` extra space, where `d` is the number of distinct values (worst case `O(n)`).

**Strong articulation:** “I track the latest index of each value and check whether its distance from the current index is at most k.”

### Approach B — HashSet + Sliding Window (space optimization)

Only the previous `k` positions can match the current index, so a bounded set is sufficient.

**Invariant:** Before index `i`, `window` contains the values from indices `max(0, i-k)` through `i-1`. These values are distinct whenever the scan has not already returned `true`.

**Pseudocode:**

```text
function containsNearbyDuplicate(nums, k):
    if k <= 0:
        return false
    window = empty set
    for i from 0 to length(nums) - 1:
        if nums[i] in window:
            return true
        window.add(nums[i])
        if size(window) > k:
            window.remove(nums[i - k])
    return false
```

**Complexity:** Expected `O(n)` time and `O(min(n, k + 1))` extra space for positive `k`, including the temporary insertion before eviction; `O(1)` extra space for `k <= 0`.

**Strong articulation:** “I check the previous k positions for a duplicate and evict the oldest value after insertion.”

### Recognition Rule — Index Distance

| | At most `k` | At least `k` |
| --- | --- | --- |
| Condition | `distance <= k` | `distance >= k` |
| Objective | Minimize distance | Maximize distance |
| Store | Latest index | First index |
| Map operation | `map.put(num, i)` | `map.putIfAbsent(num, i)` |
| Time | Expected `O(n)` | Expected `O(n)` |
| Space | `O(n)` | `O(n)` |

> **Common rule:** Check whether a previous occurrence exists before comparing distances.
