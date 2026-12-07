# Greedy

Greedy is a decision-making strategy: make a safe local choice, commit to it and solve the remaining problem without reconsidering the choice. A locally attractive choice is not automatically globally optimal.

For examples, invariants, pseudocode and exercises, see [Problem Walkthrough](problem-walkthrough.md). For chapter priorities, see the [roadmap](../../ROADMAP.md).

**Chapter status:** In progress. Fundamentals and a Coin Change counterexample have been discussed. Assign Cookies was explained with guided/reference pseudocode; independent derivation and Java implementation remain pending. The other four mandatory problems have not yet been studied. No Java files are included at this stage.

## 1. Core Mental Model

```text
Problem statement -> Objective and constraints -> Candidate local decision
        |
        v
Challenge with counterexamples -> Define state and invariant
        |
        v
Justify safe choice -> Derive algorithm -> Pseudocode -> Java -> Complexity
```

| Concept | Meaning |
| --- | --- |
| Feasible solution | Satisfies every constraint, but need not be optimal |
| Local optimum | Best choice according to a local criterion |
| Global optimum | Best feasible solution for the entire problem |
| Greedy choice property | There exists a globally optimal solution consistent with the chosen local decision |
| Optimal substructure | After fixing a safe choice, an optimal solution to the remaining subproblem completes an optimum |
| Invariant | A property that remains true throughout the algorithm |
| Exchange argument | Replace a choice in an optimal solution with the greedy choice without worsening the objective |
| Stays-ahead argument | Show that a greedy solution's progress is at least as good as any competing feasible solution |
| Counterexample | One valid input on which a proposed strategy fails |

The key question is: **Why can I commit to this decision without losing the possibility of a global optimum?**

Trying a candidate strategy is part of deriving an algorithm; a correct greedy algorithm is not trial and error. A successful example is not a proof. More remaining choices alone do not guarantee optimality.

## 2. Pattern Recognition Map

```text
                         GREEDY
                            |
   +------------------------+------------------------+
   |                        |                        |
 Resource matching      Local gains             Reachability
 Sort + two pointers    Linear scan             Boundary tracking
   |                        |                        |
  455                      122                     55 / 45

   +------------------------+------------------------+
   |                        |                        |
 Partitioning          Candidate elimination    Interval scheduling
 Hashing + boundaries  Running state            Sort by end
  763                      134                     435
```

| Recognition clue | Candidate approach | Key question |
| --- | --- | --- |
| Maximize number of satisfied requirements | Sorting and two pointers | Can a smaller sufficient resource replace a larger one? |
| Accumulate profit under unrestricted transactions | Linear traversal | Can local gains be combined without conflict? |
| Reach the final index | Maintain reachable boundary | Which positions can actually be reached? |
| Minimize number of jumps | Track reachable layers | When is another jump necessary? |
| Maximize valid partitions | Last-occurrence lookup and boundaries | When can a partition close safely? |
| Find a feasible circular starting point | Running surplus | Which failed candidates can be eliminated? |
| Maximize compatible intervals | End ordering | Which choice preserves future opportunities? |

These are candidate approaches, not automatic proof of correctness.

## 3. Variation Map and Learning Plan

