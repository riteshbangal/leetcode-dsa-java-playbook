# Heap Sort

[Sorting Fundamentals](README.md) · [Roadmap](roadmap.md)

> **Intuition:** Build a Max Heap in the original array so the largest element is at the root. Swap the root with the last active element, exclude that finalized element from the heap, and sift the new root down to restore the Max Heap. Repeat until the entire array is sorted.

**Revision status:** Covered; revisit needed. Practise deriving heapify and the bottom-up build independently.

| Best | Average | Worst | Auxiliary space | In-place | Stable | Adaptive |
| --- | --- | --- | --- | --- | --- | --- |
| O(n log n) (distinct keys) | O(n log n) | O(n log n) | O(1) iterative | Yes | No | No |

## 1. Heap fundamentals and walkthrough

![Max Heap: tree, array and index relationships](../../../assets/heap-sort-max-heap.svg)

A heap is a complete binary tree: all levels except possibly the last are full, and the last is filled left to right. A Max Heap requires every parent to be at least as large as each child; a Min Heap reverses this condition. Siblings have no ordering requirement. Even-sized heaps and nodes with only a left child are valid.

Java's PriorityQueue maintains a heap internally. Its default ordering is a Min Heap for integers; use new PriorityQueue<Integer>(Collections.reverseOrder()) for a Max Heap. offer inserts, peek reads the root, poll removes it and restores the heap. It does not fully sort after each operation. Heap Sort implements the underlying maintenance directly in the original array, without a separate PriorityQueue.

For zero-based index i: left = 2*i+1, right = 2*i+2, parent = (i-1)/2 (integer division, only for i > 0). A child exists only when its index is less than heapSize.

Start with [9, 7, 8, 2, 3, 5, 4]. Swap root 9 with the last element. The sorted suffix contains 9; the active heap is [4, 7, 8, 2, 3, 5].

```text
       4                 8                 8
     /   \             /   \             /   \
    7     8           7     4           7     5
   / \   /           / \   /           / \   /
  2   3 5           2   3 5           2   3 4
       swap 4,8  -->       swap 4,5  -->
```

| Step | Active heap | Sorted suffix |
| --- | --- | --- |
| Root swapped | [4,7,8,2,3,5] | [9] |
| Compare 4,7,8; swap with 8 | [8,7,4,2,3,5] | [9] |
| Compare 4,5; swap with 5 | [8,7,5,2,3,4] | [9] |

## 2. Derive heapify (sift-down)

Precondition: both child subtrees are already heaps; only the current root may violate the property. Scanning the entire array for the maximum and swapping once does not fix a violation lower in the tree. Compare only the parent and its immediate children, then follow the swapped child.

```text
function heapify(nums, heapSize, index):
    while index < heapSize / 2:
        maxIndex = index
        left = 2 * index + 1
        right = 2 * index + 2

        if left < heapSize AND nums[left] > nums[maxIndex]:
            maxIndex = left
        if right < heapSize AND nums[right] > nums[maxIndex]:
            maxIndex = right
        if maxIndex == index:
            break

        swap(nums[index], nums[maxIndex])
        index = maxIndex
```

Integer division is assumed. The loop condition excludes leaves and prevents overflow in child-index calculations for Java arrays. heapSize is exclusive, not the last index. Recursive alternative: replace the loop with one comparison round and, after a swap, call heapify recursively at maxIndex; return at a leaf or when no swap is needed. Iterative is preferred for constant auxiliary space.

## 3. Build and sort

Leaves already satisfy the heap property. The last non-leaf index is n/2 - 1. Process backwards so each node's child subtrees are heaps before heapifying it.

```text
function buildMaxHeap(nums):
    for i = nums.length / 2 - 1 down to 0:
        heapify(nums, nums.length, i)

function heapSort(nums):
    buildMaxHeap(nums)
    for i = nums.length - 1 down to 1:
        swap(nums[0], nums[i])
        heapify(nums, i, 0)
```

| Active heap | Sorted suffix |
| --- | --- |
| [9,7,8,2,3,5,4] | [] |
| [8,7,5,2,3,4] | [9] |
| [7,4,5,2,3] | [8,9] |
| [5,4,3,2] | [7,8,9] |
| [4,2,3] | [5,7,8,9] |
| [3,2] | [4,5,7,8,9] |
| [2] | [3,4,5,7,8,9] |

Invariant: active prefix is a Max Heap; suffix is sorted and contains the largest extracted keys.

## 4. Java implementation

```java
class HeapSort {
    static void heapSort(int[] nums) {
        int n = nums.length;
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(nums, n, i);
        }
        for (int i = n - 1; i > 0; i--) {
            swap(nums, 0, i);
            heapify(nums, i, 0);
        }
    }

    static void heapify(int[] nums, int heapSize, int index) {
        while (index < heapSize / 2) {
            int maxIndex = index;
            int left = 2 * index + 1;
            int right = 2 * index + 2;

            if (left < heapSize && nums[left] > nums[maxIndex]) {
                maxIndex = left;
            }
            if (right < heapSize && nums[right] > nums[maxIndex]) {
                maxIndex = right;
            }
            if (maxIndex == index) {
                break;
            }
            swap(nums, index, maxIndex);
            index = maxIndex;
        }
    }

    static void swap(int[] nums, int i, int j) {
        int temp = nums[i];
        nums[i] = nums[j];
        nums[j] = temp;
    }
}
```

Assumes non-null input. Empty and singleton arrays require no swaps.

## 5. Time and space complexity

| Operation | Time | Auxiliary space |
| --- | --- | --- |
| One heapify | O(log n) worst | O(1) iterative; O(log n) recursive |
| Bottom-up build | Θ(n) | O(1) iterative |
| Extraction phase | O(n log n) | O(1) iterative |
| Complete sort | Θ(n log n) average/worst for distinct keys | O(1) iterative |

Bottom-up build is linear, not tightly n log n: about half the nodes are leaves, about a quarter can move down one level, about an eighth two levels, etc. The weighted sum n/4 + 2n/8 + 3n/16 + ... is O(n). Distinct-key best case is Θ(n log n); all-equal input with early stopping takes Θ(n).

## 6. Sorting properties

Strictly in-place with iterative heapify; recursive heapify uses stack space. Unstable: [2A,2B,1] can become [1,2B,2A]. Non-adaptive to existing sorted order.

## 7. When to use it

Use when guaranteed O(n log n) worst-case time and constant extra memory matter. Avoid when stability is required; practical cache locality can be worse than Quick Sort.

**DSA connections:** PriorityQueue, Top K, kth largest, scheduling. Interview exercises: implement a heap, build a heap from an array, LeetCode 912 (Sort an Array), 215 (Kth Largest Element), 703 (Kth Largest in a Stream). Standard heap problems normally permit PriorityQueue unless prohibited.

## 8. Interview revision

> Build a Max Heap bottom-up in linear time. Repeatedly swap the root with the last active element, shrink the heap, and sift down by comparing the parent with its two children and following only the larger child when a swap is needed.

| Quick check | Expected |
| --- | --- |
| [] or [7] | Unchanged |
| [4,7,8,2,3,5] heapify at 0 | [8,7,5,2,3,4] |
| [9,7,8,2,3,5,4] sort | [2,3,4,5,7,8,9] |
| [3,-1,3,0] sort | [-1,0,3,3] |

Revisit: derive child indices, explain why scanning all elements is unnecessary, implement sift-down without hints, derive the build loop, and explain its linear time.
