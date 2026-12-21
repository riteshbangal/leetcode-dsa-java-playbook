# 02 — DP State and Implementation

[Previous: Understanding Dynamic Programming](01-understanding-dynamic-programming.md)

## 1. Optimal substructure and overlapping subproblems

Consider the minimum-cost paths from A to E and F in this directed acyclic graph (DAG).

```mermaid
flowchart LR
    A -->|2| B
    B -->|3| C
    A -->|8| C
    A -->|4| D
    D -->|5| C
    C -->|4| E
    C -->|6| F
```

**Optimal substructure:** Every path to E or F passes through C. The best path to either destination therefore uses the minimum-cost path to C.

**Overlapping subproblems:** Both destinations need the same minimum cost to C. Compute it once and reuse it.

## 2. State, recurrence, base case and computation order

| Component | Question | Graph example |
| --- | --- | --- |
| State | What does each stored result mean? | `dp[v]` = minimum cost from A to v |
| Recurrence | How do smaller results determine this state? | Minimum cost across incoming edges |
| Base case | What is already known? | `dp[A] = 0` |
| Computation order | Which states must be resolved first? | A → B, D → C → E, F |

Calculate the candidates for C:

```text
dp[A] = 0
dp[B] = 2
dp[D] = 4

dp[C] = min(dp[A] + 8, dp[B] + 3, dp[D] + 5)
      = min(8, 5, 9) = 5

dp[E] = dp[C] + 4 = 9
dp[F] = dp[C] + 6 = 11
```

If the direct edge A → C costs 3 instead of 8:

```text
dp[C] = min(3, 5, 9) = 3
dp[E] = 3 + 4 = 7
dp[F] = 3 + 6 = 9
```

Evaluate all valid alternatives, select the minimum and reuse it. This example assumes acyclic dependencies; arbitrary cyclic graphs cannot be solved by this single-pass recurrence.

## 3. Memoization vs. tabulation — Fibonacci

| Component | Fibonacci |
| --- | --- |
| State | `dp[i]` = i-th Fibonacci number |
| Recurrence | `dp[i] = dp[i - 1] + dp[i - 2]` |
| Base cases | `dp[0] = 0`, `dp[1] = 1` |
| Bottom-up order | Increasing index, starting at 2 |

Both approaches use the same recurrence. All Java examples assume `0 <= n <= 46` so the result fits in an `int`.

### Top-down — Memoization

Start from the target, solve required dependencies recursively and cache their results.

```java
// import java.util.Map; import java.util.HashMap;
int fib(int n, Map<Integer, Integer> memo) {
    if (n <= 1) return n;
    if (!memo.containsKey(n)) {
        memo.put(n, fib(n - 1, memo) + fib(n - 2, memo));
    }
    return memo.get(n);
}
// Start with an empty map: fib(n, new HashMap<>())
```

### Bottom-up — Tabulation

Start from the base cases and compute states in dependency order.

```java
int fib(int n) {
    if (n <= 1) return n;
    int[] dp = new int[n + 1];
    dp[1] = 1;

    for (int i = 2; i <= n; i++) {
        dp[i] = dp[i - 1] + dp[i - 2];
    }
    return dp[n];
}
```

## 4. Space optimization

Only the two latest Fibonacci values are needed for the next calculation.

| State to calculate | Required values | Result |
| --- | --- | ---: |
| fib(6) | fib(4) = 3, fib(5) = 5 | 8 |
| fib(7) | fib(5) = 5, fib(6) = 8 | 13 |
| fib(8) | fib(6) = 8, fib(7) = 13 | 21 |

```java
int fib(int n) {
    if (n <= 1) return n;
    int previous = 0, current = 1;

    for (int i = 2; i <= n; i++) {
        int next = previous + current;
        previous = current;
        current = next;
    }
    return current;
}
```

**Invariant:** Before iteration i, `previous = fib(i - 2)` and `current = fib(i - 1)`.

**Rule:** Retain only the states required by future computations. Not every DP recurrence permits constant auxiliary space.

## 5. Complexity

| Fibonacci approach | Time | Auxiliary space |
| --- | --- | --- |
| Naive recursion | O(2^n) upper bound | O(n) stack |
| Memoization | O(n) | O(n) cache + stack |
| Tabulation | O(n) | O(n) table |
| Space-optimized tabulation | O(n) | O(1) |

Assumes constant-time arithmetic and expected constant-time HashMap operations.

General DP analysis: multiply the number of computed states by the work per state when that work is uniform. Otherwise, sum the work across states. Include recursion stack and retained states in auxiliary space.

## 6. Revision checklist

- [ ] Distinguish optimal substructure from overlapping subproblems.
- [ ] Define state, recurrence, base cases and dependency order.
- [ ] Derive top-down and bottom-up approaches independently.
- [ ] Justify which states can be discarded and calculate time and space complexity.

**Next:** Module 20 — One-Dimensional DP.
