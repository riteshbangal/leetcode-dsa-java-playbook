# Bubble Sort

[Sorting Fundamentals](README.md) · [Roadmap](roadmap.md)

> **Intuition:** Scan the unsorted portion from left to right, comparing neighboring elements and swapping them if they are out of order. Each pass pushes the largest remaining element to its final position at the right. Shrink the unsorted portion and repeat; stop early if a pass makes no swaps.

| Best | Average | Worst | Aux. space | In-place | Stable | Adaptive |
| --- | --- | --- | --- | :---: | :---: | :---: |
| O(n) | O(n²) | O(n²) | O(1) | ✓ | ✓ | ✓ |

*Optimized Bubble Sort, with early termination.*

## 1. Visual walkthrough

### Pass 1 — compare neighboring elements

```text
  5   3   8   1   4       Compare 5 > 3
  └───┘                    → Swap

  3   5   8   1   4       Compare 5 > 8
      └───┘                → No swap

  3   5   8   1   4       Compare 8 > 1
          └───┘            → Swap

  3   5   1   8   4       Compare 8 > 4
              └───┘        → Swap

  3   5   1   4  [8]      Largest is in its final position
```

### All passes — shrink the unsorted portion

```text
           Unsorted         Final sorted suffix
        ┌─────────────────┬───────────────────┐
Start   │ 5  3  8  1  4   │                   │
Pass 1  │ 3  5  1  4      │ 8                 │  4 comparisons
Pass 2  │ 3  1  4         │ 5  8              │  3 comparisons
Pass 3  │ 1  3            │ 4  5  8           │  2 comparisons
Pass 4  │ 1               │ 3  4  5  8        │  1 comparison
        └─────────────────┴───────────────────┘
Result    1  3  4  5  8
```

**Invariant:** Before pass `i` (zero-based), the last `i` elements are already in their final positions.

## 2. Derive the loops

```text
Example: n = 5, i = 1 (second pass)

Index     0   1   2   3  |  4
Values    3   5   1   4  |  8
          └───┘         |      j = 0
              └───┘     |      j = 1
                  └───┘ |      j = 2
                        |      Already final
```

| Variable | Meaning | Inclusive range |
| --- | --- | --- |
| `i` | Pass number / final suffix size | 0 … n − 2 |
| `j` | Left index of adjacent pair | 0 … n − i − 2 |

Compare **`nums[j]` and `nums[j+1]`**, not `nums[i]`.

### Basic pseudocode

```text
n = nums.length

for i = 0 .. n-2:
    for j = 0 .. n-i-2:
        if nums[j] > nums[j+1]:
            swap(nums[j], nums[j+1])
```

## 3. Optimization — early termination

> **No swaps in an entire pass = already sorted.**

```text
Input:  [1, 2, 4, 3, 5]
              └──┘
                 ↓ Swap

Pass 1: [1, 2, 3, 4, 5]    swapped = true
Pass 2: [1, 2, 3, 4, 5]    swapped = false → STOP
```

| Basic | Optimized |
| --- | --- |
| 10 comparisons | 7 comparisons |

A single comparison without a swap is **not** sufficient. Check after the inner loop.

### Optimized pseudocode

```text
n = nums.length

for i = 0 .. n-2:
    swapped = false

    for j = 0 .. n-i-2:
        if nums[j] > nums[j+1]:
            swap(nums[j], nums[j+1])
            swapped = true

    if swapped == false:
        break
```

## 4. Java implementation

```java
static void bubbleSort(int[] nums) {
    int n = nums.length;

    for (int i = 0; i < n - 1; i++) {
        boolean swapped = false;

        for (int j = 0; j < n - i - 1; j++) {
            if (nums[j] > nums[j + 1]) {
                int temp = nums[j];
                nums[j] = nums[j + 1];
                nums[j + 1] = temp;
                swapped = true;
            }
        }

        if (!swapped) {
            break;
        }
    }
}
```

**Boundary check:** Java uses `j < n - i - 1`, equivalent to inclusive `j <= n - i - 2`. Input is a non-null array; empty and singleton arrays need no special handling.

## 5. Time and space complexity

| Case | Basic | Optimized | Why? |
| --- | --- | --- | --- |
| Best | O(n²) | O(n) | Sorted input: one pass |
| Average | O(n²) | O(n²) | Random distinct keys: quadratic work |
| Worst | O(n²) | O(n²) | Reverse-sorted: every pass |
| Aux. space | O(1) | O(1) | Fixed variables only |

### Worst-case comparisons

```text
n = 5

Pass 1   ● ● ● ●     n − 1
Pass 2   ● ● ●       n − 2
Pass 3   ● ●         n − 3
Pass 4   ●           1

Total = (n − 1) + (n − 2) + … + 1
      = n(n − 1) / 2
      = Θ(n²)
```

In an already sorted array, optimized Bubble Sort makes only n − 1 comparisons for n ≥ 2. The optimization does not change the average or worst asymptotic complexity.

## 6. Sorting properties

| Property | Result | Reason |
| --- | :---: | --- |
| In-place | ✓ | Loop counters, temporary value and flag only |
| Stable | ✓ | Strict `>` never swaps equal keys |
| Adaptive | ✓ | Stops after a no-swap pass (optimized only) |

```text
Stable example:

[ 3A, 1, 3B ]  →  [ 1, 3A, 3B ]
                      A still before B

Using >= instead of > can reverse equal-key records.
```

Adaptive does not mean always fast on nearly sorted input: a small element at the far right moves left by only one position per pass.

## 7. When to use it

| Use / understand | Avoid |
| --- | --- |
| Learn adjacent comparisons and invariants | Large inputs: quadratic time |
| Demonstrate early termination and stability | General production sorting |
| Tiny arrays, as an educational choice | Prefer Insertion Sort for nearly sorted data |

**DSA connection:** Sorted output enables Two Pointers, Binary Search and interval scans. Include the sorting cost; Bubble Sort can dominate an otherwise efficient solution.

## 8. Interview revision

> I compare adjacent elements, swap out-of-order pairs and shrink the unsorted range after every pass. I stop early when a complete pass makes no swaps.

### Quick checks

| Input | Expected |
| --- | --- |
| `[]` or `[7]` | Unchanged |
| `[1, 2, 3]` | Stop after first pass |
| `[3, 2, 1]` | All passes required |
| `[2, 1, 2, -1]` | `[-1, 1, 2, 2]` |
