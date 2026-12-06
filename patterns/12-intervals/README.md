# Intervals

Intervals is a strategy for reasoning about relationships between ranges rather than individual elements. Each interval has a start and end boundary. The problem determines whether touching boundaries overlap, whether ordering is useful, and what must be preserved or optimized.

For problem definitions, examples, invariants and complete pseudocode, see [Problem Walkthrough](problem-walkthrough.md).

**Chapter status:** Core complete (5 of 5 agreed core problems). Merge Intervals (56) and Meeting Rooms (252) were independently implemented after guided conceptual learning. Insert Interval (57) was implemented with guided reasoning. Non-overlapping Intervals (435) was solved in pseudocode with guided greedy reasoning; Java implementation was intentionally skipped by the learner and is provided as reference. Interval List Intersections (986) was solved in pseudocode with guided reasoning; Java is provided as reference. Independent revision remains pending. Minimum Number of Arrows (452) and basic sweep-line/event-counting exercises (such as Meeting Rooms II) are deferred to supplementary practice; sweep line has not yet been studied.

## 1. Core Mental Model

```text
Problem statement → Important clues → Boundary semantics
        ↓
Choose sorting order (if needed) → Define state → Invariant
        ↓
Prove safe decisions → Algorithm → Java implementation
        ↓
Time and space complexity
```

| Concept | Meaning | Example |
| --- | --- | --- |
| Pattern | Reusable strategy | Intervals |
| Interval | Range represented by two boundaries | `[start, end]` |
| Boundary semantics | Whether an endpoint belongs to the range | Closed `[1,3]` versus half-open `[1,3)` |
| Ordering | Which boundary gives useful monotonic information | Sort by start for merging |
| Invariant | What remains true throughout the algorithm | Finalized ranges cannot overlap unprocessed intervals |
| Algorithm | Complete problem-specific steps | Sort, maintain active range, merge or finalize |

### Interval relationships

Assume valid closed intervals with start <= end.

| Relationship | A | B | Overlap? |
| --- | --- | --- | --- |
| Partial overlap | [1,5] | [3,7] | Yes |
| Disjoint | [1,3] | [5,7] | No |
| Touching | [1,3] | [3,6] | Yes |
| Containment | [1,9] | [3,6] | Yes |
| Identical | [2,6] | [2,6] | Yes |
| Reverse-order disjoint | [5,9] | [1,3] | No |

```text
Overlapping:
A: 1 ├────────┤ 5
B:     3 ├────────┤ 7

Contained:
A: 1 ├────────────────┤ 9
B:     3 ├──────┤ 6

Disjoint:
A: 1 ├────┤ 3
B:             5 ├────┤ 7
```

For two arbitrary closed intervals:

```java
boolean overlap = bEnd >= aStart && aEnd >= bStart;
```

For two non-empty half-open intervals (end excluded):

```java
boolean overlap = bEnd > aStart && aEnd > bStart;
```

Touching closed intervals share a point; back-to-back meetings usually do not conflict. Always derive the comparison from the problem specification.

## 2. Pattern Recognition Map

```text
                          INTERVALS
                              |
       +----------------------+----------------------+
       |                      |                      |
  MERGE / CONFLICT       SELECT / REMOVE          INTERSECT
       |                      |                      |
  Start ordering         End ordering          Two sorted lists
  Active range           Greedy selection      Two pointers
       |
  Already sorted?
       |
  Reuse ordering (e.g. Insert Interval)
```

### Fast Decision Rules

| Recognition clue | Candidate approach | Key question |
| --- | --- | --- |
| Combine overlapping ranges | Sort by start + active interval | Can the current range still expand? |
| Detect whether any meetings conflict | Start ordering + boundary comparison | Does endpoint equality count as a conflict? |
| Insert a range into sorted, disjoint ranges | Linear traversal | Can the given ordering be reused? |
| Keep as many compatible intervals as possible | End ordering + greedy selection | Which choice preserves future opportunities? |
| Find common ranges in two sorted, disjoint lists | Two pointers | Which range can be safely retired? |

