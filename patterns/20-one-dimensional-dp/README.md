# One-Dimensional Dynamic Programming

Solve a problem by defining reusable subproblems indexed by a single independent state variable, such as an index, length or amount.

For the foundations, see [Understanding DP](../00-fundamentals/dynamic-programming/01-understanding-dynamic-programming.md) and [DP State and Implementation](../00-fundamentals/dynamic-programming/02-dp-state-and-implementation.md). For examples and pseudocode, see [Problem Walkthrough](problem-walkthrough.md).

**Priority:** Mandatory | **Progress:** 5/5 core problems covered (guided reasoning and pseudocode; independent Java pending).

## 1. Core Mental Model

```text
Identify repeated subproblems and how their results combine
        ↓
Define dp[i] precisely → Establish base cases
        ↓
Derive recurrence → Choose dependency order
        ↓
Memoization or tabulation → Return the required state
        ↓
Optimize storage if earlier states are no longer needed
```

| Decision | Question |
| --- | --- |
| State | What does dp[i] represent? |
| Transition | Which smaller states are needed? How do they combine? |
| Base case | Which results are known directly? |
| Order | Are dependencies available before computing this state? |
| Answer | Return a particular state or combine several states? |

One-dimensional refers to the state definition, not the number of loops or the amount of storage.

## 2. Pattern Recognition Map

```text
                     ONE-DIMENSIONAL DP
                              |
       +-----------+----------+----------+-----------+
       |           |          |          |           |
     Count       Take/skip   Min cost   Target     Sequence
     ways        decisions   / effort   amount     ending at i
```

| Recognition clue | Candidate approach |
| --- | --- |
| Count ways to reach a position | Combine counts from all valid preceding states. |
| Maximize value with incompatible choices | Compare taking and skipping the current item. |
| Minimize cost | Compare the costs of valid preceding states. |
| Reach an amount using reusable choices | Evaluate valid transitions from smaller amounts. |
| Extend a subsequence | Examine compatible earlier positions. |

**Quick check:** Can I define a sufficient state using one variable, derive valid dependencies and reuse their results? Optimization keywords alone do not guarantee DP is appropriate.

## 3. Variation Map

