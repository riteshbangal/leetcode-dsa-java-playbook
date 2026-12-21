# One-Dimensional DP — Problem Walkthrough

For each problem, define the state, derive the recurrence and base cases, then choose an implementation strategy.

## 1. Climbing Stairs

**Problem:** Count the distinct ways to climb n stairs, starting at stair 0. See [LeetCode 70](https://leetcode.com/problems/climbing-stairs/).

- **Input:** Integer n (1 <= n <= 45).
- **Rules:** Each move climbs exactly one or two stairs. Different orders of moves count as different ways.
- **Output:** Number of distinct ways to reach stair n exactly.

**Examples:**

```text
n = 2 → 2 ways: [1,1], [2]
n = 3 → 3 ways: [1,1,1], [1,2], [2,1]
n = 4 → 5 ways: [1,1,1,1], [1,2,1], [2,1,1], [1,1,2], [2,2]
n = 5 → 8 ways
```

**Recognition:** Counting ways with overlapping subproblems. Consider the last move into stair i: either one stair from i - 1 or two stairs from i - 2. These cases are exhaustive and disjoint, so add their counts. Two successive one-stair moves belong to the first case, not the second.

| Component | Definition |
| --- | --- |
| State | `dp[i]` = number of distinct ways to reach stair i |
| Base cases | `dp[1] = 1`, `dp[2] = 2` |
| Recurrence | `dp[i] = dp[i - 1] + dp[i - 2]`, i >= 3 |
| Answer | `dp[n]` |

Fibonacci-like recurrence, different base cases. If defining stair 0, `dp[0] = 1` (the empty path).

### Approach 1 — Top-down DP (memoization)

**Invariant:** Each cached entry stores the complete number of ways to reach its key.

**Pseudocode:**

```text
function climbStairs(n, memo):
    if n <= 2:
        return n

    if memo.containsKey(n):
        return memo.get(n)

    result = climbStairs(n - 1, memo)
           + climbStairs(n - 2, memo)

    memo.put(n, result)
    return result

// Initial call: climbStairs(n, empty HashMap)
```

### Approach 2 — Bottom-up DP (space optimized)

Only the two latest results are needed; a full DP array is unnecessary.

**Invariant:** Before iteration i, `previous = dp[i - 2]` and `current = dp[i - 1]`.

**Pseudocode:**

```text
function climbStairs(n):
    if n <= 2:
        return n

    previous = 1
    current = 2

    for i = 3 to n:
        next = previous + current
        previous = current
        current = next

    return current
```

**Java implementation:** [ClimbingStairs.java](ClimbingStairs.java) — placeholder for independent practice (prefer Approach 2).

**Complexity:**

| Approach | Time | Auxiliary space |
| --- | --- | --- |
| Top-down memoization | O(n) | O(n) cache + recursion stack |
| Bottom-up table | O(n) | O(n) |
| Bottom-up rolling variables | O(n) | O(1) |

Constant work per state, assuming expected constant-time HashMap operations.

**Strong articulation:** “The final move comes from either the previous stair or two stairs earlier. These cases are disjoint, so I add their counts. I start with one and two ways for stairs one and two, then compute each subsequent count using only the two latest results: O(n) time and O(1) auxiliary space.”
