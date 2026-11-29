# Pattern 12 — Intervals

Workflow:

```text
boundary semantics -> sorting decision -> invariant -> interval processing
```

Interval problems require reasoning about relationships between ranges rather than individual elements.

For problem-by-problem reasoning, pseudocode and traces, see [problem-walkthrough.md](problem-walkthrough.md).

## Chapter status

**In progress.** Merge Intervals has been independently implemented after guided conceptual learning. Other interval techniques remain to be studied.

| Problem | Main idea | Learning status |
| --- | --- | --- |
| Merge Intervals (56) | Sort by start; maintain active merged range | Independently implemented after guided reasoning |

## Recognition clues

- Input contains pairs of start/end boundaries.
- The objective involves overlapping, merging, inserting, intersecting or scheduling ranges.
- Boundary equality may or may not represent a conflict; read the specification first.

## Core interval relationships

For valid closed intervals A and B, including single-point intervals:

```java
boolean overlap = bEnd >= aStart && aEnd >= bStart;
```

For non-empty half-open intervals, where the end is excluded:

```java
boolean overlap = bEnd > aStart && aEnd > bStart;
```

| Relationship | A | B | Closed interval overlap? |
| --- | --- | --- | --- |
| Partial overlap | [1,5] | [3,7] | Yes |
| Disjoint | [1,3] | [5,7] | No |
| Touching | [1,3] | [3,6] | Yes |
| Containment | [1,9] | [3,6] | Yes |
| Identical | [2,6] | [2,6] | Yes |
| Reverse-order disjoint | [5,9] | [1,3] | No |

A meeting ending at time 3 may allow another meeting to start at time 3. Do not apply the closed-interval comparison blindly to scheduling problems.

## Sorting by start time

```java
Arrays.sort(intervals, Comparator.comparingInt(a -> a[0]));
```

Avoid subtraction-based comparators, which can overflow.

Once A starts at or before B, the relationship `aStart <= bStart <= bEnd` is guaranteed. For closed intervals, the overlap test reduces to:

```java
aEnd >= bStart
```

If the current interval ends before the next interval starts, all subsequent starts are at least as large. Therefore the current range can be finalized safely.

Sorting by start is useful for merging; it is not a universal rule for interval problems. Sorting by end time and other strategies will be studied separately.

## Merging invariant

At the beginning of each iteration:

- The result contains finalized, mutually non-overlapping intervals that cannot overlap any unprocessed interval.
- The active interval represents the merged range of the remaining processed intervals and may still expand.
- Together they cover exactly the ranges of all processed input intervals.

For overlapping intervals, use the minimum start and maximum end. After sorting by start, the active start stays unchanged.

## Implementations

| Problem | Implementation | Time | Auxiliary space | Output space |
| --- | --- | --- | --- | --- |
| Merge Intervals | [MergeIntervals.java](MergeIntervals.java) | O(n log n) | O(n) worst case (Java object-array sort) | O(n) worst case |

The merging traversal uses O(1) working state excluding sorting and result storage. The implementation mutates the input array and its interval rows.

## Common mistakes

1. Using a single overlap comparison before establishing ordering.
2. Confusing closed and half-open boundary semantics.
3. Replacing the active end with the next end instead of taking the maximum.
4. Comparing the next interval against the original previous interval rather than the active merged range.
5. Discarding a finalized non-overlapping range instead of adding it to the output.
6. Forgetting to add the active range after the loop.
7. Assuming all interval problems require sorting by start.
8. Ignoring sorting space when analyzing Java's comparator-based array sort.

## Revision checklist

- Can I derive the overlap condition for unsorted intervals?
- Can I explain why sorting eliminates one comparison?
- Can I distinguish touching, contained, identical and disjoint intervals?
- Can I explain why a finalized range cannot overlap later intervals?
- Can I implement Merge Intervals independently and state its invariant?
- Can I explain boundary equality, input mutation and Java sorting complexity?
