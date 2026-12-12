# 03 — Factorial and Recursive Space Complexity

[Previous: Recursive Execution Order](02-recursion-execution-order.md) · [Next: Branching Recursion](04-recursion-branching-and-stack-complexity.md)

## 1. Problem and recursive contract

Given a non-negative integer `n`, return `n!`. For example, `4! = 4 × 3 × 2 × 1 = 24`; `0! = 1`.

| Design question | Answer |
|---|---|
| Function contract | `factorial(n)` returns `n!`. |
| Base case | `n == 0` or `n == 1`: return `1`. |
| Smaller subproblem | `factorial(n - 1)` |
| Current responsibility | Multiply local `n` by the returned factorial of `n - 1`. |
| Termination | `n` decreases by one until the base case. |

### Original implementation

```python
def factorial(n: int) -> int:
    if n == 1 or n == 0:
        return 1
    return n * factorial(n - 1)
```

`n == 1` is optional; `n == 0` alone is sufficient.

## 2. Call stack and unwinding

For the original implementation, `factorial(4)` reaches its base case at `n = 1`.

```text
TOP — currently executing
┌─────────────────────────────────────┐
│ factorial(1)   n=1   return 1       │
├─────────────────────────────────────┤
│ factorial(2)   n=2   pending 2 × ?  │
├─────────────────────────────────────┤
│ factorial(3)   n=3   pending 3 × ?  │
├─────────────────────────────────────┤
│ factorial(4)   n=4   pending 4 × ?  │
└─────────────────────────────────────┘
BOTTOM — outer caller omitted
```

| Frame that resumes | Operation | Returns |
|---|---|---:|
| `factorial(1)` | Base case | 1 |
| `factorial(2)` | `2 × 1` | 2 |
| `factorial(3)` | `3 × 2` | 6 |
| `factorial(4)` | `4 × 6` | 24 |

**Why return `1` rather than `0`?** `1` is the multiplicative identity. Returning `0` would cause every subsequent product to be zero. In recursive sum, the corresponding identity is `0` because the operation is addition.

## 3. Equivalent iterative solution

```python
def factorial_iterative(n: int) -> int:
    result = 1
    while n > 1:
        result *= n
        n -= 1
    return result
```

| Recursive | Iterative |
|---|---|
| Each invocation retains its own local `n`. | The same local variable slots are reused. |
| Multiplication occurs during unwinding. | Multiplication occurs during each iteration. |
| Pending operations are stored in the call stack. | The running product is stored in `result`. |
| Maximum of `n` factorial frames for `n ≥ 1` with the original base case. | One factorial invocation frame. |
| Time: O(n) | Time: O(n) |
| Auxiliary stack space: O(n) | Auxiliary space: O(1) |

**Special note:** Auxiliary stack space depends on the maximum number of simultaneously existing stack frames, not the number of declared variables. Complexity assumes constant-cost arithmetic; Python integers grow with the result, and deep recursion is limited by the recursion limit.

## Interview articulation

Recursive factorial reduces the problem to `factorial(n - 1)` and multiplies the returned result by `n` during unwinding. Both implementations take O(n) time under the standard interview model. Recursion requires O(n) auxiliary stack space because each invocation retains its own frame, whereas iteration reuses a fixed number of local variables in a single frame, requiring O(1) auxiliary space.