# 02 | Big Omega and Big Theta

**Status:** Optional · Deferred · Not required for V1 completion

## Bounds vs. execution cases

Execution cases select the work function; mathematical bounds describe its growth. They are independent concepts.

| Notation | Meaning |
|---|---|
| O(g(n)) | Asymptotic upper bound |
| Ω(g(n)) | Asymptotic lower bound |
| Θ(g(n)) | Both bounds, same growth order |

For sufficiently large n, with positive constants c, c₁, c₂:
- O: f(n) ≤ c·g(n)
- Ω: f(n) ≥ c·g(n)
- Θ: c₁·g(n) ≤ f(n) ≤ c₂·g(n)

Example: worst-case linear search performs n comparisons. The bounds n/2 and 2n enclose n, so it is O(n), Ω(n), and Θ(n). O(n²) is also valid but loose.

| Linear search case | Tight upper bound | Tight lower bound | Tight bound |
|---|---|---|---|
| Best | O(1) | Ω(1) | Θ(1) |
| Worst | O(n) | Ω(n) | Θ(n) |
| Average (uniform first-match position) | O(n) | Ω(n) | Θ(n) |

Big O does not mean worst case; Omega does not mean best case; Theta does not mean average case.

## Resume here later

For f(n) = 5n² + 3n + 10, decide whether O(n³), Ω(n), and Θ(n²) are valid and explain why. This exercise was intentionally deferred.
