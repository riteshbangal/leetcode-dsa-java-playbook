# 02 — Recursive Execution Order

[Previous: Call Stack and Unwinding](01-recursion-call-stack-and-unwinding.md)

## Objective

Understand how the position of a statement relative to a recursive call determines when that statement executes.

All examples assume `n` is a non-negative integer.

## 1. Version A — Work before recursion

```python
def print_nums(n):
    if n == 0:
        return

    print(n)
    print_nums(n - 1)
```

For `print_nums(5)`, the output is `5 4 3 2 1` (one number per line). Each invocation prints its own value before delegating the smaller subproblem. No further printing occurs during unwinding.

## 2. Version B — Work after recursion

```python
def print_nums(n):
    if n == 0:
        return

    print_nums(n - 1)
    print(n)
```

For `print_nums(5)`, the output is `1 2 3 4 5` (one number per line). Each non-base invocation suspends before reaching its print statement. Printing starts only when the base case returns.

### Call stack for `print_nums(2)`

```text
Top of stack
+----------------------------------+
| print_nums(0) — Active           |
| Local n = 0                      |
| Executing: return                |
+----------------------------------+
| print_nums(1) — Suspended        |
| Local n = 1                      |
| Pending: print(1)                |
+----------------------------------+
| print_nums(2) — Suspended        |
| Local n = 2                      |
| Pending: print(2)                |
+----------------------------------+
Bottom of recursive stack
```

The outer caller frame is omitted. When `print_nums(0)` returns, `print_nums(1)` resumes after its recursive call, prints `1`, and returns. Then `print_nums(2)` resumes, prints `2`, and returns.

### Key learning correction

Initial prediction: Version B would print nothing because the base case executes `return`.

Corrected understanding: Nothing is printed during descent, but `return` terminates only the current invocation. Suspended callers resume at the statement immediately following their recursive call, not from the beginning of the function. Each retains its own local parameter value.

## 3. Combined version — Work before and after recursion

```python
def print_nums(n):
    if n == 0:
        return

    print(n)
    print_nums(n - 1)
    print(n)
```

For `print_nums(3)`, the exact output is:

```text
3
2
1
1
2
3
```

| Step | Invocation | Phase | Operation | Output |
|---:|---|---|---|---:|
| 1 | `print_nums(3)` | Descent | First print | 3 |
| 2 | `print_nums(2)` | Descent | First print | 2 |
| 3 | `print_nums(1)` | Descent | First print | 1 |
| 4 | `print_nums(0)` | Base case | Return | — |
| 5 | `print_nums(1)` | Unwinding | Second print | 1 |
| 6 | `print_nums(2)` | Unwinding | Second print | 2 |
| 7 | `print_nums(3)` | Unwinding | Second print | 3 |

## 4. General mental model

```text
Work before recursion  → executed during descent
           ↓
Recursive call         → delegate work; suspend caller
           ↓ (after return)
Work after recursion   → executed during unwinding
```

| Statement position | Execution order for these examples |
|---|---|
| Before recursive call | N to 1 |
| After recursive call | 1 to N |
| Both before and after | N to 1, then 1 to N |

## 5. Complexity

All three versions make `n + 1` invocations, including the base case. Time complexity is O(n) under the usual constant-cost model for each print operation; auxiliary call-stack space is O(n). Version A and B each print `n` values, while the combined version prints `2n`. At `n = 0`, none prints anything. Python's recursion limit constrains practical input size.

## 6. Connection to future patterns

- Tree DFS: positioning work before, between or after recursive calls determines traversal order.
- Graph DFS: work can be performed when entering or finishing a vertex.
- Backtracking: choices can be made before recursion and undone after recursion returns.

## 7. Mastery checkpoint

The combined version was traced correctly and independently: `3 2 1` during descent, followed by `1 2 3` during unwinding. The distinction between returning from a single invocation and terminating the entire recursive chain is now understood for these examples.

Next exercise: derive factorial independently using a recursive function contract, base case, smaller subproblem and return-value composition.
