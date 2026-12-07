# Greedy

Greedy is a decision-making strategy that commits to a safe local choice at each step without exploring every alternative. A locally attractive choice does not necessarily produce a globally optimal solution.

See [Problem Walkthrough](problem-walkthrough.md) for discussed problems, examples, pseudocode and complexity.

**Chapter status:** In progress. Greedy fundamentals and the Coin Change counterexample are documented. Assign Cookies is covered through guided reasoning with reference pseudocode and Java (1 of 5 mandatory problems). Independent implementation is pending.

## 1. Core Mental Model

| Concept | Meaning |
| --- | --- |
| Feasible solution | Satisfies all constraints |
| Local optimum | Best choice according to a local criterion |
| Global optimum | Best feasible solution for the entire problem |
| Greedy choice property | At least one global optimum is consistent with the chosen local decision |
| Optimal substructure | After a safe choice, an optimal solution to the remaining subproblem completes an optimum |
| Invariant | A property that remains true throughout the algorithm |
| Exchange argument | Replace an optimal solution's choice with the greedy choice without worsening the objective |
| Stays-ahead argument | Show that greedy progress is at least as good as competing feasible choices |
| Counterexample | A valid input on which a proposed strategy fails |

The central question is: **Why can I commit to this choice without losing the possibility of a global optimum?**

For example, the earliest-ending compatible interval is safe in unweighted interval scheduling: it leaves at least as much room for subsequent intervals as any alternative first interval. See [Non-overlapping Intervals](../12-intervals/problem-walkthrough.md#4-non-overlapping-intervals).

## 2. Pattern Recognition

| Recognition clue | Candidate technique |
| --- | --- |
| Maximize satisfied requirements | Sorting + two pointers |
| Maximize cumulative gains | Linear traversal |
| Determine reachability or minimum steps | Boundary tracking |
| Maximize valid partitions | Hashing + boundaries |
| Eliminate invalid starting candidates | Running state |
| Maximize compatible intervals | Sorting by end |

These are recognition clues, not guarantees. The problem's objective and constraints determine whether the local decision is safe.

## 3. Generic Pseudocode

```text
initialize problem-specific state
sort input if necessary

for each relevant decision:
    make a provably safe local choice
    update state

return result
```

Unlike binary search, greedy has no single concrete implementation template. It describes **how to decide**, not how to traverse the input. Sorting, two pointers, hashing and other techniques can support greedy decisions.

## 4. When Greedy Fails

With unlimited denominations `[1, 3, 4]` and target `6`:

| Strategy | Result | Coins |
| --- | --- | ---: |
| Largest denomination first | 4 + 1 + 1 | 3 |
| Optimal | 3 + 3 | 2 |

The largest-first rule works for target 8 but fails for target 6. One successful example does not prove correctness. When alternative choices cannot be safely eliminated, consider another technique, such as dynamic programming or exhaustive search.

See [Foundation — When Greedy Fails](problem-walkthrough.md#0-foundation--when-greedy-fails).

## 5. Problem Progression

| Problem | Difficulty | Variation | Priority | Status |
| --- | --- | --- | --- | --- |
| [Assign Cookies (455)](problem-walkthrough.md#1-assign-cookies) | Easy | Resource allocation | Mandatory | Guided reasoning; [reference Java](AssignCookies.java) |
| [Best Time to Buy and Sell Stock II (122)](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-ii/) | Medium | Local gains | Mandatory | Planned |
| [Jump Game (55)](https://leetcode.com/problems/jump-game/) | Medium | Reachability | Mandatory | Planned |
| [Jump Game II (45)](https://leetcode.com/problems/jump-game-ii/) | Medium | Minimum steps | Mandatory | Planned |
| [Partition Labels (763)](https://leetcode.com/problems/partition-labels/) | Medium | Partition boundaries | Mandatory | Planned |
| [Gas Station (134)](https://leetcode.com/problems/gas-station/) | Medium | Candidate elimination | Optional | Planned |
| [Non-overlapping Intervals (435)](../12-intervals/problem-walkthrough.md#4-non-overlapping-intervals) | Medium | Interval scheduling | Reinforcement | Covered in Pattern 12 |

All five mandatory problems admit iterative greedy solutions without requiring recursion, backtracking or dynamic programming. Walkthrough entries are appended as each exercise is covered.

## 6. Common Mistakes

- Assuming the largest or smallest element is always the safest choice.
- Treating sorting or a successful example as proof of greedy correctness.
- Confusing a feasible solution with an optimal one.
- Assuming more remaining options necessarily guarantee a better result.

## 7. Deferred Exercises / TODO

| Problem | Revisit after | Purpose |
| --- | --- | --- |
| [Coin Change (322)](https://leetcode.com/problems/coin-change/) | One-Dimensional DP | Derive the general minimum-coin solution; greedy counterexample covered |
| [Combination Sum (39)](https://leetcode.com/problems/combination-sum/) | Backtracking | Explore alternative combinations |
| [Stock with Transaction Fee (714)](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-transaction-fee/) | One-Dimensional DP | Compare DP and fee-aware greedy; ordinary Stock II gains are insufficient |

Deferred exercises do not block core Greedy completion.
