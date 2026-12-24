# Merge Sort

[Sorting Fundamentals](README.md) · [Roadmap](roadmap.md)

> **Intuition:** Recursively split the array into halves until each contains at most one element. Merge pairs of sorted halves by comparing their next available elements and copying them in order. Repeat the merging up the recursion tree until one sorted array remains. The actual sorting happens during merging.

| Best | Average | Worst | Aux. space | In-place | Stable | Adaptive |
| --- | --- | --- | --- | :---: | :---: | :---: |
| O(n log n) | O(n log n) | O(n log n) | O(n) | No | Yes | No |

## 1. Visual walkthrough

```text
                  [5, 3, 8, 1]
                  /          \
             [5, 3]          [8, 1]
             /    \          /    \
           [5]    [3]      [8]    [1]    Base cases
             \    /          \    /
             [3, 5]          [1, 8]
                  \          /
                  [1, 3, 5, 8]
```

Divide until each subarray has at most one element. Actual ordering happens during merging.

### Merge two sorted arrays — right to left

```text
Left   = [3, 5, 7]       i = 2
Right  = [1, 4, 8]       j = 2
Merged = [_, _, _, _, _, _]  k = 5
```

| Pick | i after | j after | k after | Merged |
| --- | ---: | ---: | ---: | --- |
| 8 | 2 | 1 | 4 | [_, _, _, _, _, 8] |
| 7 | 1 | 1 | 3 | [_, _, _, _, 7, 8] |
| 5 | 0 | 1 | 2 | [_, _, _, 5, 7, 8] |
| 4 | 0 | 0 | 1 | [_, _, 4, 5, 7, 8] |
| 3 | -1 | 0 | 0 | [_, 3, 4, 5, 7, 8] |
| 1 (remainder) | -1 | -1 | -1 | [1, 3, 4, 5, 7, 8] |

**Invariant:** The filled suffix of the output contains the largest elements of the combined input in their final sorted positions.

## 2. Derive the merge helper

| Pointer | Initial value | Responsibility |
| --- | --- | --- |
| i | left.length - 1 | Last unprocessed left element |
| j | right.length - 1 | Last unprocessed right element |
| k | merged.length - 1 | Next output position |

```text
function merge(left, right):
    merged = new array[left.length + right.length]
    i = left.length - 1
    j = right.length - 1
    k = merged.length - 1

    while i >= 0 AND j >= 0:
        if left[i] > right[j]:
            merged[k] = left[i]
            i--
        else:
            merged[k] = right[j]
            j--
        k--

    while i >= 0:
        merged[k] = left[i]
        i--
        k--

    while j >= 0:
        merged[k] = right[j]
        j--
        k--

    return merged
```

Index 0 is valid; -1 means exhausted. Both remainder loops are necessary because the result is a separate array. Merging arrays of sizes m and n takes Θ(m+n) time and Θ(m+n) output storage, with O(1) pointer space.

## 3. Integrate recursive division

```text
function mergeSort(nums):
    if nums.length <= 1:
        return nums

    mid = nums.length / 2
    left = nums[0:mid]
    right = nums[mid:nums.length]

    leftSorted = mergeSort(left)
    rightSorted = mergeSort(right)

    return merge(leftSorted, rightSorted)
```

Slices use inclusive start and exclusive end. Integer division rounds down.

| Common mistake | Correction |
| --- | --- |
| Start pointers at array length | Start at length - 1 |
| Stop at index 0 | Stop at -1 |
| Return an element at the base case | Return the array |
| Exclude mid-1 or the last element | Use half-open slices |
| Merge original halves | Merge returned sorted halves |

## 4. Java implementation

