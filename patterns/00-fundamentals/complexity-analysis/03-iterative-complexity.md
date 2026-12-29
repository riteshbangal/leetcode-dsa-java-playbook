# 03 | Iterative Complexity

**Mandatory · Interview revision**

## 1. Mental model — count the total work

> **Time:** Number of operations, not the number of loops.
>
> **Auxiliary space:** Peak additional memory, not the number of times variables are reused.

```text
Count iterations → Identify cost per iteration → Combine work → Simplify
```

- Sequential loops: add their work.
- Independent nested loops: multiply execution counts.
- Dependent nested loops: sum the actual inner-loop executions.
- Shared pointers: count total pointer movements across the entire algorithm.

Assume positive input size n and constant-time loop bodies unless stated otherwise. The examples below use fixed-size variables, so auxiliary space is O(1).

## 2. Linear, independent and dependent loops

> ```java
> for (int i = 0; i < n; i++) { /* work */ }
> for (int j = 0; j < n; j++) { /* work */ }
> ```
> Sequential: n + n = 2n → **O(n)**.
>
> ```java
> for (int i = 0; i < n; i++) {
>     for (int j = 0; j < n; j++) { /* work */ }
> }
> ```
> Independent nested: n × n → **O(n²)**.

### Dependent nested loops — arithmetic series

> ```java
> for (int i = 0; i < n; i++) {
>     for (int j = 0; j < i; j++) { /* work */ }
> }
> ```
> Increasing workload: 0 + 1 + … + (n − 1) = n(n − 1)/2 → **O(n²)**.
>
> ```java
> for (int i = 0; i < n; i++) {
>     for (int j = i; j < n; j++) { /* work */ }
> }
> ```
> Decreasing workload: n + (n − 1) + … + 1 = n(n + 1)/2 → **O(n²)**.

Dry run, n = 5 (each filled square is one inner-body execution):

```text
i      j < i       j starts at i
0      ·····       ■■■■■
1      ■····       ·■■■■
2      ■■···       ··■■■
3      ■■■··       ···■■
4      ■■■■·       ····■
Total  10          15
```

Both have quadratic growth despite fewer operations than n × n.

## 3. Logarithmic loops

| Update | Progression (example) | Time |
|---|---|---|
| i++ / i += 2 | 0, 1, 2, … or 0, 2, 4, … | O(n) |
| i *= 2 | 1, 2, 4, 8, … | O(log n) |
| i /= 2 | n, n/2, n/4, … | O(log n) |

> ```java
> for (long i = 1; i < n; i *= 2) { /* work */ }
>
> while (n > 1) {
>     n /= 2;
> }
> ```

After k doublings, i = 2ᵏ. After k halvings, the value is approximately n/2ᵏ. Reaching the termination boundary takes about log₂ n steps.

| Original n | 16 | 32 | 64 | 1,024 |
|---|---:|---:|---:|---:|
| Iterations in either example | 4 | 5 | 6 | 10 |

Doubling the input adds one iteration. The logarithm base does not matter in Big O for a fixed base greater than 1.

## 4. Mixed linear and logarithmic loops

### A. Independent — O(n log n)

> ```java
> for (int i = 0; i < n; i++) {
>     for (long j = 1; j < n; j *= 2) { /* work */ }
> }
> ```

n outer iterations × approximately log n inner iterations each → **O(n log n)**.

### B. Dependent logarithmic inner loop — O(n log n)

> ```java
> for (int i = 0; i < n; i++) {
>     for (long j = 1; j <= i; j *= 2) { /* work */ }
> }
> ```

For n = 8:

| i | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Inner executions | 0 | 1 | 2 | 2 | 3 | 3 | 3 | 3 |

Total = 17 for n = 8. In general, sum (⌊log₂ i⌋ + 1) over i = 1 … n − 1.

The inner loop executes at most about log n times per outer iteration. At least the last half of the outer iterations execute about log n times each. Therefore **O(n log n)** is a tight upper bound.

### C. Logarithmic outer loop with dependent linear inner loop — O(n)

> ```java
> // Increasing workload
> for (long i = 1; i < n; i *= 2) {
>     for (int j = 0; j < i; j++) { /* work */ }
> }
>
> // Decreasing workload
> for (int i = n; i > 0; i /= 2) {
>     for (int j = 0; j < i; j++) { /* work */ }
> }
> ```

Dry run, n = 16:

| Increasing | Decreasing |
|---|---|
| 1 + 2 + 4 + 8 | 16 + 8 + 4 + 2 + 1 |
| 15 = n − 1 | 31 = 2n − 1 |
| O(n) | O(n) |

```text
Decreasing workload
16  ■■■■■■■■■■■■■■■■
 8  ■■■■■■■■
 4  ■■■■
 2  ■■
 1  ■
    Total = 31, not 16 × 5
```

For arbitrary positive n, the same sums are bounded by a constant multiple of n, and the largest term is proportional to n (for n ≥ 2). The exact formulas above apply to powers of two.

**Key distinction:** An outer logarithmic loop does not automatically make nested work O(n log n). The varying geometric workload adds up to O(n).

Java note: doubling counters use long with int-sized n to avoid overflow in the loop update.

## 5. Shared pointers — aggregate counting

> ```java
> int j = 0;
> for (int i = 0; i < n; i++) {
>     while (j < n) {
>         j++;
>     }
> }
> ```

j is initialized outside the loop. It moves only n times in total, rather than resetting for each i.

> ```java
> int left = 0;
> for (int right = 0; right < n; right++) {
>     while (right - left > 2) {
>         left++;
>     }
> }
> ```

Sliding-window style, n = 6:

| right | 0 | 1 | 2 | 3 | 4 | 5 |
|---|---:|---:|---:|---:|---:|---:|
| left after while | 0 | 0 | 0 | 1 | 2 | 3 |
| Inner executions | 0 | 0 | 0 | 1 | 1 | 1 |

right advances n times; left advances at most n times. Including condition checks, total work is O(n + n) = **O(n)**. Both pointers use O(1) auxiliary space.

This reasoning applies to two-pointer and sliding-window algorithms when pointer movements are bounded and each step has constant cost.

## 6. Quick interview revision

| Pattern | Work | Time |
|---|---|---|
| Sequential full traversals | n + n | O(n) |
| Independent nested traversals | n × n | O(n²) |
| Dependent triangular loops | 1 + 2 + … + n | O(n²) |
| Doubling / halving | log n | O(log n) |
| Linear × independent log | n × log n | O(n log n) |
| Linear outer, dependent log inner | sum of log i | O(n log n) |
| Log outer, geometric linear workload | 1 + 2 + 4 + … | O(n) |
| Shared forward-only pointers | total bounded movements | O(n) |

**Arithmetic series:** consecutive terms grow by a fixed difference.

**Geometric series:** consecutive terms grow or shrink by a fixed ratio.

**Checklist:** What changes per iteration? Does the inner loop reset? Are its bounds dependent? What is the total number of operations? How much additional memory exists simultaneously?

All examples here have O(1) auxiliary space; if a loop allocates or retains growing data, analyze that separately.

> Never infer complexity from the number of nested loops alone. Derive the total work.

[Back to Complexity Analysis](README.md)
