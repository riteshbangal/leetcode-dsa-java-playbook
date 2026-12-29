# Heap / Priority Queue

Workflow: **Candidate set → Priority → Heap invariant → Bounded state**.

A heap is useful when the problem repeatedly needs the current highest- or lowest-priority candidate while the candidate set changes. See [Problem Walkthrough](problem-walkthrough.md) for examples, traces and pseudocode.

## 1. Core Mental Model

```text
Problem statement → Identify active candidates
        ↓
Choose heap entry and priority → Decide what must be at the root
        ↓
Offer / peek / poll → Maintain candidate set → Return answer
```

| Concept | Meaning |
| --- | --- |
| Min-heap | Root has the smallest priority key |
| Max-heap | Root has the largest priority key |
| Heap entry | Value, point, map entry, or node retained as a candidate |
| Comparator | Defines the priority ordering |
| Bounded heap | Retains at most k candidates; root is the weakest retained candidate |

### Heap Is Not a Sorted Collection

A heap may internally look like:

```text
        2
       / \
      4   3
```

That is valid for a min-heap even though the level order is not globally sorted.

The only property required by the algorithms in this chapter is:

> `peek()` / `poll()` returns the current root candidate according to the comparator.

Therefore, never rely on iterating over `PriorityQueue` to produce ascending or descending order.

## 2. Pattern Recognition Map

| Recognition clue | Choose | Decision |
| --- | --- | --- |
| Repeated current largest/smallest | Max/min-heap | Poll the required extreme |
| Keep largest k | Bounded min-heap | Evict smallest retained value |
| Keep smallest k | Bounded max-heap | Evict largest retained value |
| Top k by frequency | HashMap + min-heap | Finalize frequencies first; retain strongest candidates |
| Streaming kth largest | Persistent min-heap | Update per incoming value |
| Merge sorted sources | Min-heap of active heads | Poll smallest and expose its successor |
| One-time maximum/minimum | Linear scan | Heap is unnecessary |

### Heap vs. Monotonic Stack

| Heap / Priority Queue | Monotonic Stack |
| --- | --- |
| Selects the current highest- or lowest-priority candidate | Resolves order-based neighbor relationships |
| Original position is often irrelevant | Index/order is central |
| Root is globally best among active candidates | Top is the latest unresolved candidate |
| Insert/remove usually costs `O(log h)` | Each item is usually pushed/popped once for amortized `O(n)` |
| Examples: top `k`, scheduling, merging sorted sources | Examples: next greater, previous smaller, histogram boundaries |

## 3. Variation Map

| Goal | Heap | Root means | Eviction rule |
| --- | --- | --- | --- |
| Repeated current maximum | Max-heap | Largest available item | `poll()` largest |
| Keep largest `k` | Min-heap of size `k` | Smallest among current top `k` | Remove root when size exceeds `k` |
| Keep smallest `k` | Max-heap of size `k` | Largest among current bottom `k` | Remove root when size exceeds `k` |
| Top K Frequent | Frequency map + bounded min-heap | Weakest retained frequency | Remove lowest-frequency entry when size exceeds `k` |
| Merge sorted sources | Min-heap of active candidates | Smallest next output | Poll root, then expose successor |
| Streaming kth largest | Persistent min-heap of size `k` | Current kth largest | Update on every `add()` |

The counterintuitive rule is worth memorizing only after understanding it:

```text
Keep largest k  -> min-heap of size k
Keep smallest k -> max-heap of size k
```

The root is the weakest member of the candidates currently being kept, so it is the easiest one to evict.

### Choose the Heap by What Must Be Easy to Remove

> **Do not choose min-heap or max-heap only from the final goal. Choose it from the candidate you need at the root — especially the candidate you may need to evict.**

This is the important distinction:

```text
Need smallest item immediately       -> min-heap
Need largest item immediately        -> max-heap

Keep largest k candidates            -> min-heap of size k
  root = smallest among the kept k
  root = weakest kept candidate
  evict root when size > k

Keep smallest k candidates           -> max-heap of size k
  root = largest among the kept k
  root = weakest kept candidate
  evict root when size > k
```

**Why K Closest uses a max-heap**

Suppose the values below represent distances and `k = 3`:

```text
1, 5, 2, 4, 7, 3
```

We want to keep only the **3 smallest distances seen so far**.

| Incoming | Candidates after insert | Root before eviction | Evicted if size > 3 | Kept candidates |
| ---: | --- | ---: | ---: | --- |
| 1 | {1} | **1** | — | {1} |
| 5 | {1, 5} | **5** | — | {1, 5} |
| 2 | {1, 2, 5} | **5** | — | {1, 2, 5} |
| 4 | {1, 2, 4, 5} | **5** | **5** | {1, 2, 4} |
| 7 | {1, 2, 4, 7} | **7** | **7** | {1, 2, 4} |
| 3 | {1, 2, 3, 4} | **4** | **4** | {1, 2, 3} |

