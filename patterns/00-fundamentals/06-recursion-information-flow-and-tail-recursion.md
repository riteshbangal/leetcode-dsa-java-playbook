# 06 — Downward vs. Upward Information Flow

[Previous: Recursive Function Design](05-recursion-function-design.md)

## 1. Recursive sum — two approaches

Assume `n >= 0`.

```python
# Upward computation: return the sum from 1 to n.
def sum_up(n: int) -> int:
    if n == 0:
        return 0
    return n + sum_up(n - 1)

# Downward accumulation: return total plus the sum from 1 to n.
def sum_down(n: int, total: int) -> int:
    if n == 0:
        return total
    return sum_down(n - 1, total + n)
```

```text
UPWARD: sum_up(3)                 DOWNWARD: sum_down(3, 0)

Descent          Unwinding       Descent                 Unwinding
sum_up(3)        3 + 3 = 6        sum_down(3, 0)           return 6
   ↓                 ↑                ↓                       ↑
sum_up(2)        2 + 1 = 3        sum_down(2, 3)           return 6
   ↓                 ↑                ↓                       ↑
sum_up(1)        1 + 0 = 1        sum_down(1, 5)           return 6
   ↓                 ↑                ↓                       ↑
sum_up(0)        return 0         sum_down(0, 6)           return 6
```

Both return `6`. The upward approach combines results during unwinding. The downward approach accumulates the result in parameters during descent and propagates the final result unchanged during unwinding.

## 2. Factorial — non-tail vs. tail recursion

```python
# Non-tail recursion
def factorial_up(n: int) -> int:
    if n == 0:
        return 1
    return n * factorial_up(n - 1)

# Tail recursion
def factorial_down(n: int, total: int) -> int:
    if n == 0:
        return total
    return factorial_down(n - 1, n * total)
```

Initial calls: `factorial_up(3)` and `factorial_down(3, 1)` both return `6`.

| Phase | Non-tail | Tail |
|---|---|---|
| Descent | `3 → 2 → 1 → 0` | `(3,1) → (2,3) → (1,6) → (0,6)` |
| Base case | Return `1` | Return `6` |
| Unwinding | `1 → 1 → 2 → 6` | `6 → 6 → 6 → 6` |
| Pending multiplication | Yes | No |

A tail call returns the recursive result directly, with no pending computation after the call returns. Non-tail recursion is natural when combining results from smaller subproblems.

## 3. Complexity and design choice

| Aspect | Non-tail (these examples) | Tail (these examples) | Iteration |
|---|---|---|---|
| Time | O(n) | O(n) | O(n) |
| Auxiliary stack without TCO | O(n) | O(n) | O(1) |
| Auxiliary stack with tail-call optimization (TCO) | O(n) | O(1) if optimized | O(1) |

**Special notes:**

- Tail recursion alone does not reduce stack space. Python and Java do not guarantee tail-call optimization. Count peak simultaneous frames, not the number of parameters. Complexity assumes constant-cost arithmetic and frame size.
- These examples require non-negative input; decrementing a negative number will not reach zero. The initial accumulator is `0` for sum and `1` for factorial (the respective identities).
- Prefer downward parameters for accumulated or remaining state (current path, remaining target); prefer upward returns for computed subproblem results (subtree height, maximum). Both flows can coexist. Do not force tail recursion merely for readability.

## 4. When to prefer which?

| Aspect | Non-tail recursion | Tail recursion |
|---|---|---|
| Readability | Natural for recursive result composition | Natural for accumulator-based thinking |
| State management | Often fewer parameters | Often an additional accumulator |
| Computation in these examples | During unwinding | During descent |
| Maintainability | Problem-dependent | Problem-dependent |
| Conversion to iteration | May require more work | Usually straightforward |

| Problem | Natural recursive approach |
|---|---|
| Factorial | **Non-tail** — directly expresses the mathematical definition |
| Running accumulator | **Tail** — pass accumulated state downward |
| Maximum depth of a tree | **Non-tail** — combine subtree heights |
| Palindrome check | **Tail** — propagate the boolean result directly |
| Backtracking | **Typically non-tail** — restore state after recursive calls |
| Combining subtree results | **Non-tail** — combine returned values |

**Recommendation:** Do not force tail recursion. Prefer the approach that naturally expresses the problem's information flow. Neither style is inherently more maintainable. The table compares recursive designs, not recursion against iteration.

## Interview articulation

Information flows downward through arguments and upward through return values. In accumulator-based tail recursion, the computation occurs before the recursive call and the result is propagated unchanged. In non-tail recursion, an invocation may combine a returned subproblem result during unwinding. Tail recursion only reduces call-stack space when the runtime optimizes the tail call.
