# 04 | Recursive Complexity

**Mandatory · Interview revision**

## 1. Mental model — count work and peak memory separately

| Time complexity | Auxiliary space complexity |
|---|---|
| Total invocations, including base cases | Maximum simultaneously active stack frames |
| Local work per invocation (excluding recursive children) | Memory per frame, plus other live working data |

> **Time = total calls × work per call** when every call has constant or uniform cost. Otherwise, sum the local work of all calls.
>
> **Stack space = maximum depth × memory per frame** when frame sizes are uniform. Include other auxiliary allocations separately and count peak live memory, not cumulative allocations.

Base cases count too: a condition check, return and temporary stack frame have a cost. The value of an argument or returned result is not the number of operations.

Assume sequential Java recursion, constant-time primitive operations, fixed-size frames unless otherwise specified, and inputs within the representable range. Java does not guarantee tail-call elimination.

## 2. Single recursive call — linear vs. logarithmic

> ```java
> int sum(int n) {
>     if (n == 0) return 0;
>     return n + sum(n - 1);
> }
> ```
> n + 1 invocations, including the base case. Constant work per call.

> ```java
> int countHalvings(int n) {
>     if (n <= 1) return 0;
>     return 1 + countHalvings(n / 2);
> }
> ```
> For n ≥ 1, ⌊log₂ n⌋ + 1 calls; the returned value counts the halvings, not the calls.

Dry run, n = 8:

```text
Linear:       8 → 7 → 6 → 5 → 4 → 3 → 2 → 1 → 0
Logarithmic:  8 → 4 → 2 → 1
```

| Pattern | Total calls / peak stack (n = 8) | Time | Auxiliary |
|---|---:|---|---|
| n − 1 | 9 | O(n) | O(n) |
| n / 2 | 4 | O(log n) | O(log n) |

Recursive binary search also follows one branch with half the search range: worst-case time O(log n), auxiliary O(log n).

## 3. Branching recursion — Fibonacci vs. divide and conquer

> ```java
> int fib(int n) {
>     if (n <= 1) return n;
>     return fib(n - 1) + fib(n - 2);
> }
> ```

For fib(4), all 9 nodes are visited; the deepest active path contains 4 frames (4 → 3 → 2 → 1).

> ```java
> int sum(int[] nums, int left, int right) {
>     if (left == right) return nums[left];
>     int mid = left + (right - left) / 2;
>     return sum(nums, left, mid)
>          + sum(nums, mid + 1, right);
> }
> ```

The second algorithm sums a nonempty array by halving its index range. It passes the same array by reference value; no slices or copies are created.

### Side-by-side recursion trees (n = 8)

```text
Fibonacci                    Divide and conquer
     8                              8
   /   \                          /   \
  7     6                        4     4
 / \   / \                      / \   / \
6   5 5   4                    2   2 2   2
... continues ...             /\  /\ /\  /\
                             1 1 1 1 1 1 1 1
Depth: O(n)                  Depth: O(log n)
Total: 67 calls              Total: 15 calls
```

**Why two calls with halving produce linear time:** for powers of two, the number of branching levels is log₂ n.

- Leaves = 2^(log₂ n) = n.
- Internal nodes = n − 1.
- Total invocations = 2n − 1 → O(n).
- Maximum active frames = log₂ n + 1 → O(log n).

For uneven splits in the array sum, there are still n leaves and n − 1 internal nodes, with at most ⌈log₂ n⌉ + 1 frames.

| | Fibonacci | Divide-and-conquer sum |
|---|---|---|
| Reduction | n − 1 and n − 2 | Approximately n / 2 in both branches |
| Local work | O(1) | O(1) |
| Time | O(2ⁿ) upper bound | O(n) |
| Auxiliary | O(n) | O(log n) |

Fibonacci's tree is not complete. Its tighter growth bound is O(φⁿ), where φ ≈ 1.618; O(2ⁿ) is a valid, looser interview upper bound. Two identical n − 1 branches have exactly 2^(n+1) − 1 calls (base case n = 0).

**Time counts every node; space counts the longest active path.** A completed branch unwinds before the next branch executes.

## 4. Non-constant work per call — merge sort

