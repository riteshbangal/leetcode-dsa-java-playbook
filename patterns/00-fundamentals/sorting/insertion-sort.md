# Insertion Sort

[Sorting Fundamentals](README.md) · [Roadmap](roadmap.md)

> **Intuition:** Treat the first element as a sorted prefix. Pick the next element as a key, shift larger elements in the prefix one position right, then insert the key into the gap. Repeat until the prefix covers the whole array, like arranging playing cards in your hand.

| Best | Average | Worst | Aux. space | In-place | Stable | Adaptive |
| --- | --- | --- | --- | :---: | :---: | :---: |
| O(n) | O(n²) | O(n²) | O(1) | ✓ | ✓ | ✓ |

## 1. Visual walkthrough

```text
          Sorted prefix     Unsorted
Start     [5]             | 3  8  1  4
Pass 1    [3  5]          | 8  1  4
Pass 2    [3  5  8]       | 1  4
Pass 3    [1  3  5  8]    | 4
Pass 4    [1  3  4  5  8] |
```

**Invariant:** Before processing index `i`, indices `0 … i-1` are sorted, but not necessarily in their final positions.

### Pass 3 — save, shift, insert

```text
Index       0  1  2  3  4
Original    3  5  8  1  4     key = 1

j = 2       3  5  8  8  4     Shift 8 right
j = 1       3  5  5  8  4     Shift 5 right
j = 0       3  3  5  8  4     Shift 3 right
j = -1                         Stop
Insert      1  3  5  8  4     nums[j+1] = key
```

The temporary duplicates are intentional: `key` preserves the overwritten value.

## 2. Derive the loops

| Variable | Meaning | Initial value / range |
| --- | --- | --- |
| `i` | Next unsorted index | 1 … n − 1 |
| `key` | Value to insert | nums[i] |
| `j` | Scan sorted prefix backwards | i − 1 |

```text
       smaller or equal   larger than key
       [ ...  nums[j]  |  ... ]
                       ↑
                  insert at j+1
```

Stop when `j < 0` or `nums[j] <= key`. Insert at `j+1`: immediately after the last smaller or equal element, or at index 0 if none exists.

### Pseudocode

```text
function insertionSort(nums):
    n = nums.length

    for i = 1 .. n-1:
        key = nums[i]
        j = i-1

        while j >= 0 AND nums[j] > key:
            nums[j+1] = nums[j]
            j--

        nums[j+1] = key
```

## 3. Optimization — shift instead of swap

```text
Adjacent swaps           Shifting (key = 1)
3  5  8  1               3  5  8  _
3  5  1  8               3  5  _  8
3  1  5  8               3  _  5  8
1  3  5  8               _  3  5  8
                         1  3  5  8
```

| Operation | Adjacent swaps | Shifting |
| --- | --- | --- |
| Move key past k larger elements | k swaps | k shifts + 1 insertion |
| Array writes | 2k | k + 1 |
| Auxiliary space | O(1) | O(1) |

Shifting saves writes for k > 1, not auxiliary space. Optionally skip the final write when `j == i-1` (no shifts).

**Common mistake:** Comparing against `nums[i]` after overwriting it. Always compare against the saved `key`.

## 4. Java implementation

```java
static void insertionSort(int[] nums) {
    for (int i = 1; i < nums.length; i++) {
        int key = nums[i];
        int j = i - 1;

        while (j >= 0 && nums[j] > key) {
            nums[j + 1] = nums[j];
            j--;
        }

        nums[j + 1] = key;
    }
}
```

**Boundary check:** Check `j >= 0` before accessing `nums[j]`. Non-null empty and singleton arrays require no special handling.

## 5. Time and space complexity

| Case | Time | Why? |
| --- | --- | --- |
| Best | Θ(n) | Already sorted: one key comparison per pass |
| Average | Θ(n²) | Random distinct keys: quadratic shifts on average |
| Worst | Θ(n²) | Reverse sorted: shift entire prefix each pass |
| Aux. space | O(1) | Fixed variables only |

```text
Reverse sorted, n = 5
Pass 1   ●          1 shift
Pass 2   ● ●        2 shifts
Pass 3   ● ● ●      3 shifts
Pass 4   ● ● ● ●    4 shifts

Total = 1 + 2 + … + (n − 1)
      = n(n − 1)/2 = Θ(n²)
```

More precisely, time is Θ(n + I), where I is the number of inversions (out-of-order pairs). Each shift removes one inversion.

## 6. Sorting properties

| Property | Result | Reason |
| --- | :---: | --- |
| In-place | ✓ | Constant auxiliary space |
| Stable | ✓ | Strict `>` never shifts equal keys past each other |
| Adaptive | ✓ | Fewer inversions mean fewer shifts |

```text
[3A, 3B, 1] → [1, 3A, 3B]
                   A still before B
```

Using `>=` instead of `>` can reverse equal-key records. No separate early termination flag is needed.

## 7. When to use it

| Use / understand | Avoid |
| --- | --- |
| Small or nearly sorted arrays | Large randomly ordered arrays |
| Incrementally maintaining a sorted prefix | Large reverse-sorted arrays |
| Stable sorting with constant extra space | When guaranteed O(n log n) time is required |

**DSA connection:** Maintaining a sorted prefix is useful for incremental ordering. Sorting also enables Two Pointers and Binary Search; account for the sorting cost. Binary search can locate the insertion position faster, but shifting still costs O(n) per insertion in the worst case.

## 8. Interview revision

> I maintain a sorted prefix, save the next key, shift larger elements right, and insert the key at j+1. The algorithm is stable, in-place and adaptive, with linear best-case and quadratic worst-case time.

| Quick check | Expected |
| --- | --- |
| `[]` or `[7]` | Unchanged |
| `[1, 2, 3]` | No shifts |
| `[3, 2, 1]` | 3 shifts |
| `[2, 1, 2, -1]` | `[-1, 1, 2, 2]` |
| `[3A, 3B, 1]` | `[1, 3A, 3B]` — stable |
