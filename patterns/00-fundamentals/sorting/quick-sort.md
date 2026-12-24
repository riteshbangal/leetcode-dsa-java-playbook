# Quick Sort

[Sorting Fundamentals](README.md) · [Roadmap](roadmap.md)

> **Intuition:** Choose a pivot (here, the last element). Partition the original array so smaller elements go to its left and greater or equal elements go to its right. Put the pivot in its final position, then recursively sort both remaining ranges. Unlike Merge Sort, no merging is needed.

| Best | Average | Worst | Auxiliary space | In-place | Stable | Adaptive |
| --- | --- | --- | --- | --- | --- | --- |
| O(n log n) | O(n log n) | O(n²) | O(log n) average; O(n) worst | Yes, excluding stack | No | No |

## 1. Partition walkthrough

Use the last element as pivot (Lomuto partition).

| Step | Array | first | second |
| --- | --- | ---: | ---: |
| Initial | [5, 3, 8, 1, 4] | 0 | 0 |
| Skip 5 | [5, 3, 8, 1, 4] | 0 | 1 |
| Move 3 | [3, 5, 8, 1, 4] | 1 | 2 |
| Skip 8 | [3, 5, 8, 1, 4] | 1 | 3 |
| Move 1 | [3, 1, 8, 5, 4] | 2 | 4 |
| Place pivot | [3, 1, 4, 5, 8] | 2 | 4 |

Pivot index = 2. Recursively sort indices 0..1 and 3..4.

**Invariant:** Before each scan, indices left..first-1 contain keys smaller than pivot; first..second-1 contain keys greater than or equal to pivot; second..right-1 are unprocessed. The pivot remains at right until the final swap.

## 2. Derive the partition helper

| Variable | Initial value | Responsibility |
| --- | --- | --- |
| first | left | Next slot for a smaller element |
| second | left | Scan unprocessed elements |
| pivot | nums[right] | Fixed pivot value |

```text
function partition(nums, left, right):
    first = left
    second = left
    pivot = nums[right]

    while second < right:
        if nums[second] < pivot:
            swap(nums[first], nums[second])
            first++
        second++

    nums[right] = nums[first]
    nums[first] = pivot
    return first
```

The final two assignments are equivalent to swapping first and right because pivot holds the original right value. Partition takes Θ(m) time and O(1) auxiliary space for a range of m elements.

## 3. Integrate recursive division

```text
function quickSort(nums, left, right):
    if left >= right:
        return

    pivotIndex = partition(nums, left, right)
    quickSort(nums, left, pivotIndex - 1)
    quickSort(nums, pivotIndex + 1, right)

quickSort(nums, 0, nums.length - 1)
```

Both boundaries are inclusive. Empty and singleton ranges are base cases. Unlike the copying Merge Sort implementation, Quick Sort passes the same array to each recursive call.

| Common mistake | Correction |
| --- | --- |
| Create separate subarrays | Pass inclusive index ranges |
| Stop when left <= right | Stop when left >= right |
| Start pointers at zero | Start both at left |
| Choose right - 1 as pivot | Choose right |
| Scan through the pivot | Stop at second < right |
| Include pivot in recursive ranges | Exclude its final index |

## 4. Java implementation

```java
class QuickSort {
    static void quickSort(int[] nums) {
        quickSort(nums, 0, nums.length - 1);
    }

    static void quickSort(int[] nums, int left, int right) {
        if (left >= right) {
            return;
        }

        int pivotIndex = partition(nums, left, right);
        quickSort(nums, left, pivotIndex - 1);
        quickSort(nums, pivotIndex + 1, right);
    }

    static int partition(int[] nums, int left, int right) {
        int first = left;
        int second = left;
        int pivot = nums[right];

        while (second < right) {
            if (nums[second] < pivot) {
                int temp = nums[first];
                nums[first] = nums[second];
                nums[second] = temp;
                first++;
            }
            second++;
        }

        nums[right] = nums[first];
        nums[first] = pivot;
        return first;
    }
}
```

Assumes non-null input. Sorts the original array. The helper is named partition rather than getPivotIndex because it rearranges elements as well as returning the pivot index.

## 5. Time and space complexity

Partition scans m - 1 elements for a range of size m. Total work depends on the partition balance.

| Case | Recursion depth | Time | Stack space |
| --- | --- | --- | --- |
| Best (balanced) | O(log n) | Θ(n log n) | O(log n) |
| Average (random permutation of distinct keys) | Expected O(log n) | Expected Θ(n log n) | Expected O(log n) |
| Worst (one-sided) | O(n) | Θ(n²) | O(n) |

Balanced recurrence: T(n) = 2T(n/2) + Θ(n), approximately, giving Θ(n log n).

Worst-case recurrence: T(n) = T(n-1) + Θ(n), giving Θ(n²).

### Already sorted input

| Range | Pivot | Comparisons |
| --- | --- | ---: |
| [1, 2, 3, 4, 5] | 5 | 4 |
| [1, 2, 3, 4] | 4 | 3 |
| [1, 2, 3] | 3 | 2 |
| [1, 2] | 2 | 1 |

Total comparisons = n(n-1)/2. Sorted input is a worst case for this pivot strategy. Reverse-sorted and all-equal inputs also yield one-sided partitions.

Partition itself uses O(1) auxiliary space; recursive stack frames determine overall auxiliary space. Deep recursion can cause StackOverflowError in Java.

## 6. Sorting properties

| Property | Result | Question to remember |
| --- | --- | --- |
| In-place (conventional) | Yes | Does it modify the original array without allocating another array? |
| Strictly in-place | No | Does it use O(1) auxiliary space, including stack frames? |
| Stable | No | Does it preserve the relative order of equal keys? |
| Adaptive | No | Does it exploit existing order to perform less work? |

Stability counterexample: [3A, 3B, 2] becomes [2, 3B, 3A] after partitioning. Equal keys have reversed relative order.

In-place is about memory, not whether elements move. Adaptivity is about exploiting existing order, not whether the output differs from the input. This implementation performs quadratic work on already sorted input.

## 7. When to use it

| Use / understand | Avoid |
| --- | --- |
| General array sorting with low extra array storage | Guaranteed worst-case O(n log n) requirements |
| Partition-based selection | Stability requirements |
| Randomized or robust pivot strategies | Fixed last pivot on sorted or duplicate-heavy inputs |

Randomizing the pivot gives expected O(n log n) time for distinct keys but does not eliminate the worst case or solve all-equal input with this two-way partition. Three-way partitioning handles duplicate-heavy inputs better. Recursing on the smaller range and iterating over the larger can bound stack usage by O(log n), even when time is quadratic.

**DSA connections:** Divide and Conquer, Recursion, Two Pointers, Quickselect (kth smallest/largest).

## 8. Interview revision

> I select the last element as pivot and use two pointers to collect smaller elements in a contiguous prefix. I place the pivot at its final index and recursively sort the ranges on either side. Balanced partitions give Θ(n log n) time; one-sided partitions give Θ(n²). The algorithm is conventionally in-place, unstable and non-adaptive, with recursion stack space of O(log n) on average and O(n) in the worst case.

| Quick check | Expected |
| --- | --- |
| [] or [7] | Unchanged |
| [5, 3, 8, 1, 4] | [1, 3, 4, 5, 8] |
| [1, 2, 3, 4, 5] | Unchanged; worst case |
| [5, 4, 3, 2, 1] | [1, 2, 3, 4, 5]; worst case |
| [3, 3, 3] | Unchanged; worst case |
| [3, -1, 3, 0] | [-1, 0, 3, 3] |
