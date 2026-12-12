# 04 — Branching Recursion and Stack Complexity

[Previous: Factorial and Space Complexity](03-recursion-factorial-and-space-complexity.md)

## 1. Example: two recursive calls

```python
def explore(n):
    if n == 0:
        return

    explore(n - 1)  # Call A
    explore(n - 1)  # Call B

explore(2)
```

Assume `n` is a non-negative integer. Each non-base invocation runs call A to completion, then call B to completion, then returns. This is ordinary sequential Python execution, not parallel execution.

## 2. Recursive call tree

Numbers identify invocation order; two calls with the same `n` are distinct invocations. The tree represents all calls over time, not the simultaneous runtime stack.

```mermaid
graph TD
    R["#1 explore(2)"] -->|A| L["#2 explore(1)"]
    R -->|B| Q["#5 explore(1)"]
    L -->|A| X["#3 explore(0)"]
    L -->|B| Y["#4 explore(0)"]
    Q -->|A| Z["#6 explore(0)"]
    Q -->|B| W["#7 explore(0)"]
```

## 3. Visual execution trace — all 14 steps

![Animated 14-step execution trace showing the recursive call tree, runtime call stack, current Python statement, local parameters, pending operations, total invocations, current depth and peak depth.](../../assets/recursion-branching-stack-trace.svg)

The animation automatically loops through all 14 execution steps every 46 seconds, synchronizing the recursive call tree, runtime call stack and current Python statement. Each state shows the stack immediately after a push or pop; the outer caller is omitted.

**Color legend:**

- Green — Currently executing
- Gray — Suspended caller
- Blue — Completed invocation (returned)
- Dashed outline — Not yet invoked

Observe how stack frames are pushed and popped, and how the total invocation count differs from the current and peak stack depth.

For static revision, refer to the [exact execution trace in Section 4](#4-exact-trace-text-alternative).

**Focus on step 7:** invocation #2 and its two child invocations (#3, #4) have returned. Their frames are removed. Invocation #1 resumes just before call B; the right subtree has not yet started. Four calls have occurred, but only one recursive frame remains.

## 4. Exact trace (text alternative)

Stack is shown **bottom → top**. The rightmost frame is executing; the others wait for their current child call. `#id:n` identifies the invocation and its local `n`.

| Step | Event | Stack | Active frame’s next action | Calls so far | Depth | Peak |
|---:|---|---|---|---:|---:|---:|
| 1 | Start root | `#1:2` | Next: call A | 1 | 1 | 1 |
| 2 | Enter first branch | `#1:2 → #2:1` | Next: call A | 2 | 2 | 2 |
| 3 | Reach first base case | `#1:2 → #2:1 → #3:0` | Base case: return | 3 | 3 | 3 |
| 4 | Base case returns | `#1:2 → #2:1` | Next: call B | 3 | 2 | 3 |
| 5 | Enter second leaf | `#1:2 → #2:1 → #4:0` | Base case: return | 4 | 3 | 3 |
| 6 | Second leaf returns | `#1:2 → #2:1` | Both calls done: return | 4 | 2 | 3 |
| 7 | First branch completed | `#1:2` | Next: call B | 4 | 1 | 3 |
| 8 | Enter second branch | `#1:2 → #5:1` | Next: call A | 5 | 2 | 3 |
| 9 | Reach third base case | `#1:2 → #5:1 → #6:0` | Base case: return | 6 | 3 | 3 |
| 10 | Third leaf returns | `#1:2 → #5:1` | Next: call B | 6 | 2 | 3 |
| 11 | Enter final leaf | `#1:2 → #5:1 → #7:0` | Base case: return | 7 | 3 | 3 |
| 12 | Final leaf returns | `#1:2 → #5:1` | Both calls done: return | 7 | 2 | 3 |
| 13 | Second branch completed | `#1:2` | Both calls done: return | 7 | 1 | 3 |
| 14 | Root returns | Empty | Done | 7 | 0 | 3 |

## 5. Why time and stack space differ

| Measure | For `explore(2)` | For `explore(n)` |
|---|---:|---|
| Total invocations | 7 | 2^(n+1) − 1 |
| Maximum simultaneous frames | 3 | n + 1 |
| Time, constant work per call | — | Θ(2^n) |
| Auxiliary stack space, constant space per frame | — | Θ(n) as n grows |

At each non-base node, two child calls are made. The call-count recurrence is `T(0) = 1`, `T(n) = 1 + 2T(n-1)`. A single path from root to base case has `n + 1` frames; sibling branches are executed sequentially.

**Not every branching recursive algorithm is exponential.** Tree DFS typically visits each node once, so time is O(number of nodes) and auxiliary stack space is O(tree height), assuming constant frame size.

## 6. Important misconception and correction

Initial reasoning: if a recursive algorithm makes 100 calls, it must need 100 simultaneous stack frames or overflow.

Correction: completed calls return and their frames are removed before later sibling calls begin. A total of 100 calls with peak depth 10 needs at most 10 simultaneous recursive frames, not 100. No overflow follows merely from making 100 calls; excessive nesting may cause one.

## 7. Quick revision

- Call tree = history/structure of every invocation.
- Call stack = only currently unfinished invocations, including suspended callers.
- Calls with identical arguments may be separate invocations.
- In sequential Python, call A completes before call B starts.
- Time depends on total work; stack space depends on maximum simultaneous depth and per-frame space.

**Interview articulation:** The first recursive branch finishes and its frames are popped. The original invocation resumes at its second recursive call. Therefore the total number of calls can be much larger than the maximum number of simultaneous stack frames.