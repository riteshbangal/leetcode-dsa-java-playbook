# 01 | Complexity Fundamentals

**Mandatory · Learning completed · Interview revision**

## 1. The two questions to ask

| | Time complexity | Space complexity |
|---|---|---|
| What to count? | **Number of operations** | **Amount of memory** |
| What matters? | Total operations performed | Peak memory needed at the same time |
| Why? | Predict how processing work grows | Predict how memory requirements grow |
| Additional memory? | — | **Number and size of additional variables, data structures and stack frames** |

> **Time:** How many times does the operation execute as the input grows?
>
> **Auxiliary space:** How much extra memory must exist simultaneously as the input grows?

Complexity describes growth, not execution time in milliseconds or exact memory in bytes. Define the input size first: e.g., `n = nums.length`. Assume fixed-width Java primitive operations cost constant time and space.

## 2. Derive time complexity — count the operations

```text
Input size → Operations per iteration → Number of iterations
            → Total work → Simplify using Big O
```

For repeated constant-cost work: **total work = executions × cost per execution**. If individual execution costs differ, add those costs instead.

### A. Fixed work — O(1)

> ```java
> int fixed(int[] nums) { // at least 3 elements
>     int result = nums[0];
>     result += nums[1];
>     result += nums[2];
>     return result;
> }
> ```
>
> Three elements accessed, regardless of n. One fixed-size result variable.

### B. Sequential loops — O(n)

> ```java
> int sequential(int[] nums) {
>     int result = 0;
>     for (int a : nums) result += a;
>     for (int a : nums) result -= a;
>     return result;
> }
> ```
>
> First loop: n operations. Second loop: n operations. Add their work.

### C. Nested loops — O(n²)

> ```java
> int nested(int[] nums) {
>     int result = 0;
>     for (int a : nums) result += a;
>     for (int a : nums)
>         for (int b : nums) result += a * b;
>     return result;
> }
> ```
>
> First loop: n operations. Nested loops: n × n inner-body executions. Each inner-body execution has constant cost.

### Compare the three

| | Fixed work | Sequential work | Nested work |
|---|---|---|---|
| Relevant work | 3 accesses | n + n updates | n + n² updates |
| Example, n = 10 | 3 | 20 | 110 |
| Example, n = 100 | 3 | 200 | 10,100 |
| **Time** | **O(1)** | **O(n)** | **O(n²)** |
| Extra working memory | result | result, a | result, a, b |
| **Auxiliary space** | **O(1)** | **O(1)** | **O(1)** |
| **Total space** | **O(n)** | **O(n)** | **O(n)** |

The counts are illustrative operation/body-execution counts, not exact machine instruction counts.

Even though the loops also use temporary variables, **their memory requirement remains constant**. Repeatedly initializing a loop variable does not accumulate memory. All three methods use the same existing array; repeated access is not a copy.

## 3. Big O — three simplification rules

Big O is an asymptotic upper bound. In interviews, give the tightest useful upper bound and state the execution case.

| Rule | Example |
|---|---|
| **Drop constant factors** | O(2n) → O(n); O(100) → O(1) |
| **Keep the dominant term** for the same input | O(n² + n + 5) → O(n²) |
| **Preserve independent input variables** | O(n + m) stays O(n + m); O(n × m) stays O(n × m) |

### Two independent inputs

> ```java
> int pairs(int[] nums1, int[] nums2) {
>     int result = 0;
>     for (int a : nums1)
>         for (int b : nums2) result += a * b;
>     return result;
> }
> ```

Let n = nums1.length and m = nums2.length.

| Structure | Work | Time | Auxiliary | Total space |
|---|---|---|---|---|
| Traverse both arrays sequentially | n + m | O(n + m) | O(1) | O(n + m) |
| Traverse the second for each element of the first | n × m | O(nm) | O(1) | O(n + m) |

The nested time bound assumes positive lengths. Including empty arrays and loop overhead, the bound is O(1 + n + nm). Do not simplify independent sizes unless a relationship is known.

### Common growth rates

```text
O(1) → O(log n) → O(n) → O(n log n) → O(n²) → O(2ⁿ) → O(n!)
```

| Growth | Typical operation pattern |
|---|---|
| Constant | Fixed operations |
| Logarithmic | Repeated halving |
| Linear | One full traversal |
| Linearithmic | Merge sort |
| Quadratic | All pairs |
| Exponential | Binary branching recursion with constant work per node |
| Factorial | Permutation search with constant work per node |

## 4. Space complexity — classify the memory

**Total space = Input space + Auxiliary space + Output space**

Count distinct memory once; two references to the same array do not mean two arrays.

![Space complexity — input, auxiliary, output and total space](../../../assets/complexity-space-breakdown.png)

| Classification | Question to ask |
|---|---|
| Input space | How much memory does the existing input occupy? |
| Auxiliary space | How much extra working memory is needed? |
| Output space | How much memory is needed for the returned result? |
| Total space | What is the peak combined memory requirement? |

**Why auxiliary space matters:** it isolates the algorithm's extra working memory, so we can compare solutions fairly and reason about time–space trade-offs. Our convention excludes both input and output from auxiliary space; clarify this convention in interviews.

### Example: new output array vs. temporary working array

> ```java
> int[] doubled(int[] nums) {
>     int n = nums.length;
>     int[] result = new int[n];
>     for (int i = 0; i < n; i++)
>         result[i] = nums[i] * 2;
>     return result;
> }
> ```

| Input | Auxiliary | Output | Total |
|---|---|---|---|
| nums: O(n) | n, i and bookkeeping: O(1) | result array: O(n) | O(n) + O(1) + O(n) = O(n) |

Time is O(n) in every case. The new array is **output**, not auxiliary space under our convention. If it were a temporary array used for intermediate computation rather than returned, it would count toward auxiliary space.

> **Remember:** O(1) space does not mean zero memory. It means memory does not grow with input size. A single additional variable can also reference a growing data structure — count the data it holds, not just the variable name.

## 5. Best, worst and average cases

Compare execution scenarios **at the same input size n**.

> ```java
> boolean contains(int[] nums, int target) {
>     for (int num : nums)
>         if (num == target) return true;
>     return false;
> }
> ```

| Case | When? | Comparisons | Time |
|---|---|---:|---|
| Best (minimum work) | Target is first | 1 | O(1) |
| Worst (maximum work) | Target is last or absent | n | O(n) |
| Average (expected work) | First match equally likely at any position | (n + 1)/2 | O(n) |

Average example, n = 5, assuming target is present:

```text
Possible first-match positions: 1  2  3  4  5
Number of comparisons:          1  2  3  4  5
Average = (1 + 2 + 3 + 4 + 5) / 5 = 3
```

Auxiliary space: O(1) (num and iteration bookkeeping). Input: O(n) (array + target). Output: O(1) (boolean). Total: O(n).

A full traversal without early exit takes n iterations in all three cases. An empty array has zero loop iterations, not a separate complexity class O(0). Big O itself does not mean worst case.

## 6. Interview revision checklist

1. **Input:** define n, m or other independent sizes.
2. **Time:** count relevant operations, including helper-method costs; add sequential work or sum nested work.
3. **Simplify:** remove constants, keep dominant terms and preserve independent sizes.
4. **Cases:** consider early exits and state best, worst or average as appropriate.
5. **Space:** count peak additional memory, classify the input and output, then calculate total space.

**Common mistakes:** repeated reads are not extra memory; O(n²) time does not imply O(n²) space; one variable may reference an O(n) collection; an output array is not auxiliary under our convention.

[Big Omega and Big Theta](02-big-omega-and-theta.md) — optional, intentionally deferred.
