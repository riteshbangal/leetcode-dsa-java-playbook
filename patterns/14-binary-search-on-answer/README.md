# Binary Search on Answer

Search an ordered range of candidate answers for the **minimum or maximum feasible answer**. The input itself need not be sorted; feasibility must be monotonic.

For problem definitions, examples and pseudocode, see [Problem Walkthrough](problem-walkthrough.md).

**Priority:** Recommended | **Progress:** 4/4 core problems covered (guided reasoning; independent revision and Java pending).

## 1. Core Mental Model

```text
Optimization objective (minimize / maximize)
        ↓
Define answer space → Derive low and high
        ↓
Define isFeasible(candidate) → Prove monotonicity
        ↓
Pick mid → Check feasibility → Record if feasible
        ↓
Discard the half that cannot improve the answer
        ↓
Repeat while low <= high → Return best feasible answer
```

| Ordinary Binary Search | Binary Search on Answer |
| --- | --- |
| Usually searches array indices | Searches candidate answers |
| Compares element with target | Checks candidate feasibility |
| Usually requires sorted input | Requires monotonic feasibility |

**Monotonicity:** As candidates increase, feasibility can switch at most once, in one direction. A feasible candidate satisfies the constraints; it is not necessarily optimal.

```text
Candidate:      1  2  3  4  5  6  7  8
First true:     F  F  F  T  T  T  T  T  → minimize (4)
                         ^
Last true:      T  T  T  T  T  F  F  F  → maximize (5)
                            ^
Non-monotonic:  T  F  T  F  T  T  F  T  → unsafe to halve
```

## 2. Pattern Recognition Map

```text
                 BINARY SEARCH ON ANSWER
                          |
           +--------------+--------------+
           |                             |
       FIRST TRUE                    LAST TRUE
       F F F T T T                   T T T F F F
           |                             |
   Minimum feasible answer       Maximum feasible answer
   Minimize a maximum            Maximize a minimum
```

| Recognition clue | Candidate / direction |
| --- | --- |
| Minimum sufficient speed, capacity or time | Smallest feasible value (first true) |
| Minimize the largest load or cost | Smallest feasible upper limit (first true) |
| Maximize the minimum distance or allocation | Largest feasible lower limit (last true) |
| Largest value satisfying a bound | Largest feasible value (last true) |

**Quick check:** Can I define an ordered answer space, test a candidate efficiently and prove that feasibility never reverses? Optimization keywords alone are not sufficient. Bounds must contain the optimum, but need not be tight.

## 3. Variation Map

| Variation | Problem | Status |
| --- | --- | --- |
| Numeric answer; last true | [Sqrt(x) (69)](problem-walkthrough.md#1-sqrtx) | Guided; Java pending |
| First true | [Koko Eating Bananas (875)](problem-walkthrough.md#2-koko-eating-bananas) | Guided; Java pending |
| First true + greedy | [Capacity to Ship Packages (1011)](problem-walkthrough.md#3-capacity-to-ship-packages-within-d-days) | Guided; Java pending |
| Last true + greedy | [Magnetic Force Between Two Balls (1552)](problem-walkthrough.md#4-magnetic-force-between-two-balls) | Guided; greedy helper revision and Java pending |
| First true + adjacency | Minimum Days to Make Bouquets (1482) | Optional |
| Minimize maximum | Split Array Largest Sum (410) | Optional |

## 4. Common Invariant

> `result` stores the best feasible candidate recorded so far (or a no-answer sentinel). Any better feasible candidate must remain within the inclusive range `[low, high]`.

| Check | First true (minimize) | Last true (maximize) |
| --- | --- | --- |
| Feasible | Record; `high = mid - 1` | Record; `low = mid + 1` |
| Infeasible | `low = mid + 1` | `high = mid - 1` |

### Generic dry run — how the range shrinks

```text
FIRST TRUE                          LAST TRUE
F F F T T T T T                     T T T T T F F F
1 2 3 4 5 6 7 8                     1 2 3 4 5 6 7 8

Range  Mid Check Result  Next       Range  Mid Check Result  Next
[1,8]   4    T     4     [1,3]      [1,8]   4    T     4     [5,8]
[1,3]   2    F     4     [3,3]      [5,8]   6    F     4     [5,5]
[3,3]   3    F     4     [4,3]      [5,5]   5    T     5     [6,5]

low > high → return 4               low > high → return 5
```

Each step excludes the tested midpoint. Monotonicity makes the discarded half safe; recording feasible midpoints preserves the best answer.

## 5. Java Tools and Reusable Idioms

| Purpose | Idiom |
| --- | --- |
| Inclusive search | `while (low <= high)` |
| Safe midpoint (non-negative bounds) | `low + (high - low) / 2` |
| Separate decision from search | `isFeasible(mid)` |
| Save feasible candidate | `result = mid` |
| Search smaller / larger candidates | `high = mid - 1` / `low = mid + 1` |
| Avoid arithmetic overflow | Use `long` for large products, sums or bounds when needed |
| No feasible answer | Initialize `result` to a sentinel outside the answer space |

Use a known feasible fallback only when justified. Keep the feasibility check independent of the search loop. It may use another pattern, such as a greedy traversal; binary search chooses the candidate, while the helper determines feasibility.

## 6. Complexity

| Component | Complexity |
| --- | --- |
| Search over `R` candidates | `O(log(R + 1))` iterations |
| Feasibility check | `O(F)` time, `O(S)` space |
| Total (excluding preprocessing) | `O(F log(R + 1))` time, `O(1 + S)` auxiliary space |

`R = high - low + 1` initially. Include preprocessing (e.g. sorting) separately. A linear feasibility check gives `O(n log(R + 1))` time.

## 7. Common Mistakes

| Mistake | Correct approach |
| --- | --- |
| Searching input indices instead of answers | Define what `mid` represents first. |
| Guessing bounds | Derive a range guaranteed to contain the optimum. |
| Assuming feasibility is monotonic | Prove which direction preserves feasibility. |
| Returning the first feasible midpoint | Record it and search for a better one. |
| Reversing the search direction | First true searches left on success; last true searches right. |
| Using `low = mid` or `high = mid` | Exclude `mid` with `+1` / `-1` for this inclusive template. |
| Overflow or invalid fallback | Widen arithmetic before operations; handle no feasible answer. |
| Claiming `O(log R)` time regardless of predicate | Multiply by the cost of each feasibility check. |

## 8. Revision Checklist

- [ ] Define objective, answer space, bounds and feasibility.
- [ ] Prove monotonicity; distinguish first true from last true.
- [ ] State the invariant and justify both boundary updates.
- [ ] Derive pseudocode, termination and complexity independently.
- [ ] Check overflow, single-candidate and no-answer cases where applicable.
