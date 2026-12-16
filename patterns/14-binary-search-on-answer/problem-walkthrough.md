# Binary Search on Answer — Problem Walkthrough

For each problem, derive the answer space, feasibility condition and monotonicity before choosing the binary search direction.

## 1. Sqrt(x)

**Problem:** Given a non-negative integer `x`, return its square root rounded down, without using built-in exponent functions or operators. See [LeetCode 69](https://leetcode.com/problems/sqrtx/).

Example:

```text
x = 4
answer = 2

x = 30
answer = 5

x = 0
answer = 0
```

Search `[0, x]` because the integer square root of a non-negative integer cannot exceed `x`. A candidate is feasible if `mid * mid <= x`. Once a square exceeds `x`, all larger squares also exceed it. Find the last true (maximum feasible answer).

**Invariant:** `result` is the best feasible candidate recorded so far, initialized to the feasible fallback `0`. Any larger feasible candidate remains within `[low, high]`.

**Pseudocode:**

```text
function mySqrt(x):
    low = 0
    high = x
    result = 0

    while low <= high:
        mid = low + (high - low) / 2

        if mid * mid <= x:
            result = mid
            low = mid + 1
        else:
            high = mid - 1

    return result
```

**Java implementation:** [SqrtX.java](SqrtX.java) — placeholder for independent practice. Use `(long) mid * mid` to avoid integer overflow.

**Complexity:** `O(log(x + 2))` time (commonly `O(log x)`), `O(1)` auxiliary space. Each iteration halves the range; checking a square takes constant time.

**Strong articulation:** “I search the numeric range from zero to x for the largest integer whose square is at most x. Since feasibility is monotonic, I record feasible midpoints and search right for a better answer; otherwise I discard the right half.”
