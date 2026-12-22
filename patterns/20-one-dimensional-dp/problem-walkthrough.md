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

## 4. Coin Change

**Problem:** Find the minimum number of coins required to make an exact target amount. See [LeetCode 322](https://leetcode.com/problems/coin-change/).

- **Input:** Positive integer denominations `coins` and nonnegative target `amount`.
- **Rules:** Each denomination can be used unlimited times.
- **Output:** Minimum number of coins, or -1 if impossible.

**Examples:**

```text
coins = [1,2,5], amount = 11 → 3 (5 + 5 + 1)
coins = [1,3,4], amount = 6  → 2 (3 + 3)
coins = [2], amount = 3      → -1
coins = [2], amount = 0      → 0
```

**Recognition:** Greedy fails for [1,3,4] and target 6: selecting 4 first needs three coins (4 + 1 + 1), whereas 3 + 3 needs two. Instead, compare every affordable coin and reuse the optimal result for the remaining amount.

| Component | Definition |
| --- | --- |
| State | `dp[i]` = minimum number of coins needed to make amount i exactly |
| Base case | `dp[0] = 0` |
| Initialization | All other states are infinity (unreachable until proven otherwise) |
| Recurrence | `dp[i] = min(1 + dp[i - coin])` over all coins <= i |
| Answer | `dp[amount]`, or -1 if unreachable |

The index is the target amount; the value is the coin count. The additional 1 counts the selected coin, not its denomination. Equality is allowed: if coin equals i, the remaining amount is zero. Positive denominations ensure all dependencies are smaller amounts.

### Approach — Bottom-up DP (tabulation)

**Invariant:** Before computing amount i, all smaller amounts have their optimal coin counts or an unreachable marker. Every solution for i uses some affordable coin, leaving a smaller subproblem. Taking the minimum across these alternatives yields the optimum.

**Pseudocode:**

```text
function coinChange(coins, amount):
    dp = new array of size amount + 1
    fill dp with infinity
    dp[0] = 0

    for i = 1 to amount:
        for coin in coins:
            if coin <= i:
                dp[i] = min(dp[i], 1 + dp[i - coin])

    if dp[amount] == infinity:
        return -1

    return dp[amount]
```

The outer loop builds the DP array; the inner loop evaluates denominations, not every previous index.

### Dry run

For coins = [1,2,5], amount = 3, initialize dp = [0, ∞, ∞, ∞].

| Amount | Coin 1 | Coin 2 | Coin 5 | Final dp[i] |
| --- | --- | --- | --- | --- |
| 1 | 1 + dp[0] = 1 | Skip | Skip | 1 |
| 2 | 1 + dp[1] = 2 | 1 + dp[0] = 1 | Skip | 1 |
| 3 | 1 + dp[2] = 2 | 1 + dp[1] = 2 | Skip | 2 |

For the same coins and amount = 11:

| Amount | Coin 1 candidate | Coin 2 candidate | Coin 5 candidate | Minimum |
| --- | --- | --- | --- | --- |
| 1 | 1 | — | — | 1 |
| 2 | 2 | 1 | — | 1 |
| 3 | 2 | 2 | — | 2 |
| 4 | 3 | 2 | — | 2 |
| 5 | 3 | 3 | 1 | 1 |
| 6 | 2 | 3 | 2 | 2 |
| 7 | 3 | 2 | 2 | 2 |
| 8 | 3 | 3 | 3 | 3 |
| 9 | 4 | 3 | 3 | 3 |
| 10 | 4 | 4 | 2 | 2 |
| 11 | 3 | 4 | 3 | 3 |

```text
Index: 0 1 2 3 4 5 6 7 8 9 10 11
DP:    0 1 1 2 2 1 2 2 3 3  2  3
```

Answer: 3 coins. For coins = [2], amount = 3, the final array is [0, ∞, 1, ∞]; return -1.

**Java implementation:** [CoinChange.java](CoinChange.java) — placeholder for independent practice.

**Java initialization:** Use `Arrays.fill(dp, amount + 1)` (import java.util.Arrays), then set `dp[0] = 0`. A reachable amount cannot need more coins than the amount itself because denominations are positive integers. Therefore amount + 1 is a safe unreachable marker under the problem constraints, unlike Integer.MAX_VALUE which can overflow when adding 1. Zero initialization would incorrectly win every minimum comparison. Return -1 if the final state still equals the marker.

**Complexity:** A = target amount, n = number of denominations.

| Approach | Time | Auxiliary space |
| --- | --- | --- |
| Bottom-up table | O(A × n) | O(A) |

Initialization takes O(A) time. Dependencies vary with the denominations, so the two-variable optimization from earlier problems does not generally apply.

**Strong articulation:** “I define dp[i] as the minimum coin count for amount i. Starting with dp[0] = 0, I compute each amount in increasing order by trying every affordable coin and adding one to the optimal count for the remaining amount. I retain the minimum and return -1 if the target remains unreachable. This takes O(A × n) time and O(A) auxiliary space.”

## 5. Longest Increasing Subsequence

**Problem:** Find the length of the longest strictly increasing subsequence. See [LeetCode 300](https://leetcode.com/problems/longest-increasing-subsequence/).

- **Input:** Non-empty integer array `nums`.
- **Rules:** Preserve relative order; elements need not be contiguous. Each selected value must be strictly greater than the preceding selected value.
- **Output:** Maximum subsequence length.

**Examples:**

```text
nums = [10,9,2,5,3,7,101,18] → 4 (2,3,7,101)
nums = [3,1,2,5,4]           → 3 (1,2,4)
nums = [7,7,7,7]             → 1
```

**Recognition:** Sliding Window requires contiguous elements. A single running subsequence or choosing the next larger value greedily can miss better alternatives: [1,5,2,3,4] gives length 2 if 5 is selected immediately, versus 4 by skipping it. DP reuses optimal subsequences ending at earlier compatible positions.

| Component | Definition |
| --- | --- |
| State | `dp[i]` = length of the longest increasing subsequence ending exactly at index i |
| Base case | Initialize every state to 1 (singleton subsequence) |
| Recurrence | For each j < i with nums[j] < nums[i], update `dp[i] = max(dp[i], dp[j] + 1)` |
| Answer | Maximum of all DP states |

The index is the original array position, not its value. Every non-singleton increasing subsequence ending at i has a smaller predecessor j. Extending the optimal subsequence ending at each eligible j and taking the maximum covers all possibilities.

### Approach — Bottom-up DP (tabulation)

**Invariant:** Before iteration i, every earlier state stores the optimal length ending exactly at that index. The running maximum stores the best length among processed states.

**Pseudocode:**

```text
function lengthOfLIS(nums):
    n = nums.length
    dp = new array of size n
    fill dp with 1

    maxLength = 1

    for i = 1 to n - 1:
        for j = 0 to i - 1:
            if nums[j] < nums[i]:
                dp[i] = max(dp[i], dp[j] + 1)

        maxLength = max(maxLength, dp[i])

    return maxLength
```

### Dry run and counterexamples

For nums = [3,1,2,5,4]:

| Index | Value | Best valid predecessor index | dp[i] |
| --- | --- | --- | --- |
| 0 | 3 | None | 1 |
| 1 | 1 | None | 1 |
| 2 | 2 | 1 | 2 |
| 3 | 5 | 2 | 3 |
| 4 | 4 | 2 | 3 |

At index 4, skip value 5 and extend the subsequence ending at value 2. Answer: 3.

- **Adjacent-only with carry-forward fails:** For [3,5,1,2], carrying forward the previous length when the value decreases produces [1,2,2,3]. The correct DP is [1,2,1,2], answer 2. Carrying forward falsely treats [3,5] as ending at 1.
- **Nearest smaller predecessor fails:** For [1,2,3,0,4], the nearest smaller predecessor of 4 is 0, whose DP value is 1. Extending from 3 instead yields length 4.
- **Returning the final state fails:** For [1,2,3,4,0], DP is [1,2,3,4,1]. Return 4, not 1.

**Java implementation:** [LongestIncreasingSubsequence.java](LongestIncreasingSubsequence.java) — placeholder for independent practice. Use `Arrays.fill(dp, 1)` to initialize singleton states.

**Complexity:**

| Approach | Time | Auxiliary space |
| --- | --- | --- |
| Bottom-up table | O(n²) | O(n) |

The inner loop performs n(n - 1)/2 comparisons in total. Earlier states may be needed at arbitrary indices, so the two-variable rolling optimization does not apply. An O(n log n) Greedy + Binary Search approach exists but is deferred.

**Strong articulation:** “I define dp[i] as the longest increasing subsequence ending exactly at index i. Every element starts with length one. I examine all earlier smaller elements and extend the best compatible subsequence by one. Since the optimal subsequence can end anywhere, I return the maximum across all states. This takes O(n²) time and O(n) auxiliary space.”
