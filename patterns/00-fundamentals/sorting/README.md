# Sorting Fundamentals

> **Sort:** Rearrange elements according to a defined order without adding or removing elements.

[Algorithm comparison](#3-algorithm-comparison) · [DSA applications](#4-sorting-in-dsa) · [Roadmap](roadmap.md)

## 1. The idea

```text
Unsorted               Ascending              Descending

5  3  8  1  4    →     1  3  4  5  8     or   8  5  4  3  1
```

| Term | Remember |
| --- | --- |
| Key | Value/property used to order elements |
| Comparison | Decide which key comes first |
| Swap | Exchange two elements |
| Pass | One traversal of a portion of the input |
| Sorted region | Elements already in order; not necessarily at their final indices |

### Different ways to sort

```text
                         SORTING
                            │
             ┌──────────────┴──────────────┐
         Compare keys                 Exploit key structure
             │                             │
       ┌─────┼──────────┐             Counting Sort
       │     │          │             Radix Sort
     Simple  Divide &   Heap-based
             Conquer
       │     │          │
     Bubble  Merge      Heap
     Select  Quick
     Insert
```

**Key note:** General comparison sorting requires Ω(n log n) comparisons in the worst case. Counting/Radix Sort use additional assumptions about the keys.

## 2. Three sorting properties

### In-place → Extra memory

```text
In-place                          Extra storage

Original array                    Original array
[ 5  3  1 ]                       [ 5  3  1 ]
      │                                 │
      ▼                                 ▼
[ 1  3  5 ]                       [ 1  3  5 ]  ← New buffer
 Same array
```

- **In-place (conventional array sorting):** Modify the original array without allocating another array, using constant extra storage for the local rearrangement. Recursive stack space is reported separately.
- **Strictly in-place:** O(1) total auxiliary space, including the recursion stack.
- Count recursive stack frames too when stating space complexity.

### Stable → Relative order of equal keys

Sort records by score. The letters identify different records.

```text
Original:       [ 3A, 1, 3B, 2 ]

Stable:         [ 1, 2, 3A, 3B ]  A still before B ✓
Unstable:       [ 1, 2, 3B, 3A ]  B now before A   ✗
```

Both outputs are sorted. Only the first preserves the original **relative order** of equal keys, not their original indices.

### Adaptive → Exploit existing order

Optimized Bubble Sort, with five elements:

```text
Already sorted  [1, 2, 3, 4, 5]   ████         4 comparisons
Nearly sorted   [1, 2, 4, 3, 5]   ███████      7 comparisons
Reverse sorted  [5, 4, 3, 2, 1]   ██████████  10 comparisons
```

Ask: does the algorithm perform less work when the input is already or nearly sorted? Adaptivity is about exploiting existing order, not whether elements move. An adaptive sort can do less work on ordered inputs. It does not guarantee fast execution for every nearly sorted input.

## 3. Algorithm comparison

### Strategy

| Algorithm | Core idea |
| --- | --- |
| [Bubble Sort](bubble-sort.md) | Compare and swap out-of-order neighbors. Each pass moves the largest remaining element to the end; shrink the unsorted region and repeat. |
| [Selection Sort](selection-sort.md) | Scan the unsorted suffix for its minimum index, then swap that element into the first unsorted position. Grow the finalized prefix. |
| [Insertion Sort](insertion-sort.md) | Save the next element, shift larger elements in the sorted prefix right, and insert it into the gap. Grow the sorted prefix. |
| [Merge Sort](merge-sort.md) | Split recursively into single-element arrays, then merge sorted halves in order until the entire array is sorted. |
| [Quick Sort](quick-sort.md) | Choose a pivot, partition smaller keys to its left and greater or equal keys to its right, then recursively sort both sides. |
| [Heap Sort](heap-sort.md) | Build a Max Heap, swap its root with the last active element, shrink the heap and sift down. Repeat to finalize the sorted suffix. |
| [Counting Sort](counting-sort.md) | Count each integer using its value (or offset) as a frequency-array index. Scan counters in ascending order and reconstruct the sorted values. |
| [Radix Sort](radix-sort.md) | Group by units digit, collect buckets in digit order preserving insertion order, then repeat for tens, hundreds and higher digits. |

### Complexity

| Algorithm | Best | Average | Worst | Auxiliary space |
| --- | --- | --- | --- | --- |
| Bubble (optimized) | O(n) | O(n²) | O(n²) | O(1) |
| Selection | O(n²) | O(n²) | O(n²) | O(1) |
| Insertion | O(n) | O(n²) | O(n²) | O(1) |
| Merge | O(n log n) | O(n log n) | O(n log n) | O(n) |
| Quick | O(n log n) | O(n log n) | O(n²) | O(log n) avg; O(n) worst |
| Heap | O(n log n)¹ | O(n log n) | O(n log n) | O(1) |
| Counting (reconstruction) | O(n + k) | O(n + k) | O(n + k) | O(k) |
| Radix (LSD) | O(n + d(n + b)) | O(n + d(n + b)) | O(n + d(n + b)) | O(n + b) |

`n` = items · `k` = integer key range · `d` = digit passes · `b` = radix

### Properties

| Algorithm | Strictly in-place² | Stable | Adaptive |
| --- | :---: | :---: | :---: |
| Bubble (optimized) | ✓ | ✓ | ✓ |
| Selection | ✓ | ✗ | ✗ |
| Insertion | ✓ | ✓ | ✓ |
| Merge | ✗ | ✓ | ✗ |
| Quick | ✗² | ✗ | ✗ |
| Heap | ✓ | ✗ | ✗ |
| Counting (reconstruction) | ✗ | Not record-stable | ✗ |
| Radix (LSD) | ✗ | ✓ | ✗ |

> **Assumptions:** Common array implementations: standard top-down Merge Sort (no early merge skipping), recursive Quick Sort (randomized pivot for expected performance), iterative Heap Sort, frequency-reconstruction Counting Sort (stable output-array variant requires O(n + k) auxiliary space) and stable LSD Radix Sort. Equal-key handling can change stability.
>
> ¹ Conventional distinct-key Heap Sort analysis; some implementations run faster on all-equal input.
>
> ² Strict O(1) auxiliary memory: Quick Sort is conventionally in-place because it partitions in the original array without allocating another array, but is not strictly in-place because it uses a recursion stack.

## 4. Sorting in DSA

```text
Input  ──→  Sort  ──→  Exploit ordering  ──→  Result

          O(n log n)      Often O(n)
          comparison      for a scan
          sort
```

| Pattern | What sorting enables |
| --- | --- |
| [Two Pointers](../../02-two-pointers/) | Move pointers by sum comparisons; skip duplicates (3Sum). |
| [Binary Search](../../05-binary-search/) | Eliminate half of the search space using order. |
| [Intervals](../../12-intervals/) | Sort by start, then merge overlapping intervals. |
| Greedy | Order by the criterion required for a safe choice, e.g. earliest finishing interval. |
| Binary Search on Answer | Sort positions, then greedily test a minimum-distance candidate. |

**Before sorting, ask:**
- Does ordering help enough to justify the sorting cost?
- Does the problem require the original order or indices?
- Do I need the entire sorted result, or just a few extremes (heap)?

## 5. Java and interview revision

Use built-in sorting unless implementing the sort is the task. Avoid subtraction-based integer comparators (overflow risk).

[Java sorting fundamentals](java-sorting.md) — arrays, lists, comparators and multi-field sorting.

[Python sorting fundamentals](python-sorting.md) — built-in sorting, regular key functions, lambda and multi-field sorting.

For any sorting algorithm, explain:
- **Invariant:** What is guaranteed after each step?
- **Cost:** Best / average / worst time and auxiliary space?
- **Properties:** In-place / stable / adaptive?
- **Choice:** When is this algorithm useful, and when is it not?
