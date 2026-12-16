# Greedy

Greedy commits to a safe local decision at each step instead of exploring every alternative. The decision must preserve the possibility of achieving a globally optimal solution; a locally attractive choice alone is not sufficient.

For problem definitions, examples, invariants and complete pseudocode, see [Problem Walkthrough](problem-walkthrough.md).

## 1. Core Mental Model

```text
Problem statement → Important clues → Objective and constraints
        ↓
Identify candidate local choice → Challenge with counterexamples
        ↓
Define state and invariant → Justify safe selection or elimination
        ↓
Commit and update state → Algorithm → Time and space complexity
```

| Concept | Meaning | Greedy example |
| --- | --- | --- |
| Pattern | Reusable decision-making strategy | Greedy |
| Feasible solution | Satisfies all constraints | An assignment with no reused cookie |
| Local optimum | Best choice according to a local criterion | Smallest sufficient cookie |
| Global optimum | Best feasible solution to the entire problem | Maximum number of satisfied children |
| Greedy choice property | At least one global optimum is consistent with the proposed local choice | Match the smallest requirement to the smallest sufficient resource |
| Optimal substructure | After fixing a safe choice, an optimal solution to the remaining subproblem completes an optimum | Match the remaining children and cookies |
| Invariant | What remains true at a precise checkpoint | Committed matches can be extended to an optimal matching |
| Counterexample | A valid input on which a proposed strategy fails | Largest-coin-first with coins [1, 3, 4], target 6 |

The central question is: **Why can I commit to this choice without losing the possibility of a global optimum?**

### When Greedy fails

With unlimited denominations `[1, 3, 4]` and target `6`:

| Strategy | Result | Coins |
| --- | --- | ---: |
| Largest denomination first | 4 + 1 + 1 | 3 |
| Optimal | 3 + 3 | 2 |

