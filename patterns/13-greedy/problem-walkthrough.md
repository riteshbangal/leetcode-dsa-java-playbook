# Greedy — Problem Walkthrough

For every problem, state the objective, constraints, candidate decision, invariant and why the decision preserves an optimum. Derive pseudocode before Java. This is an in-progress walkthrough: future exercises deliberately have no final solution or pseudocode yet. Java implementations and links will be added only when available.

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

This may return a nonminimal count or fail even when a solution exists. For k denominations and t selected coins, scanning all denominations for each choice costs O(k * (t + 1)) time and O(1) working space; this is not a correct general solver.

**Strong articulation:** “The largest denomination is locally attractive, but choosing it can exclude all globally optimal solutions. A greedy strategy needs a proof of safety, not just a successful test case.”

**Learning status:** Counterexample discussed; DP pseudocode was shown in conversation as reference, not independently derived or implemented. TODO: solve the general problem after Pattern 20 (One-Dimensional DP).

## 1. Assign Cookies

**Problem:** Given arrays `g` (minimum acceptable cookie size for each child) and `s` (sizes of available cookies), maximize the number of satisfied children. Each child receives at most one cookie; each cookie can be used at most once. A cookie may go to any child whose requirement is at most its size. See [LeetCode 455](https://leetcode.com/problems/assign-cookies/).

Examples:

```text
g = [1, 2, 3], s = [1, 1]
answer = 1

g = [1, 2], s = [1, 2, 3]
answer = 2

g = [4, 2, 1, 3], s = [3, 1, 2]
answer = 3

g = [2, 5], s = [2, 5]
answer = 2

g = [1], s = []
answer = 0
```

Brute force would explore possible assignments and compare their cardinalities; this is unnecessary once a safe matching rule is established.

Sort both arrays ascending. Process the smallest remaining child and smallest remaining cookie. If the cookie satisfies the child, assign it and advance both pointers. Otherwise, discard the cookie and advance only the cookie pointer.

**Invariant:** Before each iteration, the first i children are matched using the processed cookies, and i is the maximum number of children that can be satisfied by the first j cookies. Pointer j identifies the next unprocessed cookie.

**Why it is safe:** If the smallest remaining cookie is too small for the smallest remaining child, it is too small for every remaining child. If it is sufficient, there is an optimal matching containing this pair: if the smallest child and cookie are matched to different partners, swap the assignments, since the child's former cookie is at least as large as the smallest cookie; if just one is matched, redirect that assignment; if neither is matched, adding the pair improves cardinality, contradicting optimality. Thus committing to the pair preserves an optimum.

For the counterexample `g = [2,5], s = [2,5]`, assigning cookie 5 to child 2 first leaves no cookie for child 5. Assigning cookie 2 first satisfies both children.

**Trace:**

| Child pointer i | Cookie pointer j | Requirement | Cookie size | Decision | Next (i, j) |
| ---: | ---: | ---: | ---: | --- | --- |
| 0 | 0 | 1 | 1 | Match | (1, 1) |
| 1 | 1 | 2 | 2 | Match | (2, 2) |
| 2 | 2 | 3 | 3 | Match | (3, 3) |

Trace uses sorted inputs `g = [1,2,3,4], s = [1,2,3]`; the loop stops because all cookies are processed.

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

**Complexity:** O(n log n + m log m) time including sorting, O(n + m) traversal, O(1) auxiliary traversal space excluding sorting. Total sorting workspace depends on the sort implementation. n and m are the two input lengths.

**Java implementation:** Pending; no Java file yet.

**Strong articulation:** “I sort the requirements and resources, then match the smallest sufficient cookie to the smallest remaining requirement. A smaller insufficient cookie cannot satisfy any remaining child. A sufficient match is safe by exchange, so I advance both pointers; otherwise I advance only the cookie pointer. The child pointer is the count of satisfied children.”

**Learning status:** Guided explanation and reference pseudocode provided. Independent derivation, correctness explanation and Java implementation pending.

## 2. Best Time to Buy and Sell Stock II

**Problem:** Given daily stock prices, maximize profit with as many transactions as desired, holding at most one share at a time; a new purchase requires selling any currently held share. See [LeetCode 122](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-ii/).

```text
prices = [7,1,5,3,6,4]
answer = 7

prices = [1,2,3,4,5]
answer = 4
```

**Learning focus:** Contrast with Stock I; determine when individual price gains can be combined, and justify the effect of transaction restrictions.

**TODO:** Derive decision, invariant, correctness, pseudocode, Java, complexity and articulation independently during training. Status: planned, mandatory.

## 3. Jump Game

**Problem:** Starting at index 0, each nonnegative array element is the maximum jump length from that index. Return whether the last index can be reached. See [LeetCode 55](https://leetcode.com/problems/jump-game/).

```text
nums = [2,3,1,1,4]
answer = true

nums = [3,2,1,0,4]
answer = false
```

**Learning focus:** Distinguish current position, maximum local jump length and overall reachable positions; determine when a position is unreachable.

**TODO:** Derive decision, invariant, correctness, pseudocode, Java, complexity and articulation during training. Status: planned, mandatory.

## 4. Jump Game II

**Problem:** Under the same jump-length rules, return the minimum number of jumps to the final index, which is guaranteed reachable. See [LeetCode 45](https://leetcode.com/problems/jump-game-ii/).

```text
nums = [2,3,1,1,4]
answer = 2

nums = [0]
answer = 0
```

**Learning focus:** Distinguish feasibility from minimization; understand reachable layers and why choosing the longest immediate jump is insufficient.

**TODO:** Derive decision, invariant, correctness, pseudocode, Java, complexity and articulation during training. Status: planned, mandatory.

## 5. Partition Labels

**Problem:** Partition a string into as many nonempty contiguous parts as possible, such that each character appears in at most one part. Return part lengths in order. See [LeetCode 763](https://leetcode.com/problems/partition-labels/).

```text
s = "ababcbacadefegdehijhklij"
answer = [9,7,8]

s = "eccbbbbdec"
answer = [10]
```

**Learning focus:** Identify information needed to decide whether a partition can close and justify maximizing the number of valid partitions.

**TODO:** Derive decision, invariant, correctness, pseudocode, Java, complexity and articulation during training. Status: planned, mandatory.

## 6. Gas Station

**Problem:** Given gas supplied and travel cost at each station on a circular route, return an index from which the circuit can be completed starting with an empty tank, or -1 if impossible. The tank has unlimited capacity; a solution is unique if one exists under the problem's contract. See [LeetCode 134](https://leetcode.com/problems/gas-station/).

```text
gas  = [1,2,3,4,5]
cost = [3,4,5,1,2]
answer = 3

gas  = [2,3,4]
cost = [3,4,3]
answer = -1
```

**Learning focus:** Local versus global feasibility, candidate elimination and justification of safe resets.

**TODO:** Derive decision, invariant, correctness, pseudocode, Java, complexity and articulation if selected. Status: planned, optional; may be deferred.

## 7. Interval Scheduling Reinforcement

[Non-overlapping Intervals (435)](../12-intervals/problem-walkthrough.md#4-non-overlapping-intervals) was covered in Pattern 12 using guided pseudocode. Its existing Java implementation is reference material. Revisit the exchange argument for selecting the earliest-ending compatible interval; do not duplicate implementations.

## 8. Deferred Cross-Pattern Exercises

| Problem | Revisit after | Task |
| --- | --- | --- |
| [322. Coin Change](https://leetcode.com/problems/coin-change/) | One-Dimensional DP | Derive the correct minimum-coin recurrence and implement independently |
| [39. Combination Sum](https://leetcode.com/problems/combination-sum/) | Backtracking | Explore alternative combinations; explain why one greedy choice cannot enumerate them all |
| [714. Stock with Transaction Fee](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-transaction-fee/) | One-Dimensional DP | Compare DP and fee-aware greedy; explain why unmodified local gains are insufficient |

These exercises are TODO, not completed and not blockers for Greedy core coverage.

## 9. Independent Revision Questions

- Why is a feasible solution not necessarily optimal?
- Why does largest-coin-first fail for target 6?
- Why does selecting a small sufficient cookie preserve an optimal assignment?
- Why can a too-small cookie be discarded after sorting?
- Why does the child pointer equal the answer?
- Why does earliest-ending interval selection preserve future opportunities?
- Can you derive the state and prove safety for an unseen greedy exercise?

Complete independent consolidation after the five core exercises. Record actual learning outcomes rather than marking reference solutions as independently solved.
