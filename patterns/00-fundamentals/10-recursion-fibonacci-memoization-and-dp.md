# 10 — Fibonacci, Memoization and DP Foundations

[Previous: Backtracking Foundations](09-recursion-backtracking-foundations.md)

> **Mental model:** Define the subproblem, reuse computed results, then optimize storage if earlier states are no longer needed.

## 1. Fibonacci (LeetCode 509) — ordinary recursion

Given a non-negative integer `n`, return the nth Fibonacci number, not the entire sequence.

```text
n:     0  1  2  3  4  5  6  7
F(n):  0  1  1  2  3  5  8  13
```

**Recurrence:** `F(n) = F(n - 1) + F(n - 2)`; base cases: `F(0) = 0`, `F(1) = 1`.

Do not confuse Fibonacci (two recursive calls, addition) with factorial (`n * factorial(n - 1)`, one recursive call, base case `factorial(0) = 1`).

```python
def fib_recursive(n):
    if n <= 1:
        return n
    return fib_recursive(n - 1) + fib_recursive(n - 2)
```

```mermaid
graph TD
    A["F(4)"] --> B["F(3)"]
    A --> C["F(2)"]
    B --> D["F(2)"]
    B --> E["F(1)"]
    D --> F["F(1)"]
    D --> G["F(0)"]
    C --> H["F(1)"]
    C --> I["F(0)"]
    classDef repeated fill:#fde2e2,stroke:#b91c1c,color:#222
    class C,D repeated
```

`F(2)` is fully computed twice. This is an **overlapping subproblem**: the same state is reached through different recursive branches. Time is exponential; stack depth is linear.

## 2. Memoization — top-down DP

Use a shared dictionary to store computed results (not just whether a state was visited).

```python
def fib_memo(n, memo):
    if n <= 1:
        return n
    if n in memo:
        return memo[n]
    res = fib_memo(n - 1, memo) + fib_memo(n - 2, memo)
    memo[n] = res
    return res

# fib_memo(5, {}) -> 5
```

**Pattern:** Base case → Lookup → Compute → Store → Return.

| State completed | Cache after storing |
|---|---|
| F(2) | `{2: 1}` |
| F(3) | `{2: 1, 3: 2}` |
| F(4) | `{2: 1, 3: 2, 4: 3}` |
| F(5) | `{2: 1, 3: 2, 4: 3, 5: 5}` |

Base cases are returned directly, not cached in this implementation. Each non-base state is computed once; subsequent calls retrieve it in average O(1) lookup time.

**Special note — shared state:** Unlike backtracking, memoization intentionally preserves changes during unwinding. We never undo cached results. In Java, a `Map<Integer, Integer>` can serve the same purpose.

## 3. Tabulation — bottom-up DP

Start from the known base cases and build toward the target. `dp[i]` stores `F(i)`; `dp` is a list in Python and an array in Java, not a map. The recurrence is unchanged; recursive calls become array lookups.

```python
def fib_tabulation(n):
    if n <= 1:
        return n
    dp = [0] * (n + 1)
    dp[0] = 0
    dp[1] = 1
    for i in range(2, n + 1):
        dp[i] = dp[i - 1] + dp[i - 2]
    return dp[n]
```

```java
public static int fibTabulation(int n) {
    if (n <= 1) return n;
    int[] dp = new int[n + 1];
    dp[0] = 0;
    dp[1] = 1;
    for (int i = 2; i <= n; i++) {
        dp[i] = dp[i - 1] + dp[i - 2];
    }
    return dp[n];
}
```

For `n = 5`: `[0, 1, ?, ?, ?, ?]` → `[0, 1, 1, ?, ?, ?]` → `[0, 1, 1, 2, ?, ?]` → `[0, 1, 1, 2, 3, ?]` → `[0, 1, 1, 2, 3, 5]`. Each state is calculated once, with no recursive call stack.

## 4. Space-optimized DP — rolling variables

Only the two preceding states are needed. Replace the array with `prev2`, `prev1` and a temporary `curr`.

```python
def fib_optimized(n):
    if n <= 1:
        return n
    prev2 = 0
    prev1 = 1
    for i in range(2, n + 1):
        curr = prev1 + prev2
        prev2 = prev1
        prev1 = curr
    return prev1
```

```java
public static int fibOptimized(int n) {
    if (n <= 1) return n;
    int prev2 = 0;
    int prev1 = 1;
    for (int i = 2; i <= n; i++) {
        int curr = prev1 + prev2;
        prev2 = prev1;
        prev1 = curr;
    }
    return prev1;
}
```

| i | prev2 before | prev1 before | curr | Pair after update |
|---:|---:|---:|---:|---|
| 2 | 0 | 1 | 1 | (1, 1) |
| 3 | 1 | 1 | 2 | (1, 2) |
| 4 | 1 | 2 | 3 | (2, 3) |
| 5 | 2 | 3 | 5 | (3, 5) |

**Invariant:** Before iteration `i`, `prev2 = F(i - 2)` and `prev1 = F(i - 1)`. Compute `curr` before overwriting either value. This removes the DP array without changing the recurrence.

## 5. Complexity — quick revision

| Approach | Time | Stack | Extra storage | Total auxiliary space |
|---|---|---|---|---|
| Ordinary recursion | O(2ⁿ) upper bound | O(n) | O(1) | O(n) |
| Memoization | O(n) | O(n) | O(n) dictionary | O(n) |
| Tabulation | O(n) | O(1) | O(n) array | O(n) |
| Rolling variables | O(n) | O(1) | O(1) | O(1) |

Memoization computes O(n) distinct states with constant expected work per state; tabulation eliminates stack space; rolling variables eliminate the array. Ordinary recursion has the tighter bound Θ(φⁿ), where φ is the golden ratio. These are standard DSA bounds assuming constant-cost integer arithmetic and storage per value. Python integers grow with `n`; Java signed `int` overflows starting at F(47).

## 6. Why is this 1D DP?

A state is identified by one independent parameter, `i`, meaning the Fibonacci number at position `i`. The number of stored variables, recursion branches or loops does not determine the DP dimension. Even the rolling-variable solution is still logically 1D DP.

2D DP uses two state parameters (for example, `dp[row][col]`). Detailed 1D and 2D DP problem patterns are deferred to their dedicated modules; they are outside this recursion foundation chapter.

## Interview articulation

I first derive the recurrence and base cases. If subproblems overlap, I memoize their results rather than recomputing them. I can then compute states bottom-up in dependency order to eliminate recursion. If each state only depends on a fixed number of earlier states and no older values are needed, I retain only those values, reducing auxiliary space.
