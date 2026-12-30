# 06 | Practical Complexity Analysis

**Mandatory · Interview revision**

## 1. Amortized complexity — ArrayList resizing

> ```java
> List<Integer> nums = new ArrayList<>();
> for (int i = 0; i < n; i++) {
>     nums.add(i);
> }
> ```

A single append adds one element, regardless of the current list size.

```text
Available capacity           Full capacity
[10, 20, 30, _]              [10, 20, 30, 40]
           ↓ add(40)                    ↓ add(50)
[10, 20, 30, 40]             [10, 20, 30, 40, 50, _, _, _]
No copying                   Copy 4 existing elements
O(1)                         O(n) for this append
```

For a simplified doubling-capacity model, starting with capacity 1:

| Number of appends | Regular insertions | Resize copies |
|---:|---:|---:|
| 4 | 4 | 1 + 2 = 3 |
| 8 | 8 | 1 + 2 + 4 = 7 |
| 16 | 16 | 1 + 2 + 4 + 8 = 15 |

For powers of two, combined work = n + (n − 1) = 2n − 1 → **O(n)**. Geometric capacity growth gives the same asymptotic result for arbitrary n. Doubling is illustrative, not a guarantee of Java's exact growth policy.

- Single append: O(1) amortized, O(n) worst case.
- n appends: O(n) total time and O(n) list storage.
- Amortized analysis spreads the cost across a sequence; it does not rely on an input probability distribution as average-case analysis does.

## 2. Java and Python collection costs

Let n be the collection size. Assume constant-cost hashing, equality and comparisons. The structures themselves occupy O(n) storage when they hold n fixed-size entries.

| Operation | Java | Python | Time |
|---|---|---|---|
| Dynamic array append | `list.add(x)` | `lst.append(x)` | O(1) amortized |
| Indexed access/update | `list.get(i)` / `list.set(i,x)` | `lst[i]` / `lst[i] = x` | O(1) |
| List membership | `list.contains(x)` | `x in lst` | O(n) worst case |
| List insertion/removal at front | `list.add(0,x)` / `list.remove(0)` | `lst.insert(0,x)` / `lst.pop(0)` | O(n) |
| Map lookup | `map.get(key)` | `d.get(key)` | O(1) expected |
| Map insertion | `map.put(key,val)` | `d[key] = val` | O(1) expected amortized |
| Set membership | `set.contains(x)` | `x in s` | O(1) expected |
| Set insertion | `set.add(x)` | `s.add(x)` | O(1) expected amortized |
| Deque append | `dq.offerLast(x)` | `dq.append(x)` | O(1) amortized |
| Deque remove at front | `dq.pollFirst()` | `dq.popleft()` | O(1) |
| Heap insertion | `heap.offer(x)` | `heapq.heappush(h,x)` | O(log n) amortized upper bound |
| Heap remove root | `heap.poll()` | `heapq.heappop(h)` | O(log n) heap adjustment |
| Heap peek | `heap.peek()` | `h[0]` | O(1) |
| Heap search arbitrary value | `heap.contains(x)` | `x in h` | O(n) worst case |
| Bulk heap construction | Build heap from collection | `heapq.heapify(h)` | O(n) with bottom-up heapify |

Java types: ArrayList, HashMap, HashSet, ArrayDeque, PriorityQueue. Python: list, dict, set, collections.deque, heapq.

Hash-based expected bounds are not unconditional worst-case guarantees; collisions, costly key operations and resizing matter. Python list backing storage may also resize. For individual heap insertions, a resize may cost O(n).

### PriorityQueue — height, not number of nodes

> ```java
> PriorityQueue<Integer> minHeap = new PriorityQueue<>();
> PriorityQueue<Integer> maxHeap =
>     new PriorityQueue<>(Comparator.reverseOrder());
>
> for (int num : nums) minHeap.offer(num);
> ```

```text
          2    ← root (minimum)               Height: O(log n)
        /   \
       4     5
      / \   / \
     7   9 8   1  ← newly inserted element
               ↑
       1 moves along one path to the root, not every node.
```

A complete binary heap has logarithmic height. Thus heap adjustment is O(log n), n individual insertions take O(n log n) in the worst case, and the heap holds O(n) elements. Bulk bottom-up heapify is O(n), not O(n log n).

A heap guarantees the root has the minimum or maximum priority, but does not partition values like a binary search tree. Arbitrary membership may scan every element.

## 3. Hidden costs — count operations inside APIs

### Copying an array inside a loop

> ```java
> for (int i = 0; i < n; i++) {
>     int[] temp = nums.clone();
>     // use temp without retaining it
> }
> ```

If nums.length = n, each clone copies n elements, so n × n = **O(n²)** time. Only one size-n copy need be live at a time: **O(n)** auxiliary space. Cumulative allocation is O(n²), not peak live memory.

### Immutable string concatenation vs. StringBuilder

