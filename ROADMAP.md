# DSA Learning Roadmap

Learn patterns in the order recorded by the repository's [pattern index](patterns/README.md). Chapter numbers preserve the intended learning sequence; preparation priority determines what to study first when time is limited.

## Current progress

- **11 of 23 chapters** have completed preliminary/core coverage (10 of 15 mandatory chapters).
- **Current practice:** mixed Easy to Easy/Medium problems from covered patterns, emphasizing independent reasoning, complete correctness conditions, index boundaries and counterexamples.
- **Next new chapter:** Pattern 12 — Intervals, when new-pattern study resumes. Pattern 13 — Graph DFS and BFS follows.
- The completed chapter numbers (01–11) are unchanged. Intervals and Data Structure Design are newly planned; they are not yet completed.
- Pattern 11 — Binary Search Tree preliminary core coverage is complete; six problems are covered, with Delete Node deferred to revision. See the [chapter README](patterns/11-binary-search-tree/).

## Interview preparation priority

Priority is a preparation recommendation for senior/staff software engineering interviews (especially backend/platform roles) where coding rounds mostly use Easy and Medium problems. It is not a universal employer requirement or a measured question-frequency ranking.

- **Mandatory:** master the core Easy/Medium variants before treating DSA preparation as ready.
- **Recommended:** cover after mandatory fundamentals are reliable; raise priority for target-company signals.
- **Optional:** defer when preparation time is limited; revisit for more algorithm-heavy interviews.

Priority refers to core variants, not every advanced problem in a chapter. Chapter completion and independent interview readiness are separate.

## Pattern roadmap

| Number | Pattern | Status | Easy–Medium interview priority | Material |
| --- | --- | --- | --- | --- |
| 01 | Hashing | Completed | Mandatory | [Chapter](patterns/01-hashing/) |
| 02 | Two Pointers | Completed | Mandatory | [Chapter](patterns/02-two-pointers/) |
| 03 | Sliding Window | Completed | Mandatory | [Chapter](patterns/03-sliding-window/) |
| 04 | Prefix Sum | Completed | Mandatory | [Chapter](patterns/04-prefix-sum/) |
| 05 | Binary Search | Completed | Mandatory | [Chapter](patterns/05-binary-search/) |
| 06 | Stack | Completed | Mandatory | [Chapter](patterns/06-stack/) |
| 07 | Monotonic Stack | Completed (preliminary; revision pending) | Recommended | [Chapter](patterns/07-monotonic-stack/) |
| 08 | Linked List Pointers | Completed (core; Reorder List deferred to revision) | Mandatory | [Chapter](patterns/08-linked-list-pointers/) |
| 09 | Heap / Priority Queue | Completed (preliminary core; Median deferred to revision) | Mandatory | [Chapter](patterns/09-heap-priority-queue/) |
| 10 | Tree DFS and BFS | Completed (preliminary core; revision pending) | Mandatory | [Chapter](patterns/10-tree-dfs-bfs/) |
| 11 | Binary Search Tree | Completed (preliminary core; Delete Node deferred to revision) | Mandatory | [Chapter](patterns/11-binary-search-tree/) |
| 12 | Intervals | Next | Mandatory | — |
| 13 | Graph DFS and BFS | Planned | Mandatory | — |
| 14 | Topological Sort | Planned | Recommended | — |
| 15 | Union Find | Planned | Optional | — |
| 16 | Greedy | Planned | Mandatory | — |
| 17 | Data Structure Design | Planned | Mandatory | — |
| 18 | Backtracking | Planned | Recommended | — |
| 19 | Binary Search on Answer | Planned | Recommended | — |
| 20 | One-Dimensional DP | Planned | Mandatory | — |
| 21 | Two-Dimensional DP | Planned | Optional | — |
| 22 | Knapsack-Style DP | Planned | Optional | — |
| 23 | Subsequence DP | Planned | Optional | — |

## Remaining chapter scope

| Number | Pattern | Core learning scope |
| --- | --- | --- |
| 12 | Intervals | Sort by endpoints; overlap and touching-boundary rules; merge/insert intervals; meeting rooms. |
| 13 | Graph DFS and BFS | Adjacency lists, grid traversal, visited-state timing; BFS with Queue (ArrayDeque), iterative DFS with Stack (Deque/ArrayDeque), recursive DFS. |
| 14 | Topological Sort | Kahn's algorithm (indegree + queue), cycle detection; understand DFS-based alternative. |
| 15 | Union Find | Connected components, path compression, union by rank/size. |
| 16 | Greedy | Local choice, exchange/correctness argument, simple scheduling and reachability. |
| 17 | Data Structure Design | LRU Cache (HashMap + doubly linked list), Min Stack, Design HashMap; API contracts and operation complexity. |
| 18 | Backtracking | Recursive choose/explore/undo, subsets, permutations, combinations. |
| 19 | Binary Search on Answer | Monotonic feasibility, search boundaries and termination. |
| 20 | One-Dimensional DP | Basic state and transition, base cases; Climbing Stairs, House Robber. |
| 21 | Two-Dimensional DP | Grid DP and basic two-index state transitions. |
| 22 | Knapsack-Style DP | Take/skip state, capacity, iteration direction. |
| 23 | Subsequence DP | Sequence alignment and state transitions; e.g. Longest Common Subsequence. |

## Revision backlog

- 07 — Monotonic Stack: independent revision.
- 08 — Linked List Pointers: Reorder List.
- 09 — Heap / Priority Queue: Find Median from Data Stream (advanced; defer if targeting Easy/Medium).
- 10 — Tree DFS and BFS: independent revision.
- 11 — Binary Search Tree: Delete Node in a BST.

Deferred problems remain separate from the mandatory core of each chapter.

## Interview practice progression

1. Consolidate covered patterns with unseen mixed Easy problems; prioritize correctness over speed.
2. Progress to Easy/Medium and then standard Medium only when requirements, invariant, boundaries, Java implementation and manual tests are consistently reliable.
3. Resume mandatory new chapters first when ready; cover recommended and optional chapters according to target-company expectations and available time.
4. Introduce timed mixed practice and mock interviews gradually. Track recurring mistakes and retry them independently.

## Chapter workflow

1. Read a clear problem statement and input/output examples.
2. Think aloud about brute force and recognition clues.
3. Define the invariant, state representation, and exact update conditions.
4. Implement in Java and review mistakes.
5. Consolidate solutions, walkthroughs, revision notes, and indexes.
6. Revisit independently before claiming mastery.

Completion labels describe preliminary chapter progress, not a claim that every problem was independently solved. Keep reasoning-only, guided, independent, reference-implementation, and deferred statuses explicit.
