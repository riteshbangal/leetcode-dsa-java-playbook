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

## 1. Assign Cookies

**Problem:** Given arrays `g` (minimum acceptable cookie size for each child) and `s` (available cookie sizes), return the maximum number of satisfied children. Each child receives at most one cookie, each cookie is used at most once, and cookies cannot be split. A child is satisfied when `s[j] >= g[i]`; the two indices are independent. See [LeetCode 455](https://leetcode.com/problems/assign-cookies/).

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

**Pattern recognition:** Greedy determines which assignment is safe. Sorting puts requirements and resources in ascending order, and two pointers implement matching efficiently. Sliding window is not appropriate because there is no contiguous range to maintain.

**Greedy decision:** Match the smallest remaining requirement with the smallest sufficient cookie. The objective is to maximize satisfied children, not to minimize unused cookie size.

| Condition | Decision | Pointer update |
| --- | --- | --- |
| `s[j] < g[i]` | Discard cookie: too small for every remaining child | Advance j only |
| `s[j] >= g[i]` | Assign cookie to current child | Advance i and j |

**Why the decisions are safe:** An insufficient cookie cannot satisfy any remaining child because the requirements are sorted. For a sufficient cookie, consider an optimal matching of the remaining children and cookies. If the smallest child and the smallest sufficient cookie are matched to different partners, swap their assignments: the child's former cookie is no smaller, so it can satisfy the other child. If only one of the pair is matched, redirect that assignment to form the greedy pair; if neither is matched, adding the pair increases the count, contradicting optimality. Thus an optimal matching exists that contains the greedy pair, and committing to it preserves optimality.

**Invariant:** Before each iteration, i is the number of matched children, which are the first i children in ascending requirement order. The first j cookies have been assigned or discarded, and the committed matches can be extended to a globally optimal matching. The two pointers identify the next remaining child and cookie.

**Trace:** Sorted requirements `[2,4,6]`, cookies `[1,3,5,7]`.

| i | j | Requirement | Cookie | Decision | Next (i, j) |
| ---: | ---: | ---: | ---: | --- | --- |
| 0 | 0 | 2 | 1 | Discard | (0, 1) |
| 0 | 1 | 2 | 3 | Assign | (1, 2) |
| 1 | 2 | 4 | 5 | Assign | (2, 3) |
| 2 | 3 | 6 | 7 | Assign | (3, 4) |

Return 3. Both pointers must be within bounds before comparing elements. For `g = [2,4,6], s = [2,4]`, after two matches, i = 2 and j = 2. Using OR instead of AND would continue and access an invalid cookie index. A separate count is unnecessary: i increases exactly once per satisfied child.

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

**Complexity:** For n children and m cookies, sorting costs O(n log n + m log m) time (with the usual worst-case sorting bound), and traversal costs O(n + m) time as a simple upper bound (at most m iterations). Auxiliary traversal space is O(1); total auxiliary space includes any sorting workspace. The implementation sorts both supplied arrays in place, so it changes their order.

**Strong articulation:** “I sort the child requirements and cookie sizes. I discard cookies too small for the smallest remaining child because they cannot satisfy any remaining child. Otherwise, I assign the smallest sufficient cookie to that child, preserving larger cookies for future requirements. I advance the child pointer only on a match and the cookie pointer on every iteration. I stop when either array is exhausted and return the child pointer as the number of satisfied children.”

**Learning status:** Core reasoning covered with guidance. The learner articulated the sorted matching strategy, safe elimination, pointer movements and return value; the loop's AND condition was clarified through an example. Pseudocode and Java are provided as reference at the learner's request, rather than marked as independently implemented.

**Verification:** Reference Java compiled successfully and passed 10 fixed cases plus 1,000 seeded small random comparisons against exhaustive matching.
