# 01 — Understanding Dynamic Programming

## 1. Core mental model

Dynamic Programming (DP) solves a problem by combining solutions to smaller subproblems and reusing computed results.

> **Compute once, reuse when needed.**

| Property | Meaning |
| --- | --- |
| Overlapping subproblems | The same subproblem occurs repeatedly. |
| Optimal substructure | An optimal solution can be built from optimal solutions of appropriately defined smaller subproblems. |

DP also solves counting and decision problems by combining smaller results. It is an algorithmic technique, not a data structure, and does not require recursion.

## 2. Why DP? — Fibonacci

```java
int fib(int n) {
    if (n <= 1) return n;
    return fib(n - 1) + fib(n - 2);
}
```

For `fib(5)`, ordinary recursion makes **15 calls for just 6 distinct states**. For example, `fib(3)` is called twice and `fib(2)` three times.

DP avoids these repeated computations without changing the recurrence.

![Fibonacci vs Binary Search — overlapping subproblems versus search-space elimination](../../../assets/dynamic-programming/fibonacci-vs-binary-search.png)

| Approach | Time | Auxiliary space |
| --- | --- | --- |
| Naive recursion | O(2^n) upper bound | O(n) stack |
| Memoized recursion | O(n) | O(n) cache + stack |

Assumes constant-time arithmetic and array lookup.

### Result storage

| Storage | Use |
| --- | --- |
| `HashMap` | Sparse or complex state keys |
| `int[]` / `int[][]` | Integer-indexed states |
| Variables | Only a fixed number of previous results are needed |

**Memoization:** cache results of recursive calls (top-down).  
**Tabulation:** compute and store results in dependency order (bottom-up).

See [Fibonacci and DP in Recursion Foundations](../recursion/10-fibonacci-memoization-and-dp.md).

## 3. When does DP help?

| Algorithm | Subproblem behavior | DP benefit? |
| --- | --- | --- |
| Fibonacci | Both branches need overlapping states. | Yes |
| Binary Search | Examines one smaller range and eliminates the rest. | No |
| Merge Sort | Sorts two independent halves, then merges them (Divide and Conquer). | No |

**Recognition rule:** Breaking a problem into smaller pieces is not enough. Look for repeated states whose results can be combined.

## 4. Revision checklist

- [ ] Explain DP and why it reduces repeated work.
- [ ] Identify overlapping states in Fibonacci.
- [ ] Explain why ordinary Binary Search and Merge Sort do not benefit from DP.
- [ ] Distinguish memoization from tabulation and choose appropriate storage.

**Next:** Overlapping subproblems and optimal substructure.
