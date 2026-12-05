# Intervals — Problem Walkthrough

For each problem, establish the boundary semantics, decide whether sorting is necessary, and state what the maintained interval or result represents before deriving the algorithm.

## 1. Merge Intervals

**Problem:** Given a non-empty array of closed intervals `[start, end]`, merge all overlapping intervals and return non-overlapping intervals that cover exactly the same ranges as the original input. Touching intervals also overlap. See [LeetCode 56](https://leetcode.com/problems/merge-intervals/).

Example:

```text
intervals = [[1,3], [2,6], [8,10], [15,18]]
answer = [[1,6], [8,10], [15,18]]

intervals = [[1,4], [4,5]]
answer = [[1,5]]

intervals = [[1,5], [2,3], [4,8], [10,12], [11,15]]
answer = [[1,8], [10,15]]
```

Sort by start time and maintain an active merged interval. If the next start is at most the current end, merge by taking the maximum end; this prevents a contained interval from shrinking the active range. Otherwise, finalize the current interval because no subsequent interval can overlap it. Append the last active interval after the loop.

**Invariant:** Before each iteration, `result` contains finalized, mutually non-overlapping intervals that cannot overlap any unprocessed interval. `current` represents the active merged range. Together, they cover exactly the ranges of all processed input intervals.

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

**Complexity:** `O(n log n)` time and `O(n)` space (worst case). Sorting dominates the linear scan, and Java comparator-based sorting and result storage can each require linear space.

**Strong articulation:** “I sort by start time and maintain an active merged interval. When the next interval overlaps, I extend the end to the maximum. Otherwise, I finalize the active interval because no later start can overlap it. I append the final active interval after the loop.”

## 2. Meeting Rooms

**Problem:** Given an array of meeting intervals `[start, end]`, where each meeting has positive duration, return `true` if a person can attend all meetings without a conflict, or `false` otherwise. A meeting ending at time `t` does not conflict with a meeting starting at `t`. See [LeetCode 252](https://leetcode.com/problems/meeting-rooms/).

Example:

```text
intervals = [[0,30], [5,10], [15,20]]
answer = false

intervals = [[7,10], [2,4]]
answer = true

intervals = [[1,3], [3,5]]
answer = true

intervals = []
answer = true
```

Sort by start time and compare the current meeting's end with the next meeting's start. If the end is greater than the next start, return false immediately. Otherwise advance the current meeting. Because all later starts are at least the next start, a meeting that does not conflict with its successor cannot conflict with a later meeting. No merging is required.

**Invariant:** Before each iteration, all previously processed meetings are mutually non-overlapping, and `current` represents the last processed meeting.

**Pseudocode:**

```text
function canAttendMeetings(intervals):
    if length(intervals) < 2:
        return true

    sort intervals by start ascending
    current = intervals[0]

    for i from 1 to length(intervals) - 1:
        next = intervals[i]
        if current.end > next.start:
            return false
        current = next

    return true
```

**Java implementation:** [MeetingRooms.java](MeetingRooms.java).

**Complexity:** `O(n log n)` time and `O(n)` auxiliary space (worst case). Sorting dominates the linear scan and Java comparator-based sorting can require linear workspace.

**Strong articulation:** “I sort meetings by start time and compare consecutive boundaries. If the current meeting ends after the next starts, there is a conflict. Otherwise, ordering guarantees that the current meeting cannot conflict with any later meeting. If the scan completes, all meetings can be attended.”

## 3. Insert Interval

**Problem:** Given an array of closed intervals sorted by start time and mutually non-overlapping, insert a new interval and merge all resulting overlaps. Return sorted, non-overlapping intervals. Touching intervals overlap, and the original array may be empty. See [LeetCode 57](https://leetcode.com/problems/insert-interval/).

Example:

```text
intervals = [[1,3], [6,9]]
newInterval = [2,5]
answer = [[1,5], [6,9]]

intervals = [[1,2], [3,5], [6,7], [8,10], [12,16]]
newInterval = [4,8]
answer = [[1,2], [3,10], [12,16]]

intervals = [[1,2], [6,7], [9,10]]
newInterval = [3,5]
answer = [[1,2], [3,5], [6,7], [9,10]]

intervals = [[1,2], [3,5]]
newInterval = [7,9]
answer = [[1,2], [3,5], [7,9]]

intervals = []
newInterval = [2,5]
answer = [[2,5]]
```

Reuse the existing ordering rather than sorting again. Append intervals strictly before the new range unchanged. Merge overlaps by expanding both boundaries with minimum start and maximum end. On reaching an interval strictly after the new range, append the merged new interval once using a Boolean flag, then append the current interval. If the new interval is still pending after the scan, append it then. The implementation updates the supplied new interval in place.

**Invariant:** Before each iteration, the result contains finalized, sorted, non-overlapping intervals. The new interval represents the merged range of the original new interval and all processed intervals merged into it. The flag records whether that range is still pending insertion. Together, the result and any pending range cover exactly the processed input and the original new interval.

**Pseudocode:**

```text
function insert(intervals, newInterval):
    result = empty list
    toBeInserted = true

    for current in intervals:
        if current.end < newInterval.start:
            result.add(current)
        else if current.start > newInterval.end:
            if toBeInserted:
                result.add(newInterval)
                toBeInserted = false
            result.add(current)
        else:
            newInterval.start = min(newInterval.start, current.start)
            newInterval.end = max(newInterval.end, current.end)

    if toBeInserted:
        result.add(newInterval)

    return array(result)
```

**Java implementation:** [InsertInterval.java](InsertInterval.java).

**Complexity:** `O(n)` time, `O(1)` working space excluding result storage, and `O(n)` total extra space. The input is already sorted, so one linear scan suffices, and the result list and returned array can each hold up to n + 1 intervals.

**Strong articulation:** “I reuse the sorted input and classify each interval as before, overlapping, or after the new range. I preserve disjoint intervals and expand overlapping boundaries. A Boolean flag ensures I insert the merged range exactly once, including when it remains pending after traversal.”

## 4. Non-overlapping Intervals

**Problem:** Given an array of intervals with positive duration, return the minimum number of intervals to remove so that the remaining intervals are mutually non-overlapping. Touching intervals do not overlap, and interval boundaries cannot be modified. See [LeetCode 435](https://leetcode.com/problems/non-overlapping-intervals/).

Example:

```text
intervals = [[1,2], [2,3], [3,4], [1,3]]
answer = 1

intervals = [[1,2], [1,2], [1,2]]
answer = 2

intervals = [[1,2], [2,3]]
answer = 0

intervals = [[1,10], [2,3], [4,5], [6,7]]
answer = 1
```

Minimizing removals is equivalent to maximizing the number of compatible intervals retained. Sort by end time and retain the earliest-ending compatible interval. If the next start is less than the last retained end, discard the next interval and increment the count; otherwise retain it. Choosing the earliest end leaves at least as many future opportunities as any alternative: replacing the first interval of an optimal remaining schedule with the earliest-ending compatible choice preserves all later selections. Sorting by start beforehand is unnecessary.

**Invariant:** Before each iteration, the retained intervals form a maximum-cardinality non-overlapping selection of the processed prefix, `currInterval` is the last retained interval with the earliest possible final end among such selections, and `count` records the number of discarded intervals.

**Pseudocode:**

```text
function eraseOverlapIntervals(intervals):
    if length(intervals) < 2:
        return 0

    sort intervals by end ascending
    count = 0
    currInterval = intervals[0]

    for i from 1 to length(intervals) - 1:
        nextInterval = intervals[i]
        if nextInterval.start < currInterval.end:
            count++
        else:
            currInterval = nextInterval

    return count
```

**Java implementation:** [NonOverlappingIntervals.java](NonOverlappingIntervals.java).

**Complexity:** `O(n log n)` time and `O(n)` auxiliary space (worst case). Sorting dominates the linear scan and Java comparator-based sorting can require linear workspace; the greedy traversal uses constant working space.

**Strong articulation:** “I minimize removals by maximizing the number of compatible intervals retained. I sort by end time and keep the earliest-ending compatible interval because it leaves at least as many future choices as any alternative. I count conflicting intervals as removals and retain the current interval unchanged.”
