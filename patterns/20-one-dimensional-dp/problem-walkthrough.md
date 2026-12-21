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

## 2. House Robber

**Problem:** Maximize the money robbed from a row of houses without robbing adjacent houses. See [LeetCode 198](https://leetcode.com/problems/house-robber/).

- **Input:** Array `nums` of nonnegative amounts (at least one house).
- **Rule:** No two adjacent houses can be robbed.
- **Output:** Maximum total money obtainable.

**Examples:**

```text
nums = [1,2,3,1]   → 4  (1 + 3)
nums = [2,7,9,3,1] → 12 (2 + 9 + 1)
nums = [2,1,1,2]   → 4  (2 + 2, mixed index parity)
```

**Recognition:** At each house, decide whether to take or skip it. Greedily choosing the largest amount can fail: in `[2,3,2]`, choosing 3 prevents taking both 2s. Restricting the selection to even or odd indices can also miss the optimum.

| Component | Definition |
| --- | --- |
| State | `dp[i]` = maximum money obtainable from houses 0 through i, inclusive |
| Take house i | `nums[i] + dp[i - 2]` |
| Skip house i | `dp[i - 1]` |
| Recurrence | `dp[i] = max(nums[i] + dp[i - 2], dp[i - 1])`, i >= 2 |
| Base cases | `dp[0] = nums[0]`, `dp[1] = max(nums[0], nums[1])` (if n >= 2) |
| Answer | `dp[n - 1]` |

The take and skip cases cover every valid solution. Taking house i excludes its neighbor; skipping it leaves the previous prefix unchanged. Both cases reuse the best results of smaller prefixes.

### Approach 1 — Bottom-up DP (tabulation)

**Invariant:** Before iteration i, every state from 0 through i - 1 stores the optimal result for its prefix.

**Pseudocode:**

```text
function rob(nums):
    n = nums.length
    if n == 1:
        return nums[0]

    dp = new array of size n
    dp[0] = nums[0]
    dp[1] = max(dp[0], nums[1])

    for i = 2 to n - 1:
        dp[i] = max(dp[i - 2] + nums[i], dp[i - 1])

    return dp[n - 1]
```

### Approach 2 — Bottom-up DP (space optimized)

Only the two preceding states are needed; no DP array is required.

**Invariant:** Before iteration i, `previous = dp[i - 2]` and `current = dp[i - 1]`.

**Pseudocode:**

```text
function rob(nums):
    n = nums.length
    if n == 1:
        return nums[0]

    previous = nums[0]
    current = max(nums[0], nums[1])

    for i = 2 to n - 1:
        next = max(previous + nums[i], current)
        previous = current
        current = next

    return current
```

Compute `next` before updating either dependency. Return `current`, not an array entry.

**Java implementation:** [HouseRobber.java](HouseRobber.java) — placeholder for independent practice (prefer Approach 2).

**Complexity:**

| Approach | Time | Auxiliary space |
| --- | --- | --- |
| Bottom-up table | O(n) | O(n) |
| Bottom-up rolling variables | O(n) | O(1) |

**Strong articulation:** “At house i, I either rob it and add the best result through house i - 2, or skip it and retain the best result through house i - 1. I take the maximum of those alternatives. Since the recurrence depends on only two previous states, I can solve it in O(n) time and O(1) auxiliary space.”

## 3. Min Cost Climbing Stairs

**Problem:** Find the minimum total cost to reach the top of a staircase. See [LeetCode 746](https://leetcode.com/problems/min-cost-climbing-stairs/).

- **Input:** Array `cost` of nonnegative stair costs (at least two stairs).
- **Rules:** Start at index 0 or 1. After paying the current stair's cost, climb one or two steps. The top is at index n, beyond the last stair, with no additional cost.
- **Output:** Minimum total cost to reach the top.

**Examples:**

```text
cost = [10,15,20]   → 15 (index 1 → TOP)
cost = [10,15,20,5] → 20 (index 1 → 3 → TOP)
cost = [5,2]        → 2  (index 1 → TOP)
```

**Recognition:** Every stair i can be reached from i - 1 or i - 2. Choose the cheaper preceding path and pay the current stair's cost. Unlike House Robber, consecutive indices are allowed, but jumping more than two steps is not.

| Component | Definition |
| --- | --- |
| State | `dp[i]` = minimum total cost to reach stair i and pay its cost |
| Base cases | `dp[0] = cost[0]`, `dp[1] = cost[1]` |
| Recurrence | `dp[i] = cost[i] + min(dp[i - 1], dp[i - 2])`, i >= 2 |
| Answer | `min(dp[n - 1], dp[n - 2])` |

Starting directly at either of the first two stairs is allowed. The top can be reached from either of the last two stairs without paying an additional cost.

**Comparison with House Robber:**

| Component | House Robber | Min Cost Climbing Stairs |
| --- | --- | --- |
| State | Best result over prefix 0..i | Minimum cost ending at i (including its cost) |
| Transition | `max(nums[i] + dp[i - 2], dp[i - 1])` | `cost[i] + min(dp[i - 2], dp[i - 1])` |
| Answer | `dp[n - 1]` | `min(dp[n - 2], dp[n - 1])` |

Same dependency structure, different state meaning and decision rules.

### Approach 1 — Bottom-up DP (tabulation)

**Invariant:** Before iteration i, every state from 0 through i - 1 stores the minimum cost of reaching and paying for that stair.

**Pseudocode:**

```text
function minCostClimbingStairs(cost):
    n = cost.length
    dp = new array of size n
    dp[0] = cost[0]
    dp[1] = cost[1]

    for i = 2 to n - 1:
        dp[i] = cost[i] + min(dp[i - 2], dp[i - 1])

    return min(dp[n - 2], dp[n - 1])
```

### Approach 2 — Bottom-up DP (space optimized)

Only the two preceding states are needed.

**Invariant:** Before iteration i, `previous = dp[i - 2]` and `current = dp[i - 1]`.

**Pseudocode:**

```text
function minCostClimbingStairs(cost):
    n = cost.length
    previous = cost[0]
    current = cost[1]

    for i = 2 to n - 1:
        next = cost[i] + min(previous, current)
        previous = current
        current = next

    return min(previous, current)
```

**Java implementation:** [MinCostClimbingStairs.java](MinCostClimbingStairs.java) — placeholder for independent practice (prefer Approach 2).

**Complexity:**

| Approach | Time | Auxiliary space |
| --- | --- | --- |
| Bottom-up table | O(n) | O(n) |
| Bottom-up rolling variables | O(n) | O(1) |

**Strong articulation:** “To reach stair i, I must come from one of the previous two stairs and pay the current cost. I add it to the cheaper of those two optimal subproblem results. Since the top is reachable from either of the last two stairs, I return their minimum. Tracking only the two latest states gives O(n) time and O(1) auxiliary space.”
