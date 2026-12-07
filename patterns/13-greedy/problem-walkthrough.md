# Greedy — Problem Walkthrough

## 0. Foundation — When Greedy Fails

**Problem:** With unlimited copies of denominations `[1, 3, 4]`, make exactly the target using the fewest coins. See [LeetCode 322](https://leetcode.com/problems/coin-change/).

Candidate strategy: repeatedly choose the largest denomination not exceeding the remaining target.

```text
target = 8
largest-first = 4 + 4       (2 coins, optimal)

target = 6
largest-first = 4 + 1 + 1   (3 coins)
optimal       = 3 + 3       (2 coins)
```

| Remaining target | Selected coin | New remaining target |
| ---: | ---: | ---: |
| 6 | 4 | 2 |
| 2 | 1 | 1 |
| 1 | 1 | 0 |

**Why the choice fails:** Selecting 4 reduces the remaining amount fastest, but leaves 2, which requires two coins of denomination 1. Selecting 3 instead permits another 3. No denomination 2 exists. The first strategy is feasible for this input but not globally optimal.

**Pseudocode (incorrect for general minimum Coin Change; counterexample demonstration only):**

```text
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

This may return a nonminimal count or fail even when a solution exists.

**Complexity:** For k denominations and t selected coins, scanning all denominations for each choice costs O(k * (t + 1)) time and O(1) working space. This describes the attempted greedy strategy, not a correct general solver.

**Strong articulation:** “The largest denomination is locally attractive, but choosing it can exclude all globally optimal solutions. A greedy strategy needs a proof of safety, not just a successful test case.”

**Learning status:** Counterexample discussed; DP pseudocode was shown in conversation as reference, not independently derived or implemented. TODO: solve the general problem after Pattern 20 (One-Dimensional DP).
