# 01 — Understanding Dynamic Programming

[Recursion Foundations — Fibonacci, Memoization and DP](../recursion/10-fibonacci-memoization-and-dp.md)

## 1. What is Dynamic Programming?

Dynamic Programming (DP) is an algorithmic technique that solves a problem by defining smaller subproblems (states), combining their solutions and reusing previously computed results instead of repeating the same work.

**Core mental model:** Compute a subproblem once; reuse its result whenever needed.

Two important properties commonly characterize DP problems:

| Property | Meaning |
| --- | --- |
| Overlapping subproblems | The same subproblem is needed multiple times. |
| Optimal substructure | For optimization problems, an optimal solution can be constructed from optimal solutions of appropriately defined smaller subproblems. Counting and decision problems similarly combine smaller subproblem results. |

DP is not a data structure, and recursion is not required to implement it.

## 2. Why do we need DP? — Fibonacci

Consider the recursive Fibonacci function (for non-negative integers):

```java
int fib(int n) {
    if (n <= 1) {
        return n;
    }
    return fib(n - 1) + fib(n - 2);
}
```

For `fib(5)`, the recursive call tree contains repeated computations:

| Subproblem | Number of calls |
| --- | ---: |
| fib(5) | 1 |
| fib(4) | 1 |
| fib(3) | 2 |
| fib(2) | 3 |
| fib(1) | 5 |
| fib(0) | 3 |
| **Total** | **15** |

There are only six distinct subproblems, but ordinary recursion makes 15 calls. Each repeated state has the same result: for example, `fib(3)` is always 2.

With DP, a previously computed result can be retrieved rather than recursively computing it again. The mathematical recurrence stays the same.

| Approach | Time | Auxiliary space |
| --- | --- | --- |
| Naive recursive Fibonacci | O(2^n) upper bound | O(n) recursion stack |
| Memoized recursive Fibonacci | O(n) | O(n) memo + recursion stack |

These bounds assume constant-time arithmetic and array lookup. The Java `int` example is intended for small inputs; larger Fibonacci numbers overflow.

## 3. Where do we store computed results?

DP is not tied to a particular storage mechanism.

| Storage | Typical use |
| --- | --- |
| `HashMap<K, V>` | Sparse states or more complex keys |
| `int[]` | Predictable one-dimensional integer states |
| `int[][]` | States indexed by two integer dimensions |
| A fixed number of variables | Only a fixed number of previous results are needed |

Caching computed states in a top-down recursive solution is called **memoization**. An iterative solution can instead compute states in dependency order (**tabulation**). We will examine both approaches separately.

## 4. Why does Fibonacci benefit from DP, but Binary Search does not?

![Fibonacci repeats the same recursive subproblems; Binary Search progressively eliminates candidate ranges without repeating states.](../../../assets/dynamic-programming/fibonacci-vs-binary-search.png)

Both algorithms reduce a problem to smaller subproblems, but their behavior differs.

- **Fibonacci:** Both recursive branches contribute to the answer, and they repeatedly request the same smaller Fibonacci values.
- **Binary Search:** Each comparison eliminates one portion of the search space. Only one smaller range is examined next, so ordinary binary search does not revisit the same state during a search.

Storing the result of every binary-search step would not remove repeated computations, because such repetitions do not occur in a standard single search.

### A brief comparison with Divide and Conquer

Merge Sort recursively splits an array into two independent halves, sorts both halves, and merges the sorted results. For example, `[8, 3, 5, 2]` splits into `[8, 3]` and `[5, 2]`. Neither half requires solving the other's subproblem.

| Algorithm | Subproblem behavior | Benefit from DP? |
| --- | --- | --- |
| Binary Search | Examines one smaller range; eliminates the other | No, for ordinary single-query binary search |
| Merge Sort | Solves both independent halves, then merges | No, the subproblems do not overlap |
| Fibonacci | Solves smaller states that occur in multiple branches | Yes, reuse avoids repeated computations |

Merge Sort is a Divide and Conquer sorting algorithm, not Topological Sort or Dynamic Programming. Its implementation is outside the scope of this lesson and can be studied separately in Sorting Fundamentals.

**Recognition clue:** Breaking a problem into smaller pieces does not by itself make it a DP problem. Ask whether the *same* subproblem is needed again and whether smaller results can be combined to compute the desired answer.

## 5. Recursion vs Dynamic Programming

| Recursion | Dynamic Programming |
| --- | --- |
| An implementation technique using function calls | An algorithmic technique for solving and reusing subproblem results |
| May repeat the same computation | Avoids redundant computation of the same state |
| Uses a call stack | Can be implemented recursively or iteratively |
| Does not inherently cache results | Retains the results needed by subsequent states |

## 6. Revision checklist

- [ ] Explain DP in my own words.
- [ ] Identify repeated Fibonacci subproblems.
- [ ] Explain why a HashMap is not required for DP.
- [ ] Distinguish Fibonacci, Binary Search and Merge Sort by their subproblem behavior.
- [ ] Explain why recursion alone does not imply dynamic programming.

**Strong articulation:** “Dynamic Programming solves a problem through smaller subproblems and reuses their computed results. Fibonacci benefits because multiple recursive branches ask for the same values. Ordinary binary search eliminates a portion of the search space at each step, and Merge Sort solves independent halves, so caching their subproblem results does not remove redundant work.”

**Next:** Overlapping subproblems and optimal substructure.
