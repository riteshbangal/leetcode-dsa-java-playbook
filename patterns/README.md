# DSA Pattern Index & Learning Progress

The single place to track pattern coverage, learning status, revision needs and recursion dependencies. For the target curriculum without progress tracking, see the [roadmap](../ROADMAP.md).

## Structured learning path

<p align="center">
  <a href="../assets/structured-dsa-path.webp"><img src="../assets/structured-dsa-path.webp" alt="Structured DSA Path: seven learning phases, optional patterns, and daily practice workflow" width="720"></a>
</p>

## Progress overview

| Scope | Core complete | Remaining | Coverage |
| --- | ---: | ---: | --- |
| Mandatory patterns | 11 / 15 | 4 | **73%** |
| Recommended patterns | 1 / 4 | 3 | **25%** |
| Optional patterns | 0 / 4 | 4 | **0%** |
| All numbered patterns | 12 / 23 | 11 | **52%** |

```text
Mandatory  [███████████████░░░░░]  73%
Overall    [██████████░░░░░░░░░░]  52%
```

> **Most recently completed:** 12 — Intervals (five core problems). Independent revision, optional Minimum Number of Arrows and supplementary sweep-line practice remain pending.
>
> **Next in the repository roadmap:** 13 — Greedy, then Binary Search on Answer and a Recursion Fundamentals deep dive before Graph DFS/BFS.

Coverage counts chapters with preliminary/core completion, not mastery or the percentage of all possible DSA topics. In-progress and reference-only chapters are excluded. Recursion is an unnumbered foundation and is excluded from the denominator. Percentages are rounded.

## Pattern list

| # | Pattern / foundation | Interview priority | Learning status | Material |
| --- | --- | --- | --- | --- |
| 01 | Hashing | Mandatory | Complete | [Chapter](01-hashing/) |
| 02 | Two Pointers | Mandatory | Complete | [Chapter](02-two-pointers/) |
| 03 | Sliding Window | Mandatory | Complete | [Chapter](03-sliding-window/) |
| 04 | Prefix Sum | Mandatory | Complete | [Chapter](04-prefix-sum/) |
| 05 | Binary Search | Mandatory | Complete | [Chapter](05-binary-search/) |
| 06 | Stack | Mandatory | Complete | [Chapter](06-stack/) |
| 07 | Monotonic Stack | Recommended | Core complete; revision pending | [Chapter](07-monotonic-stack/) |
| 08 | Linked List Pointers | Mandatory | Core complete; revision pending | [Chapter](08-linked-list-pointers/) |
| 09 | Heap / Priority Queue | Mandatory | Core complete; revision pending | [Chapter](09-heap-priority-queue/) |
| 10 | Tree DFS and BFS | Mandatory | Core complete; revision pending | [Chapter](10-tree-dfs-bfs/) |
| 11 | Binary Search Tree | Mandatory | Core complete; revision pending | [Chapter](11-binary-search-tree/) |
| 12 | Intervals & Sweep Line | Mandatory | Core intervals complete; revision and sweep line pending | [Chapter](12-intervals/) |
| 13 | Greedy | Mandatory | Next | [Roadmap](../ROADMAP.md) |
| 14 | Binary Search on Answer | Recommended | Planned | [Roadmap](../ROADMAP.md) |
| — | Recursion Fundamentals | Foundational | Planned before Graph DFS/BFS | [Roadmap](../ROADMAP.md) |
| 15 | Graph DFS and BFS | Mandatory | Planned | [Roadmap](../ROADMAP.md) |
| 16 | Topological Sort | Recommended | Planned | [Roadmap](../ROADMAP.md) |
| 17 | Union Find | Optional | Planned | [Roadmap](../ROADMAP.md) |
| 18 | Data Structure Design | Mandatory | Reference coverage; consolidation pending | [Composite problems](../composite-problems/README.md) |
| 19 | Backtracking | Recommended | Planned | [Roadmap](../ROADMAP.md) |
| 20 | One-Dimensional DP | Mandatory | Planned | [Roadmap](../ROADMAP.md) |
| 21 | Two-Dimensional DP | Optional | Planned | [Roadmap](../ROADMAP.md) |
| 22 | Knapsack-Style DP | Optional | Planned | [Roadmap](../ROADMAP.md) |
| 23 | Subsequence DP | Optional | Planned | [Roadmap](../ROADMAP.md) |

### Priority and status legend

- **Mandatory / Recommended / Optional:** preparation priority for predominantly Easy/Medium Senior/Staff coding interviews; not a universal hiring requirement.
- **Foundational:** prerequisite skill, outside the numbered pattern count.
- **Complete / Core complete:** preliminary or core curriculum covered; independent revision may still be required.
- **In progress / Next / Planned:** current chapter, following chapter or future learning.
- **Reference coverage:** solutions and explanations exist; independent implementation and consolidation are not yet verified.

