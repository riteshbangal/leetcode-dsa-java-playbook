# Intervals — Problem Walkthrough

For each problem, establish the boundary semantics, determine whether ordering is needed, and define the maintained state before deriving the algorithm. Explain why each decision is safe rather than memorizing comparison operators.

Only completed problems are documented in detail. Independent revision remains pending.

## 1. Merge Intervals

**Problem:** Given a non-empty array of valid closed intervals, merge all overlapping intervals and return non-overlapping intervals covering exactly the same ranges as the input. Touching intervals such as `[1,3]` and `[3,5]` must merge. Input mutation is allowed in this implementation.

[LeetCode 56](https://leetcode.com/problems/merge-intervals/) · Medium · Independently implemented after guided conceptual learning.

Example:

```text
intervals = [[1,3], [2,6], [8,10], [15,18]]
answer = [[1,6], [8,10], [15,18]]

intervals = [[1,4], [4,5]]
answer = [[1,5]]
```

Sort by start, then maintain an active merged range. A later interval can overlap the active range only if its start is at most the active end. Otherwise the active range is finalized because all subsequent starts are at least as large. On overlap, take the maximum end so containment never shrinks the range.

| Alternative | Time | Key idea |
| --- | --- | --- |
| Repeated pairwise merging | `O(n³)` worst case for restarting pairwise scans after each merge | Keep merging overlapping pairs until none remain |
| Sort + active interval | `O(n log n)` | Sort once; merge with a linear scan |

**Invariant:** Before each iteration, `result` contains finalized mutually disjoint ranges that cannot overlap any unprocessed interval. `current` is the active merged range of the remaining processed intervals. Together they cover exactly the union of all processed input intervals.

**Pseudocode:**

```text
function merge(intervals):
    sort intervals by start ascending
    result = empty list
    current = intervals[0]

    for i from 1 to length(intervals) - 1:
        next = intervals[i]

        if current.end >= next.start:
            current.end = max(current.end, next.end)
        else:
            result.add(current)
            current = next

    result.add(current)
    return array(result)
```

**Java implementation:** [MergeIntervals.java](MergeIntervals.java).

### Dry run

Input: `[[1,5],[2,3],[4,8],[10,12],[11,15]]` (already sorted for illustration).

| Next interval | Decision | Active interval | Finalized result |
| --- | --- | --- | --- |
| Initialize | Take first interval | [1,5] | [] |
| [2,3] | Contained; keep maximum end | [1,5] | [] |
| [4,8] | Overlap; expand | [1,8] | [] |
| [10,12] | Disjoint; finalize active | [10,12] | [[1,8]] |
| [11,15] | Overlap; expand | [10,15] | [[1,8]] |
| End of loop | Append last active interval | — | [[1,8],[10,15]] |

### Edge cases and lessons

| Scenario | Input | Expected output |
| --- | --- | --- |
| Single interval | [[1,3]] | [[1,3]] |
| Touching | [[1,3],[3,5]] | [[1,5]] |
| Contained | [[1,9],[2,5]] | [[1,9]] |
| Identical | [[1,5],[1,5]] | [[1,5]] |
| Disjoint | [[1,3],[5,7]] | [[1,3],[5,7]] |
| Unsorted | [[5,8],[1,6]] | [[1,8]] |
| Chained overlap | [[1,3],[2,5],[4,7]] | [[1,7]] |
| Single-point | [[1,1],[1,2]] | [[1,2]] |

- For arbitrary unsorted intervals, one end-to-start comparison is insufficient.
- Touching closed intervals overlap; touching non-empty half-open intervals do not.
- Compare against the active merged range, not the original previous input.
- Do not discard finalized ranges, and append the last active range after the loop.
- LeetCode 56 guarantees non-empty input; a general-purpose API accepting empty input needs a guard before reading index 0.
- The implementation sorts the original array and updates referenced rows. Copy both levels if input preservation is required.

**Complexity:** `O(n log n)` time for sorting plus `O(n)` traversal and up to `O(n)` result conversion. The scan uses `O(1)` working state apart from result storage. Java comparator-based object-array sorting requires `O(n)` auxiliary space in the worst case; the result list and output array use `O(r)` references each for `r <= n` merged intervals. Overall worst-case space is `O(n)`.

**Strong articulation:** “I sort by start time and maintain an active merged range. If the next start is at most the active end, I extend the end to the maximum. Otherwise I finalize the active range because no later interval can overlap it. I append the final active range after traversal.”

**Revision prompts:**

- Why is one comparison enough after start sorting?
- Why must the merged end be the maximum?
- What is the distinction between the finalized result and active range?
- Why is a final append necessary?
- How would input preservation change the implementation?
- What comparison changes if touching intervals do not overlap?

