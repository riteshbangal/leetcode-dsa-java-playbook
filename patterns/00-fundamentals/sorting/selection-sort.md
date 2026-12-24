# Selection Sort

[Sorting Fundamentals](README.md) · [Roadmap](roadmap.md)

> **Intuition:** Start at the first unsorted position. Scan the entire remaining portion to find its minimum, remember its index, then swap it into that position. Move the boundary one step right and repeat. Each pass finalizes one smallest remaining element.

| Best | Average | Worst | Aux. space | In-place | Stable | Adaptive |
| --- | --- | --- | --- | :---: | :---: | :---: |
| O(n²) | O(n²) | O(n²) | O(1) | ✓ | ✗ | ✗ |

## 1. Visual walkthrough

### Pass 1 — remember the minimum index

```text
Index       0   1   2   3   4
Values      5   3   8   1   4
            ↑
         minIndex = 0
```

| j | Comparison | minIndex | Minimum |
| --- | --- | --- | --- |
| 1 | 3 < 5 ✓ | 1 | 3 |
| 2 | 8 < 3 ✗ | 1 | 3 |
| 3 | 1 < 3 ✓ | 3 | 1 |
| 4 | 4 < 1 ✗ | 3 | 1 |

```text
  5   3   8   1   4
  └───────────┘       Swap indices 0 and 3
          ↓
 [1]  3   8   5   4   Minimum finalized
```

### All passes — grow the sorted prefix

```text
         Final prefix     Unsorted
Start    [          ]  |  5  3  8  1  4
Pass 1   [1         ]  |  3  8  5  4    Swap 5, 1
Pass 2   [1  3      ]  |  8  5  4       No swap
Pass 3   [1  3  4   ]  |  5  8          Swap 8, 4
Pass 4   [1  3  4  5]  |  8             No swap
Result   [1  3  4  5  8]
```

**Invariant:** Before pass `i`, the first `i` elements are already in their final sorted positions.

## 2. Derive the loops

```text
Index      0  |  1   2   3   4
Values     1  |  3   8   5   4
                 ↑   └────────┘
                 i    j scans right
              minIndex = i initially
```

| Variable | Meaning | Inclusive range |
| --- | --- | --- |
| `i` | Target position | 0 … n − 2 |
| `j` | Candidate index | i + 1 … n − 1 |
| `minIndex` | Index of smallest key seen | i … j (after comparison) |

- Return the minimum **index**, not its value.
- Compare against `nums[minIndex]`, not always `nums[i]`.
- Swap only after the entire search. Immediate swaps produce exchange sort instead.

### Pseudocode

```text
function selectionSort(nums):
    n = nums.length

    for i = 0 .. n-2:
        minIndex = findMinIndex(nums, i)

        if minIndex != i:
            swap(nums[i], nums[minIndex])

function findMinIndex(nums, start):
    minIndex = start

    for j = start+1 .. nums.length-1:
        if nums[j] < nums[minIndex]:
            minIndex = j

    return minIndex
```

## 3. Optimizations

| Optimization | Benefit |
| --- | --- |
| Stop outer loop at n − 2 | Last element is automatically finalized |
| Swap only if `minIndex != i` | Avoid self-swaps |
| Bidirectional selection (optional variant) | Select min and max per pass; fewer passes, still quadratic time |

### Why no Bubble Sort-style early termination?

```text
Input:   [1, 5, 3, 4, 2]
Pass 1:  [1, 5, 3, 4, 2]   No swap
             └────────┘    Still unsorted!
```

| No swap in a full pass | Meaning |
| --- | --- |
| Bubble Sort | Entire array sorted |
| Selection Sort | Current position correct; suffix may be unsorted |

## 4. Java implementation

```java
static void selectionSort(int[] nums) {
    for (int i = 0; i < nums.length - 1; i++) {
        int minIndex = findMinIndex(nums, i);
        if (minIndex != i) {
            int temp = nums[i];
            nums[i] = nums[minIndex];
            nums[minIndex] = temp;
        }
    }
}

static int findMinIndex(int[] nums, int start) {
    int minIndex = start;
    for (int j = start + 1; j < nums.length; j++) {
        if (nums[j] < nums[minIndex]) {
            minIndex = j;
        }
    }
    return minIndex;
}
```

**Boundary check:** Input is non-null. Empty and singleton arrays require no special handling. The helper is called only with a valid start index.

## 5. Time and space complexity

| Case | Complexity | Why? |
| --- | --- | --- |
| Best | Θ(n²) | Sorted input still requires every search |
| Average | Θ(n²) | Same number of comparisons |
| Worst | Θ(n²) | Same number of comparisons |
| Aux. space | O(1) | Fixed variables and constant helper stack depth |

```text
n = 5
Pass 1   ● ● ● ●    n − 1
Pass 2   ● ● ●      n − 2
Pass 3   ● ●        n − 3
Pass 4   ●          1

Comparisons = n(n − 1) / 2 = Θ(n²)
Swaps       = 0 … n − 1 (n ≥ 1)
```

| Operation | Bubble Sort (optimized) | Selection Sort |
| --- | --- | --- |
| Best comparisons | n − 1 | n(n − 1)/2 |
| Worst comparisons | Θ(n²) | Θ(n²) |
| Worst swaps | Θ(n²) | n − 1 |

## 6. Sorting properties

| Property | Result | Reason |
| --- | :---: | --- |
| In-place | ✓ | Constant auxiliary space |
| Stable | ✗ | Non-adjacent swaps can reverse equal keys |
| Adaptive | ✗ | Comparisons independent of initial order |

```text
Equal keys: 5A and 5B

Before:  [5A, 5B, 1]
          └───────┘    Swap 5A with 1
After:   [1, 5B, 5A]
             B before A → unstable
```

Strict `<` does not guarantee stability: equal keys can cross indirectly. A stable variant shifts intervening elements instead of swapping, sacrificing the low-write advantage.

## 7. When to use it

| Use / understand | Avoid |
| --- | --- |
| Tiny arrays and learning invariants | Large datasets |
| When writes are costly relative to comparisons | Stability required |
| Constant auxiliary memory | Nearly sorted input: prefer Insertion Sort |

**DSA connection:** Sorted output enables Two Pointers, Binary Search and interval scans. For large inputs, prefer a more efficient sort so sorting does not dominate the overall complexity.

## 8. Interview revision

> I maintain a sorted prefix. For each position, I scan the remaining suffix, remember the minimum index and perform at most one swap. This gives quadratic comparisons in every case, linear worst-case swaps and constant auxiliary space.

| Quick check | Expected |
| --- | --- |
| `[]` or `[7]` | Unchanged |
| `[1, 2, 3]` | 3 comparisons, zero swaps |
| `[1, 3, 2]` | First pass no swap; must continue |
| `[2, 1, 2, -1]` | `[-1, 1, 2, 2]` |
| `[5A, 5B, 1]` | `[1, 5B, 5A]` — unstable |