## Recursion requirements by pattern

Recursion is an implementation technique, not a prerequisite for every DSA problem. The column below describes **learning importance**, not a claim that an iterative alternative is impossible.

| # | Pattern | Recursion importance | Recommended Java approach |
| --- | --- | --- | --- |
| 01 | Hashing | Not needed | HashMap / HashSet and loops |
| 02 | Two Pointers | Not needed | Iterative pointer movement |
| 03 | Sliding Window | Not needed | Iterative expansion and shrinking |
| 04 | Prefix Sum | Not needed | Iterative accumulation |
| 05 | Binary Search | Optional | Iterative boundary search; recursive variant for practice |
| 06 | Stack | Not needed | Deque / ArrayDeque |
| 07 | Monotonic Stack | Not needed | Deque / ArrayDeque with monotonic invariant |
| 08 | Linked List Pointers | Optional | Iterative rewiring; recursive reversal as reinforcement |
| 09 | Heap / Priority Queue | Not needed | PriorityQueue and loops |
| 10 | Tree DFS and BFS | High for DFS | Recursive DFS for subtree composition; iterative DFS also useful; BFS with queue |
| 11 | Binary Search Tree | Useful | Iterative ordered search; recursive validation or subtree updates |
| 12 | Intervals & Sweep Line | Not needed | Sorting, loops, heaps or event processing |
| 13 | Greedy | Not needed | Iterative safe choices and state updates |
| 14 | Binary Search on Answer | Not needed | Iterative search with feasibility predicate |
| — | Recursion Fundamentals | Core skill | Call-stack tracing, function contracts, base cases and return propagation |
| 15 | Graph DFS and BFS | High for DFS | Learn recursive and iterative DFS; BFS with ArrayDeque; prefer iteration for deep graphs |
| 16 | Topological Sort | Optional | Kahn’s indegree + queue; recursive DFS alternative |
| 17 | Union Find | Optional | Iterative find with path compression; recursive find also valid |
| 18 | Data Structure Design | Not needed for core scope | Compose collections, pointers and API operations |
| 19 | Backtracking | High | Recursive choose/explore/undo; explicit-stack alternatives exist |
| 20 | One-Dimensional DP | Useful | Bottom-up tabulation; top-down memoization for deriving states |
| 21 | Two-Dimensional DP | Useful | Iterative table or recursive memoization |
| 22 | Knapsack-Style DP | Useful | Bottom-up take/skip; top-down memoization for state design |
| 23 | Subsequence DP | Useful | Bottom-up tables; recursive memoization for decomposition |

**Recursion study focus:** master independent stack frames, base cases, termination, pending operations, result propagation, multiple branches, Java reference semantics, shared-state restoration and recursion depth. Then revisit tree DFS before starting graph DFS. Java does not guarantee tail-call optimization; use an explicit stack when recursion depth risks overflow.

## Data Structure Design consolidation

Pattern 18 reuses existing material rather than duplicating implementations:

| Material | Current coverage |
| --- | --- |
| [LRU Cache](../composite-problems/lru-cache/) | Reference solution; independent practice pending |
| [Insert Delete GetRandom O(1)](../composite-problems/insert-delete-getrandom/) | Reference solution; independent practice pending |
| [Time-Based Key-Value Store](../composite-problems/time-based-key-value-store/) | Reference solution; independent practice pending |
| [FIFO, LFU and MRU variants](../composite-problems/README.md) | Reference material; additional breadth |
| [Min Stack](06-stack/) | Previously covered in Stack |
| Design HashMap | Planned consolidation exercise |

Complete the core API/invariant and complexity assessment independently before marking the chapter complete. Advanced cache variants are supplementary.

## Revision backlog

| Pattern | Revision focus |
| --- | --- |
| 07 — Monotonic Stack | Independent boundary and amortized-complexity practice |
| 08 — Linked List Pointers | Reorder List |
| 09 — Heap / Priority Queue | Find Median from Data Stream (advanced) |
| 10 — Tree DFS and BFS | Independent revision and recursive execution |
| 11 — Binary Search Tree | Delete Node in a BST |
| 12 — Intervals & Sweep Line | Independent revision of five core problems; optional Minimum Number of Arrows and supplementary sweep-line/event-counting practice deferred |

## Chapter conventions

Each numbered folder is created when study starts and contains recognition clues, invariants, walkthroughs, pseudocode, Java solutions, complexity, mistakes and revision prompts. Use lowercase kebab-case names and keep one canonical implementation per problem. Track independent, guided, reference and deferred learning accurately in each chapter.

For standalone material see [LeetCode problems](../problems/leetcode/); for combined techniques see [composite problems](../composite-problems/README.md).