> ```java
> String result = "";
> for (char ch : chars) result = result + ch;
> return result;
> ```
>
> ```java
> StringBuilder result = new StringBuilder();
> for (char ch : chars) result.append(ch);
> return result.toString();
> ```

| Iteration | Concatenated string | Characters written |
|---:|---|---:|
| 1 | a | 1 |
| 2 | ab | 2 |
| 3 | abc | 3 |
| 4 | abcd | 4 |

For ordinary repeated concatenation, total copying/writing = 1 + 2 + … + n → O(n²). With a geometrically growing mutable buffer, appends plus the final conversion take O(n) total time.

| Metric | Concatenation | StringBuilder |
|---|---|---|
| Time | O(n²) | O(n) |
| Cumulative character allocation | O(n²) | O(n) |
| Peak auxiliary space | O(n) | O(n) |
| Returned string | O(n) | O(n) |

Previous strings need not remain reachable; the builder avoids repeated copying, not the need to hold n characters. Actual JVM allocation and GC overhead may differ from the live-memory model.

### Other costs to remember

| Operation / pattern | Cost |
|---|---|
| Copy n elements / slice length k | O(n) / O(k) time and new storage |
| Traverse n values | O(n) time |
| Standard comparison sort (e.g. merge sort) | O(n log n) time; auxiliary depends on algorithm |
| Sort, then scan | O(n log n) + O(n) = O(n log n) |

Do not assume built-in sorting is in-place or that a method call is constant time. Check the actual algorithm, implementation and input constraints when the choice matters.

## 4. Time–space trade-offs

### Example — Contains Duplicate

> ```java
> boolean containsDuplicate(int[] nums) {
>     for (int i = 0; i < nums.length; i++) {
>         for (int j = i + 1; j < nums.length; j++) {
>             if (nums[i] == nums[j]) return true;
>         }
>     }
>     return false;
> }
> ```
> Brute force: up to n(n − 1)/2 comparisons; no growing working data.
>
> ```java
> boolean containsDuplicate(int[] nums) {
>     Set<Integer> seen = new HashSet<>();
>     for (int num : nums) {
>         if (!seen.add(num)) return true;
>     }
>     return false;
> }
> ```
> HashSet: one expected-amortized constant-time insertion/check per element; store up to n distinct values.

| Approach | Time on worst-case input | Auxiliary | Preserves input? |
|---|---|---|---|
| Brute force | O(n²) | O(1) | Yes |
| HashSet | Expected O(n) | O(n) | Yes |
| Sort and scan (e.g. in-place heapsort) | O(n log n) | O(1) | No |

### Common DSA examples

| Problem | Memory-efficient approach | Faster or more targeted approach |
|---|---|---|
| Two Sum | Compare pairs: O(n²) time, O(1) extra | HashMap: expected O(n) time, O(n) extra |
| Contains Duplicate | Compare pairs: O(n²), O(1) | HashSet: expected O(n), O(n) |
| Range sum queries (immutable array) | Scan each range: O(n) worst per query, O(1) extra | Prefix sum: O(n) build, O(1) per query, O(n) extra |
| Top K largest (2 ≤ k ≤ n) | In-place heapsort: O(n log n), O(1) extra | Size-k min-heap: O(n log k), O(k) extra |
| Fibonacci | Naive recursion: O(2ⁿ) upper bound, O(n) stack | Memoization: expected O(n) time, O(n) stack + O(n) cache |

Space excludes returned output. Top K assumes unordered output; if sorted output is required, account for sorting the selected k elements. Prefix sums are most beneficial for repeated queries; a single query may not justify preprocessing.

Memoized Fibonacci uses more actual memory than naive recursion, but O(n) stack + O(n) cache remains O(n) asymptotic auxiliary space. A cache can be a map or an indexed array. Iterative Fibonacci improves **both** time and space over naive recursion: O(n) time, O(1) auxiliary space.

### How to choose

- Small input / strict memory limit: consider a simple low-memory algorithm.
- Large input / latency constraint: trade additional storage for faster lookup or reused results.
- Can input be modified? In-place sorting or rearrangement may reduce extra memory.
- Repeated queries: consider indexing, preprocessing or caching.
- Evaluate actual constraints and asymptotic bounds; do not optimize one resource blindly.

## 5. Interview revision checklist

1. Define independent input sizes and constraints.
2. Count all work, including helper methods and collection operations.
3. For loops, add or sum execution counts; for recursion, count local work across all calls including base cases.
4. Calculate peak live memory: input + auxiliary + output, without double-counting shared data.
5. Simplify constants and dominant terms; keep independent sizes.
6. State the case and assumptions: worst-case, expected, average or amortized.
7. Compare alternatives and explain why the trade-off is appropriate.

**Practice follow-up (deferred):** independently derive time and space for sorting followed by a linear scan; a sliding window with a set; and maintaining a size-k heap. Revisit the branching-versus-depth exercise from Part 04.

[Back to Complexity Analysis](README.md)
