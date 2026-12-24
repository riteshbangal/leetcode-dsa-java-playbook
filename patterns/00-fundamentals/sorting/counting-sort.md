# Counting Sort

[Sorting Fundamentals](README.md) · [Roadmap](roadmap.md)

**Priority:** Recommended

> **Intuition:** Find the minimum and maximum integer values, allocate a frequency array for that range, and count each value using its offset as an index. Scan the counters in ascending index order and write each value back as many times as it occurs. No pairwise ordering comparisons are needed; sort by value, not frequency.

| Best | Average | Worst | Auxiliary space | In-place | Stable | Adaptive |
| --- | --- | --- | --- | --- | --- | --- |
| O(n + k) | O(n + k) | O(n + k) | O(k) | No | Record stability not preserved | No |

*Frequency reconstruction variant; k = max − min + 1. Stable output-array variant uses O(n + k) space.*

## 1. Visual walkthrough

```text
nums = [4, 2, 2, 8, 3, 3, 1]
min = 1, max = 8
```

For the initial non-negative version, allocate `max + 1` counters. Java initializes every counter to zero. The key trick is that **the input value becomes the frequency array index**: `freq[num]++` is equivalent to `freq[num] = freq[num] + 1`.

| Input | Updated counter | Frequency array (indices 0–8) |
|---|---|---|
| Initial | — | 0 0 0 0 0 0 0 0 0 |
| 4 | freq[4] = 1 | 0 0 0 0 1 0 0 0 0 |
| 2 | freq[2] = 1 | 0 0 1 0 1 0 0 0 0 |
| 2 | freq[2] = 2 | 0 0 2 0 1 0 0 0 0 |
| 8 | freq[8] = 1 | 0 0 2 0 1 0 0 0 1 |
| 3 | freq[3] = 1 | 0 0 2 1 1 0 0 0 1 |
| 3 | freq[3] = 2 | 0 0 2 2 1 0 0 0 1 |
| 1 | freq[1] = 1 | 0 1 2 2 1 0 0 0 1 |

Each counter is independent. No HashMap, HashSet or contains check is required.

Traverse indices in ascending order, writing each index as many times as its counter. Zero counters require no writes.

```text
index:  0 1 2 3 4 5 6 7 8
freq:   0 1 2 2 1 0 0 0 1
output: [1, 2, 2, 3, 3, 4, 8]
```

## 2. Derive the three-step algorithm

Assume a non-empty array of non-negative integers and a feasible counter array size.

```text
// Step 1: Find maximum
max = nums[0]
for num in nums:
    max = Math.max(max, num)

// Step 2: Populate frequency array
freq = int[max + 1]
for num in nums:
    freq[num]++

// Step 3: Reconstruct sorted array
resIndex = 0
for i = 0..freq.length-1:
    for j = 0..freq[i]-1:
        nums[resIndex] = i
        resIndex++
return nums
```

The original learner solution used a separate result array and skipped zero counters explicitly. Both are unnecessary: all input information has already been counted, and the inner loop executes zero times for zero counters. Rewriting the original array saves O(n) additional memory.

## 3. Handle negative numbers using an offset

Find both minimum and maximum. Map a value to index `num - min`, and restore it with `i + min`. No shifted copy of the input is needed.

```text
nums = [-3, 2, -1, 2, 0]
min = -3, max = 2
k = max - min + 1 = 6

value: -3 -2 -1  0  1  2
index:  0  1  2  3  4  5
freq:   1  0  1  1  0  2

output: [-3, -1, 0, 2, 2]
```

## 4. Java implementation

```java
public void countingSort(int[] nums) {
    if (nums.length <= 1) return;

    // Step 1: Find minimum and maximum
    int min = nums[0];
    int max = nums[0];
    for (int num : nums) {
        min = Math.min(min, num);
        max = Math.max(max, num);
    }

    // Step 2: Populate frequency array
    long range = (long) max - min + 1;
    if (range > Integer.MAX_VALUE) {
        throw new IllegalArgumentException("Value range too large");
    }
    int[] freq = new int[(int) range];
    for (int num : nums) {
        freq[num - min]++;
    }

    // Step 3: Reconstruct sorted array
    int resIndex = 0;
    for (int i = 0; i < freq.length; i++) {
        for (int j = 0; j < freq[i]; j++) {
            nums[resIndex++] = i + min;
        }
    }
}
```

The long calculation avoids integer overflow in the range. Even a representable range may exceed the JVM array limit or available memory. In production, enforce a practical memory budget or choose another sort before allocation. The method assumes non-null input.

## 5. Time and space complexity

`n` = number of elements; `k` = number of possible integer values in the allocated range (not maximum frequency).

| Operation | Time |
|---|---|
| Find min and max | Θ(n) |
| Initialize counters | Θ(k) |
| Count elements | Θ(n) |
| Scan counters | Θ(k) |
| Write elements | Θ(n) |

For n >= 2, best, average and worst time are Θ(n + k), parameterized by n and k. Auxiliary space is Θ(k). The nested reconstruction loops are additive, not multiplicative: the sum of all counters is n.

### Why quadratic sorting can be faster

For `[4, 2, 100000, 1]`, n = 4 and k = 100000.

```text
Illustrative growth expressions (logarithmic bar scale)
Merge Sort     n log₂ n       8  ████
Bubble Sort    n²            16  █████
Counting Sort  n + k    100004  ████████████████████
```

These are complexity expressions, not exact operation counts or benchmark timings. The logarithmic scale makes the smaller values visible. Counting Sort must scan 100,000 counters for just four elements. Big-O alone does not determine actual runtime; consider all independent parameters and input characteristics.

| Input | n | k (offset version) | Counter payload |
|---|---:|---:|---:|
| [4, 2, 8, 1] | 4 | 8 | 32 bytes |
| [4, 2, 1000000000, 1] | 4 | 1000000000 | ~4 GB |

Java int counters use four bytes each, excluding array overhead.

## 6. Sorting properties

| Property | Frequency reconstruction |
|---|---|
| Comparison-based | No (ordering does not compare pairs of keys; min/max discovery uses comparisons) |
| Strictly in-place | No |
| Stable | Does not preserve associated record identities; equal primitive integers are indistinguishable |
| Adaptive | No, not to existing order |
| Auxiliary space | Θ(k) |

### Stable Counting Sort — preview for Radix Sort

For records with equal keys, stability means retaining their original relative order. Plain frequency reconstruction loses record identity. A stable variant counts keys, computes cumulative frequencies (prefix sums), then traverses input records right-to-left, placing each record at `--freq[key - min]` in a separate output array. Cumulative counts initially represent exclusive ending positions. This preserves the order of equal keys and uses Θ(n + k) time and Θ(n + k) auxiliary space. This variant is a preview, not yet practiced in this lesson.

## 7. When to use or avoid

Use for bounded integer domains such as scores, ages, character codes or frequency-based tasks. Stable Counting Sort is a building block for least-significant-digit Radix Sort. Avoid for large sparse ranges, limited memory or arbitrary floating-point values. A HashMap can count sparse keys but still needs ordered key traversal or sorting to produce sorted output.

## 8. Interview revision

- Why does `freq[num]++` count duplicates independently?
- Why is the counter size `max - min + 1`?
- Why do nested reconstruction loops take Θ(n + k)?
- Why can Bubble Sort outperform Counting Sort on small sparse inputs?
- How does offset indexing support negative numbers?
- Why does the stable variant need cumulative counts and a separate output?

Quick checks: empty array, singleton, duplicates, all equal, negative-only, mixed signs, already sorted, and a range too large to allocate safely.