| Variation | Problem | Status |
| --- | --- | --- |
| Counting; fixed dependencies | [Climbing Stairs (70)](problem-walkthrough.md#1-climbing-stairs) | Mandatory; guided, Java pending |
| Take / skip | [House Robber (198)](problem-walkthrough.md#2-house-robber) | Mandatory; guided, Java pending |
| Minimum cost | [Min Cost Climbing Stairs (746)](problem-walkthrough.md#3-min-cost-climbing-stairs) | Mandatory; guided, Java pending |
| Unbounded choices | [Coin Change (322)](problem-walkthrough.md#4-coin-change) | Mandatory; guided, Java pending |
| Sequence-ending state | [Longest Increasing Subsequence (300)](problem-walkthrough.md#5-longest-increasing-subsequence) | Mandatory; guided, Java pending |
| Circular dependency | [House Robber II (213)](https://leetcode.com/problems/house-robber-ii/) | Optional |
| Boolean prefix DP | [Word Break (139)](https://leetcode.com/problems/word-break/) | Optional |

Coin Change revisits the [Greedy counterexample](../13-greedy/problem-walkthrough.md#0-foundation--when-greedy-fails). Stock with Transaction Fee (714) remains a deferred Greedy follow-up; it is not part of the five core problems.

## 4. Common Invariant

> Each computed state correctly represents its defined subproblem result.

For bottom-up DP, every dependency used by a transition must already be computed. For memoization, every cached state is a complete, correct result.

For Climbing Stairs, before computing stair i, `previous` stores ways(i - 2) and `current` stores ways(i - 1). Updating both after computing the sum preserves this invariant.

House Robber and Min Cost Climbing Stairs use the same rolling dependency structure: `previous = dp[i - 2]`, `current = dp[i - 1]`. Their transitions and return values differ because their states represent different subproblems.

For Coin Change, before computing amount i, every smaller amount has its optimal coin count or an unreachable marker. Evaluate every affordable denomination.

For LIS, every earlier state stores the best subsequence ending exactly at its index. Extend only smaller earlier values and retain the maximum length.

## 5. Java Tools and Reusable Idioms

| Purpose | Idiom |
| --- | --- |
| Dense integer-indexed states | `int[] dp = new int[n + 1]` when indexing 0 through n |
| Sparse states / memoization | `Map<Integer, Integer> memo = new HashMap<>()` |
| Check cached state | `memo.containsKey(i)` |
| Store a computed state | `memo.put(i, result)` |
| Initialize unreachable states | `Arrays.fill(dp, amount + 1)` for Coin Change |
| Initialize singleton subsequences | `Arrays.fill(dp, 1)` for LIS |
| Compare valid alternatives | `Math.min(...)` / `Math.max(...)` |
| Space optimization | Keep only dependencies needed by future states; compute the new value before overwriting old values. |

## 6. Complexity

Time = total work over computed states, including transition and lookup costs. With S states and at most T work per state, time is O(S × T), excluding any preprocessing.

| Climbing Stairs approach | Time | Auxiliary space |
| --- | --- | --- |
| Naive recursion | O(2^n) upper bound | O(n) stack |
| Memoization | O(n) | O(n) memo + stack |
| Tabulation | O(n) | O(n) table |
| Space-optimized tabulation | O(n) | O(1) |

House Robber and Min Cost Climbing Stairs likewise take O(n) time with O(n) auxiliary space for tabulation or O(1) with rolling variables.

Coin Change takes O(A × n) time and O(A) auxiliary space, where A is the target amount and n is the number of denominations.

Longest Increasing Subsequence takes O(n²) time and O(n) auxiliary space with bottom-up DP.

Assumes constant-time arithmetic and expected constant-time HashMap operations. A one-dimensional DP is not necessarily linear-time or constant-space.

## 7. Common Mistakes

| Mistake | Correct approach |
| --- | --- |
| Write code before defining the state | State exactly what dp[i] means. |
| Copy a recurrence from another problem | Derive transitions from the actual constraints. |
| Count a path twice | Partition alternatives into disjoint cases, as with the final move in Climbing Stairs. |
| Use Fibonacci's base cases without checking | Climbing Stairs uses ways(1) = 1 and ways(2) = 2. |
| Restrict House Robber to odd or even indices | Compare taking and skipping each house; the best selection may mix parities. |
| Assume dp[i] must include house i | House Robber's state is the best result over the prefix, whether or not house i is robbed. |
| Access dp[1] for a single house | Handle n = 1 before initializing the second state. |
| Treat Min Cost Climbing Stairs as take/skip | Reaching stair i requires paying `cost[i]` regardless of the preceding stair. |
| Return the last stair's cost only | The top is reachable from either of the last two stairs; return their minimum total cost. |
| Choose only the largest affordable coin | Coin Change must compare every affordable denomination; Greedy can fail. |
| Initialize minimum coin counts to zero | Initialize to `amount + 1` except `dp[0] = 0`. |
| Carry forward the previous LIS state or choose the nearest smaller element | Compare all smaller predecessors; each state must end at its own index. |
| Return the last LIS state | Return the maximum across all states. |
| Recompute an already cached state | Check the memo before recursing. |
| Overwrite a dependency prematurely | Compute the new result, then update rolling variables. |
| Assume all DP can use O(1) space | Check which earlier states are required in future transitions. |

## 8. Revision Checklist

- [ ] Define state, recurrence, base cases, computation order and return value.
- [ ] Explain the overlapping subproblems and why the recurrence is correct.
- [ ] Derive memoization and bottom-up approaches for Climbing Stairs independently.
- [ ] Dry-run the rolling variables and test n = 1, 2 and 3.
- [ ] Derive House Robber's take/skip recurrence and implement both bottom-up variants.
- [ ] Test House Robber with one house and a mixed-parity optimal selection.
- [ ] Derive Min Cost Climbing Stairs' recurrence and explain why its base cases and return value differ from House Robber.
- [ ] Derive Coin Change's amount-indexed recurrence, explain the +1 and unreachable marker, and dry-run reachable and unreachable targets.
- [ ] Derive LIS's sequence-ending state, test counterexamples to adjacent-only transitions, and explain why the answer is the global maximum.
- [ ] Explain time and auxiliary space, including the recursion stack.
