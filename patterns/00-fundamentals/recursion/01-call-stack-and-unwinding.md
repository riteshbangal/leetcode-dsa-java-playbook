# 01 — Call Stack and Stack Unwinding

> Recursion Fundamentals — an unnumbered foundational chapter, before Pattern 15 (Graph DFS and BFS).

## 1. Recursive sum

**Problem:** Given a non-negative integer `n`, calculate the sum of all integers from `1` through `n`.

**Function contract:** `sum(n)` returns the sum of integers from `1` through `n`, inclusive. For `n = 0`, it returns `0`.

### Python implementation

```python
def sum(n: int) -> int:
    if n == 0:
        return 0
    return n + sum(n - 1)
```

The name `sum` is retained from the learning exercise; it shadows Python's built-in `sum` function.

- **Base case:** `n == 0` — no further recursive call is needed.
- **Smaller subproblem:** `sum(n - 1)`.
- **Current invocation's responsibility:** Add its own `n` to the result returned by the smaller subproblem.
- **Termination:** For non-negative integers, each call decreases `n` by one until it reaches zero.

## 2. Recursive descent

For `sum(5)`, the calls are made in this order:

```text
sum(5) → 5 + sum(4)
sum(4) → 4 + sum(3)
sum(3) → 3 + sum(2)
sum(2) → 2 + sum(1)
sum(1) → 1 + sum(0)
sum(0) → return 0
```

Each invocation has its own logical stack frame and retains its own parameter `n`. The caller suspends its execution while waiting for the recursive call to return. None of the pending additions has completed when the base case is reached.

## 3. Call stack at the base case

![Call stack for sum(5) at the base case: sum(0) is active, and sum(1) through sum(5) are suspended with their pending additions.](../../../assets/sum-call-stack.png)

*Figure 1 — The six recursive frames immediately before `sum(0)` returns. Any outer caller frame is omitted.*

The base case stops further recursive descent; it does not discard the suspended caller frames.

## 4. Stack unwinding and return-value propagation

As each invocation returns, its immediate caller resumes, performs the pending addition and returns its own result.

| Active invocation | Operation | Returned value |
|---|---|---:|
| `sum(0)` | Base case | 0 |
| `sum(1)` | `1 + 0` | 1 |
| `sum(2)` | `2 + 1` | 3 |
| `sum(3)` | `3 + 3` | 6 |
| `sum(4)` | `4 + 6` | 10 |
| `sum(5)` | `5 + 10` | 15 |

**Final result:** `15`.

## 5. Iterative versus recursive thinking

| Iterative sum with a running total | Recursive sum shown above |
|---|---|
| Adds during each loop iteration | Adds while unwinding |
| Updates a loop variable and accumulator | Retains a separate `n` in each frame |
| Loop condition stops iteration | Base case stops recursive descent |
| O(n) time, O(1) auxiliary space | O(n) time, O(n) auxiliary stack space |

The complexity assumes constant-time integer operations and counts auxiliary stack frames. Deep recursion is limited by Python's recursion limit and Java's available stack space.

## 6. Key learning correction

It is mathematically valid to expand the expression into `5 + 4 + 3 + 2 + 1 + 0`. However, the actual execution does not progressively add these numbers during recursive descent. Each addition waits for the corresponding recursive return value.

**Mental model:** Recursive descent delegates work; stack unwinding completes pending work.

## 7. Check your understanding

- Why does `return 0` from `sum(0)` not terminate the entire recursive chain?
- Which invocation receives that `0`, and what does it do next?