| Variation | Problem | Difficulty | Priority | Learning status |
| --- | --- | --- | --- | --- |
| Resource allocation | [Assign Cookies (455)](problem-walkthrough.md#1-assign-cookies) | Easy | Mandatory | Guided explanation/reference pseudocode; independent revision pending |
| Local gain accumulation | [Best Time to Buy and Sell Stock II (122)](problem-walkthrough.md#2-best-time-to-buy-and-sell-stock-ii) | Medium | Mandatory | Planned |
| Reachability | [Jump Game (55)](problem-walkthrough.md#3-jump-game) | Medium | Mandatory | Planned |
| Minimum-step optimization | [Jump Game II (45)](problem-walkthrough.md#4-jump-game-ii) | Medium | Mandatory | Planned |
| Partition boundaries | [Partition Labels (763)](problem-walkthrough.md#5-partition-labels) | Medium | Mandatory | Planned |
| Candidate elimination | [Gas Station (134)](problem-walkthrough.md#6-gas-station) | Medium | Optional | Planned; may defer |
| Interval scheduling | [Non-overlapping Intervals (435)](../12-intervals/problem-walkthrough.md#4-non-overlapping-intervals) | Medium | Revision only | Guided pseudocode in Pattern 12; reference Java exists |

All five core problems admit iterative greedy solutions without requiring recursion, backtracking or dynamic programming. Core completion does not imply independent mastery.

## 4. Invariant and Correctness

A useful general formulation is: before each decision, the committed choices can be extended to an optimal solution, and the maintained state describes the relevant remaining problem. The actual invariant must be problem-specific.

For Assign Cookies, after processing a prefix of sorted cookies, the matched children are the first `i` children in sorted requirement order; `i` is the maximum number of matches achievable with the processed cookies. The remaining cookie pointer identifies the next unused cookie.

- A cookie too small for the smallest remaining requirement cannot satisfy any remaining child.
- A smallest sufficient cookie can replace a larger cookie assigned to that child without making another assignment worse. If it was assigned to a different child in an optimal matching, the larger cookie can satisfy that child as well.
- If an optimal matching omits the smallest child but matches a different child, redirecting a sufficient cookie to the smallest child preserves cardinality. These exchanges justify committing to the match and repeating on the remainder.

For Non-overlapping Intervals, retaining the earliest-ending compatible interval is safe: replacing the first interval of an optimal remaining schedule with it leaves at least as much room for the rest. See [Pattern 12](../12-intervals/README.md).

## 5. Java Tools and Reusable Idioms

| Purpose | Java idiom |
| --- | --- |
| Sort primitive arrays | `Arrays.sort(g)`, `Arrays.sort(s)` |
| Coordinated traversal | Two integer pointers and a loop guarding both bounds |
| Maintain a boundary | `Math.max(currentBoundary, candidate)` |
| Record last occurrence | Integer array or `HashMap<Character, Integer>` |
| Sort intervals by end | `Arrays.sort(intervals, Comparator.comparingInt(a -> a[1]))` |

Greedy has no universal concrete pseudocode template like binary search. The following is a reasoning framework, not an executable algorithm:

```text
initialize problem-specific state
sort input if useful and permitted
for each relevant element or decision:
    identify a provably safe choice
    commit and update state
return result
```

Assign Cookies combines sorting and two pointers. Future problems will add their own pseudocode after study; no Java implementation is being added yet.

## 6. Complexity

| Scenario | Time | Auxiliary working space |
| --- | --- | --- |
| Assign Cookies, sorted inputs | O(n + m) | O(1) |
| Assign Cookies, including sorting | O(n log n + m log m) | O(1) traversal; sorting workspace depends on implementation |
| Interval scheduling, already end-sorted | O(n) | O(1) traversal |
| Interval scheduling with Java object-array comparator sort | O(n log n) | O(n) worst-case sorting workspace |

Here n and m are input lengths. Sorting in place may mutate inputs. Do not equate constant traversal state with constant total sorting workspace.

## 7. Common Mistakes and Corrected Articulation

| Mistake | Correction |
| --- | --- |
| Greedy is just trying a solution that might work | A proposed strategy may fail; a justified greedy algorithm must satisfy its correctness contract for every valid input |
| Always select the largest element for minimization | The choice depends on the objective and constraints |
| More remaining alternatives proves safety | Show that an optimum remains attainable |
| Cookie requirements count cookies | Each requirement is a minimum size; each child receives at most one cookie |
| Match both arrays by the same index | Cookie and child indices are independent |
| A coin denomination can be any integer below the target | Only supplied denominations are available; target must be exact |
| One successful example proves optimality | A counterexample disproves a strategy; correctness requires a general argument |

## 8. Deferred Exercises / TODO

These are cross-pattern revision exercises, not blockers for Greedy core completion.

- [ ] [Coin Change (322)](https://leetcode.com/problems/coin-change/) — revisit after One-Dimensional DP; derive minimum-coin algorithm independently. Largest-first counterexample covered; DP was shown as a reference only.
- [ ] [Combination Sum (39)](https://leetcode.com/problems/combination-sum/) — revisit after Backtracking; enumerate valid combinations rather than committing to one choice.
- [ ] [Best Time to Buy and Sell Stock with Transaction Fee (714)](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-transaction-fee/) — revisit after One-Dimensional DP; compare DP and a valid fee-aware greedy strategy. The simple Stock II rule does not carry over unchanged.
- [ ] Gas Station (134) — optional greedy extension; may be deferred to revision.

## 9. Learning Workflow and Revision

For each problem: interpret constraints and objective, describe brute force, derive a greedy choice, challenge it with counterexamples, state the invariant, justify correctness, trace examples, write pseudocode, implement Java, analyze complexity and explain the result as in an interview.

- [ ] Assign Cookies: independently derive and explain both pointer movements.
- [ ] Complete the remaining four mandatory problems.
- [ ] Revisit why earliest-ending interval selection is safe.
- [ ] Independently solve a small unseen greedy exercise and assess transfer.
- [ ] Add Java implementations and corresponding relative links after learning; distinguish independent, guided and reference solutions.

Next: independently revise Assign Cookies, then Best Time to Buy and Sell Stock II.