> ```java
> void mergeSort(int[] nums, int left, int right) {
>     if (left >= right) return;
>     int mid = left + (right - left) / 2;
>     mergeSort(nums, left, mid);
>     mergeSort(nums, mid + 1, right);
>     merge(nums, left, mid, right);
> }
> ```

Assume a standard merge that scans both sorted halves and uses temporary storage proportional to the segment size.

```text
                 [5, 7, 2, 4]
                   /      \
                [5,7]    [2,4]
                 / \      / \
                5   7    2   4
                 \ /      \ /
                [5,7]    [2,4]    2 + 2 = 4 placements
                   \      /
                 [2, 4, 5, 7]     4 placements
```

Merging is a linear traversal with two pointers, not sorting the halves again. Unlike array sum (one addition to combine two results), the merge must process every element in the segment.

| Level (n = 8) | Calls | Merge work per call | Total merge work |
|---|---:|---:|---:|
| 0 | 1 | 8 | 8 |
| 1 | 2 | 4 | 8 |
| 2 | 4 | 2 | 8 |
| 3 | 8 | 0 (base) | 0 |

O(n) merge work per non-base level × O(log n) levels = **O(n log n)** time. Base-case and other local work total O(n).

Stack O(log n); temporary merge arrays O(n) peak under the standard implementation. Combined auxiliary: O(n + log n) = **O(n)**.

### Another non-constant workload — linearly decreasing loop

> ```java
> int sumPrefixes(int[] nums, int n) {
>     if (n == 0) return 0;
>     int total = 0;
>     for (int i = 0; i < n; i++) total += nums[i];
>     return total + sumPrefixes(nums, n - 1);
> }
> ```

n + 1 calls; loop work = n + (n − 1) + … + 1 = n(n+1)/2. Time **O(n²)**, auxiliary **O(n)**. The array is shared; it is not duplicated per call.

## 5. Memoization — eliminate repeated computation

> ```java
> int fib(int n, Map<Integer, Integer> memo) {
>     if (n <= 1) return n;
>     if (memo.containsKey(n)) return memo.get(n);
>     int result = fib(n - 1, memo) + fib(n - 2, memo);
>     memo.put(n, result);
>     return result;
> }
> ```

With a fresh HashMap and expected/amortized O(1) map operations:

- Distinct non-base subproblems (2 … n): n − 1; each expands only once.
- For n ≥ 2, total calls including cache hits and base cases: 2n − 1 → O(n).
- One shared map: O(n). Stack: O(n). Add, not multiply: O(n) auxiliary.

> ```java
> int fibIterative(int n) {
>     if (n <= 1) return n;
>     int prev = 0, curr = 1;
>     for (int i = 2; i <= n; i++) {
>         int next = prev + curr;
>         prev = curr;
>         curr = next;
>     }
>     return curr;
> }
> ```

| Fibonacci approach | Time | Auxiliary |
|---|---|---|
| Naive recursive | O(2ⁿ) upper bound | O(n) |
| Memoized recursive | O(n) expected | O(n) |
| Iterative | O(n) | O(1) |

Memoization trades extra storage for less repeated work. Passing the map to a child copies only the reference, not the entire map.

## 6. Quick interview revision

| Pattern | Time | Auxiliary |
|---|---|---|
| One recursive branch, n − 1 | O(n) | O(n) |
| One branch, n / 2 (binary search) | O(log n) | O(log n) |
| Two branches, n − 1 | O(2ⁿ) | O(n) |
| Two branches, n / 2 | O(n) | O(log n) |
| Two halves + linear merge | O(n log n) | O(n), including merge buffer |
| One branch, n − 1 + loop of size n | O(n²) | O(n) |

Assumptions: constant per-call work except where shown; constant frame memory; no other growing allocations except the merge buffer.

**Checklist:** What is the base case? How many child calls actually execute? How much does each reduce input? What local work is performed? How many calls occur in total? How many frames are active at once? What other memory is alive simultaneously?

**Revision follow-up (deferred):** independently derive the count and stack depth of two half-size branches again, including base cases, without looking at the table. The key distinction is width versus depth.

[Back to Complexity Analysis](README.md) · [Recursion foundations](../recursion/)