```java
import java.util.Arrays;

class MergeSort {
    static int[] mergeSort(int[] nums) {
        if (nums.length <= 1) {
            return nums;
        }

        int mid = nums.length / 2;
        int[] left = Arrays.copyOfRange(nums, 0, mid);
        int[] right = Arrays.copyOfRange(nums, mid, nums.length);

        int[] leftSorted = mergeSort(left);
        int[] rightSorted = mergeSort(right);

        return merge(leftSorted, rightSorted);
    }

    static int[] merge(int[] left, int[] right) {
        int[] merged = new int[left.length + right.length];
        int i = left.length - 1;
        int j = right.length - 1;
        int k = merged.length - 1;

        while (i >= 0 && j >= 0) {
            if (left[i] > right[j]) {
                merged[k--] = left[i--];
            } else {
                merged[k--] = right[j--];
            }
        }

        while (i >= 0) {
            merged[k--] = left[i--];
        }

        while (j >= 0) {
            merged[k--] = right[j--];
        }

        return merged;
    }
}
```

Assumes non-null input. The original array is not modified; capture the returned array. Empty and singleton inputs return the original reference.

## 5. Time and space complexity

```text
n = 8
Split depth 0:       8           Total size = 8
Split depth 1:     4   4         Total size = 8
Split depth 2:    2 2 2 2        Total size = 8
Split depth 3:   1 1 1 1 1 1 1 1 Base cases

Merge levels = log2(8) = 3
Work per merge level = Θ(n)
Total = Θ(n log n)
```

For arbitrary n, the maximum splitting depth is ceil(log2(n)) for n >= 1. The recurrence is T(n) = T(floor(n/2)) + T(ceil(n/2)) + Θ(n) for n > 1, with constant-time base cases.

| Case | Complexity | Reason |
| --- | --- | --- |
| Best | Θ(n log n) | Still splits and copies sorted input |
| Average | Θ(n log n) | Linear work per level |
| Worst | Θ(n log n) | Balanced recursive division |
| Peak live array storage | O(n) | Geometrically decreasing sizes along active recursion, plus retained sibling results |
| Recursion stack | O(log n) | Balanced recursive depth |
| Overall auxiliary space | O(n) | Arrays dominate stack |

**Important:** This copying implementation allocates Θ(n log n) array elements cumulatively over the entire execution, but only O(n) are live at once. Actual JVM heap usage depends on garbage collection. A reusable auxiliary buffer and index ranges reduce allocation churn.

## 6. Sorting properties

| Property | Result | Reason |
| --- | --- | --- |
| In-place | No | Allocates temporary arrays |
| Stable | Yes | Selects right element on ties when filling backwards |
| Adaptive | No | Standard version splits and merges even sorted input |

```text
Left [3A], Right [3B] — equal keys

Pick right first: [_, 3B] → [3A, 3B]  Stable
Pick left first:  [_, 3A] → [3B, 3A]  Unstable
```

For forward merging, choose left on ties instead. Stability concerns relative order, not memory.

**Optimization:** An index-range implementation can skip merging if the last sorted left element is <= the first sorted right element. With no unconditional copying, this can yield linear best-case time. Simply skipping comparisons in the copying implementation above does not eliminate its Θ(n log n) copying cost.

## 7. When to use it

| Use / understand | Avoid |
| --- | --- |
| Guaranteed O(n log n) sorting | Tight auxiliary memory budgets for arrays |
| Stable sorting of records | Tiny arrays where insertion sort is simpler |
| Linked-list sorting and external sorting variants | Unnecessary allocation churn in performance-critical code |

**DSA connections:** Divide and Conquer, Recursion, Two Pointers (LeetCode 88 — Merge Sorted Array), inversion counting, and merging sorted runs. Unlike LeetCode 88, this implementation creates a separate output array.

## 8. Interview revision

> I divide the array into halves until each has at most one element. I recursively sort each half and merge the returned sorted arrays using three pointers. There are logarithmically many levels, each doing linear work, giving Θ(n log n) time and O(n) peak auxiliary space. The standard implementation is stable but neither in-place nor adaptive.

| Quick check | Expected |
| --- | --- |
| [] or [7] | Unchanged |
| [5, 3, 8, 1] | [1, 3, 5, 8] |
| [5, 2, 1] | [1, 2, 5] — unequal split |
| [3, -1, 3, 0] | [-1, 0, 3, 3] |
| [3A, 3B] | [3A, 3B] — stable |
| merge([1, 2, 3], [4, 5, 6]) | [1, 2, 3, 4, 5, 6] — copy left remainder |
| merge([], [1, 2]) | [1, 2] — copy right remainder |
