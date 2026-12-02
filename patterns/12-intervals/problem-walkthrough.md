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
