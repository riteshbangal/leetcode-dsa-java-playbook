# Greedy — Problem Walkthrough

For each problem, identify the optimization objective, derive a safe local decision, and state what the maintained state represents. Pseudocode follows the repository Java implementations unless explicitly marked as a counterexample.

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