The answer needs the **closest** points, but the heap root should be the **farthest currently retained point**, because that is the one we want to remove when a better candidate arrives.

> **For K Closest: keep the best `k` candidates, but expose the worst of those `k` at the root. That is why the bounded heap is a max-heap.**

Also remember: a heap does **not** maintain a guaranteed "second top". After `poll()`, the heap reheapifies and promotes the correct remaining min/max to the root.

### Chapter Status

**Completed: preliminary core coverage with six covered problems.**

Find Median from Data Stream is intentionally deferred to revision as the advanced two-heap composition problem. Preliminary completion does not mean independent mastery.

| Problem | Main idea | Learning status |
| --- | --- | --- |
| Last Stone Weight | Repeatedly remove the two largest values | Guided implementation |
| Kth Largest Element in an Array | Keep only the largest `k` values | Guided implementation |
| Top K Frequent Elements | Hash map + bounded heap ordered by frequency | Guided implementation |
| K Closest Points to Origin | Keep the smallest `k` computed priorities | Guided implementation |
| Kth Largest Element in a Stream | Persistent bounded heap across calls | Independently implemented after concept discussion |
| Merge k Sorted Lists | One active candidate per sorted list | Reference solution after guided reasoning |
| Find Median from Data Stream | Two heaps and balancing | Deferred to revision |

### Implementations

All chapter implementations and supporting code live directly in this folder.

| Problem | Implementation |
| --- | --- |
| Last Stone Weight | [LastStoneWeight.java](LastStoneWeight.java) |
| Kth Largest Element in an Array | [KthLargestElementInAnArray.java](KthLargestElementInAnArray.java) |
| Top K Frequent Elements | [TopKFrequentElements.java](TopKFrequentElements.java) |
| K Closest Points to Origin | [KClosestPointsToOrigin.java](KClosestPointsToOrigin.java) |
| Kth Largest Element in a Stream | [KthLargest.java](KthLargest.java) |
| Merge k Sorted Lists | [MergeKSortedLists.java](MergeKSortedLists.java) |
| Local linked-list node support | [ListNode.java](ListNode.java) |

No implementation is added for Find Median from Data Stream because it was intentionally deferred.

## 4. Common Invariant

The root is the highest-priority eligible candidate according to the comparator.

**Last Stone Weight**

> Before each smash, the max-heap contains exactly the stones still alive, and its root is the heaviest remaining stone.

**Kth Largest / bounded top `k`**

> After processing each value, the min-heap contains at most the largest `k` values seen so far. When it contains `k` values, the root is the kth largest among those processed values.

**Top K Frequent**

> After each completed frequency-map candidate is processed, the heap contains at most the `k` highest-frequency candidates seen so far, and the root is the weakest kept frequency.

**K Closest Points**

> After each point is processed, the max-heap contains at most the `k` closest points seen so far, and its root is the farthest point among those currently kept.

**Kth Largest in a Stream**

> The object permanently stores the largest `k` values seen in the stream, so the min-heap root is the current kth largest whenever at least `k` values exist.

**Merge k Sorted Lists**

> The min-heap contains the first unmerged node from each non-exhausted list. Its root is therefore the smallest value that can legally come next in the merged output.

## 5. Java Tools and Reusable Idioms

### PriorityQueue Operations

A heap guarantees the priority of its root. It does **not** guarantee that iteration produces sorted order.

```text
Min-heap:
    root = smallest priority

Max-heap:
    root = largest priority
```

For Java:

```java
PriorityQueue<Integer> minHeap = new PriorityQueue<>();

PriorityQueue<Integer> maxHeap =
        new PriorityQueue<>(Collections.reverseOrder());
```

The common operations are:

```java
heap.offer(value);   // insert
heap.peek();         // inspect root without removing
heap.poll();         // remove and return root
```

For a heap with `h` elements:

| Operation | Complexity |
| --- | ---: |
| `peek()` | `O(1)` |
| `offer()` | `O(log h)` |
| `poll()` | `O(log h)` |

### Java Comparator Rules

The queue may store integers, map entries, points, nodes, or custom objects. The comparator defines what "priority" means.

Frequency:

```java
(a, b) -> Integer.compare(a.getValue(), b.getValue())
```

Linked-list node value:

```java
(a, b) -> Integer.compare(a.val, b.val)
```

**Comparator direction: `a, b` vs `b, a`**

For Java's `PriorityQueue`, if:

```java
compare(a, b) < 0
```

then `a` comes before `b` in the comparator order. The root is a least element according to that order.

For normal integers:

```java
// Min-heap: smaller value gets higher priority
(a, b) -> Integer.compare(a, b)

// Max-heap: larger value gets higher priority
(a, b) -> Integer.compare(b, a)
```

For computed priorities such as squared distance:

