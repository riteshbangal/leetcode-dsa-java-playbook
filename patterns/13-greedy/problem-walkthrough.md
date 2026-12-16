# Greedy — Problem Walkthrough

For each problem, identify the optimization objective, derive a safe local decision, and state what the maintained state represents. Pseudocode follows the repository Java implementations unless explicitly marked as a counterexample or pending implementation.

## 0. Foundation — When Greedy Fails

**Problem:** Given coin denominations and an unlimited supply of each, return the minimum number of coins required to make exactly the target amount, or `-1` if no combination exists. See [LeetCode 322](https://leetcode.com/problems/coin-change/).

Example:

```text
coins = [1, 3, 4]

target = 8
largest-first = 4 + 4       (2 coins, optimal)

target = 6
largest-first = 4 + 1 + 1   (3 coins)
optimal       = 3 + 3       (2 coins)
```

The proposed greedy strategy repeatedly selects the largest available denomination not exceeding the remaining target.

| Remaining target | Selected coin | New remaining target |
| ---: | ---: | ---: |
| 6 | 4 | 2 |
| 2 | 1 | 1 |
| 1 | 1 | 0 |

Selecting 4 reduces the remaining amount fastest but leaves 2, which requires two coins of denomination 1. Selecting 3 instead permits another 3. No denomination 2 exists. The first strategy is feasible for this input but not globally optimal.

**Invariant:** The selected coins total the original target minus the remaining amount, and the remaining amount is nonnegative. This establishes feasibility if the remainder reaches zero, not optimality.

**Pseudocode (failed greedy strategy, not a correct general solver):**

```text
function largestCoinFirst(coins, target):
    remaining = target
    count = 0

    while remaining > 0:
        choose largest coin <= remaining
        if no eligible coin:
            return -1
        remaining -= coin
        count++

    return count
```

This strategy may return a nonminimal count or fail even when a solution exists.

**Complexity:** For `k` denominations and `t` selected coins, scanning all denominations for each decision costs `O(k * (t + 1))` time as an upper bound and `O(1)` auxiliary space. This describes the attempted strategy only.

**Strong articulation:** “The largest denomination is locally attractive, but choosing it can exclude all globally optimal solutions. A greedy strategy needs a proof of safety, not just a successful test case.”

**Deferred:** Solve the general Coin Change problem after One-Dimensional DP. No Java implementation is provided for this incorrect strategy.

## 1. Assign Cookies

**Problem:** Given arrays `g` (minimum acceptable cookie size for each child) and `s` (available cookie sizes), return the maximum number of satisfied children. Each child receives at most one cookie, each cookie is used at most once, and cookies cannot be split. A child is satisfied when `s[j] >= g[i]`; the indices are independent. See [LeetCode 455](https://leetcode.com/problems/assign-cookies/).

Examples:

```text
g = [1,2,3], s = [1,1]
answer = 1

g = [2,4,6], s = [1,3,5,7]
answer = 3

g = [2,4,6], s = [3,4,5]
answer = 2

g = [2,4,6], s = [2,4]
answer = 2

g = [1], s = []
answer = 0
```

Sort both arrays and match the smallest remaining requirement with the smallest sufficient cookie. The objective is to maximize satisfied children, not to minimize unused cookie size. Two pointers coordinate the independent arrays; no contiguous window is needed.

| Condition | Decision | Pointer update |
| --- | --- | --- |
| `s[j] < g[i]` | Discard the cookie | Advance `j` only |
| `s[j] >= g[i]` | Assign the cookie | Advance `i` and `j` |

An insufficient cookie cannot satisfy any remaining child because the requirements are sorted. For a sufficient cookie, consider an optimal matching of the remaining children and cookies. If the smallest child and the smallest sufficient cookie are matched to different partners, swap their assignments: the child's former cookie is no smaller, so it can satisfy the other child. If only one of the pair is matched, redirect that assignment to form the greedy pair; if neither is matched, adding the pair increases the count, contradicting optimality. Thus an optimal matching exists that contains the greedy pair.

For sorted requirements `[2,4,6]` and cookies `[1,3,5,7]`:

| i | j | Requirement | Cookie | Decision | Next (i, j) |
| ---: | ---: | ---: | ---: | --- | --- |
| 0 | 0 | 2 | 1 | Discard | (0, 1) |
| 0 | 1 | 2 | 3 | Assign | (1, 2) |
| 1 | 2 | 4 | 5 | Assign | (2, 3) |
| 2 | 3 | 6 | 7 | Assign | (3, 4) |

Both pointers must be within bounds before comparing elements. For `g = [2,4,6], s = [2,4]`, after two matches, `i = 2` and `j = 2`. Using OR instead of AND would continue and access an invalid cookie index. A separate count is unnecessary because `i` increases exactly once per satisfied child.

**Invariant:** Before each iteration, the first `i` sorted children are matched, the first `j` cookies have been assigned or discarded, and the committed matches can be extended to a globally optimal matching. Both pointers identify the next remaining child and cookie.

**Pseudocode:**

```text
function findContentChildren(g, s):
    sort(g)
    sort(s)

    i = 0
    j = 0

    while i < length(g) and j < length(s):
        if s[j] >= g[i]:
            i++
        j++

    return i
```

**Java implementation:** [AssignCookies.java](AssignCookies.java).

**Complexity:** `O(n log n + m log m)` time including the usual sorting bound and `O(n + m)` traversal as an upper bound (at most `m` iterations). Auxiliary traversal space is `O(1)`, excluding sorting workspace. Here `n` and `m` are the number of children and cookies. Sorting mutates the input arrays.

**Strong articulation:** “I sort the requirements and resources, discard cookies too small for the smallest remaining child, and assign the smallest sufficient cookie when possible. This preserves an optimal matching. I advance the child pointer only on a match and the cookie pointer on every iteration, returning the child pointer as the number satisfied.”

## 2. Best Time to Buy and Sell Stock II

**Problem:** Given an array `prices`, where `prices[i]` is the stock price on day `i`, return the maximum total profit from multiple transactions. Hold at most one share at a time; selling and buying on the same day is allowed. There are no transaction fees, cooldowns or transaction limits. See [LeetCode 122](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-ii/).

Examples:

```text
prices = [7,1,5,3,6,4]
answer = 7  # (5 - 1) + (6 - 3)

prices = [1,3,4,4,6]
answer = 5

prices = [5,1,4,2,6]
answer = 7

prices = [7,6,4,3,1]
answer = 0
```

Unlike Stock I, multiple transactions are allowed. Searching for the highest future selling price can miss profitable intermediate transactions. For example, buying at 1 and selling at 6 in `[7,1,5,3,6,4]` yields 5 instead of 7. Holding a fixed buy pointer in `[5,1,4]` can also miss the gain from 1 to 4.

Compare adjacent prices and accumulate only nonnegative differences. Advance the index every iteration, even when the price drops. This is Greedy + Linear Traversal; neither sorting nor independent pointers are needed.

For `prices = [5,1,4,2,6]`:

| Previous price | Current price | Difference | Profit |
| ---: | ---: | ---: | ---: |
| 5 | 1 | -4 (ignore) | 0 |
| 1 | 4 | +3 | 3 |
| 4 | 2 | -2 (ignore) | 3 |
| 2 | 6 | +4 | 7 |

The choice is safe because the profit of any transaction equals the sum of its adjacent price differences. With at most one share held, no daily difference can be counted more than once. Therefore, the sum of all positive differences is an upper bound on every valid strategy. It is also attainable by capturing each increase and avoiding each decrease. Splitting a non-decreasing run into consecutive transactions preserves its total profit; for example, `(3 - 1) + (4 - 3) + (4 - 4) + (6 - 4) = 6 - 1 = 5`.

**Invariant:** After processing index `i`, `profit` equals the maximum achievable profit from day `0` through day `i`.

**Pseudocode:**

```text
function maxProfit(prices):
    profit = 0

    for i from 1 to length(prices) - 1:
        if prices[i] >= prices[i - 1]:
            profit += prices[i] - prices[i - 1]

    return profit
```

Using `>` instead of `>=` is equivalent because equal prices contribute zero.

**Java implementation:** [BestTimeToBuyAndSellStockII.java](BestTimeToBuyAndSellStockII.java) — placeholder; implementation intentionally pending.

**Complexity:** `O(n)` time and `O(1)` auxiliary space. One scan with constant work per iteration; only the index and accumulated profit are maintained.

**Strong articulation:** “I accumulate every positive difference between consecutive prices. With unlimited transactions and no transaction costs, I can capture every increase without absorbing any decrease. The sum is an attainable upper bound on the profit of any valid strategy.”

## 3. Jump Game

**Problem:** Given a nonempty array `nums` of nonnegative integers, start at index `0` and return whether the last index is reachable. Each `nums[i]` represents the maximum forward jump length from index `i`; any shorter positive jump is also allowed. The objective is reachability, not the minimum number of jumps. See [LeetCode 55](https://leetcode.com/problems/jump-game/).

Examples:

```text
nums = [2,3,1,1,4]
answer = true  # indices 0 -> 1 -> 4

nums = [3,2,1,0,4]
answer = false

nums = [0]
answer = true  # already at the destination
```

A brute-force approach explores possible jumping paths. Instead, scan reachable indices once and maintain the farthest reachable index, without committing to a particular jump.

| Incorrect approach | Counterexample | Why it fails |
| --- | --- | --- |
| Always take the maximum jump | `[2,3,0,1,4]` | Jumping from 0 to 2 gets stuck; 0 to 1 to 4 succeeds. |
| Choose a larger jump value | `[3,1,1,1,0]` | All later values are smaller, but 0 to 3 to 4 succeeds. Reach depends on index plus jump length. |
| Use every index's jump capacity without a reachability check | `[1,0,5,1,4]` | Index 2 is unreachable, so its jump capacity cannot be used. |

**Greedy decision:** Examine each reachable index `i` and extend the boundary using `maxReach = max(maxReach, i + nums[i])`. If `i > maxReach`, return `false` before updating the boundary. The last index is `length(nums) - 1`.

`i` is the index being examined, not an actual jumping position. `i + nums[i]` is the potential reach from that index, while `maxReach` preserves the greatest reach discovered so far.

For `nums = [3,0,0,1,0]`:

| i | nums[i] | i + nums[i] | Previous maxReach | Updated maxReach |
| ---: | ---: | ---: | ---: | ---: |
| 0 | 3 | 3 | 0 | 3 |
| 1 | 0 | 1 | 3 | 3 |
| 2 | 0 | 2 | 3 | 3 |
| 3 | 1 | 4 | 3 | 4 |
| 4 | 0 | 4 | 4 | 4 |

Overwriting `maxReach` with `i + nums[i]` at index 1 would incorrectly shrink the boundary from 3 to 1. `max()` preserves the earlier possibility of reaching index 3, from which we can reach index 4. A zero value is not necessarily a failure.

The decision is safe because all indices up to the discovered boundary are reachable: a jump from a reachable index can land at any intermediate position. Processing that index can only preserve or extend this contiguous range. If the next index lies beyond the boundary, every earlier index has already been considered and no forward jump can cross the gap. There is no need to explore individual paths.

**Invariant:** After processing a reachable index `i`, `maxReach` is the greatest potential endpoint from the processed reachable positions (or the initial position). Every in-bounds index from `0` through `min(maxReach, lastIndex)` is reachable using jumps from processed positions. The boundary never decreases.

**Pseudocode:**

```text
function canJump(nums):
    lastIndex = length(nums) - 1
    maxReach = 0

    for i from 0 to lastIndex:
        if i > maxReach:
            return False

        maxReach = max(maxReach, i + nums[i])

    return maxReach >= lastIndex
```

Optional optimization: return `True` immediately once `maxReach >= lastIndex`. The pseudocode above retains the original full-scan approach.

**Java implementation:** [JumpGame.java](JumpGame.java) — placeholder; implementation intentionally pending.

**Complexity:** `O(n)` worst-case time (one traversal, constant work per index) and `O(1)` auxiliary space (a fixed number of variables).

**Strong articulation:** “I scan reachable indices and maintain the farthest reachable boundary rather than choosing an actual jumping path. Each reachable index can extend that boundary but never shrink it. If the next index is beyond the boundary, the destination is unreachable. Otherwise, I succeed when the boundary covers the last index.”