The same rule works for target 8 but fails for target 6. A feasible solution is not necessarily optimal, and one successful example is not a proof. See [Foundation — When Greedy Fails](problem-walkthrough.md#0-foundation--when-greedy-fails). The general Coin Change solution is deferred until One-Dimensional DP.

## 2. Pattern Recognition Map

```text
                              GREEDY
                                 |
                 +---------------+---------------+
                 |                               |
           RESOURCE / ORDER                  LINEAR SCAN
                 |                               |
       +---------+---------+       +-------------+-------------+
       |                   |       |             |             |
   RESOURCE             INTERVAL  LOCAL       REACHABILITY  PARTITIONS /
   MATCHING            SCHEDULING GAINS       / MIN STEPS   CANDIDATES
       |                   |       |             |             |
   Sort + two          Sort by   Running       Boundary      Lookup /
   pointers            end       profit        tracking      running state
```

### Fast Decision Rules

| Recognition clue | Candidate approach | Core question |
| --- | --- | --- |
| Maximize satisfied requirements | Sorting + two pointers | Can a smaller sufficient resource replace a larger one? |
| Maximize compatible intervals | Sorting by end | Which compatible choice leaves room for future intervals? |
| Maximize cumulative gains | Linear traversal | Can local gains be combined without conflict? |
| Determine reachability or minimum steps | Boundary tracking | What information represents the reachable positions? |
| Maximize valid partitions | Hashing + boundaries | When can a partition close safely? |
| Eliminate invalid starting candidates | Running state | Can failed candidates be ruled out permanently? |

These are candidate approaches, not guarantees. Resource matching, local gain accumulation, reachability and interval scheduling have been studied so far.

### Greedy vs. supporting techniques

| Technique | Responsibility |
| --- | --- |
| Greedy | Justify which local decision is safe |
| Sorting | Establish an ordering that supports safe decisions |
| Two Pointers | Coordinate traversal of two sequences or positions |
| Sliding Window | Maintain an active contiguous range |
| Dynamic Programming | Evaluate and reuse subproblem results when choices cannot be safely eliminated |
| Backtracking | Explore alternative choices and restore state |

Assign Cookies uses Greedy + Sorting + Two Pointers, not Sliding Window: the two pointers refer to different arrays, not the boundaries of a contiguous range. Stock II uses Greedy + Linear Traversal: compare adjacent prices using one index, without sorting or independent pointers. Jump Game uses Greedy + Linear Traversal with a non-decreasing reachable boundary; it does not select an actual jumping path.

## 3. Variation Map

| Variation | Recognition clue | State / key logic | Problem | Status |
| --- | --- | --- | --- | --- |
| Resource allocation | Maximize satisfied children | Sorted requirements and cookies; smallest sufficient resource | [Assign Cookies (455)](problem-walkthrough.md#1-assign-cookies) | Mandatory; guided reasoning, reference Java |
| Interval scheduling | Maximize compatible intervals | Last retained end; earliest-ending compatible choice | [Non-overlapping Intervals (435)](../12-intervals/problem-walkthrough.md#4-non-overlapping-intervals) | Reinforcement from Pattern 12 |
| Local gains | Maximize profit with multiple transactions | Running profit; accumulate positive adjacent differences | [Stock II (122)](problem-walkthrough.md#2-best-time-to-buy-and-sell-stock-ii) | Mandatory; pseudocode and complexity derived, Java pending |
| Reachability | Can the last index be reached? | `maxReach`; process reachable indices and extend the boundary | [Jump Game (55)](problem-walkthrough.md#3-jump-game) | Mandatory; pseudocode derived, Java pending |
| Minimum steps | Fewest jumps to the last index | Reachable boundaries and jump count | [Jump Game II (45)](https://leetcode.com/problems/jump-game-ii/) | Mandatory; planned |
| Partition boundaries | Maximize valid parts | Last occurrences and partition boundary | [Partition Labels (763)](https://leetcode.com/problems/partition-labels/) | Mandatory; planned |
| Candidate elimination | Feasible circular starting point | Running state and candidate start | [Gas Station (134)](https://leetcode.com/problems/gas-station/) | Optional; planned |

Core progress: 3 of 5 mandatory problems covered at the algorithm and pseudocode level. Append walkthroughs as each problem is studied. The five mandatory problems admit iterative greedy solutions without requiring recursion, backtracking or dynamic programming.

## 4. Common Invariant

> Before each decision, the committed choices can be extended to a globally optimal solution, and the maintained state describes the relevant remaining problem.

This is a correctness framework; each problem requires a precise invariant.

| Variation | Invariant / checkpoint |
| --- | --- |
| Assign Cookies | Before each iteration, the first `i` sorted children are matched, the first `j` cookies are assigned or discarded, and the committed matches can be extended to an optimal matching. |
| Stock II | After processing day `i`, `profit` equals the maximum achievable profit through day `i`. |
| Jump Game | After processing a reachable index, every index from `0` through `min(maxReach, lastIndex)` is reachable using jumps from processed positions. `maxReach` never decreases. |
| Non-overlapping Intervals | After each decision, retained intervals are compatible and can be extended to an optimal schedule; the maintained end belongs to the last retained interval. |

### Safe selection and safe elimination

| Decision | Why it is safe |
| --- | --- |
| Discard an insufficient cookie | It is smaller than the smallest remaining requirement, so it cannot satisfy any remaining child. |
| Assign the smallest sufficient cookie | An optimal matching can be rearranged to include this pair without reducing its cardinality. Larger cookies remain available for other requirements. |
| Accumulate positive adjacent price differences | Without fees, cooldowns or transaction limits, every positive difference can be captured without holding through negative differences. Their sum is attainable and bounds every valid strategy's profit. |
| Extend the reachable boundary | Each reachable index offers all shorter jumps as well as its maximum jump. Keeping the greatest boundary preserves all discovered reachable positions; an index beyond it cannot be used to extend it. |
| Retain the earliest-ending compatible interval | Replacing the first interval of an optimal remaining schedule with this interval leaves at least as much room for the rest. |

An **exchange argument** proves safety by replacing a choice in an optimal solution with the greedy choice without worsening the objective. A **stays-ahead argument** instead proves that the greedy solution's progress is at least as good as competing feasible choices at the relevant checkpoints. The precise measure depends on the problem.

## 5. Java Tools and Reusable Idioms

Greedy has no universal concrete implementation template like binary search. The following is a reasoning framework, not an executable algorithm:

```text
initialize problem-specific state
sort input if necessary

for each relevant decision:
    make a provably safe local choice
    update state

return result
```

### Sorting + two-pointer matching

```java
Arrays.sort(g);
Arrays.sort(s);

int i = 0, j = 0;
while (i < g.length && j < s.length) {
    if (s[j] >= g[i]) {
        i++;
    }
    j++;
}
return i;
```

Both pointers start at zero. Advance the child pointer only on a match; advance the cookie pointer on every iteration. See [AssignCookies.java](AssignCookies.java).

### Common Java idioms

| Purpose | Java idiom |
| --- | --- |
| Sort primitive arrays | `Arrays.sort(g)`, `Arrays.sort(s)` |
| Guard two independent array indices | `i < g.length && j < s.length` |
| Check whether a resource is sufficient | `s[j] >= g[i]` |
| Count matched children | Return `i` when it advances only on a successful match |
| Compare adjacent values | Start at index `1`; compare `prices[i]` and `prices[i - 1]` |
| Check reachability before extending | `i > maxReach` means the current index is unreachable |
| Preserve farthest reach | `maxReach = Math.max(maxReach, i + nums[i])` |
| Sort intervals by end | `Arrays.sort(intervals, Comparator.comparingInt(a -> a[1]))` |

Sorting the input arrays changes their order; copy first if the contract requires preserving them.

## 6. Complexity

| Scenario | Time | Auxiliary working space |
| --- | --- | --- |
| Assign Cookies, already sorted inputs | `O(n + m)` upper bound; at most `m` loop iterations | `O(1)` |
| Assign Cookies, including sorting | `O(n log n + m log m)` for the usual sorting bound | `O(1)` traversal, plus sorting workspace |
| Stock II, positive adjacent differences | `O(n)` | `O(1)` |
| Jump Game, reachable boundary scan | `O(n)` | `O(1)` |
| Interval scheduling, already end-sorted | `O(n)` | `O(1)` traversal |
| Interval scheduling with Java comparator-based object-array sort | `O(n log n)` worst case | `O(n)` worst-case sorting workspace |

For Assign Cookies, `n` is the number of children and `m` is the number of cookies. The space required for sorting depends on the Java sorting implementation. For Stock II, `n` is the number of days; for Jump Game, it is the array length.

### Complexity Memory Rules

- Count sorting and traversal separately; sorting often dominates.
- Two forward-only pointers do not imply quadratic time.
- A fixed number of counters or pointers uses constant traversal space.
- Constant traversal space does not automatically imply constant total auxiliary space.
- Greedy is not inherently linear; complexity depends on the supporting operations.

## 7. Common Mistakes

| Mistake | Correct approach |
| --- | --- |
| Assuming the largest or smallest element is always optimal | Justify the choice against the actual objective and constraints. |
| Treating a successful example as proof | Seek counterexamples and establish a general correctness argument. |
| Confusing feasibility with optimality | A valid solution must also attain the best objective value. |
| Assuming more future options guarantees optimality | Show that a globally optimal solution remains possible. |
| Treating sorting as proof of correctness | Explain why the ordering makes selection or elimination safe. |
| Matching cookie and child by the same index | Use independent pointers; any suitable cookie may be assigned. |
| Combining partial cookies | Each cookie is indivisible and each child receives at most one. |
| Using a strict greater-than test for matching | Equality satisfies the minimum requirement: `s[j] >= g[i]`. |
| Advancing the child pointer on an insufficient cookie | Advance only the cookie pointer; the child still needs a match. |
| Using OR in the two-array loop condition | Both indices must be valid; use AND. |
| Searching for the highest future stock price | May miss intervening profitable transactions; compare adjacent prices instead. |
| Keeping the previous stock position fixed after a decrease | Advance through every day, including price drops. |
| Always taking the maximum jump | Examine every reachable index, not just one chosen path. |
| Using an unreachable index to extend the boundary | Check `i > maxReach` before updating. |
| Overwriting the boundary with the current reach | Use `max(maxReach, i + nums[i])` to preserve earlier reach. |
| Treating zero as automatic failure | A zero can be skipped, or may already be the destination. |

## 8. Revision Checklist

- [ ] Can I distinguish a feasible solution from a globally optimal one?
- [ ] Can I explain why a proposed greedy choice is safe or construct a counterexample?
- [ ] Can I state the problem-specific invariant?
- [ ] Can I distinguish Greedy from its supporting traversal techniques?
- [ ] Can I derive Assign Cookies independently, including both pointer updates, the AND condition and return value?
- [ ] Can I explain why accumulating positive adjacent differences solves Stock II without tracking transactions?
- [ ] Can I derive Jump Game and explain why the reachability check comes before the update and why the boundary never shrinks?
- [ ] Can I justify earliest-ending interval selection?
- [ ] Can I separate sorting complexity from traversal complexity?

### Deferred Exercises / TODO

| Problem | Revisit after | Purpose |
| --- | --- | --- |
| [Coin Change (322)](https://leetcode.com/problems/coin-change/) | One-Dimensional DP | Derive the general minimum-coin solution; greedy counterexample covered |
| [Combination Sum (39)](https://leetcode.com/problems/combination-sum/) | Backtracking | Explore alternative combinations |
| [Stock with Transaction Fee (714)](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-transaction-fee/) | One-Dimensional DP | Compare DP and fee-aware greedy; ordinary Stock II gains are insufficient |

Deferred exercises do not block core Greedy completion.
