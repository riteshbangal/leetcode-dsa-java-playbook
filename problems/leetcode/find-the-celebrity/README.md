# LeetCode 277 — Find the Celebrity

**Difficulty:** Medium  
**Interview:** Superbet (matrix variant)  
**LeetCode:** https://leetcode.com/problems/find-the-celebrity/ (Premium)  
**Matrix variant:** https://www.geeksforgeeks.org/problems/the-celebrity-problem/1

## Problem

Given an `n × n` binary matrix `M` representing relationships among people numbered 0 to n - 1:

- `M[i][j] = 1` means person i knows person j.
- `M[i][j] = 0` means person i does not know person j.

A celebrity knows none of the other people but is known by all of them. Return the celebrity's index, or `-1` if no celebrity exists.

Ignore the diagonal `M[i][i]`. Assume the input is a square binary matrix. For an empty matrix, return -1.

LeetCode 277 exposes the same relationship through a `knows(a, b)` API instead of providing direct matrix access.

### Example

```text
M = [
    [0, 1, 1, 0],
    [0, 0, 0, 0],
    [1, 1, 0, 0],
    [0, 1, 1, 0]
]

Output = 1
```

Person 1 knows nobody else (row 1) and everyone else knows person 1 (column 1).

## Initial Approach — Directed Graph

Build two maps (outgoing and incoming relationships) from the matrix:

- `outgoing[i]`: people person i knows.
- `incoming[i]`: people who know person i.

Ignoring self-connections, find a person with outgoing count 0 and incoming count n - 1.

Time: O(n²); auxiliary space: O(n²) in the worst case.

Storing only the counts reduces auxiliary space to O(n), but still requires O(n²) time. Breaking early when a row contains a non-diagonal 1 also does not guarantee linear time.

## Optimal Approach — Candidate Elimination

For two distinct people a and b, inspect just one cell:

- If `M[a][b] == 1`, a cannot be the celebrity.
- If `M[a][b] == 0`, b cannot be the celebrity.

Every comparison eliminates one person. Start with candidate 0 and compare it with each remaining person. After n - 1 comparisons, only one possible celebrity remains.

Verify that candidate in a second pass. Elimination alone does not establish that a celebrity exists.

## Invariant

After processing people 0 through i, all processed people except the current candidate have been ruled out. If a celebrity exists among those processed people, it must be the current candidate.

### Dry Run

Using the example matrix:

| i | Candidate before | Lookup | Eliminated | Candidate after |
| --- | --- | --- | --- | --- |
| 1 | 0 | M[0][1] = 1 | 0 | 1 |
| 2 | 1 | M[1][2] = 0 | 2 | 1 |
| 3 | 1 | M[1][3] = 0 | 3 | 1 |

Verification checks that row 1 contains only zeros off the diagonal and column 1 contains only ones off the diagonal. Return 1.

## Corner Cases

| Input | Output | Reason |
| --- | --- | --- |
| [[0]] | 0 | No other people |
| [[1]] | 0 | Diagonal ignored |
| [[0, 1], [1, 0]] | -1 | Both know someone |
| [[0, 0], [0, 0]] | -1 | Nobody is known by everyone |
| [[0, 0], [1, 0]] | 0 | First person is the celebrity |
| [[0, 1], [0, 0]] | 1 | Last person is the celebrity |

## Pseudocode

```text
findCelebrity(M):
    n = M.length

    if n == 0:
        return -1

    candidate = 0

    // Phase 1: Eliminate non-celebrities
    for i from 1 to n - 1:
        if M[candidate][i] == 1:
            candidate = i

    // Phase 2: Verify the remaining candidate
    for i from 0 to n - 1:
        if i == candidate:
            continue

        if M[candidate][i] == 1 OR M[i][candidate] == 0:
            return -1

    return candidate
```

## Java

[Solution.java](Solution.java) implements the interview matrix variant directly.

For the LeetCode API variant, use `class Solution extends Relation` with `findCelebrity(int n)`. Replace matrix checks `M[a][b] == 1` with `knows(a, b)` and `M[a][b] == 0` with `!knows(a, b)`; the algorithm stays identical.

## Complexity

- Time: O(n) — one elimination pass and one verification pass.
- Auxiliary space: O(1) — a single candidate and loop indices, excluding the input.
- Matrix lookups or API calls: at most 3(n - 1) for n >= 1.

## Pattern

**Greedy candidate elimination**

The key is to rule out exactly one of two candidates using a single relationship query, rather than processing every edge.