Merging, conflict detection, insertion, greedy interval removal and two-list intersection have been covered. Supplementary sweep-line/event-counting practice is deferred.

## 3. Variation Map

| Variation | Recognition clue | Approach | Problem | Learning status |
| --- | --- | --- | --- | --- |
| Merge ranges | Return the union as disjoint intervals | Sort by start + active range | [Merge Intervals (56)](problem-walkthrough.md#1-merge-intervals) | Independently implemented after guided reasoning |
| Conflict detection | Can all meetings be attended? | Start ordering + overlap detection | [Meeting Rooms (252)](problem-walkthrough.md#2-meeting-rooms) | Independently implemented after guided reasoning |
| Insert range | Input is already sorted and disjoint | Linear traversal | [Insert Interval (57)](problem-walkthrough.md#3-insert-interval) | Guided implementation; independent revision pending |
| Remove overlaps | Minimize removals / maximize compatible intervals | Greedy + end ordering | [Non-overlapping Intervals (435)](problem-walkthrough.md#4-non-overlapping-intervals) | Correct pseudocode with guided reasoning; reference Java |
| Intersect lists | Two sorted, internally disjoint lists | Two pointers | [Interval List Intersections (986)](problem-walkthrough.md#5-interval-list-intersections) | Correct pseudocode with guided reasoning; reference Java |
| Cover intervals | Minimize points needed to hit ranges | Greedy interval boundaries | Minimum Number of Arrows (452) | Optional; deferred |
| Concurrent intervals | Maximum simultaneous active ranges | Sweep line / event counting | Meeting Rooms II (253) | Deferred; not yet studied |

## 4. Common Invariant

> Before each iteration, the processed ranges are correctly accounted for, and the maintained state contains everything needed to make the next safe decision.

For Merge Intervals:

| State | Invariant |
| --- | --- |
| `result` | Contains finalized, mutually disjoint intervals that cannot overlap any unprocessed interval. |
| `currentInterval` | Represents the active merged range of the remaining processed intervals; it may still expand. |
| Both together | Cover exactly the union of all processed input intervals. |

For Meeting Rooms:

| State | Invariant |
| --- | --- |
| Processed prefix | All previously processed meetings are mutually non-overlapping, provided the scan has not returned false. |
| `currentInterval` | Represents the last processed meeting, not a merged range. |

For Insert Interval:

| State | Invariant |
| --- | --- |
| `resIntervals` | Contains finalized, sorted, mutually non-overlapping intervals. |
| `newInterval` | Represents the union of the original new interval and all processed intervals merged into it. |
| `toBeInserted` | True until the merged new interval has been appended exactly once. |

Together, the result and the pending new interval (if not yet inserted) cover exactly the union of the processed input intervals and the original new interval.

For Non-overlapping Intervals:

| State | Invariant |
| --- | --- |
| Retained intervals | Mutually non-overlapping and maximum in number among the processed prefix. |
| `currInterval` | Last retained interval, with the earliest possible final end among maximum-cardinality compatible selections of the processed prefix. |
| `count` | Number of discarded intervals in the processed prefix. |

For Interval List Intersections:

| State | Invariant |
| --- | --- |
| `first`, `second` | Point to the earliest intervals not yet retired from their respective lists. |
| `res` | Contains all non-empty intersections involving any retired interval, with no duplicates. |

Any intersection not yet recorded must involve intervals at or beyond both current pointers.

### Why sorting by start is useful

After sorting, for two valid intervals in order:

```text
aStart <= bStart <= bEnd
```

The condition `bEnd >= aStart` is guaranteed, so closed-interval overlap reduces to `aEnd >= bStart`. The start of the active range also remains unchanged when merging subsequent overlapping ranges.

If the current end is less than the next start, it is less than every later start. The current range can therefore be finalized safely.

| Decision | Why it is safe |
| --- | --- |
| Merge an overlapping next range | Extending the end to the maximum preserves the exact union. |
| Keep the active end for containment | A contained interval must not shrink the active range. |
| Finalize a disjoint active range | All future starts are at least the next start. |
| Append the last active range | No subsequent iteration remains to finalize it. |

For Meeting Rooms, if consecutive meetings A and B do not conflict, `aEnd <= bStart`. Since every later start is at least `bStart`, A cannot conflict with a later meeting. Checking consecutive meetings is sufficient; return false at the first conflict. Unlike Merge Intervals, no merging or output list is needed.

For Insert Interval, the input is already sorted and internally disjoint. Classify each existing interval relative to the expanding new interval: strictly before, strictly after, or overlapping. Once an existing interval starts after the new end, every later interval must also start after that end, so the new interval can be finalized exactly once.

### Why sorting by end is useful

Non-overlapping Intervals asks for minimum removals, which equals the total number of intervals minus the maximum number that can be retained. Choose the compatible interval that ends earliest. In any optimal remaining schedule, replacing its first interval with this earliest-ending compatible interval preserves compatibility with every subsequent interval. Repeating this exchange argument establishes the greedy choice.

| Decision | Why it is safe |
| --- | --- |
| Keep the first interval in end-sorted order | It ends no later than any alternative first choice. |
| Next start is less than the last retained end | Discard the next interval; its end is no earlier than the retained end. |
| Next start is at least the last retained end | Keep it; touching is allowed and it is the earliest-ending remaining compatible choice. |

For example, retaining [1,10] from [[1,10],[2,3],[4,5],[6,7]] would force three removals. End ordering retains [2,3], [4,5] and [6,7], requiring only one removal. Sorting by start and always discarding the next overlapping interval is therefore unsafe. Start sorting can also support a correct alternative if an overlap triggers retention of the smaller end, rather than always discarding the next interval.

### Why the earlier-ending pointer advances

With two sorted, internally disjoint lists, compute the common range as `start = max(a.start, b.start)` and `end = min(a.end, b.end)`. A closed-interval intersection exists exactly when `start <= end`.

If A ends no later than B, every subsequent interval in B's list starts strictly after B's end (because the closed intervals within that list are disjoint), hence strictly after A's end. A cannot intersect any of them, so its pointer can advance. The symmetric argument applies when B ends earlier. When ends are equal, either pointer can advance safely. Move at least one pointer even when the current pair has no intersection.

Sorting by start is not a universal rule; use the input ordering or choose the ordering that supports the required invariant.

## 5. Java Tools and Reusable Idioms

| Purpose | Java idiom |
| --- | --- |
| Represent one interval | `int[] interval = {start, end}` |
| Represent many intervals | `int[][] intervals` |
| Sort by start | `Arrays.sort(intervals, Comparator.comparingInt(a -> a[0]))` |
| Alternative safe sort by start | `Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]))` |
| Sort by end | `Arrays.sort(intervals, Comparator.comparingInt(a -> a[1]))` |
| Alternative safe sort by end | `Arrays.sort(intervals, (a, b) -> Integer.compare(a[1], b[1]))` |
| Overlap after start sorting (closed) | `current[1] >= next[0]` |
| Overlap after start sorting (non-empty half-open) | `current[1] > next[0]` |
| Merge overlapping ranges (arbitrary order) | `Math.min(a[0], b[0])`, `Math.max(a[1], b[1])` |
| Extend active range after sorting | `current[1] = Math.max(current[1], next[1])` |
| Collect finalized intervals | `List<int[]> result = new ArrayList<>()` |
| Existing interval strictly before new range | `current[1] < newInterval[0]` |
| Existing interval strictly after new range | `current[0] > newInterval[1]` |
| Conflict with last retained interval (end-sorted, positive duration) | `nextInterval[0] < currInterval[1]` |
| Track pending insertion | `boolean toBeInserted = true;` |
| Intersection start | `Math.max(a[0], b[0])` |
| Intersection end | `Math.min(a[1], b[1])` |
| Valid closed intersection | `start <= end` |
| Record a fresh intersection | `res.add(new int[]{start, end})` |
| Return an array | `result.toArray(new int[result.size()][])` |

Avoid subtraction-based comparators such as `a[0] - b[0]`, which can overflow. Sorting and modifying interval rows can mutate the input; copy first if the contract requires preservation.

### Sort + active range skeleton

```text
sort intervals by start
result = empty list
current = first interval

for each remaining interval:
    if current overlaps next:
        extend current end to max(current.end, next.end)
    else:
        append current to result
        current = next

append current to result
return result
```

This skeleton assumes non-empty closed intervals. Add an empty-input guard if the problem allows empty input. See [MergeIntervals.java](MergeIntervals.java) for the implemented Java solution.

### Sort + conflict detection skeleton

```text
if fewer than two meetings:
    return true
sort meetings by start
current = first meeting
for each remaining meeting:
    if current.end > next.start:
        return false
    current = next
return true
```

This assumes positive-duration meetings where touching boundaries are allowed. See [MeetingRooms.java](MeetingRooms.java).

### Insert into already sorted disjoint ranges

```text
result = empty list
toBeInserted = true
for each current interval:
    if current.end < new.start:
        append current
    else if current.start > new.end:
        if toBeInserted:
            append new
            toBeInserted = false
        append current
    else:
        new.start = min(new.start, current.start)
        new.end = max(new.end, current.end)
if toBeInserted:
    append new
return result
```

Closed intervals are assumed. The flag prevents duplicate insertion; the final append handles empty input and a new interval that remains pending at the end. See [InsertInterval.java](InsertInterval.java).

### Sort by end + greedy selection

```text
if fewer than two intervals:
    return 0
sort intervals by end ascending
count = 0
curr = first interval

for each remaining interval:
    if next.start < curr.end:
        count++
    else:
        curr = next

return count
```

The current interval is the last retained interval, not necessarily the previous input interval. See [NonOverlappingIntervals.java](NonOverlappingIntervals.java).

### Two sorted lists + intersection

```text
first = 0
second = 0
res = empty list

while first < length(firstList) and second < length(secondList):
    a = firstList[first]
    b = secondList[second]
    start = max(a.start, b.start)
    end = min(a.end, b.end)
    if start <= end:
        append [start, end]
    if a.end < b.end:
        first++
    else:
        second++

return res
```

See [IntervalListIntersections.java](IntervalListIntersections.java).

## 6. Complexity

| Scenario | Time | Auxiliary working space |
| --- | --- | --- |
| Compare two intervals | `O(1)` | `O(1)` |
| Java comparator-based object-array sort | `O(n log n)` worst case | `O(n)` worst case |
| Merge already sorted intervals | `O(n)` | `O(1)` working state + result storage |
| Sort + merge (Merge Intervals) | `O(n log n)` | `O(n)` worst-case sorting workspace + result storage |
| Sort + conflict detection (Meeting Rooms) | `O(n log n)` | `O(n)` worst-case sorting workspace; scan uses `O(1)` |
| Insert Interval (already sorted) | `O(n)` | `O(1)` working state + `O(n)` result storage |
| Sort by end + greedy removal (Non-overlapping Intervals) | `O(n log n)` | `O(n)` worst-case sorting workspace; scan uses `O(1)` |
| Two sorted lists (Interval List Intersections) | `O(n + m)` | `O(1)` working state + `O(r)` result storage |

Here `n` is the number of input intervals and `r` is the number of returned intervals. The result list and final returned array each use `O(r)` references, with `r <= n` for Merge Intervals and `r <= n + 1` for Insert Interval. The merging scan uses constant working state apart from result storage. For the single-list problems, overall worst-case space is `O(n)`. For intersection, `n` and `m` are the list lengths and `r` is the number of returned intersections, at most `n + m - 1` when both lists are nonempty (zero if either is empty). Overall worst-case space for intersection is `O(n + m)`.

### Complexity Memory Rules

- Sorting followed by a linear scan → `O(n log n)` time.
- Reuse existing ordering when the input contract guarantees it.
- A fixed number of interval comparisons or boundary updates is constant work.
- Separate traversal state, sorting workspace and result storage.
- Java `int[][]` is an object array of `int[]` references, so comparator-based sorting can require linear auxiliary space.

## 7. Common Mistakes

| Mistake | Correct approach |
| --- | --- |
| Using a single overlap comparison for unsorted intervals | Compare both end-to-start relationships unless ordering is guaranteed. |
| Treating touching intervals identically in all problems | Derive the strict or inclusive comparison from boundary semantics. |
| Assuming every interval problem sorts by start | Choose the order according to the objective and invariant. |
| Subtracting boundaries in the comparator | Use `Comparator.comparingInt` to avoid overflow. |
| Replacing the active end with the next end | Take the maximum to handle containment. |
| Comparing with the original previous interval | Compare against the active merged range. |
| Discarding a disjoint finalized range | Append it to the result and start a new active range. |
| Merging meetings when only conflict detection is required | Return false on the first conflict; otherwise advance to the next meeting. |
| Treating back-to-back meetings as conflicting | Use strict `>` for the end-to-start comparison. |
| Merging disjoint intervals during insertion | Merge only when neither strictly-before nor strictly-after condition holds. |
| Combining insertion flag with interval classification | Check the flag inside the after branch; always preserve the existing interval. |
| Forgetting a pending insertion after traversal | Append the new interval if the flag remains true. |
| Forgetting the active interval after the loop | Append it once after traversal. |
| Accessing index 0 when empty input is allowed | Handle the empty-input case before initialization. |
| Accidentally mutating input | Copy the outer array and rows when preservation is required. |
| Sorting by start and always discarding the next overlap in LC 435 | Sort by end and retain the earlier-ending compatible interval. |
| Sorting twice before greedy removal | End ordering alone suffices; ties require no special start ordering. |
| Advancing the retained interval when discarding a conflict | Keep the last retained interval unchanged when incrementing the removal count. |
| Using union boundaries for intersection | Take the maximum start and minimum end; add only when start <= end. |
| Moving both pointers after every intersection | Advance the earlier-ending interval; the later-ending interval may still intersect future intervals. |
| Moving pointers only when an intersection exists | Advance a pointer on every iteration to guarantee progress. |
| Ignoring sorting or result storage in complexity | Analyze all stages and distinguish working space from output. |

## 8. Revision Checklist

- [ ] Can I recognize interval problems and describe the role of each boundary?
- [ ] Can I derive the overlap condition for unsorted closed intervals and non-empty half-open intervals?
- [ ] Can I distinguish touching, contained, identical and disjoint intervals?
- [ ] Can I explain why sorting by start eliminates one comparison?
- [ ] Can I justify why a finalized range cannot overlap any later interval?
- [ ] Can I distinguish the active range from finalized results and state the invariant?
- [ ] Can I derive Merge Intervals pseudocode and implement it independently?
- [ ] Can I explain why the maximum end and final append are necessary?
- [ ] Have I handled boundary equality, containment, single intervals and input mutation?
- [ ] Can I explain why consecutive comparisons suffice for Meeting Rooms?
- [ ] Can I distinguish the Meeting Rooms invariant from the merging invariant?
- [ ] Can I implement Meeting Rooms without merging or allocating an output list?
- [ ] Can I classify intervals as before, overlapping or after without sorting again?
- [ ] Can I explain why the insertion flag must be checked inside the after branch?
- [ ] Can I derive Insert Interval independently, including empty input and a pending final insertion?
- [ ] Can I account for sorting, traversal and output space separately?
- [ ] Can I explain why minimum removals equals maximum retention subtracted from the input size?
- [ ] Can I justify earliest-end selection with an exchange argument?
- [ ] Can I explain why start ordering with unconditional removal of the next overlap can fail?
- [ ] Can I distinguish the last retained interval from the previous input interval?
- [ ] Can I derive intersection boundaries and the single valid-intersection condition, including touching points?
- [ ] Can I prove why the earlier-ending interval cannot intersect any later interval in the opposite list?
- [ ] Can I derive the two-list traversal independently, including empty inputs, disjoint pairs and equal ends?
- [ ] Can I distinguish `O(n + m)` traversal time, constant working state and `O(r)` result storage?
- [ ] During supplementary practice, can I solve Minimum Number of Arrows and learn basic sweep-line/event counting?
