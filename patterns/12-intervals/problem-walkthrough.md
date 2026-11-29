# Intervals — Problem Walkthrough

Use this file for revision after attempting the problems independently.

## Implemented files

- [MergeIntervals.java](MergeIntervals.java)

---

## 1. Merge Intervals — LeetCode 56

[Problem statement](https://leetcode.com/problems/merge-intervals/)

**Learning status:** Independently implemented after guided conceptual learning. Independent revision remains pending.

### Objective

Merge all overlapping closed intervals and return non-overlapping intervals covering exactly the same ranges as the input. Touching intervals such as [1,3] and [3,5] must merge.

### Recognition

The input may be unsorted. Sorting by start time makes future starts monotonic, allowing finalized ranges to be emitted without revisiting them.

### Brute-force approach

Repeatedly find an overlapping pair and replace it with its merged range until no overlapping pair remains. Restarting pairwise scans after each merge can take O(n^3) time in the worst case. Sorting enables a single linear merging traversal instead.

### Core invariant

> Before each iteration, the result holds finalized disjoint ranges that cannot overlap any unprocessed interval, and the active interval covers the remaining processed range. Together they cover exactly the processed input.

### Pseudocode

```text
sort intervals by start ascending
result = empty list
current = intervals[0]

for next in intervals starting at index 1:
    if current.end >= next.start:
        current.end = max(current.end, next.end)
    else:
        append current to result
        current = next

append current to result
return result as array
```

### Walkthrough

Input: `[[1,5],[2,3],[4,8],[10,12],[11,15]]` (already sorted for illustration).

| Next interval | Decision | Active interval | Finalized result |
| --- | --- | --- | --- |
| Initialize | Take first interval | [1,5] | [] |
| [2,3] | Contained; keep maximum end | [1,5] | [] |
| [4,8] | Overlap; expand | [1,8] | [] |
| [10,12] | Disjoint; finalize active | [10,12] | [[1,8]] |
| [11,15] | Overlap; expand | [10,15] | [[1,8]] |
| End of loop | Append last active interval | — | [[1,8],[10,15]] |

### Why the algorithm works

After sorting, if the active end is less than the next start, it is also less than every later start. The active range is therefore complete. If the next interval overlaps, extending the end to the maximum preserves the exact union, including containment cases.

### Edge cases

| Scenario | Input | Expected output |
| --- | --- | --- |
| Single | [[1,3]] | [[1,3]] |
| Touching | [[1,3],[3,5]] | [[1,5]] |
| Contained | [[1,9],[2,5]] | [[1,9]] |
| Identical | [[1,5],[1,5]] | [[1,5]] |
| Disjoint | [[1,3],[5,7]] | [[1,3],[5,7]] |
| Unsorted | [[5,8],[1,6]] | [[1,8]] |
| Chained overlap | [[1,3],[2,5],[4,7]] | [[1,7]] |
| Single-point | [[1,1],[1,2]] | [[1,2]] |

LeetCode 56 guarantees non-empty input. For a general-purpose API allowing empty input, add a guard before accessing index 0.

### Mistakes and lessons

- A single end-to-start comparison can produce false positives for unsorted intervals.
- Touching closed intervals overlap; touching non-empty half-open intervals do not.
- A contained interval must not shrink the active interval.
- A finalized interval belongs in the output, not in discarded state.
- Compare with the active merged interval rather than the original previous input.
- The active range must be appended once after the loop.
- Sorting and updating referenced rows mutate the original input; copy first if required by the contract.

### Complexity

- Sorting: O(n log n) time and O(n) worst-case auxiliary space for Java comparator-based object-array sorting.
- Traversal: O(n) time, O(1) working state excluding result storage.
- Output/list storage: O(n) worst case; array conversion is O(n) worst case.
- Overall: O(n log n) time and O(n) space.

### Interview articulation

> I sort by start time, maintain an active merged interval, and compare its end with the next interval's start. If they overlap, I extend the end to the maximum. Otherwise, I finalize the active interval because no later start can overlap it. I append the last active interval after traversal.

### Revision prompts

1. Why is one comparison enough only after sorting by start?
2. Why must the merged end be the maximum?
3. What is the difference between finalized results and the active range?
4. Why must the final active range be appended outside the loop?
5. How would you preserve the original input if required?
6. What changes if touching intervals do not overlap?