```java
// Min-heap by distance: closest point at root
(a, b) -> Long.compare(distanceSquared(a), distanceSquared(b))

// Max-heap by distance: farthest point at root
(a, b) -> Long.compare(distanceSquared(b), distanceSquared(a))
```

> **Shortcut:** `a, b` keeps the natural ascending priority; `b, a` reverses it.

Squared distance for a max-heap:

```java
(a, b) -> Long.compare(distanceSquared(b), distanceSquared(a))
```

Prefer `Integer.compare` or `Long.compare` over subtraction such as:

```java
(a, b) -> b - a
```

because subtraction can overflow and produce incorrect ordering.

For squared coordinates, promote before multiplication:

```java
long distance =
        1L * x * x
        + 1L * y * y;
```

### Bounded Heap

```java
heap.offer(candidate);
if (heap.size() > k) {
    heap.poll();
}
```

Choose the comparator so the root is the candidate to discard.

## 6. Complexity

Let `n` be the number of input values/points, `m` the number of distinct values, `k` the requested candidate count (or number of lists), and `N` the total nodes across all input lists.

| Problem | Time | Auxiliary space |
| --- | --- | --- |
| Last Stone Weight | `O(n log(n + 1))` | `O(n)` |
| Kth Largest Array | `O(n log(k + 1))` | `O(k)` |
| Top K Frequent | Expected `O(n + m log(k + 1))` | `O(m + k)` |
| K Closest | `O(n log(k + 1))` | `O(k)` |
| Kth Largest stream constructor | `O(n log(k + 1))` | `O(k)` persistent state |
| One stream add | `O(log(k + 1))` amortized | `O(k)` persistent state; O(1) local variables |
| Merge k Sorted Lists | `O(k + N log(k + 1))` | `O(k)` |

The conventional shorthand is `O(n log k)` for k >= 2. Using `log(k + 1)` also captures constant work for k = 1. Merge's initial scan includes empty lists, hence its separate `O(k)` term. Returned output is excluded from auxiliary space. Java PriorityQueue insertion is amortized logarithmic including occasional backing-array resizing; individual resizing inserts may cost linear time.

## 7. Common Mistakes

| Mistake | Correct thinking |
| --- | --- |
| Using a heap just to find a one-time min or max. | Use a single scan. |
| Assuming a `PriorityQueue` is fully sorted. | Only the root is guaranteed. |
| Iterating over a heap and expecting priority order. | Poll repeatedly when sorted order is needed. |
| Using a max-heap for "keep largest `k`" instead of a bounded min-heap. | Keep largest k in a min-heap. |
| Using a min-heap for "keep smallest `k`" instead of a bounded max-heap. | Keep smallest k in a max-heap. |
| Forgetting that the root of a bounded heap is the eviction threshold. | Expose the weakest retained item. |
| Mixing the stored object with the property used for priority. | Define priority using the relevant field or score. |
| Updating heap priorities while a frequency is still changing instead of first completing the frequency map. | Complete the map before inserting entries. |
| Writing subtraction comparators that can overflow. | Use Integer.compare or Long.compare. |
| Squaring coordinates with `int` when a wider type may be needed. | Promote to long before multiplying, within the problem's coordinate constraints. |
| Rebuilding stream state on every call instead of keeping the heap as object state. | Keep k and heap as object fields. |
| Putting every node of every sorted list into the heap instead of one active node per list. | Offer the first non-null node of each list, then its successor. |
| Using `peek()` when the selected candidate must be removed; merging requires `poll()`. | Poll when consuming a candidate. |

## 8. Revision Checklist

- [ ] Can I explain what a heap guarantees and what it does not?
- [ ] Can I state the difference between `offer`, `peek`, and `poll`?
- [ ] Can I explain why `peek()` is `O(1)` but insertion/removal are logarithmic?
- [ ] Can I choose min-heap versus max-heap from the eviction rule?
- [ ] Can I derive why largest `k` uses a min-heap?
- [ ] Can I derive why smallest `k` uses a max-heap?
- [ ] Can I compare complex heap entries safely with `Integer.compare` / `Long.compare`?
- [ ] Can I explain why Top K Frequent is naturally a two-phase map-then-heap problem?
- [ ] Can I explain why the stream heap must persist between calls?
- [ ] Can I explain why Merge k Sorted Lists needs only one active candidate per list?
- [ ] Can I distinguish a priority candidate problem from a monotonic-stack relationship problem?
- [ ] During revision, can I derive and implement the two-heap median invariant independently?

### Interview Articulation Template

> I do not need full sorted order; I repeatedly need the current ___ candidate. I use a ___-heap because the root should represent ___. Each heap entry represents ___. I keep the heap at size ___, so when it grows too large I remove ___. The invariant is ___. The heap size is at most ___, making each insertion/removal `O(log ___)` and the total complexity ___.
